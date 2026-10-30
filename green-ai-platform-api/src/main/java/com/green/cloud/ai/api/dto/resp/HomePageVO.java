package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 首页聚合VO
 */
@Data
@Schema(name = "HomePageVO", description = "首页看板聚合数据")
public class HomePageVO {

    @Schema(description = "项目概况")
    private ProjectOverview projectOverview = new ProjectOverview();

    @Schema(description = "年度目标")
    private List<AnnualTargetSummary> annualTargets = new ArrayList<>();

    @Schema(description = "进度预警")
    private List<ScheduleWarningSummary> scheduleWarnings = new ArrayList<>();

    @Schema(description = "投资概况")
    private List<InvestmentCategorySummary> investments = new ArrayList<>();

    @Schema(description = "战略规划-指标")
    private List<StrategyPlanTargetVO> strategyPlanTargets = new ArrayList<>();

    @Schema(description = "战略规划-完成结构")
    private List<StrategyPlanStructureVO> strategyPlanStructures = new ArrayList<>();

    @Schema(description = "政策新闻（最新N条）")
    private List<PolicyNewsVO> policyNewsList = new ArrayList<>();

    @Data
    @Schema(name = "HomePageVO.ProjectOverview", description = "项目概况")
    public static class ProjectOverview {

        @Schema(description = "项目总数")
        private Long totalProjectCount = 0L;

        @Schema(description = "规划容量合计（MW）")
        private BigDecimal totalCapacityMw = BigDecimal.ZERO;

        @Schema(description = "按项目类型统计（风电FD/光伏GF）")
        private List<TypeStat> byTypeList = new ArrayList<>();

        @Schema(description = "按阶段统计")
        private List<StageStat> byStageList = new ArrayList<>();
    }

    @Data
    @Schema(name = "HomePageVO.TypeStat", description = "项目类型统计")
    public static class TypeStat {

        @Schema(description = "项目类型：FD风电 GF光伏")
        private String itemType;

        @Schema(description = "项目数")
        private Long projectCount;

        @Schema(description = "容量合计（MW）")
        private BigDecimal capacityMw;
    }

    @Data
    @Schema(name = "HomePageVO.StageStat", description = "项目阶段统计")
    public static class StageStat {

        @Schema(description = "阶段编码")
        private String projectStage;

        @Schema(description = "项目数")
        private Long projectCount;
    }

    @Data
    @Schema(name = "HomePageVO.AnnualTargetSummary", description = "年度目标汇总")
    public static class AnnualTargetSummary {

        @Schema(description = "类型: 1开发 2投产")
        private Integer targetType;

        @Schema(description = "确保目标合计（MW）")
        private BigDecimal ensureTargetMw = BigDecimal.ZERO;

        @Schema(description = "已完成合计（MW）")
        private BigDecimal completedMw = BigDecimal.ZERO;

        @Schema(description = "完成率（0-1，目标为空或0时为null）")
        private BigDecimal completionRate;
    }

    @Data
    @Schema(name = "HomePageVO.ScheduleWarningSummary", description = "进度预警汇总")
    public static class ScheduleWarningSummary {

        @Schema(description = "进度预警阶段: 1储备 2立项 3可研审查 4投资决策")
        private Integer warningStage;

        @Schema(description = "计划合计（MW）")
        private BigDecimal planMw = BigDecimal.ZERO;

        @Schema(description = "完成合计（MW）")
        private BigDecimal completedMw = BigDecimal.ZERO;

        @Schema(description = "滞后合计（MW）")
        private BigDecimal lagMw = BigDecimal.ZERO;
    }

    @Data
    @Schema(name = "HomePageVO.InvestmentCategorySummary", description = "投资概况类别汇总")
    public static class InvestmentCategorySummary {

        @Schema(description = "投资类别: 1建设投资 2乡村振兴")
        private Integer investCategory;

        @Schema(description = "本年计划小计（万元）")
        private BigDecimal planAmount = BigDecimal.ZERO;

        @Schema(description = "本年完成小计（万元）")
        private BigDecimal completedAmount = BigDecimal.ZERO;

        @Schema(description = "完成率（0-1，计划为空或0时为null）")
        private BigDecimal completionRate;

        @Schema(description = "项目明细")
        private List<InvestmentItem> items = new ArrayList<>();
    }

    @Data
    @Schema(name = "HomePageVO.InvestmentItem", description = "投资项目明细")
    public static class InvestmentItem {

        @Schema(description = "项目名称")
        private String itemName;

        @Schema(description = "本年计划（万元）")
        private BigDecimal planAmount;

        @Schema(description = "本年完成（万元）")
        private BigDecimal completedAmount;

        @Schema(description = "完成率（0-1）")
        private BigDecimal completionRate;
    }
}
