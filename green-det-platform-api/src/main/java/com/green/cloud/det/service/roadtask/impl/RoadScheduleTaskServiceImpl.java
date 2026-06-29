package com.green.cloud.det.service.roadtask.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.det.api.dto.req.AlgorithmEarthworkDTO;
import com.green.cloud.det.api.dto.req.RoadSectionConstructionDataUpdateReqDTO;
import com.green.cloud.det.controller.admin.reqdto.ProjectRoadShowReq;
import com.green.cloud.det.controller.admin.reqdto.ScheduleTaskPageReqDTO;
import com.green.cloud.det.controller.admin.respdto.ScheduleTaskRespDTO;
import com.green.cloud.det.entity.DetRoadScheduleTaskPO;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.enums.road.HuadianScheduleTaskStatusEnum;
import com.green.cloud.det.enums.road.RoadProcessEnum;
import com.green.cloud.det.mapper.DetRoadScheduleTaskMapper;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.constructiondata.RoadSectionConstructionDataService;
import com.green.cloud.det.service.roadtask.RoadScheduleTaskService;
import com.green.cloud.det.service.roadtask.dto.RoadScheduleTaskDTO;
import com.green.cloud.det.service.roadtask.dto.RoadThirdCallBackDTO;
import com.green.cloud.det.service.windturbine.impl.WindTurbineScheduleTaskServiceImpl;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 道路施工调度任务Service实现
 *
 * @author wuxy
 * @date 2026-03-18
 */
