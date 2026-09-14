package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 行政区划年度目标统计VO（含自身汇总与直接下级明细）
 */
@Data
@Schema(name = "RegionTargetStatisticsVO", description = "区划年度目标统计")
public class RegionTargetStatisticsVO {

    @Schema(description = "查询的行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "年度（入参未指定年度时为空，按年度+类型分组统计）")
    private Integer targetYear;

    @Schema(description = "类型: 1开发 2投产（入参未指定类型时为空）")
    private Integer targetType;

    @Schema(description = "范围内（含所有下级）确保目标合计（MW）")
    private BigDecimal totalEnsureTargetMw = BigDecimal.ZERO;

    @Schema(description = "范围内（含所有下级）已完成合计（MW）")
    private BigDecimal totalCompletedMw = BigDecimal.ZERO;

    @Schema(description = "整体完成率（0-1，目标为空或0时为null）")
    private BigDecimal totalCompletionRate;

    @Schema(description = "直接下级区划统计明细")
    private List<RegionTargetStatisticsVO> children = new ArrayList<>();

    @Schema(description = "按年度+类型分组的汇总（仅入参未指定年度或类型时返回）")
    private List<GroupSummaryVO> groupSummaries;
}
