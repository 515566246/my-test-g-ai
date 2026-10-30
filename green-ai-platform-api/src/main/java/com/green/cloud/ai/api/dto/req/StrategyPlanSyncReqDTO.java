package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 战略规划数据同步请求DTO（整卡全量，按批次写入）
 */
@Data
@Schema(name = "StrategyPlanSyncReqDTO", description = "战略规划同步请求")
public class StrategyPlanSyncReqDTO {

    @Schema(description = "来源系统标识")
    @NotBlank(message = "来源系统标识不能为空")
    private String sourceSystem;

    @Schema(description = "同步批次号（同一批次重复推送幂等）")
    @NotBlank(message = "同步批次号不能为空")
    private String syncBatchNo;

    @Schema(description = "同步时间，为空取当前时间")
    private LocalDateTime syncTime;

    @Schema(description = "规划期，如「十五五」")
    @NotBlank(message = "规划期不能为空")
    private String planPeriod;

    @Schema(description = "指标列表")
    @NotEmpty(message = "指标列表不能为空")
    @Valid
    private List<TargetItem> targets;

    @Schema(description = "完成结构列表（分能源类型，可空）")
    @Valid
    private List<StructureItem> structures;

    @Data
    @Schema(name = "StrategyPlanSyncReqDTO.TargetItem", description = "指标项")
    public static class TargetItem {

        @Schema(description = "指标编码，如 TOTAL_ENSURE_TARGET/TOTAL_CLIMB_TARGET/CONSTRUCTION_SCALE/APPROVAL_COMPLETED/CAPACITY_OPERATIONAL/NON_FOSSIL_RATIO")
        @NotBlank(message = "指标编码不能为空")
        private String indicatorCode;

        @Schema(description = "指标名称")
        @NotBlank(message = "指标名称不能为空")
        private String indicatorName;

        @Schema(description = "单位：万kW / %")
        private String unit;

        @Schema(description = "目标值")
        private BigDecimal targetValue;

        @Schema(description = "完成值")
        private BigDecimal completedValue;

        @Schema(description = "备注")
        private String remark;
    }

    @Data
    @Schema(name = "StrategyPlanSyncReqDTO.StructureItem", description = "完成结构项")
    public static class StructureItem {

        @Schema(description = "能源类型: 1火电 2风电 3光伏")
        private Integer energyType;

        @Schema(description = "能源类型名称")
        @NotBlank(message = "能源类型名称不能为空")
        private String energyTypeName;

        @Schema(description = "实际完成（万kW）")
        private BigDecimal actualValue;

        @Schema(description = "目标（万kW）")
        private BigDecimal targetValue;

        @Schema(description = "子项名称（如户用光伏）")
        private String subItemName;

        @Schema(description = "子项数值（万kW）")
        private BigDecimal subItemValue;
    }
}
