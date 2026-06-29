package com.green.cloud.det.service.comparison.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.green.cloud.det.api.dto.req.ComparisonCallbackDTO;
import com.green.cloud.det.entity.ComparisonResultEntity;
import com.green.cloud.det.entity.DetHoistPlatformScheduleTaskPO;
import com.green.cloud.det.entity.DetRoadScheduleTaskPO;
import com.green.cloud.det.entity.DetSubstationScheduleTaskPO;
import com.green.cloud.det.entity.DetWindTurbineScheduleTaskPO;
import com.green.cloud.det.mapper.ComparisonResultMapper;
import com.green.cloud.det.mapper.DetHoistPlatformScheduleTaskMapper;
import com.green.cloud.det.mapper.DetRoadScheduleTaskMapper;
import com.green.cloud.det.mapper.DetSubstationScheduleTaskMapper;
import com.green.cloud.det.mapper.DetWindTurbineScheduleTaskMapper;
import com.green.cloud.det.service.comparison.ComparisonCallbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 工程量对比回调服务实现
 * <p>
 * 不独立暴露回调端点，由 {@code AlgorithmCallBackController.earthwork}
 * 的 doCallback 方法内部顺带调用。算法只需关注土石方回调，
 * 对比数据随同一次回调推送（{@code comparisonIndicators} 字段），
 * 保证接口单一性。
 * </p>
 *
 * @author wuxy
 * @date 2026-06-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComparisonCallbackServiceImpl implements ComparisonCallbackService {

    private final ComparisonResultMapper comparisonResultMapper;
    private final DetRoadScheduleTaskMapper roadScheduleTaskMapper;
    private final DetWindTurbineScheduleTaskMapper windTurbineScheduleTaskMapper;
    private final DetHoistPlatformScheduleTaskMapper hoistPlatformScheduleTaskMapper;
    private final DetSubstationScheduleTaskMapper substationScheduleTaskMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessResult processIndicators(Long taskId, Integer taskType, Long projectId,
                                            List<ComparisonCallbackDTO.ComparisonIndicatorDTO> indicators) {
        if (taskId == null || taskType == null) {
            log.error("[comparison] taskId 或 taskType 为空");
            return new ProcessResult(false, 0, null);
        }
        if (CollectionUtils.isEmpty(indicators)) {
            return new ProcessResult(true, 0, null);
        }

        // Step 1: 反查调度任务获取上下文
        TaskContext ctx = resolveTaskContext(taskType, taskId);
        if (ctx == null) {
            log.error("[comparison] 无法反查调度任务: taskType={}, taskId={}", taskType, taskId);
            return new ProcessResult(false, 0, null);
        }
        log.info("[comparison] 任务上下文: projectId={}, processCode={}, targetName={}",
                ctx.projectId, ctx.processCode, ctx.targetName);

        // Step 2: 逐指标构建 Entity
        LocalDateTime now = LocalDateTime.now();
        List<ComparisonResultEntity> entities = new ArrayList<>(indicators.size());

        for (ComparisonCallbackDTO.ComparisonIndicatorDTO indicator : indicators) {
            ComparisonResultEntity entity = new ComparisonResultEntity();
            entity.setProjectId(ctx.projectId);
            entity.setTaskId(taskId);
            entity.setTaskType(taskType);
            entity.setProcessCode(ctx.processCode);
            entity.setProcessName(ctx.processName);
            entity.setTargetName(ctx.targetName);

            entity.setIndicatorName(indicator.getIndicatorName());
            entity.setIndicatorCode(indicator.getIndicatorCode());
            entity.setDesignValueJson(indicator.getDesignValueJson());
            entity.setUnit(indicator.getUnit());
            entity.setTotalSamples(indicator.getTotalSamples());
            entity.setQualifiedSamples(indicator.getQualifiedSamples());
            entity.setUnqualifiedSamples(indicator.getUnqualifiedSamples());
            entity.setQualificationRate(indicator.getQualificationRate());
            entity.setMinValue(indicator.getMinValue());
            entity.setMaxValue(indicator.getMaxValue());
            entity.setMeanValue(indicator.getMeanValue());
            entity.setSamplePointsJson(indicator.getSamplePointsJson());
            entity.setVectorFilePath(indicator.getVectorFilePath());
            entity.setCallbackTime(now);

            entities.add(entity);
        }

        // Step 3: 先删后插（幂等重入）
        LambdaQueryWrapper<ComparisonResultEntity> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ComparisonResultEntity::getTaskId, taskId);
        comparisonResultMapper.delete(deleteWrapper);

        for (ComparisonResultEntity entity : entities) {
            comparisonResultMapper.insert(entity);
        }

        log.info("[comparison] 对比数据处理完成: taskId={}, targetName={}, 指标数={}",
                taskId, ctx.targetName, entities.size());
        return new ProcessResult(true, entities.size(), ctx.targetName);
    }

    // ==================== 任务上下文解析 ====================

    private static class TaskContext {
        Long projectId;
        Integer processCode;
        String processName;
        String targetName;
    }

    private TaskContext resolveTaskContext(Integer taskType, Long taskId) {
        if (taskType == null || taskId == null) return null;
        switch (taskType) {
            case 1: return fromRoadTask(taskId);
            case 2: return fromWindTurbineTask(taskId);
            case 3: return fromHoistPlatformTask(taskId);
            case 4: return fromSubstationTask(taskId);
            default:
                log.warn("[comparison] 未知taskType: {}", taskType);
                return null;
        }
    }

    private TaskContext fromRoadTask(Long taskId) {
        DetRoadScheduleTaskPO task = roadScheduleTaskMapper.selectById(taskId);
        if (task == null) return null;
        TaskContext ctx = new TaskContext();
        ctx.projectId = task.getProjectId();
        ctx.processCode = task.getProcessCode();
        ctx.processName = task.getProcessName();
        ctx.targetName = task.getRoadName();
        return ctx;
    }

    private TaskContext fromWindTurbineTask(Long taskId) {
        DetWindTurbineScheduleTaskPO task = windTurbineScheduleTaskMapper.selectById(taskId);
        if (task == null) return null;
        TaskContext ctx = new TaskContext();
        ctx.projectId = task.getProjectId();
        ctx.processCode = task.getProcessCode();
        ctx.processName = task.getProcessName();
        ctx.targetName = task.getTurbineNo();
        return ctx;
    }

    private TaskContext fromHoistPlatformTask(Long taskId) {
        DetHoistPlatformScheduleTaskPO task = hoistPlatformScheduleTaskMapper.selectById(taskId);
        if (task == null) return null;
        TaskContext ctx = new TaskContext();
        ctx.projectId = task.getProjectId();
        ctx.processCode = task.getProcessCode();
        ctx.processName = task.getProcessName();
        ctx.targetName = task.getPlatformCode() != null ? task.getPlatformCode() : "HP-" + task.getId();
        return ctx;
    }

    private TaskContext fromSubstationTask(Long taskId) {
        DetSubstationScheduleTaskPO task = substationScheduleTaskMapper.selectById(taskId);
        if (task == null) return null;
        TaskContext ctx = new TaskContext();
        ctx.projectId = task.getProjectId();
        ctx.processCode = task.getProcessCode();
        ctx.processName = task.getProcessName();
        ctx.targetName = task.getBuildingName() != null
                ? task.getBuildingName()
                : (task.getBuildingCode() != null ? task.getBuildingCode() : "SUB-" + task.getId());
        return ctx;
    }
}
