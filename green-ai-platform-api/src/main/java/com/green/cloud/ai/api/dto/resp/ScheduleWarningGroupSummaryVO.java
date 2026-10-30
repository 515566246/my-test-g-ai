package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 按年度+阶段分组的进度预警汇总VO
 */
@Data
@Schema(name = "ScheduleWarningGroupSummaryVO", description = "年度+阶段分组统计")
public class ScheduleWarningGroupSummaryVO {

    @Schema(description = "年度")
    private Integer targetYear;

    @Schema(description = "进度预警阶段: 1储备 2立项 3可研审查 4投资决策")
    private Integer warningStage;

    @Schema(description = "计划合计（MW）")
    private BigDecimal planMw = BigDecimal.ZERO;

    @Schema(description = "完成合计（MW）")
    private BigDecimal completedMw = BigDecimal.ZERO;

    @Schema(description = "滞后合计（MW）")
    private BigDecimal lagMw = BigDecimal.ZERO;
}
