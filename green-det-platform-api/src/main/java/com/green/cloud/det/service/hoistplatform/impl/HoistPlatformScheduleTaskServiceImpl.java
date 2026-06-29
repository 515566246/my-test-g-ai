package com.green.cloud.det.service.hoistplatform.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.det.api.dto.req.AlgorithmEarthworkDTO;
import com.green.cloud.det.controller.admin.reqdto.ScheduleTaskPageReqDTO;
import com.green.cloud.det.controller.admin.respdto.ScheduleTaskRespDTO;
import com.green.cloud.det.entity.DetHoistPlatformScheduleTaskPO;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.enums.road.HuadianScheduleTaskStatusEnum;
import com.green.cloud.det.mapper.DetHoistPlatformScheduleTaskMapper;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.hoistplatform.HoistPlatformScheduleTaskService;
import com.green.cloud.det.service.hoistplatform.dto.HoistPlatformScheduleTaskDTO;
import com.green.cloud.det.service.roadtask.dto.TaskCallbackResultDTO;
import com.green.cloud.det.service.windturbine.impl.WindTurbineScheduleTaskServiceImpl;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 吊装平台施工调度任务Service实现
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Service
@Slf4j
public class HoistPlatformScheduleTaskServiceImpl extends ServiceImpl<DetHoistPlatformScheduleTaskMapper, DetHoistPlatformScheduleTaskPO>
        implements HoistPlatformScheduleTaskService {

    @Autowired
    private DetNewFileProcessService detNewFileProcessService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean generateScheduleTask(HoistPlatformScheduleTaskDTO taskDTO, Long projectId) {
        // 生成任务编号：风机编号_工序_日期
        String taskNo = String.format("%s_%02d_%s",
                taskDTO.getPlatformCode(),
                taskDTO.getProcessCode(),
                taskDTO.getEndDate().replace("-", ""));

        // 检查是否已存在完成或处理中的任务
        if (!canCreateNewTask(taskNo)) {
            log.info("吊装平台任务已存在且无需创建: taskNo={}", taskNo);
            return false;
        }

        // 创建新任务
        DetHoistPlatformScheduleTaskPO taskPO = new DetHoistPlatformScheduleTaskPO();
        taskPO.setTaskNo(taskNo);
        taskPO.setPlatformCode(taskDTO.getPlatformCode());
        taskPO.setTurbineNo(taskDTO.getTurbineNo());
        taskPO.setProcessCode(taskDTO.getProcessCode());
        taskPO.setProcessName(taskDTO.getProcessName());
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PENDING.getCode());
        taskPO.setStartDate(taskDTO.getStartDate());
        taskPO.setEndDate(taskDTO.getEndDate());
        taskPO.setFileCount(taskDTO.getFileList() != null ? taskDTO.getFileList().size() : 0);
        taskPO.setFileListJson(JsonUtil.obj2json(taskDTO.getFileList()));
        taskPO.setRemoteBasePath(taskDTO.getRemoteBasePath());
        taskPO.setDescription(taskDTO.getDescription());
        taskPO.setStartTime(LocalDateTime.now());
        taskPO.setProcessStatus(taskDTO.getProcessStatus());
        taskPO.setFileProcessId(taskDTO.getFileProcessId());
        taskPO.setProjectId(projectId);
        taskPO.setSpecialProcess(taskDTO.getSpecialProcess());

        boolean result = save(taskPO);
        if (result) {
            if (taskDTO.getFileProcessId() != null) {
                detNewFileProcessService.updateStatusByFileProcessId(taskDTO.getFileProcessId(), FileProcessStatusEnum.PROCESSED);
            }
            log.info("成功创建吊装平台调度任务: taskNo={}, 风机={}, 工序={}, 文件数={}",
                    taskNo, taskDTO.getTurbineNo(), taskDTO.getProcessName(), taskPO.getFileCount());
        }

        return result;
    }

    @Override
    public DetHoistPlatformScheduleTaskPO getByTaskNo(String taskNo) {
        LambdaQueryWrapper<DetHoistPlatformScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetHoistPlatformScheduleTaskPO::getTaskNo, taskNo);
        wrapper.orderByDesc(DetHoistPlatformScheduleTaskPO::getCreateTime);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<DetHoistPlatformScheduleTaskPO> listPendingTasks() {
        LambdaQueryWrapper<DetHoistPlatformScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetHoistPlatformScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode());
        wrapper.orderByAsc(DetHoistPlatformScheduleTaskPO::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<DetHoistPlatformScheduleTaskPO> listPendingTasksByProjectId(Long projectId) {
        LambdaQueryWrapper<DetHoistPlatformScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetHoistPlatformScheduleTaskPO::getProjectId, projectId);
        wrapper.eq(DetHoistPlatformScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode());
        wrapper.orderByAsc(DetHoistPlatformScheduleTaskPO::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToProcessing(Long taskId) {
        DetHoistPlatformScheduleTaskPO taskPO = new DetHoistPlatformScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PROCESSING.getCode());
        taskPO.setStartTime(LocalDateTime.now());
        return updateById(taskPO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToCompleted(Long taskId, String localPath) {
        DetHoistPlatformScheduleTaskPO taskPO = new DetHoistPlatformScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.COMPLETED.getCode());
        taskPO.setFinishTime(LocalDateTime.now());
        if (localPath != null) {
            taskPO.setLocalPath(localPath);
        }
        return updateById(taskPO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToFailed(Long taskId, String failReason) {
        DetHoistPlatformScheduleTaskPO taskPO = new DetHoistPlatformScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.FAILED.getCode());
        taskPO.setFinishTime(LocalDateTime.now());
        taskPO.setFailReason(failReason);
        return updateById(taskPO);
    }

    @Override
    public boolean canCreateNewTask(String taskNo) {
        DetHoistPlatformScheduleTaskPO existingTask = getByTaskNo(taskNo);
        // 如果不存在任务，可以创建
        return existingTask == null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToDispatched(Long taskId, String thirdPartyUrl, String requestParams) {
        DetHoistPlatformScheduleTaskPO taskPO = new DetHoistPlatformScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.DISPATCHED.getCode());
        taskPO.setThirdPartyUrl(thirdPartyUrl);
        taskPO.setRequestParamsJson(requestParams);
        taskPO.setStartTime(LocalDateTime.now());
        boolean result = updateById(taskPO);
        if (result) {
            log.info("吊装平台任务已分发: taskId={}, thirdPartyUrl={}", taskId, thirdPartyUrl);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleCallback(Long taskId, AlgorithmEarthworkDTO callbackData) {
        DetHoistPlatformScheduleTaskPO updatePO = getById(taskId);
        if (updatePO == null) {
            log.error("吊装平台任务不存在: taskId={}", callbackData.getTaskId());
            return false;
        }
        updatePO.setId(taskId);
        updatePO.setStatus(HuadianScheduleTaskStatusEnum.COMPLETED.getCode());
        if (!callbackData.getSuccess()) {
            updatePO.setStatus(HuadianScheduleTaskStatusEnum.FAILED.getCode());
            updateById(updatePO);
        }
        updatePO.setCallbackDataJson(JsonUtil.obj2json(callbackData));
        updatePO.setCallbackTime(LocalDateTime.now());
        updatePO.setFinishTime(LocalDateTime.now());

        // 2. 构建更新对象
        updatePO.setFileCount(callbackData.getFileCount());
//        AlgorithmEarthworkDTO.EarthworkVolumeDTO volumeJson = callbackData.getEarthworkVVolume();
//        // 4. 记录体积计算结果的关键信息到description
//        if (Objects.nonNull(volumeJson)) {
//            try {
//                String volumeInfo = String.format("净方量: %.3f, 挖方: %.3f, 填方: %.3f",
//                        volumeJson.getNetVolume(), volumeJson.getCutVolume(), volumeJson.getFillVolume());
//                String desc = updatePO.getDescription() != null ?
//                        updatePO.getDescription() + "; " + volumeInfo : volumeInfo;
//                updatePO.setDescription(desc);
//            } catch (Exception e) {
//                log.warn("吊装平台体积数据解析失败: taskId={}", callbackData.getTaskId());
//            }
//        }
        boolean result = updateById(updatePO);
        if (result) {
            log.info("吊装平台任务回调处理完成: taskId={}", taskId);

        }
        return result;
    }

    @Override
    public boolean handleTaskCallback(TaskCallbackResultDTO callbackResult) {
        return false;
    }

    @Override
    public DetHoistPlatformScheduleTaskPO getByThirdPartyTaskId(String thirdPartyTaskId) {
        return null;
    }


    @Override
    public PageResult<ScheduleTaskRespDTO> getPage(ScheduleTaskPageReqDTO pageReqDTO) {
        LambdaQueryWrapperX<DetHoistPlatformScheduleTaskPO> queryWrapper = new LambdaQueryWrapperX<DetHoistPlatformScheduleTaskPO>()
                .eqIfPresent(DetHoistPlatformScheduleTaskPO::getProjectId, pageReqDTO.getProjectId())
                .eqIfPresent(DetHoistPlatformScheduleTaskPO::getStatus, pageReqDTO.getStatus())
                .geIfPresent(DetHoistPlatformScheduleTaskPO::getCreateTime, pageReqDTO.getCreateTimeStart())
                .leIfPresent(DetHoistPlatformScheduleTaskPO::getCreateTime, pageReqDTO.getCreateTimeEnd())
                .orderByDesc(DetHoistPlatformScheduleTaskPO::getCreateTime);

        PageResult<DetHoistPlatformScheduleTaskPO> pageResult = baseMapper.selectPage(pageReqDTO, queryWrapper);
        List<ScheduleTaskRespDTO> respList = pageResult.getList().stream().map(this::convertToRespDTO).collect(java.util.stream.Collectors.toList());
        return new PageResult<>(respList, pageResult.getTotal());
    }

    @Override
    public boolean updateToPending(Long id) {
        DetHoistPlatformScheduleTaskPO taskPO = new DetHoistPlatformScheduleTaskPO();
        taskPO.setId(id);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PENDING.getCode());
        return updateById(taskPO);
    }

    private ScheduleTaskRespDTO convertToRespDTO(DetHoistPlatformScheduleTaskPO po) {
        ScheduleTaskRespDTO dto = new ScheduleTaskRespDTO();
        dto.setId(po.getId());
        dto.setFileNames(WindTurbineScheduleTaskServiceImpl.parseFileNames(po.getFileListJson()));
        dto.setStartDate(po.getStartDate());
        dto.setEndDate(po.getEndDate());
        dto.setFailReason(po.getFailReason());
        return dto;
    }

}
