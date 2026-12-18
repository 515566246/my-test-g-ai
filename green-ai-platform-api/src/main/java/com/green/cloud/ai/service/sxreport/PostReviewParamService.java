package com.green.cloud.ai.service.sxreport;


import com.green.cloud.ai.api.dto.req.report.PostReviewParamCalcReq;
import com.green.cloud.ai.api.dto.req.report.PostReviewParamItem;
import com.green.cloud.ai.controller.dto.PostReviewParamContext;

import java.time.LocalDate;
import java.util.List;

/**
 * 后评价参数计算服务。
 * <p>每个参数一个独立方法，入参统一为 {@link PostReviewParamContext}（第一阶段已加载好的数据）。
 * <p>{@link #calcAll(PostReviewParamCalcReq)} 是批量入口，内部加载上下文后调用所有独立方法。
 * <p>Scada机组曲线信息、核准备案情况、装机情况表、项目名称校验、项目概述本批未实现。
 */
public interface PostReviewParamService {

    /**
     * 计算全部参数。内部先加载上下文，再调用各独立方法。
     * <p>月发电量相关参数按 startMonth ~ endMonth 过滤；不传则取场区月发电量 min/max。
     */
    List<PostReviewParamItem> calcAll(PostReviewParamCalcReq req);

    PostReviewParamItem calcGenerationForecastValueTable(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth);

    // ==================== 可研参数 ====================

    PostReviewParamItem calcProjectName(PostReviewParamContext ctx);

    PostReviewParamItem calcYearOnlinePower(PostReviewParamContext ctx);

    PostReviewParamItem calcEquivalentFullLoadHours(PostReviewParamContext ctx);

    // ==================== SCADA 参数 ====================

    PostReviewParamItem calcScadaDeviceCoordinateTable(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDeviceHubHeightList(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDeviceCount(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDataTimeRange(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDataIntervalMinutes(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDeviceModel(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaWheelDiameter(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDeviceCapacity(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDeviceCurveImageKey(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDeviceCurveTableJson(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDeviceModelParamTable(PostReviewParamContext ctx);

    // ==================== 场区月发电量参数 ====================

    PostReviewParamItem calcScadaYearOnlinePower(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth);

    PostReviewParamItem calcPowerLossDetail(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth);

    PostReviewParamItem calcScadaEquivalentFullLoadHours(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth);

    PostReviewParamItem calcActualLimitedPower(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth);

    PostReviewParamItem calcProjectUtilizationHours(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth);

    PostReviewParamItem calcFullYearPeriod(PostReviewParamContext ctx);

    // ==================== 陕西项目 ====================

    PostReviewParamItem calcConstructionProgress(PostReviewParamContext ctx);

    PostReviewParamItem calcApprovalRecord(PostReviewParamContext ctx);

    PostReviewParamItem calcInstallationSituationTable(PostReviewParamContext ctx);

    PostReviewParamItem calcProjectNameCheck(PostReviewParamContext ctx);

    PostReviewParamItem calcProjectSummary(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaDeviceCurveInfo(PostReviewParamContext ctx);

    PostReviewParamItem calcNewSubstationDesc(PostReviewParamContext ctx);

    PostReviewParamItem calcConstructionOperation(PostReviewParamContext ctx);

    PostReviewParamItem calcProjectInvestmentComparison(PostReviewParamContext ctx);

    PostReviewParamItem calcProjectInvestmentComparisonTable(PostReviewParamContext ctx);

    PostReviewParamItem calcActualLoanContractDetailTable(PostReviewParamContext ctx);

    PostReviewParamItem calcProjectMainEconomicIndicatorTable(PostReviewParamContext ctx);

    PostReviewParamItem calcSupportFileTable(PostReviewParamContext ctx);

    PostReviewParamItem calcProjectOperationTechIndicatorTable(PostReviewParamContext ctx);

    PostReviewParamItem calcProjectOperationMaintenanceIndicatorTable(PostReviewParamContext ctx);

    PostReviewParamItem calcWindSpeedPowerComparisonTable(PostReviewParamContext ctx);

    PostReviewParamItem calcWindSpeedComparisonChart(PostReviewParamContext ctx);

    PostReviewParamItem calcPowerGenerationComparisonChart(PostReviewParamContext ctx);

    PostReviewParamItem calcWindTurbineDistanceComparisonTable(PostReviewParamContext ctx);

    PostReviewParamItem calcScadaAvgWindSpeed(PostReviewParamContext ctx);

    PostReviewParamItem calcReportAvgWindSpeed(PostReviewParamContext ctx);

    PostReviewParamItem calcTurbinePowerRatioTable(PostReviewParamContext ctx);

    PostReviewParamItem calcPowerGenerationKValueAnalysis(PostReviewParamContext ctx);

    PostReviewParamItem calcBuildCapacity(PostReviewParamContext ctx);

    PostReviewParamItem calcComprehensivePlantUseRateAnalysis(PostReviewParamContext ctx);

    PostReviewParamItem calcMesoscale20yAvgWindSpeedTable(PostReviewParamContext ctx);

    PostReviewParamItem calcWindYearClassification(PostReviewParamContext ctx);
}