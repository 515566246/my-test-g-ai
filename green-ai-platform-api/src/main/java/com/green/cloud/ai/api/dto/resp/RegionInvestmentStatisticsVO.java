package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 行政区划投资概况统计VO（含自身汇总与直接下级明细）
 */
@Data
@Schema(name = "RegionInvestmentStatisticsVO", description = "区划投资概况统计")
public class RegionInvestmentStatisticsVO {

    @Schema(description = "查询的行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "年度（入参未指定年度时为空）")
    private Integer targetYear;

    @Schema(description = "投资类别: 1建设投资 2乡村振兴（入参未指定类别时为空）")
    private Integer investCategory;

    @Schema(description = "范围内（含所有下级）本年计划合计（万元）")
    private BigDecimal totalPlanAmount = BigDecimal.ZERO;

    @Schema(description = "范围内（含所有下级）本年完成合计（万元）")
    private BigDecimal totalCompletedAmount = BigDecimal.ZERO;

    @Schema(description = "整体完成率（0-1，计划为空或0时为null）")
    private BigDecimal totalCompletionRate;

    @Schema(description = "直接下级区划统计明细")
    private List<RegionInvestmentStatisticsVO> children = new ArrayList<>();

    @Schema(description = "按年度+类别分组的汇总（仅入参未指定年度或类别时返回）")
    private List<InvestmentGroupSummaryVO> groupSummaries;
}
