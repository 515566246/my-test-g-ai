package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 行政区划进度预警统计VO（含自身汇总与直接下级明细）
 */
@Data
@Schema(name = "RegionScheduleWarningStatisticsVO", description = "区划进度预警统计")
public class RegionScheduleWarningStatisticsVO {

    @Schema(description = "查询的行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "年度（入参未指定年度时为空）")
    private Integer targetYear;

    @Schema(description = "进度预警阶段: 1储备 2立项 3可研审查 4投资决策（入参未指定阶段时为空）")
    private Integer warningStage;

    @Schema(description = "范围内（含所有下级）计划合计（MW）")
    private BigDecimal totalPlanMw = BigDecimal.ZERO;

    @Schema(description = "范围内（含所有下级）完成合计（MW）")
    private BigDecimal totalCompletedMw = BigDecimal.ZERO;

    @Schema(description = "范围内（含所有下级）滞后合计（MW），空值不计入")
    private BigDecimal totalLagMw = BigDecimal.ZERO;

    @Schema(description = "直接下级区划统计明细")
    private List<RegionScheduleWarningStatisticsVO> children = new ArrayList<>();

    @Schema(description = "按年度+阶段分组的汇总（仅入参未指定年度或阶段时返回）")
    private List<ScheduleWarningGroupSummaryVO> groupSummaries;
}
