package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 战略规划指标VO
 */
@Data
@Schema(name = "StrategyPlanTargetVO", description = "战略规划指标响应")
public class StrategyPlanTargetVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "规划期")
    private String planPeriod;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "指标编码")
    private String indicatorCode;

    @Schema(description = "指标名称")
    private String indicatorName;

    @Schema(description = "单位：万kW / %")
    private String unit;

    @Schema(description = "目标值")
    private BigDecimal targetValue;

    @Schema(description = "完成值")
    private BigDecimal completedValue;

    @Schema(description = "完成率（0-1，目标为空或0时为null）")
    private BigDecimal completionRate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "同步时间")
    private LocalDateTime syncTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
