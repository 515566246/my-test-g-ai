package com.green.cloud.det.service.comparison;

import com.green.cloud.det.api.dto.req.ComparisonCallbackDTO;

import java.util.List;

/**
 * 工程量对比回调服务
 * <p>
 * 不独立暴露回调端点，由 {@code AlgorithmCallBackController.earthwork}
 * 内部顺带调用。每次土石方回调中可以携带对比指标数据（可选），
 * 算法不感知后端对比存储逻辑，保证接口单一性。
 * </p>
 *
 * @author wuxy
 * @date 2026-06-04
 */
public interface ComparisonCallbackService {

    /**
     * 处理对比指标数据（由 earthwork 回调内部调用）
     *
     * @param taskId     调度任务ID
     * @param taskType   任务类型 1:道路 2:风机 3:吊装 4:升压站
     * @param projectId  项目ID
     * @param indicators 对比指标列表
     * @return 处理状态
     */
    ProcessResult processIndicators(Long taskId, Integer taskType, Long projectId,
                                     List<ComparisonCallbackDTO.ComparisonIndicatorDTO> indicators);

    /**
     * 对比处理结果
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    class ProcessResult {
        /** 是否成功 */
        private boolean success;
        /** 写入的指标条数 */
        private int indicatorCount;
        /** 目标名称（路段/风机号/平台号/建筑名） */
        private String targetName;
    }
}
