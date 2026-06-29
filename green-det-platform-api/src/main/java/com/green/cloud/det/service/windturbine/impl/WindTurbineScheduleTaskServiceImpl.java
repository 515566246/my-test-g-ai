package com.green.cloud.det.service.windturbine.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.det.api.dto.req.AlgorithmEarthworkDTO;
import com.green.cloud.det.api.dto.req.DeviceConstructionDataUpdateReqDTO;
import com.green.cloud.det.controller.admin.reqdto.ScheduleTaskPageReqDTO;
import com.green.cloud.det.controller.admin.respdto.ScheduleTaskRespDTO;
import com.green.cloud.det.entity.DetWindTurbineScheduleTaskPO;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.enums.road.HuadianScheduleTaskStatusEnum;
import com.green.cloud.det.mapper.DetWindTurbineScheduleTaskMapper;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.constructiondata.DeviceConstructionDataService;
import com.green.cloud.det.service.roadtask.dto.TaskCallbackResultDTO;
import com.green.cloud.det.service.windturbine.WindTurbineScheduleTaskService;
import com.green.cloud.det.service.windturbine.dto.WindTurbineScheduleTaskDTO;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 风机基础施工调度任务Service实现
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Service
@Slf4j
public class WindTurbineScheduleTaskServiceImpl extends ServiceImpl<DetWindTurbineScheduleTaskMapper, DetWindTurbineScheduleTaskPO>
        implements WindTurbineScheduleTaskService {

    @Autowired
    private DetNewFileProcessService detNewFileProcessService;
    @Autowired
    private DeviceConstructionDataService deviceConstructionDataService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean generateScheduleTask(WindTurbineScheduleTaskDTO taskDTO, Long projectId) {
        // 生成任务编号：风机编号_工序_日期
        String taskNo = String.format("%s_%02d_%s",
                taskDTO.getTurbineNo(),
                taskDTO.getProcessCode(),
                taskDTO.getEndDate().replace("-", ""));

        // 检查是否已存在完成或处理中的任务
        if (!canCreateNewTask(taskNo)) {
            log.info("风机基础任务已存在且无需创建: taskNo={}", taskNo);
            return false;
        }

        // 创建新任务
        DetWindTurbineScheduleTaskPO taskPO = new DetWindTurbineScheduleTaskPO();
        taskPO.setTaskNo(taskNo);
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
            log.info("成功创建风机基础调度任务: taskNo={}, 风机={}, 工序={}, 文件数={}",
                    taskNo, taskDTO.getTurbineNo(), taskDTO.getProcessName(), taskPO.getFileCount());
        }

        return result;
    }

    @Override
    public DetWindTurbineScheduleTaskPO getByTaskNo(String taskNo) {
        LambdaQueryWrapper<DetWindTurbineScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetWindTurbineScheduleTaskPO::getTaskNo, taskNo);
        wrapper.orderByDesc(DetWindTurbineScheduleTaskPO::getCreateTime);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<DetWindTurbineScheduleTaskPO> listPendingTasks() {
        LambdaQueryWrapper<DetWindTurbineScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetWindTurbineScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode());
        wrapper.orderByAsc(DetWindTurbineScheduleTaskPO::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<DetWindTurbineScheduleTaskPO> listPendingTasksByProjectId(Long projectId) {
        LambdaQueryWrapper<DetWindTurbineScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetWindTurbineScheduleTaskPO::getProjectId, projectId);
        wrapper.eq(DetWindTurbineScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode());
        wrapper.orderByAsc(DetWindTurbineScheduleTaskPO::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToProcessing(Long taskId) {
        DetWindTurbineScheduleTaskPO taskPO = new DetWindTurbineScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PROCESSING.getCode());
        taskPO.setStartTime(LocalDateTime.now());
        return updateById(taskPO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToCompleted(Long taskId, String localPath) {
        DetWindTurbineScheduleTaskPO taskPO = new DetWindTurbineScheduleTaskPO();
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
        DetWindTurbineScheduleTaskPO taskPO = new DetWindTurbineScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.FAILED.getCode());
        taskPO.setFinishTime(LocalDateTime.now());
        taskPO.setFailReason(failReason);
        return updateById(taskPO);
    }

    @Override
    public boolean canCreateNewTask(String taskNo) {
        DetWindTurbineScheduleTaskPO existingTask = getByTaskNo(taskNo);
        // 如果不存在任务，可以创建
        return existingTask == null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateToDispatched(Long taskId, String thirdPartyUrl, String requestParams) {
        DetWindTurbineScheduleTaskPO taskPO = new DetWindTurbineScheduleTaskPO();
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.DISPATCHED.getCode());
        taskPO.setThirdPartyUrl(thirdPartyUrl);
        taskPO.setRequestParamsJson(requestParams);
        taskPO.setStartTime(LocalDateTime.now());
        boolean result = updateById(taskPO);
        if (result) {
            log.info("风机基础任务已分发: taskId={}, thirdPartyUrl={}", taskId, thirdPartyUrl);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleCallback(Long taskId, AlgorithmEarthworkDTO callbackData) {
        DetWindTurbineScheduleTaskPO taskPO = getById(taskId);
        if (Objects.isNull(taskPO)) {
            log.error("风机基础任务不存在: taskId={}", callbackData.getTaskId());
            return false;
        }
        taskPO.setId(taskId);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.COMPLETED.getCode());
        taskPO.setCallbackDataJson(JsonUtil.obj2json(callbackData));
        taskPO.setCallbackTime(LocalDateTime.now());
        taskPO.setFinishTime(LocalDateTime.now());
        taskPO.setFileCount(callbackData.getFileCount());
        //AlgorithmEarthworkDTO.EarthworkVolumeDTO volumeJson = callbackData.getEarthworkVVolume();
        //记录体积计算结果的关键信息到description
//        if (Objects.nonNull(volumeJson)) {
//            try {
//                String volumeInfo = String.format("净方量: %.3f, 挖方: %.3f, 填方: %.3f",
//                        volumeJson.getNetVolume(), volumeJson.getCutVolume(), volumeJson.getFillVolume());
//                String desc = taskPO.getDescription() != null ?
//                        taskPO.getDescription() + "; " + volumeInfo : volumeInfo;
//                taskPO.setDescription(desc);
//            } catch (Exception e) {
//                log.warn("风机基础体积数据解析失败: taskId={}", callbackData.getTaskId());
//            }
//        }
        boolean result = updateById(taskPO);
        log.info("[windTurbine]任务回调处理完成: taskId={}", taskId);
//        if (result) {
//            DeviceConstructionDataUpdateReqDTO updateReqDTO = new DeviceConstructionDataUpdateReqDTO();
//            updateReqDTO.setDeviceName(taskPO.getTurbineNo());
//            updateReqDTO.setFillVolume(volumeJson.getFillVolume());
//            updateReqDTO.setExcavationVolume(volumeJson.getCutVolume());
//            updateReqDTO.setProjectId(taskPO.getProjectId());
//            String endDate = taskPO.getEndDate();
//            LocalDateTime now = LocalDateTime.now();
//            updateReqDTO.setYearMonth(now.getYear() + "-" + now.getMonth());
//            if (StringUtils.isNotBlank(endDate) && endDate.contains("-")) {
//                String[] split = endDate.split("-");
//                updateReqDTO.setYearMonth(split[0] + "-" + split[1]);
//            }
//
//            deviceConstructionDataService.updateConstruction(updateReqDTO);
//            log.info("[windTurbine]任务回调更新土石方工程量完成: taskId={}", taskId);
//        }
        return result;
    }

    @Override
    public DetWindTurbineScheduleTaskPO getByThirdPartyTaskId(String thirdPartyTaskId) {
        LambdaQueryWrapper<DetWindTurbineScheduleTaskPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DetWindTurbineScheduleTaskPO::getThirdPartyTaskId, thirdPartyTaskId);
        return getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleTaskCallback(TaskCallbackResultDTO callbackResult) {
        log.info("开始处理风机基础任务回调: taskId={}, projectId={}, success={}",
                callbackResult.getTaskId(), callbackResult.getProjectId(), callbackResult.getSuccess());

        TaskCallbackResultDTO.VolumeParamDTO volumeJson = callbackResult.getVolumeJson();
        // 1. 根据 taskId 查找任务
        DetWindTurbineScheduleTaskPO updatePO = getById(callbackResult.getTaskId());
        if (updatePO == null) {
            log.error("风机基础任务不存在: taskId={}", callbackResult.getTaskId());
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
                log.warn("风机基础体积数据解析失败: taskId={}", callbackResult.getTaskId());
            }
        }

        boolean result = updateById(updatePO);
        if (result) {
            log.info("风机基础任务回调处理完成: taskId={}, status={}, fileCount={}",
                    callbackResult.getTaskId(), updatePO.getStatus(), callbackResult.getFileCount());
        } else {
            log.error("风机基础任务回调更新失败: taskId={}", callbackResult.getTaskId());
        }
        return result;
    }

    @Override
    public PageResult<ScheduleTaskRespDTO> getPage(ScheduleTaskPageReqDTO pageReqDTO) {
        LambdaQueryWrapperX<DetWindTurbineScheduleTaskPO> queryWrapper = new LambdaQueryWrapperX<DetWindTurbineScheduleTaskPO>()
                .eqIfPresent(DetWindTurbineScheduleTaskPO::getProjectId, pageReqDTO.getProjectId())
                .eqIfPresent(DetWindTurbineScheduleTaskPO::getStatus, pageReqDTO.getStatus())
                .geIfPresent(DetWindTurbineScheduleTaskPO::getCreateTime, pageReqDTO.getCreateTimeStart())
                .leIfPresent(DetWindTurbineScheduleTaskPO::getCreateTime, pageReqDTO.getCreateTimeEnd())
                .orderByDesc(DetWindTurbineScheduleTaskPO::getCreateTime);


        PageResult<DetWindTurbineScheduleTaskPO> pageResult = baseMapper.selectPage(pageReqDTO, queryWrapper);
        List<ScheduleTaskRespDTO> respList = pageResult.getList().stream().map(this::convertToRespDTO).collect(Collectors.toList());
        return new PageResult<>(respList, pageResult.getTotal());
    }

    @Override
    public boolean updateToPending(Long id) {
        DetWindTurbineScheduleTaskPO taskPO = new DetWindTurbineScheduleTaskPO();
        taskPO.setId(id);
        taskPO.setStatus(HuadianScheduleTaskStatusEnum.PENDING.getCode());
        return updateById(taskPO);
    }

    private ScheduleTaskRespDTO convertToRespDTO(DetWindTurbineScheduleTaskPO po) {
        ScheduleTaskRespDTO dto = new ScheduleTaskRespDTO();
        dto.setId(po.getId());
        dto.setFileNames(parseFileNames(po.getFileListJson()));
        dto.setStartDate(po.getStartDate());
        dto.setEndDate(po.getEndDate());
        dto.setFailReason(po.getFailReason());
        return dto;
    }

    public static List<String> parseFileNames(String jsonArrayStr) {
        // 1. 对输入进行非空校验
        if (jsonArrayStr == null || jsonArrayStr.trim().isEmpty()) {
            return Collections.emptyList();
        }

        try {
            // 2. 解析 JSON 字符串为 JSONArray 对象
            JSONArray jsonArray = JSONUtil.parseArray(jsonArrayStr);

            // 3. 使用流式处理提取 fileName 字段
            // 这里使用 Stream API 结合 JSONArray 进行简洁处理
            return jsonArray.stream()
                    .map(obj -> JSONUtil.parseObj(obj))  // 将每个元素转为 JSONObject
                    .map(jsonObj -> jsonObj.getStr("fileName")) // 提取 fileName 字段，若字段为 null 则返回 null
                    .filter(fileName -> fileName != null) // 过滤掉无效的 fileName
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // 4. 稳健处理：若 JSON 格式错误或解析失败，记录错误并返回空列表
            System.err.println("JSON 解析失败: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
