package com.green.cloud.det.service.substation.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.det.api.dto.req.AlgorithmEarthworkDTO;
import com.green.cloud.det.controller.admin.reqdto.ScheduleTaskPageReqDTO;
import com.green.cloud.det.controller.admin.respdto.ScheduleTaskRespDTO;
import com.green.cloud.det.entity.DetSubstationScheduleTaskPO;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.enums.road.HuadianScheduleTaskStatusEnum;
import com.green.cloud.det.mapper.DetSubstationScheduleTaskMapper;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.roadtask.dto.TaskCallbackResultDTO;
import com.green.cloud.det.service.substation.SubstationScheduleTaskService;
import com.green.cloud.det.service.substation.dto.SubstationScheduleTaskDTO;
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
import java.util.stream.Collectors;

/**
 * 升压站施工调度任务Service实现
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Service
@Slf4j
public class SubstationScheduleTaskServiceImpl extends ServiceImpl<DetSubstationScheduleTaskMapper, DetSubstationScheduleTaskPO>
        implements SubstationScheduleTaskService {

    @Autowired
    private DetNewFileProcessService detNewFileProcessService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean generateScheduleTask(SubstationScheduleTaskDTO taskDTO, Long projectId) {
        // 生成任务编号：建筑物编号_工序_日期
        String taskNo = String.format("%s_%02d_%s",
                taskDTO.getBuildingCode(),
                taskDTO.getProcessCode(),
                taskDTO.getEndDate().replace("-", ""));

        // 检查是否已存在完成或处理中的任务
        if (!canCreateNewTask(taskNo)) {
            log.info("升压站任务已存在且无需创建: taskNo={}", taskNo);
            return false;
        }

        // 创建新任务
        DetSubstationScheduleTaskPO taskPO = new DetSubstationScheduleTaskPO();
        taskPO.setTaskNo(taskNo);
        taskPO.setBuildingCode(taskDTO.getBuildingCode());
        taskPO.setBuildingName(taskDTO.getBuildingName());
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
            log.info("成功创建升压站调度任务: taskNo={}, 建筑物={}, 工序={}, 文件数={}",
                    taskNo, taskDTO.getBuildingCode(), taskDTO.getProcessName(), taskPO.getFileCount());
        }

        return result;
    }

    @Override
    public DetSubstationScheduleTaskPO getByTaskNo(String taskNo) {
        LambdaQueryWrapper<DetSubstationScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetSubstationScheduleTaskPO::getTaskNo, taskNo);
        wrapper.orderByDesc(DetSubstationScheduleTaskPO::getCreateTime);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<DetSubstationScheduleTaskPO> listPendingTasks() {
        LambdaQueryWrapper<DetSubstationScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetSubstationScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode());
        wrapper.orderByAsc(DetSubstationScheduleTaskPO::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<DetSubstationScheduleTaskPO> listPendingTasksByProjectId(Long projectId) {
        LambdaQueryWrapper<DetSubstationScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetSubstationScheduleTaskPO::getProjectId, projectId);
        wrapper.eq(DetSubstationScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode());
        wrapper.orderByAsc(DetSubstationScheduleTaskPO::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToProcessing(Long taskId) {
        DetSubstationScheduleTaskPO taskPO = new DetSubstationScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PROCESSING.getCode());
        taskPO.setStartTime(LocalDateTime.now());
        return updateById(taskPO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToCompleted(Long taskId, String localPath) {
        DetSubstationScheduleTaskPO taskPO = new DetSubstationScheduleTaskPO();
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
        DetSubstationScheduleTaskPO taskPO = new DetSubstationScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.FAILED.getCode());
        taskPO.setFinishTime(LocalDateTime.now());
        taskPO.setFailReason(failReason);
        return updateById(taskPO);
    }

    @Override
    public boolean canCreateNewTask(String taskNo) {
        DetSubstationScheduleTaskPO existingTask = getByTaskNo(taskNo);
        // 如果不存在任务，可以创建
        return existingTask == null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToDispatched(Long taskId, String thirdPartyUrl, String requestParams) {
        DetSubstationScheduleTaskPO taskPO = new DetSubstationScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.DISPATCHED.getCode());
        taskPO.setThirdPartyUrl(thirdPartyUrl);
        taskPO.setRequestParamsJson(requestParams);
        taskPO.setStartTime(LocalDateTime.now());
        boolean result = updateById(taskPO);
        if (result) {
            log.info("升压站任务已分发: taskId={}, thirdPartyUrl={}", taskId, thirdPartyUrl);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleCallback(Long taskId, AlgorithmEarthworkDTO callbackData) {
        DetSubstationScheduleTaskPO taskPO = getById(taskId);
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.COMPLETED.getCode());
        taskPO.setCallbackDataJson(JsonUtil.obj2json(callbackData));
        taskPO.setCallbackTime(LocalDateTime.now());
        taskPO.setFinishTime(LocalDateTime.now());
        boolean result = updateById(taskPO);
        if (result) {
            log.info("升压站任务回调处理完成: taskId={}", taskId);
        }
        return result;
    }

    @Override
    public DetSubstationScheduleTaskPO getByThirdPartyTaskId(String thirdPartyTaskId) {
        LambdaQueryWrapper<DetSubstationScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetSubstationScheduleTaskPO::getThirdPartyTaskId, thirdPartyTaskId);

        return getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleTaskCallback(TaskCallbackResultDTO callbackResult) {
        log.info("开始处理升压站任务回调: taskId={}, projectId={}, success={}",
                callbackResult.getTaskId(), callbackResult.getProjectId(), callbackResult.getSuccess());

        TaskCallbackResultDTO.VolumeParamDTO volumeJson = callbackResult.getVolumeJson();
        // 1. 根据 taskId 查找任务
        DetSubstationScheduleTaskPO updatePO = getById(callbackResult.getTaskId());
        if (updatePO == null) {
            log.error("升压站任务不存在: taskId={}", callbackResult.getTaskId());
            return false;
        }

        // 2. 构建更新对象
        updatePO.setStatus(HuadianScheduleTaskStatusEnum.COMPLETED.getCode());
        if (!callbackResult.getSuccess()) {
            updatePO.setStatus(HuadianScheduleTaskStatusEnum.FAILED.getCode());
        }
        updatePO.setFinishTime(LocalDateTime.now());
        updatePO.setCallbackTime(LocalDateTime.now());
        updatePO.setFileCount(callbackResult.getFileCount());
        // 3. 保存回调数据（完整的回调JSON）
        updatePO.setCallbackDataJson(JsonUtil.obj2json(callbackResult));

        // 4. 记录体积计算结果的关键信息到description
        if (Objects.nonNull(volumeJson)) {
            try {
                String volumeInfo = String.format("净方量: %.3f, 挖方: %.3f, 填方: %.3f",
                        volumeJson.getNet_volume(), volumeJson.getCut_volume(), volumeJson.getFill_volume());
                String desc = updatePO.getDescription() != null ?
                        updatePO.getDescription() + "; " + volumeInfo : volumeInfo;
                updatePO.setDescription(desc);
            } catch (Exception e) {
                log.warn("升压站体积数据解析失败: taskId={}", callbackResult.getTaskId());
            }
        }

        boolean result = updateById(updatePO);
        if (result) {
            log.info("升压站任务回调处理完成: taskId={}, status={}, fileCount={}",
                    callbackResult.getTaskId(), updatePO.getStatus(), callbackResult.getFileCount());
        } else {
            log.error("升压站任务回调更新失败: taskId={}", callbackResult.getTaskId());
        }
        return result;
    }

    @Override
    public PageResult<ScheduleTaskRespDTO> getPage(ScheduleTaskPageReqDTO pageReqDTO) {
        LambdaQueryWrapperX<DetSubstationScheduleTaskPO> queryWrapper = new LambdaQueryWrapperX<DetSubstationScheduleTaskPO>()
                .eqIfPresent(DetSubstationScheduleTaskPO::getProjectId, pageReqDTO.getProjectId())
                .eqIfPresent(DetSubstationScheduleTaskPO::getStatus, pageReqDTO.getStatus())
                .geIfPresent(DetSubstationScheduleTaskPO::getCreateTime, pageReqDTO.getCreateTimeStart())
                .leIfPresent(DetSubstationScheduleTaskPO::getCreateTime, pageReqDTO.getCreateTimeEnd())
                .orderByDesc(DetSubstationScheduleTaskPO::getCreateTime);

        PageResult<DetSubstationScheduleTaskPO> pageResult = baseMapper.selectPage(pageReqDTO, queryWrapper);
        List<ScheduleTaskRespDTO> respList = pageResult.getList().stream().map(this::convertToRespDTO).collect(Collectors.toList());
        return new PageResult<>(respList, pageResult.getTotal());
    }

    @Override
    public boolean updateToPending(Long id) {
        DetSubstationScheduleTaskPO taskPO = new DetSubstationScheduleTaskPO();
        taskPO.setId(id);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PENDING.getCode());
        return updateById(taskPO);
    }

    private ScheduleTaskRespDTO convertToRespDTO(DetSubstationScheduleTaskPO po) {
        ScheduleTaskRespDTO dto = new ScheduleTaskRespDTO();
        dto.setId(po.getId());
        dto.setFileNames(WindTurbineScheduleTaskServiceImpl.parseFileNames(po.getFileListJson()));
        dto.setStartDate(po.getStartDate());
        dto.setEndDate(po.getEndDate());
        dto.setFailReason(po.getFailReason());
        return dto;
    }
}
