package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 按年度+类别分组的投资概况汇总VO
 */
@Data
@Schema(name = "InvestmentGroupSummaryVO", description = "年度+类别分组统计")
public class InvestmentGroupSummaryVO {

    @Schema(description = "年度")
    private Integer targetYear;

    @Schema(description = "投资类别: 1建设投资 2乡村振兴")
    private Integer investCategory;

    @Schema(description = "本年计划合计（万元）")
    private BigDecimal planAmount = BigDecimal.ZERO;

    @Schema(description = "本年完成合计（万元）")
    private BigDecimal completedAmount = BigDecimal.ZERO;

    @Schema(description = "完成率（0-1，计划为空或0时为null）")
    private BigDecimal completionRate;
}