@Service
@Slf4j
public class RoadScheduleTaskServiceImpl extends ServiceImpl<DetRoadScheduleTaskMapper, DetRoadScheduleTaskPO>
        implements RoadScheduleTaskService {

    @Autowired
    private DetNewFileProcessService detNewFileProcessService;
    @Autowired
    private RoadSectionConstructionDataService roadSectionConstructionDataService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean generateScheduleTask(RoadScheduleTaskDTO taskDTO, Long projectId) {
        // 生成任务编号
        String taskNo = String.format("%s_%s_%s_%s_%d_%s",
                taskDTO.getFileProcessId(),
                taskDTO.getRoadName(),
                taskDTO.getStartPile(),
                taskDTO.getEndPile(),
                taskDTO.getProcessCode(), taskDTO.getSpecialProcess());

        // 检查是否已存在完成或处理中的任务
        if (!canCreateNewTask(taskNo)) {
            log.info("任务已存在且无需创建: taskNo={}", taskNo);
            return false;
        }

        // 创建新任务
        DetRoadScheduleTaskPO taskPO = new DetRoadScheduleTaskPO();
        taskPO.setTaskNo(taskNo);
        taskPO.setRoadName(taskDTO.getRoadName());
        taskPO.setStartPile(taskDTO.getStartPile());
        taskPO.setEndPile(taskDTO.getEndPile());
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
        taskPO.setSpecialProcess(taskDTO.getSpecialProcess() ? 1 : 0);
        taskPO.setProcessStatus(taskDTO.getProcessStatus());
        taskPO.setFileProcessId(taskDTO.getFileProcessId());
        taskPO.setProjectId(projectId);
        boolean result = save(taskPO);
        if (result) {
            detNewFileProcessService.updateStatusByFileProcessId(taskDTO.getFileProcessId(), FileProcessStatusEnum.PROCESSED);
            log.info("成功创建调度任务: taskNo={}, 文件数={}", taskNo, taskPO.getFileCount());
        }

        return result;
    }

    @Override
    public DetRoadScheduleTaskPO getByTaskNo(String taskNo) {
        LambdaQueryWrapper<DetRoadScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetRoadScheduleTaskPO::getTaskNo, taskNo);
        wrapper.orderByDesc(DetRoadScheduleTaskPO::getCreateTime);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<DetRoadScheduleTaskPO> listPendingTasks() {
        LambdaQueryWrapper<DetRoadScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetRoadScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode());
        wrapper.orderByAsc(DetRoadScheduleTaskPO::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<DetRoadScheduleTaskPO> listPendingTasksByProjectId(Long projectId) {
        LambdaQueryWrapper<DetRoadScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetRoadScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode());
        wrapper.orderByAsc(DetRoadScheduleTaskPO::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToProcessing(Long taskId) {
        DetRoadScheduleTaskPO taskPO = new DetRoadScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PROCESSING.getCode());
        taskPO.setStartTime(LocalDateTime.now());
        return updateById(taskPO);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateToPending(Long taskId) {
        DetRoadScheduleTaskPO taskPO = new DetRoadScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PENDING.getCode());
        return updateById(taskPO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToCompleted(Long taskId, String localPath) {
        DetRoadScheduleTaskPO taskPO = new DetRoadScheduleTaskPO();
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
        DetRoadScheduleTaskPO taskPO = new DetRoadScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.FAILED.getCode());
        taskPO.setFinishTime(LocalDateTime.now());
        taskPO.setFailReason(failReason);
        return updateById(taskPO);
    }

    @Override
    public boolean canCreateNewTask(String taskNo) {
        DetRoadScheduleTaskPO existingTask = getByTaskNo(taskNo);
        // 如果不存在任务，可以创建
        return existingTask == null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToDispatched(Long taskId, String thirdPartyUrl, String requestParams) {
        DetRoadScheduleTaskPO taskPO = new DetRoadScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.DISPATCHED.getCode());
        taskPO.setThirdPartyUrl(thirdPartyUrl);
        taskPO.setRequestParamsJson(requestParams);
        taskPO.setStartTime(LocalDateTime.now());
        boolean result = updateById(taskPO);
        if (result) {
            log.info("任务已分发: taskId={}, thirdPartyUrl={}", taskId, thirdPartyUrl);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleCallback(Long taskId, AlgorithmEarthworkDTO callbackData) {
        DetRoadScheduleTaskPO taskPO = getById(taskId);
        if (Objects.isNull(taskPO)) {
            log.error("任务不存在: taskId={}", callbackData.getTaskId());
            return false;
        }
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.COMPLETED.getCode());
        if (!callbackData.getSuccess()) {
            taskPO.setStatus(HuadianScheduleTaskStatusEnum.FAILED.getCode());
        }
        taskPO.setCallbackDataJson(JsonUtil.obj2json(callbackData));
        taskPO.setCallbackTime(LocalDateTime.now());
        taskPO.setFinishTime(LocalDateTime.now());
        taskPO.setFileCount(callbackData.getFileCount());
//        AlgorithmEarthworkDTO.EarthworkVolumeDTO volumeJson = callbackData.getEarthworkVVolume();
//        //记录体积计算结果的关键信息到description
//        if (Objects.nonNull(volumeJson)) {
//            try {
//                String volumeInfo = String.format("净方量: %.3f, 挖方: %.3f, 填方: %.3f",
//                        volumeJson.getNetVolume(), volumeJson.getCutVolume(), volumeJson.getFillVolume());
//                String desc = taskPO.getDescription() != null ?
//                        taskPO.getDescription() + "; " + volumeInfo : volumeInfo;
//                taskPO.setDescription(desc);
//            } catch (Exception e) {
//                log.warn("体积数据解析失败: taskId={}", callbackData.getTaskId());
//            }
//        }
        updateById(taskPO);

        log.info("[road]任务回调处理完成: taskId={}", taskId);
//        if (result && taskPO.getProcessCode().equals(RoadProcessEnum.EARTHWORK.getCode())) {
//            RoadSectionConstructionDataUpdateReqDTO roadSectionConstructionDataUpdateReqDTO = new RoadSectionConstructionDataUpdateReqDTO();
//            roadSectionConstructionDataUpdateReqDTO.setRoadSection(taskPO.getRoadName());
//            roadSectionConstructionDataUpdateReqDTO.setFillVolume(volumeJson.getFillVolume());
//            roadSectionConstructionDataUpdateReqDTO.setExcavationVolume(volumeJson.getFillVolume());
//            roadSectionConstructionDataUpdateReqDTO.setProjectId(taskPO.getProjectId());
//            String endDate = taskPO.getEndDate();
//            LocalDateTime now = LocalDateTime.now();
//            roadSectionConstructionDataUpdateReqDTO.setYearMonth(now.getYear() + "-" + now.getMonth());
//            if (StringUtils.isNotBlank(endDate) && endDate.contains("-")) {
//                String[] split = endDate.split("-");
//                roadSectionConstructionDataUpdateReqDTO.setYearMonth(split[0] + "-" + split[1]);
//            }
//
//            roadSectionConstructionDataService.updateConstruction(roadSectionConstructionDataUpdateReqDTO);
//            log.info("[road]任务回调更新土石方工程量完成: taskId={}", taskId);
//        }
        return callbackData.getSuccess();
    }


    @Override
    public List<RoadThirdCallBackDTO> getDoneRoadScheduleTaskData(ProjectRoadShowReq req) {
        LambdaQueryWrapper<DetRoadScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetRoadScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.COMPLETED.getCode());
        wrapper.eq(DetRoadScheduleTaskPO::getProjectId, req.getProjectId());
        wrapper.eq(DetRoadScheduleTaskPO::getRoadName, req.getRoadSectionName());
        wrapper.eq(DetRoadScheduleTaskPO::getProcessCode, req.getProcessCode());
        List<DetRoadScheduleTaskPO> list = list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        return list.stream()
                .filter(taskPO -> StringUtils.isNotBlank(taskPO.getCallbackDataJson()))
                .map(taskPO -> {
                    return JsonUtil.json2pojo(taskPO.getCallbackDataJson(), RoadThirdCallBackDTO.class);
                }).toList();
    }

    @Override
    public PageResult<ScheduleTaskRespDTO> getPage(ScheduleTaskPageReqDTO pageReqDTO) {
        LambdaQueryWrapperX<DetRoadScheduleTaskPO> queryWrapper = new LambdaQueryWrapperX<DetRoadScheduleTaskPO>()
                .eqIfPresent(DetRoadScheduleTaskPO::getProjectId, pageReqDTO.getProjectId())
                .eqIfPresent(DetRoadScheduleTaskPO::getStatus, pageReqDTO.getStatus())
                .geIfPresent(DetRoadScheduleTaskPO::getCreateTime, pageReqDTO.getCreateTimeStart())
                .leIfPresent(DetRoadScheduleTaskPO::getCreateTime, pageReqDTO.getCreateTimeEnd())
                .orderByDesc(DetRoadScheduleTaskPO::getCreateTime);

        PageResult<DetRoadScheduleTaskPO> pageResult = baseMapper.selectPage(pageReqDTO, queryWrapper);
        List<ScheduleTaskRespDTO> respList = pageResult.getList().stream().map(this::convertToRespDTO).collect(Collectors.toList());
        return new PageResult<>(respList, pageResult.getTotal());
    }

    private ScheduleTaskRespDTO convertToRespDTO(DetRoadScheduleTaskPO po) {
        ScheduleTaskRespDTO dto = new ScheduleTaskRespDTO();
        dto.setId(po.getId());
        dto.setFileNames(WindTurbineScheduleTaskServiceImpl.parseFileNames(po.getFileListJson()));
        dto.setStartDate(po.getStartDate());
        dto.setEndDate(po.getEndDate());
        dto.setFailReason(po.getFailReason());
        return dto;
    }

}