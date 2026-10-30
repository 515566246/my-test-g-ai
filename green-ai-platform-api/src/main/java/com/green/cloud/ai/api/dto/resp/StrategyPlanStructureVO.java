package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 战略规划完成结构VO
 */
@Data
@Schema(name = "StrategyPlanStructureVO", description = "战略规划完成结构响应")
public class StrategyPlanStructureVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "规划期")
    private String planPeriod;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "能源类型: 1火电 2风电 3光伏")
    private Integer energyType;

    @Schema(description = "能源类型名称")
    private String energyTypeName;

    @Schema(description = "实际完成（万kW）")
    private BigDecimal actualValue;

    @Schema(description = "目标（万kW）")
    private BigDecimal targetValue;

    @Schema(description = "完成率（0-1，目标为空或0时为null）")
    private BigDecimal completionRate;

    @Schema(description = "子项名称（如户用光伏）")
    private String subItemName;

    @Schema(description = "子项数值（万kW）")
    private BigDecimal subItemValue;

    @Schema(description = "同步时间")
    private LocalDateTime syncTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
