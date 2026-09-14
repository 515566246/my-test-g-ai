package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 进度预警VO
 */
@Data
@Schema(name = "ScheduleWarningVO", description = "进度预警响应")
public class ScheduleWarningVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "父级区划代码")
    private String parentCityCode;

    @Schema(description = "年度")
    private Integer targetYear;

    @Schema(description = "进度预警阶段: 1储备 2立项 3可研审查 4投资决策")
    private Integer warningStage;

    @Schema(description = "计划（MW）")
    private BigDecimal planMw;

    @Schema(description = "完成（MW）")
    private BigDecimal completedMw;

    @Schema(description = "滞后（MW），可为空")
    private BigDecimal lagMw;

    @Schema(description = "滞后率（0-1，计划为空或0时为null）")
    private BigDecimal lagRate;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
