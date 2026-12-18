package com.green.cloud.ai.service.postReport.param.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.req.ai.FileContent;
import com.green.cloud.ai.api.dto.req.ai.WindTurbinePointDTO;
import com.green.cloud.ai.api.dto.req.report.PostReviewParamCalcReq;
import com.green.cloud.ai.api.dto.req.report.PostReviewParamItem;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.controller.dto.PostReviewParamContext;
import com.green.cloud.ai.controller.dto.PostReviewParamReq;
import com.green.cloud.ai.domain.rpc.ChartRpcDomain;
import com.green.cloud.ai.entity.*;
import com.green.cloud.ai.service.sxreport.PostReviewParamLoadService;
import com.green.cloud.ai.service.sxreport.PostReviewParamService;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.obs.FileManageApi;
import com.green.cloud.product.basic.api.device.dto.resp.DeviceInfoRespDTO;
import com.green.cloud.python.chart.api.dto.req.CurveChartReqDTO;
import com.green.cloud.python.chart.api.dto.req.basic.KVReqDTO;
import com.green.cloud.python.chart.api.dto.req.basic.SeriesReqDTO;
import com.green.cloud.python.chart.api.dto.resp.ChartRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 后评价参数计算服务实现。
 */
@Slf4j
@Service
public class PostReviewParamServiceImpl implements PostReviewParamService {

    @Resource
    private PostReviewParamLoadService postReviewParamLoadService;

    private static final DateTimeFormatter YM_CN = DateTimeFormatter.ofPattern("yyyy年M月");
    private static final DateTimeFormatter YMD_CN = DateTimeFormatter.ofPattern("yyyy年M月d日");
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private JsonUtils jsonUtils;

    // ==================== 入口 ====================

    @Override
    public List<PostReviewParamItem> calcAll(PostReviewParamCalcReq req) {
        PostReviewParamReq base = new PostReviewParamReq();
        base.setAiReportId(req.getAiReportId());
        base.setReportProjectId(req.getReportProjectId());
        base.setPostReviewId(req.getPostReviewId());
        base.setAiProjectId(req.getAiProjectId());
        PostReviewParamContext ctx = postReviewParamLoadService.loadContext(base);

        LocalDate startMonth = req.getStartMonth();
        LocalDate endMonth = req.getEndMonth();
        if (startMonth == null || endMonth == null) {
            LocalDate[] range = resolveMonthlyPowerRange(ctx);
            if (startMonth == null) startMonth = range[0];
            if (endMonth == null) endMonth = range[1];
        }

        List<PostReviewParamItem> items = new ArrayList<>();

        // 可研
        items.add(calcProjectName(ctx));
        items.add(calcBuildCapacity(ctx));
        items.add(calcYearOnlinePower(ctx));
        items.add(calcEquivalentFullLoadHours(ctx));
        items.add(calcProjectNameCheck(ctx));
        items.add(calcProjectSummary(ctx));
        items.add(calcNewSubstationDesc(ctx));

        // SCADA
        items.add(calcScadaDeviceCoordinateTable(ctx));
        items.add(calcScadaDeviceHubHeightList(ctx));
        items.add(calcScadaDeviceCount(ctx));
        items.add(calcScadaDataTimeRange(ctx));
        items.add(calcScadaDataIntervalMinutes(ctx));
        items.add(calcScadaDeviceModel(ctx));
        items.add(calcScadaWheelDiameter(ctx));
        items.add(calcScadaDeviceCapacity(ctx));
        items.add(calcScadaAvgWindSpeed(ctx));
        items.add(calcReportAvgWindSpeed(ctx));
        items.add(calcScadaDeviceCurveImageKey(ctx));
        items.add(calcScadaDeviceCurveTableJson(ctx));
        items.add(calcScadaDeviceModelParamTable(ctx));
        items.add(calcScadaDeviceCurveInfo(ctx));

        // 月发电量
        if (startMonth != null && endMonth != null) {
            items.add(calcScadaYearOnlinePower(ctx, startMonth, endMonth));
            items.add(calcPowerLossDetail(ctx, startMonth, endMonth));
            items.add(calcScadaEquivalentFullLoadHours(ctx, startMonth, endMonth));
            items.add(calcActualLimitedPower(ctx, startMonth, endMonth));
            items.add(calcProjectUtilizationHours(ctx, startMonth, endMonth));
        } else {
            log.warn("[参数计算] 场区月发电量范围缺失，跳过月发电量相关参数");
        }
        items.add(calcFullYearPeriod(ctx));
        items.add(calcGenerationForecastValueTable(ctx, startMonth, endMonth));

        // 陕西项目
        items.add(calcConstructionOperation(ctx));

        // 其他混合参数
        items.add(calcApprovalRecord(ctx));
        items.add(calcInstallationSituationTable(ctx));
        items.add(calcProjectInvestmentComparison(ctx));
        items.add(calcProjectInvestmentComparisonTable(ctx));
        items.add(calcActualLoanContractDetailTable(ctx));
        items.add(calcProjectMainEconomicIndicatorTable(ctx));
        items.add(calcSupportFileTable(ctx));
        items.add(calcProjectOperationTechIndicatorTable(ctx));
        items.add(calcProjectOperationMaintenanceIndicatorTable(ctx));
        items.add(calcWindSpeedPowerComparisonTable(ctx));
        items.add(calcWindSpeedComparisonChart(ctx));
        items.add(calcPowerGenerationComparisonChart(ctx));
        items.add(calcWindTurbineDistanceComparisonTable(ctx));
        items.add(calcTurbinePowerRatioTable(ctx));
        items.add(calcPowerGenerationKValueAnalysis(ctx));
        items.add(calcComprehensivePlantUseRateAnalysis(ctx));
        items.add(calcMesoscale20yAvgWindSpeedTable(ctx));
        items.add(calcWindYearClassification(ctx));

        return items;
    }

    // ==================== 可研参数 ====================

    @Override
    public PostReviewParamItem calcProjectName(PostReviewParamContext ctx) {
        return PostReviewParamItem.of("${project_name}", "项目名称",
                getReportParam(ctx, "${project_name}"));
    }

    @Override
    public PostReviewParamItem calcYearOnlinePower(PostReviewParamContext ctx) {
        return PostReviewParamItem.of("${projectSelectedDeviceYearPower}", "年上网电量",
                getReportParam(ctx, "${projectSelectedDeviceYearPower}"));
    }

    @Override
    public PostReviewParamItem calcEquivalentFullLoadHours(PostReviewParamContext ctx) {
        return PostReviewParamItem.of("${projectSelectedDeviceFullLoadHours}", "等效满负荷小时数",
                getReportParam(ctx, "${projectSelectedDeviceFullLoadHours}"));
    }

    // ==================== SCADA 参数 ====================

    @Override
    public PostReviewParamItem calcScadaDeviceCoordinateTable(PostReviewParamContext ctx) {
        List<PostReviewDevice> devices = ctx.getDevices();
        if (CollUtil.isEmpty(devices)) {
            return PostReviewParamItem.of("${scada_device_coordinate_table}", "Scada风机坐标表", null);
        }
        List<Map<String, Object>> rows = new ArrayList<>(devices.size());
        for (PostReviewDevice d : devices) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("标签", d.getDeviceCode());
            row.put("X", d.getLongitude());
            row.put("Y", d.getLatitude());
            row.put("高度", d.getHubHeight());
            rows.add(row);
        }
        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList("标签", "X", "Y", "高度"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${scada_device_coordinate_table}", "Scada风机坐标表",
                JsonUtils.toJsonString(table));
    }

    @Override
    public PostReviewParamItem calcScadaDeviceHubHeightList(PostReviewParamContext ctx) {
        List<PostReviewDevice> devices = ctx.getDevices();
        if (CollUtil.isEmpty(devices)) {
            return PostReviewParamItem.of("${scada_device_hub_height_list}", "Scada风机轮毂高度", null);
        }
        Map<String, Object> map = new LinkedHashMap<>();
        for (PostReviewDevice d : devices) {
            map.put(d.getDeviceCode(), d.getHubHeight());
        }
        return PostReviewParamItem.of("${scada_device_hub_height_list}", "Scada风机轮毂高度",
                JsonUtils.toJsonString(map));
    }

    @Override
    public PostReviewParamItem calcScadaDeviceCount(PostReviewParamContext ctx) {
        int count = ctx.getDevices() == null ? 0 : ctx.getDevices().size();
        return PostReviewParamItem.of("${scada_device_count}", "Scada风机台数", String.valueOf(count));
    }

    @Override
    public PostReviewParamItem calcScadaDataTimeRange(PostReviewParamContext ctx) {
        List<PostReviewDeviceScadaData> data = ctx.getScadaDataList();
        if (CollUtil.isEmpty(data)) {
            return PostReviewParamItem.of("${scada_data_time_range}", "Scada数据范围", null);
        }
        LocalDateTime min = data.stream().map(PostReviewDeviceScadaData::getDataTime)
                .filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
        LocalDateTime max = data.stream().map(PostReviewDeviceScadaData::getDataTime)
                .filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null);
        if (min == null || max == null) {
            return PostReviewParamItem.of("${scada_data_time_range}", "Scada数据范围", null);
        }
        return PostReviewParamItem.of("${scada_data_time_range}", "Scada数据范围",
                DT_FMT.format(min) + " ~ " + DT_FMT.format(max));
    }

    @Override
    public PostReviewParamItem calcScadaDataIntervalMinutes(PostReviewParamContext ctx) {
        List<PostReviewDeviceScadaData> data = ctx.getScadaDataList();
        if (CollUtil.isEmpty(data)) {
            return PostReviewParamItem.of("${scada_data_interval_minutes}", "Scada数据时间间隔", null);
        }
        // 按风机分组，每组单独算相邻时间差，再合并取众数
        Map<String, List<LocalDateTime>> byDevice = data.stream()
                .filter(d -> StrUtil.isNotBlank(d.getDeviceCode()) && d.getDataTime() != null)
                .collect(Collectors.groupingBy(PostReviewDeviceScadaData::getDeviceCode,
                        Collectors.mapping(PostReviewDeviceScadaData::getDataTime, Collectors.toList())));
        Map<Long, Long> diffCount = new HashMap<>();
        for (List<LocalDateTime> times : byDevice.values()) {
            List<LocalDateTime> sorted = times.stream().sorted().collect(Collectors.toList());
            for (int i = 1; i < sorted.size(); i++) {
                long minutes = Duration.between(sorted.get(i - 1), sorted.get(i)).toMinutes();
                if (minutes > 0) {
                    diffCount.merge(minutes, 1L, Long::sum);
                }
            }
        }
        if (diffCount.isEmpty()) {
            return PostReviewParamItem.of("${scada_data_interval_minutes}", "Scada数据时间间隔", null);
        }
        int mode = diffCount.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .map(e -> e.getKey().intValue()).orElse(0);
        return PostReviewParamItem.of("${scada_data_interval_minutes}", "Scada数据时间间隔",
                mode > 0 ? mode + "分钟" : null);
    }

    @Override
    public PostReviewParamItem calcScadaDeviceModel(PostReviewParamContext ctx) {
        String model = ctx.getPostReview() == null ? null : ctx.getPostReview().getDeviceCode();
        return PostReviewParamItem.of("${scada_device_model}", "Scada机型", model);
    }

    @Override
    public PostReviewParamItem calcScadaWheelDiameter(PostReviewParamContext ctx) {
        DeviceInfoRespDTO info = ctx.getDeviceInfo();
        String value = info != null && info.getWheelDiameter() != null
                ? info.getWheelDiameter() + "m" : null;
        return PostReviewParamItem.of("${scada_wheel_diameter}", "Scada叶轮直径", value);
    }

    @Override
    public PostReviewParamItem calcScadaDeviceCapacity(PostReviewParamContext ctx) {
        DeviceInfoRespDTO info = ctx.getDeviceInfo();
        String value = info != null && info.getDeviceCapacity() != null
                ? info.getDeviceCapacity().stripTrailingZeros().toPlainString() + "MW" : null;
        return PostReviewParamItem.of("${scada_device_capacity}", "Scada风机单机容量", value);
    }

    @Override
    public PostReviewParamItem calcScadaDeviceCurveImageKey(PostReviewParamContext ctx) {
        List<PostReportDeviceProcessData> records = ctx.getProcessDataList();
        if (CollUtil.isEmpty(records)) {
            return PostReviewParamItem.of("${scada_device_curve_image_key}", "Scada机组曲线图", null);
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (PostReportDeviceProcessData r : records) {
            if (StrUtil.isNotBlank(r.getDeviceCode())) {
                map.put(r.getDeviceCode(), r.getPowerThrustImageKey());
            }
        }
        return PostReviewParamItem.of("${scada_device_curve_image_key}", "Scada机组曲线图",
                JsonUtils.toJsonString(map));
    }

    @Override
    public PostReviewParamItem calcScadaDeviceCurveTableJson(PostReviewParamContext ctx) {
        List<PostReportDeviceProcessData> records = ctx.getProcessDataList();
        if (CollUtil.isEmpty(records)) {
            return PostReviewParamItem.of("${scada_device_curve_table_json}", "Scada机组曲线表", null);
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (PostReportDeviceProcessData r : records) {
            if (StrUtil.isNotBlank(r.getDeviceCode())) {
                map.put(r.getDeviceCode(), r.getPowerThrustDataJson());
            }
        }
        return PostReviewParamItem.of("${scada_device_curve_table_json}", "Scada机组曲线表",
                JsonUtils.toJsonString(map));
    }

@Override
public PostReviewParamItem calcScadaDeviceModelParamTable(PostReviewParamContext ctx) {
    DeviceInfoRespDTO info = ctx.getDeviceInfo();
    if (info == null) {
        return PostReviewParamItem.of("${scada_device_model_param_table}", "Scada机型参数表", null);
    }
    String modelName = StrUtil.isNotBlank(info.getDeviceModel()) ? info.getDeviceModel() : info.getDeviceCode();
    // 推荐轮毂高度：取 post_review_device 的 hubHeight 第一个值；无则用 lowestHubHeight 兜底
    String hubHeight = ctx.getDevices() == null ? null : ctx.getDevices().stream()
            .map(PostReviewDevice::getHubHeight).filter(Objects::nonNull)
            .findFirst().map(v -> v.stripTrailingZeros().toPlainString()).orElse(null);
    if (hubHeight == null && info.getLowestHubHeight() != null) {
        hubHeight = String.valueOf(info.getLowestHubHeight());
    }
    String powerMode = info.getPowerType() != null && info.getPowerType() == 1 ? "变速变桨" : null;

    List<List<Object>> rows = new ArrayList<>();
    rows.add(Arrays.asList("风机制造商", "/", info.getManufacturer(), "投运项目"));
    rows.add(Arrays.asList("额定功率", "kW", info.getRatedPower(), "投运项目"));
    rows.add(Arrays.asList("叶轮直径", "m", info.getWheelDiameter(), "投运项目"));
    rows.add(Arrays.asList("推荐轮毂高度", "m", hubHeight, "投运项目"));
    rows.add(Arrays.asList("切入风速", "m/s", info.getCutInWindSpeed(), "投运项目"));
    rows.add(Arrays.asList("额定风速", "m/s", info.getRatedWindSpeed(), "投运项目"));
    rows.add(Arrays.asList("切出风速", "m/s", info.getCutoutWindSpeed(), "投运项目"));
    rows.add(Arrays.asList("IEC安全等级", "/", info.getAuthLevel(), "投运项目"));
    rows.add(Arrays.asList("功率调节方式", "/", powerMode, "投运项目"));

    Map<String, Object> table = new LinkedHashMap<>();
    table.put("型号", modelName);
    table.put("标题", Arrays.asList("参数", "单位", modelName, "备注"));
    table.put("数据", rows);
    return PostReviewParamItem.of("${scada_device_model_param_table}", "Scada机型参数表",
            JsonUtils.toJsonString(table));
}

    // ==================== 场区月发电量参数 ====================

@Override
public PostReviewParamItem calcScadaYearOnlinePower(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
    BigDecimal sum = sumBigDecimal(filterMonthlyPower(ctx, startMonth, endMonth),
            PostReviewMonthlyPowerGeneration::getOnlinePower);
    return PostReviewParamItem.of("${scada_year_online_power}", "Scada年上网电量",
            sum.stripTrailingZeros().toPlainString() + "万kWh");
}

@Override
public PostReviewParamItem calcPowerLossDetail(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
    List<PostReviewMonthlyPowerGeneration> filtered = filterMonthlyPower(ctx, startMonth, endMonth);
    BigDecimal genSum = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getGenerationPower);
    BigDecimal lossSum = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getLossPower);
    BigDecimal lossRate = genSum.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
            : lossSum.multiply(new BigDecimal("100")).divide(genSum, 2, RoundingMode.HALF_UP);
    BigDecimal planned = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getPlannedStopLossPower);
    BigDecimal fault = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getFaultLossPower);
    BigDecimal icing = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getIcingLossPower);
    BigDecimal peak = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getPeakShavingLossPower);
    BigDecimal availability = new BigDecimal("100").subtract(lossRate);
    BigDecimal lossDeviation = availability.subtract(lossRate).abs();

    String template = String.format(
            "本项目代表年电量损失总量为%s万kwh、损失占比%s%%。具体分为：%n" +
                    "①预防性维护停机损失电量为%s万kwh：%n" +
                    "②陪停损失电量：待定%n" +
                    "③故障损失电量为%s万kwh：%n" +
                    "④自然灾害损失电量为%s万kwh：%n" +
                    "⑤限电损失电量为%s万kwh：%n" +
                    "与投资决策值对比，风机可利用率为%s%%，电量损失偏差为%s%%。",
            lossSum.stripTrailingZeros().toPlainString(),
            lossRate.stripTrailingZeros().toPlainString(),
            planned.stripTrailingZeros().toPlainString(),
            fault.stripTrailingZeros().toPlainString(),
            icing.stripTrailingZeros().toPlainString(),
            peak.stripTrailingZeros().toPlainString(),
            availability.stripTrailingZeros().toPlainString(),
            lossDeviation.stripTrailingZeros().toPlainString());

    return PostReviewParamItem.of("${power_loss_detail}", "发电量损失情况", template);
}

@Override
public PostReviewParamItem calcScadaEquivalentFullLoadHours(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
    BigDecimal sum = sumBigDecimal(filterMonthlyPower(ctx, startMonth, endMonth),
            PostReviewMonthlyPowerGeneration::getOnlinePower);
    BigDecimal capacity = ctx.getPostReview() == null ? null : ctx.getPostReview().getBuildCapacity();
    if (capacity == null || capacity.compareTo(BigDecimal.ZERO) == 0) {
        return PostReviewParamItem.of("${scada_equivalent_full_load_hours}", "Scada等效满负荷小时数", null);
    }
    BigDecimal hours = sum.divide(capacity, 1, RoundingMode.HALF_UP);
    return PostReviewParamItem.of("${scada_equivalent_full_load_hours}", "Scada等效满负荷小时数",
            hours.stripTrailingZeros().toPlainString() + "小时");
}

@Override
public PostReviewParamItem calcActualLimitedPower(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
    BigDecimal sum = sumBigDecimal(filterMonthlyPower(ctx, startMonth, endMonth),
            PostReviewMonthlyPowerGeneration::getLimitLoadPower);
    return PostReviewParamItem.of("${actual_limited_power}", "实际运行限电量",
            sum.stripTrailingZeros().toPlainString() + "万kWh");
}

@Override
public PostReviewParamItem calcProjectUtilizationHours(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
    List<PostReviewMonthlyPowerGeneration> filtered = filterMonthlyPower(ctx, startMonth, endMonth);
    BigDecimal onlineSum = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getOnlinePower);
    BigDecimal limitSum = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getLimitLoadPower);
    BigDecimal capacity = ctx.getPostReview() == null ? null : ctx.getPostReview().getBuildCapacity();
    if (capacity == null || capacity.compareTo(BigDecimal.ZERO) == 0) {
        return PostReviewParamItem.of("${project_utilization_hours}", "项目利用小时数", null);
    }
    BigDecimal hours = onlineSum.add(limitSum)
            .divide(capacity, 4, RoundingMode.HALF_UP)
            .divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);
    return PostReviewParamItem.of("${project_utilization_hours}", "项目利用小时数",
            hours.stripTrailingZeros().toPlainString() + "小时");
}

@Override
public PostReviewParamItem calcFullYearPeriod(PostReviewParamContext ctx) {
    LocalDate start = ctx.getFullYearStart();
    LocalDate end = ctx.getFullYearEnd();
    if (start == null || end == null) {
        return PostReviewParamItem.of("${full_year_period}", "截取完整年周期", null);
    }
    return PostReviewParamItem.of("${full_year_period}", "截取完整年周期",
            YMD_CN.format(start) + "～" + YMD_CN.format(end));
}

    // ==================== 陕西项目 ====================

@Override
public PostReviewParamItem calcConstructionProgress(PostReviewParamContext ctx) {
    AiProject project = ctx.getAiProject();
    if (project == null) {
        return PostReviewParamItem.of("${construction_progress}", "建设进度", null);
    }
    String template = String.format("本项目%s开工建设，%s全容量并网发电，%s转商业运行。",
            formatYearMonth(project.getProjectConstructionTime()),
            formatYearMonth(project.getFullCapacityGridDate()),
            formatYearMonth(project.getCommercialOperationDate()));
    return PostReviewParamItem.of("${construction_progress}", "建设进度", template);
}

    // ==================== 辅助方法 ====================

    private String getReportParam(PostReviewParamContext ctx, String key) {
        return ctx.getReportParams() == null ? null : ctx.getReportParams().get(key);
    }

    private List<PostReviewMonthlyPowerGeneration> filterMonthlyPower(PostReviewParamContext ctx,
                                                                      LocalDate startMonth, LocalDate endMonth) {
        List<PostReviewMonthlyPowerGeneration> list = ctx.getMonthlyPowerList();
        if (CollUtil.isEmpty(list) || startMonth == null || endMonth == null) {
            return Collections.emptyList();
        }
        LocalDate startFirst = startMonth.withDayOfMonth(1);
        return list.stream()
                .filter(m -> m.getStatMonth() != null)
                .filter(m -> !m.getStatMonth().isBefore(startFirst))
                .filter(m -> !m.getStatMonth().isAfter(endMonth))
                .collect(Collectors.toList());
    }


    /**
     * 发电量预测取值表：按本次选定时间段汇总实际数据，并结合可研修正系数测算后续年均上网电量。
     */
    public PostReviewParamItem calcGenerationForecastValueTable(PostReviewParamContext ctx,
                                                                 LocalDate startMonth, LocalDate endMonth) {
        if (startMonth == null || endMonth == null) {
            startMonth = ctx.getFullYearStart();
            endMonth = ctx.getFullYearEnd();
        }
        if (startMonth == null || endMonth == null || endMonth.isBefore(startMonth)) {
            return PostReviewParamItem.of("${发电量预测取值表}", "发电量预测取值表", null);
        }

        List<PostReviewMonthlyPowerGeneration> monthly = filterForecastMonthlyPower(ctx, startMonth, endMonth);
        if (CollUtil.isEmpty(monthly)) {
            return PostReviewParamItem.of("${发电量预测取值表}", "发电量预测取值表", null);
        }

        BigDecimal generationSum = sumBigDecimal(monthly, PostReviewMonthlyPowerGeneration::getGenerationPower);
        BigDecimal limitSum = sumBigDecimal(monthly, PostReviewMonthlyPowerGeneration::getLimitLoadPower);
        BigDecimal lossSum = BigDecimal.ZERO;
        BigDecimal companionLossSum = BigDecimal.ZERO;
        for (PostReviewMonthlyPowerGeneration m : monthly) {
            // 限电已在第3项单独统计，不重复计入故障/自然灾害/维护损失。
            lossSum = lossSum
                    .add(nvlZero(m.getPlannedStopLossPower()))
                    .add(nvlZero(m.getTransmissionBlockLossPower()))
                    .add(nvlZero(m.getFaultLossPower()))
                    .add(nvlZero(m.getIcingLossPower()));
            companionLossSum = companionLossSum.add(nvlZero(m.getCompanionStopLossPower()));
        }

        BigDecimal limitRate = percentage(limitSum, generationSum);
        BigDecimal lossRate = percentage(lossSum, generationSum);
        BigDecimal plantUseRate = averagePlantUseRate(monthly);

        List<PostReportDeviceProcessData> processData = ctx.getProcessDataList() == null
                ? Collections.emptyList() : ctx.getProcessDataList();
        List<PostReportDeviceProcessData> belowKDevices = processData.stream()
                .filter(r -> r.getKRatio() != null)
                .filter(r -> r.getKRatio().compareTo(K_VALUE_THRESHOLD) <= 0)
                .collect(Collectors.toList());
        BigDecimal guaranteeDeficitMwh = BigDecimal.ZERO;
        for (PostReportDeviceProcessData r : belowKDevices) {
            guaranteeDeficitMwh = guaranteeDeficitMwh
                    .add(nvlZero(r.getGuaranteedGeneration()).subtract(nvlZero(r.getConvertedGeneration())));
        }
        // 过程数据单位为 MWh，月发电量单位为万kWh，1万kWh = 10MWh。
        BigDecimal efficiencyIncrease = generationSum.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : guaranteeDeficitMwh.divide(new BigDecimal("10"), 8, RoundingMode.HALF_UP)
                    .divide(generationSum, 8, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));

        BigDecimal externalFactor = findReportPercent(ctx,
                new BigDecimal("98"), "周边风电场影响", "周边风电", "surrounding", "external");
        BigDecimal otherFactor = findReportPercent(ctx,
                new BigDecimal("98"), "其他因素影响", "其他因素", "otherfactor", "other_factor");

        BigDecimal onlineRate = new BigDecimal("100").subtract(plantUseRate);
        BigDecimal forecastOnlinePower = generationSum
                .multiply(BigDecimal.ONE.subtract(limitRate.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)))
                .multiply(BigDecimal.ONE.subtract(lossRate.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)))
                .multiply(BigDecimal.ONE.add(efficiencyIncrease.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)))
                .multiply(externalFactor.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP))
                .multiply(otherFactor.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP))
                .multiply(onlineRate.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP));

        // 预测结果按所选时间段折算年均值：例如 2023年8月～2025年7月共24个月，除以2年。
        long periodMonths = java.time.temporal.ChronoUnit.MONTHS.between(
                java.time.YearMonth.from(startMonth), java.time.YearMonth.from(endMonth)) + 1;
        BigDecimal periodYears = BigDecimal.valueOf(periodMonths)
                .divide(new BigDecimal("12"), 8, RoundingMode.HALF_UP);
        if (periodYears.compareTo(BigDecimal.ZERO) > 0) {
            forecastOnlinePower = forecastOnlinePower.divide(periodYears, 8, RoundingMode.HALF_UP);
        }

        BigDecimal decisionOnlinePower = parseEnergyToWanKwh(
                getReportParam(ctx, "${projectSelectedDeviceYearPower}"));

        String period = YM_CN.format(startMonth.withDayOfMonth(1)) + "～" + YM_CN.format(endMonth);
        List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList("1", "基础项目发电量",
                "按" + period + "实际发电量" + formatDecimal(generationSum) + "万千瓦时"));
        rows.add(Arrays.asList("2", "风速修正情况", buildWindSpeedCorrectionDesc(processData)));
        rows.add(Arrays.asList("3", "后续弃风电量",
                period + "实际限电量" + formatDecimal(limitSum) + "万千瓦时，限电比率为"
                        + formatDecimal(limitRate) + "%，后续弃风电量按照" + formatDecimal(limitRate) + "%考虑。"));
        rows.add(Arrays.asList("4", "后续故障、自然灾害及维护损失电量",
                period + "实际整体故障、自然灾害和维护损失电量按" + formatDecimal(lossSum)
                        + "万千瓦时，损失比例为" + formatDecimal(lossRate)
                        + "%，后续按照" + formatDecimal(lossRate) + "%考虑损失电量。"));
        rows.add(Arrays.asList("5", "陪停损失电量",
                period + "实际陪停损失电量为" + formatDecimal(companionLossSum)
                        + "万千瓦时，后续按" + formatDecimal(companionLossSum) + "万千瓦时考虑。"));
        rows.add(Arrays.asList("6", "风机机组效率提升系数",
                "考虑后续与厂家沟通，提升运行功率不达标的" + belowKDevices.size()
                        + "台风机的运行效率，按增幅" + formatDecimal(efficiencyIncrease) + "%考虑。"));
        rows.add(Arrays.asList("7", "外部环境变化系数",
                "考虑周边风电或光伏项目对风资源的影响，按" + formatDecimal(externalFactor) + "%考虑。"));
        rows.add(Arrays.asList("8", "其他系数",
                "考虑其他因素对后续发电量的影响，按" + formatDecimal(otherFactor) + "%考虑。"));
        rows.add(Arrays.asList("9", "厂用电率",
                "按" + period + "实际综合厂用电率" + formatDecimal(plantUseRate) + "%考虑。"));
        rows.add(Arrays.asList("10", "项目后续年均上网电量",
                formatDecimal(forecastOnlinePower) + "万千瓦时"));
        rows.add(Arrays.asList("11", "决策年均上网电量",
                decisionOnlinePower == null ? null : formatDecimal(decisionOnlinePower) + "万千瓦时"));

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList("序号", "项目", "取值"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${发电量预测取值表}", "发电量预测取值表",
                JsonUtils.toJsonString(table));
    }

    /**
     * 若上传表存在“全场总数据”范围，优先使用该范围，避免把全场汇总行与分场站明细重复累加。
     */
    private List<PostReviewMonthlyPowerGeneration> filterForecastMonthlyPower(PostReviewParamContext ctx,
                                                                               LocalDate startMonth,
                                                                               LocalDate endMonth) {
        List<PostReviewMonthlyPowerGeneration> filtered = filterMonthlyPower(ctx, startMonth, endMonth);
        List<PostReviewMonthlyPowerGeneration> totalRows = filtered.stream()
                .filter(m -> StrUtil.isNotBlank(m.getDataScope())
                        && (m.getDataScope().contains("全场总数据") || m.getDataScope().contains("全场合计")))
                .collect(Collectors.toList());
        return CollUtil.isNotEmpty(totalRows) ? totalRows : filtered;
    }

    private BigDecimal percentage(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return nvlZero(numerator).multiply(new BigDecimal("100"))
                .divide(denominator, 4, RoundingMode.HALF_UP);
    }

    private BigDecimal averagePlantUseRate(List<PostReviewMonthlyPowerGeneration> monthly) {
        List<BigDecimal> rates = monthly.stream()
                .map(PostReviewMonthlyPowerGeneration::getPlantUseRate)
                .filter(Objects::nonNull).collect(Collectors.toList());
        if (rates.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = rates.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(new BigDecimal(rates.size()), 4, RoundingMode.HALF_UP);
    }

    private BigDecimal findReportPercent(PostReviewParamContext ctx, BigDecimal defaultValue, String... keywords) {
        Map<String, String> params = ctx.getReportParams();
        if (params == null || params.isEmpty()) {
            return defaultValue;
        }
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String key = entry.getKey() == null ? "" : entry.getKey().toLowerCase(Locale.ROOT);
            boolean matched = false;
            for (String keyword : keywords) {
                if (key.contains(keyword.toLowerCase(Locale.ROOT))) {
                    matched = true;
                    break;
                }
            }
            if (!matched || StrUtil.isBlank(entry.getValue())) {
                continue;
            }
            BigDecimal value = parseBigDecimalOrNull(entry.getValue().replace("%", "").trim());
            if (value != null) {
                return value.abs().compareTo(BigDecimal.ONE) <= 0
                        ? value.multiply(new BigDecimal("100")) : value;
            }
        }
        return defaultValue;
    }

    private String buildWindSpeedCorrectionDesc(List<PostReportDeviceProcessData> processData) {
        if (CollUtil.isEmpty(processData)) {
            return "未获取到风速修正数据。";
        }
        PostReportDeviceProcessData data = processData.stream()
                .filter(r -> StrUtil.isNotBlank(r.getWindYearType()) || r.getCorrectRatio() != null)
                .findFirst().orElse(null);
        if (data == null) {
            return "未获取到风速修正数据。";
        }
        StringBuilder desc = new StringBuilder();
        if (StrUtil.isNotBlank(data.getWindYearType())) {
            desc.append("风年判定为").append(data.getWindYearType());
        }
        if (data.getCorrectRatio() != null) {
            if (desc.length() > 0) desc.append("，");
            desc.append("风速修正系数为").append(formatDecimal(data.getCorrectRatio()
                    .multiply(new BigDecimal("100")))).append("%");
        }
        return desc.length() == 0 ? "未获取到风速修正数据。" : desc.append("。").toString();
    }

    private BigDecimal parseEnergyToWanKwh(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        String cleaned = value.replace(",", "").trim();
        BigDecimal multiplier = BigDecimal.ONE;
        if (cleaned.contains("万kWh") || cleaned.contains("万千瓦时") || cleaned.contains("万度")) {
            cleaned = cleaned.replace("万kWh", "").replace("万千瓦时", "").replace("万度", "");
        } else if (cleaned.contains("MWh") || cleaned.contains("兆瓦时")) {
            cleaned = cleaned.replace("MWh", "").replace("兆瓦时", "");
            multiplier = new BigDecimal("0.1");
        } else if (cleaned.contains("kWh") || cleaned.contains("千瓦时") || cleaned.endsWith("度")) {
            cleaned = cleaned.replace("kWh", "").replace("千瓦时", "").replace("度", "");
            multiplier = new BigDecimal("0.0001");
        } else if (cleaned.contains("GWh") || cleaned.contains("吉瓦时")) {
            cleaned = cleaned.replace("GWh", "").replace("吉瓦时", "");
            multiplier = new BigDecimal("100");
        }
        BigDecimal number = parseBigDecimalOrNull(cleaned);
        return number == null ? null : number.multiply(multiplier);
    }

    private String formatDecimal(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    private BigDecimal sumBigDecimal(List<PostReviewMonthlyPowerGeneration> list,
                                     Function<PostReviewMonthlyPowerGeneration, BigDecimal> getter) {
        return list.stream().map(getter).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private LocalDate[] resolveMonthlyPowerRange(PostReviewParamContext ctx) {
        List<PostReviewMonthlyPowerGeneration> list = ctx.getMonthlyPowerList();
        if (CollUtil.isEmpty(list)) {
            return new LocalDate[]{null, null};
        }
        LocalDate min = list.stream().map(PostReviewMonthlyPowerGeneration::getStatMonth)
                .filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
        LocalDate max = list.stream().map(PostReviewMonthlyPowerGeneration::getStatMonth)
                .filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null);
        return new LocalDate[]{min, max};
    }

    private String formatYearMonth(LocalDateTime time) {
        return time == null ? "待定" : YM_CN.format(time);
    }

@Override
public PostReviewParamItem calcApprovalRecord(PostReviewParamContext ctx) {
    Map<String, AiProjectFileRespDTO> files = ctx.getSupportFileMap();
    if (files == null || files.isEmpty()) {
        return PostReviewParamItem.of("${approval_record}", "核准备案情况", null);
    }

    // 核准批复：批准单位 + 文号 + 取得时间
    String approvalPart = "";
    AiProjectFileRespDTO approval = files.get("核准批复");
    FileContent approvalContent = approval != null ? approval.getRecognitionContent() : null;
    if (approvalContent != null) {
        String obtainDate = formatYearMonth(approvalContent.getObtainDate());
        String unit = StrUtil.blankToDefault(approvalContent.getApprovalUnit(), "");
        String no = StrUtil.blankToDefault(approvalContent.getDispatchNo(), "");
        approvalPart = String.format("%s，取得%s印发的%s核准批复文件", obtainDate, unit, no);
    }

    // 立项批复：文号 + 取得时间（陕西公司批复，固定文案）
    String initiationPart = "";
    AiProjectFileRespDTO initiation = files.get("立项批复");
    FileContent initiationContent = initiation != null ? initiation.getRecognitionContent() : null;
    if (initiationContent != null) {
        String obtainDate = formatYearMonth(initiationContent.getObtainDate());
        String no = StrUtil.blankToDefault(initiationContent.getDispatchNo(), "");
        initiationPart = String.format("%s，陕西公司批复立项%s", obtainDate, no);
    }

    String template;
    if (approvalPart.isEmpty() && initiationPart.isEmpty()) {
        template = null;
    } else if (approvalPart.isEmpty()) {
        template = initiationPart;
    } else if (initiationPart.isEmpty()) {
        template = approvalPart;
    } else {
        template = approvalPart + "；" + initiationPart;
    }

    return PostReviewParamItem.of("${approval_record}", "核准备案情况", template);
}

@Override
public PostReviewParamItem calcInstallationSituationTable(PostReviewParamContext ctx) {
    // 投资决策容量：可研报告容量（ai_project_report.currentCapacityMw）
    BigDecimal decisionCapacity = ctx.getAiReport() != null
            ? ctx.getAiReport().getCurrentCapacityMw() : null;

    // 核准容量：核准批复文件解析的容量（FileContent.approvedCapacity，原样取不做单位换算）
    String approvedCapacityStr = null;
    if (ctx.getSupportFileMap() != null) {
        AiProjectFileRespDTO approval = ctx.getSupportFileMap().get("核准批复");
        if (approval != null && approval.getRecognitionContent() != null) {
            approvedCapacityStr = approval.getRecognitionContent().getApprovedCapacity();
        }
    }

    // 实际建设容量：用户输入容量（post_review.buildCapacity）
    BigDecimal actualCapacity = ctx.getPostReview() != null
            ? ctx.getPostReview().getBuildCapacity() : null;

    // 主要设备参数：单机容量 + 台数 + 叶轮直径 + 轮毂高度
    String deviceDesc = buildMainDeviceParamDesc(ctx);

    Map<String, Object> table = new LinkedHashMap<>();
    table.put("标题", Arrays.asList(
            "投资决策容量", "核准容量", "实际建设容量", "装机容量变化的原因", "主要设备参数"));
    List<Object> row = Arrays.asList(
            decisionCapacity != null
                    ? decisionCapacity.stripTrailingZeros().toPlainString() + "MW" : null,
            StrUtil.isBlank(approvedCapacityStr) ? null : approvedCapacityStr,
            actualCapacity != null
                    ? actualCapacity.stripTrailingZeros().toPlainString() + "MW" : null,
            "/",
            deviceDesc);
    table.put("数据", Collections.singletonList(row));

    return PostReviewParamItem.of("${installation_situation_table}", "装机情况表",
            JsonUtils.toJsonString(table));
}

/**
 * 组装"主要设备参数"：单机容量为xxMW风机，xx台，叶轮直径xxm，轮毂高度xxxm。
 * <p>台数优先取 post_review.actualFanNum（用户输入的实际风机数量），
 * 为空回退到坐标表设备数；其它字段缺失时跳过该项，全缺时返回 "/"。
 */
private String buildMainDeviceParamDesc(PostReviewParamContext ctx) {
    List<String> parts = new ArrayList<>();

    DeviceInfoRespDTO info = ctx.getDeviceInfo();
    if (info != null && info.getDeviceCapacity() != null) {
        parts.add("单机容量为" + info.getDeviceCapacity().stripTrailingZeros().toPlainString() + "MW风机");
    }

    // 台数：post_review.actualFanNum 优先，回退 devices.size()
    Integer fanNum = null;
    if (ctx.getPostReview() != null) {
        fanNum = ctx.getPostReview().getActualFanNum();
    }
    if ((fanNum == null || fanNum <= 0)
            && ctx.getDevices() != null && !ctx.getDevices().isEmpty()) {
        fanNum = ctx.getDevices().size();
    }
    if (fanNum != null && fanNum > 0) {
        parts.add(fanNum + "台");
    }

    if (info != null && info.getWheelDiameter() != null) {
        parts.add("叶轮直径" + info.getWheelDiameter() + "m");
    }

    String hubHeight = ctx.getDevices() == null ? null : ctx.getDevices().stream()
            .map(PostReviewDevice::getHubHeight).filter(Objects::nonNull)
            .findFirst().map(v -> v.stripTrailingZeros().toPlainString()).orElse(null);
    if (hubHeight != null) {
        parts.add("轮毂高度" + hubHeight + "m");
    }

    return parts.isEmpty() ? "/" : String.join("，", parts);
}

@Override
public PostReviewParamItem calcProjectNameCheck(PostReviewParamContext ctx) {
    String projectName = getReportParam(ctx, "${project_name}");
    if (StrUtil.isBlank(projectName)) {
        return PostReviewParamItem.of("${project_name_check}", "项目名称校验", null);
    }
    // 规则：开头为 陕西/陕西省/华电/县区名称，结尾为 数字+容量（万千瓦/兆瓦/MW）
    boolean valid = projectName.trim().matches(
            "^(陕西省?|华电|[^\\s]{2,8}(?:县|区)).*(\\d+(?:\\.\\d+)?)(万千瓦|兆瓦|MW|Mw|mw)$");
    String template;
    if (valid) {
        template = String.format(
                "前期立项阶段，本项目名称【%s】按照前期立项阶段“电力项目前期工作管理办法附件2”的要求，" +
                        "按照（省级名称）+华电+（地市名称）或县名称+典型名称+项目期数+项目建设规模+项目性质进行命名，" +
                        "并在后续建设条件落实、前期计划、投资决策、投资计划等各阶段工作中应保持项目名称统一。",
                projectName);
    } else {
        template = String.format(
                "投资决策阶段本项目名称【%s】未按照（省级名称）+华电+（地市名称）或县名称+典型名称+项目期数+项目建设规模+项目性质进行命名，" +
                        "请落实名称，并在后续建设条件落实、前期计划、投资决策、投资计划等各阶段工作中应保持项目名称统一。",
                projectName);
    }
    return PostReviewParamItem.of("${project_name_check}", "项目名称校验", template);
}

@Override
public PostReviewParamItem calcProjectSummary(PostReviewParamContext ctx) {
    String template = String.format(
            "【项目地址】：%s%n" +
                    "【场区海拔高度】：%s%n" +
                    "【风机台数】：%s%n" +
                    "【装机容量】：%s%n" +
                    "【单机容量】：%s%n" +
                    "【叶轮直径】：%s%n" +
                    "【轮毂高度】：%s%n" +
                    "【测风塔轮毂高度平均风速】：%s%n" +
                    "【测风塔轮毂高度平均风功率密度】：%s%n" +
                    "【风功率密度等级】：%s%n" +
                    "【升压站描述】：%s",
            nullToEmpty(getReportParam(ctx, "${project_construction_site}")),
            nullToEmpty(getReportParam(ctx, "${project_field_elevation_range}")),
            nullToEmpty(getReportParam(ctx, "${total_turbine_count}")),
            nullToEmpty(getReportParam(ctx, "${projectSelectedDeviceInstallCapacity}")),
            nullToEmpty(getReportParam(ctx, "${rated_power}")),
            nullToEmpty(getReportParam(ctx, "${wheel_diameter}")),
            nullToEmpty(getReportParam(ctx, "${hub_height}")),
            nullToEmpty(getReportParam(ctx, "${hubHeightRevisedAvgWindSpeedDesc}")),
            nullToEmpty(getReportParam(ctx, "${hubHeightRevisedAvgWindPowerDesc}")),
            nullToEmpty(getReportParam(ctx, "${windPowerLevel}")),
            nullToEmpty(getReportParam(ctx, "${newSubDesc}")));
    return PostReviewParamItem.of("${project_summary}", "项目概述", template);
}

@Override
public PostReviewParamItem calcScadaDeviceCurveInfo(PostReviewParamContext ctx) {
    List<PostReportDeviceProcessData> records = ctx.getProcessDataList();
    if (CollUtil.isEmpty(records)) {
        return PostReviewParamItem.of("${scada_device_curve_info}", "Scada机组曲线信息", null);
    }
    List<Map<String, Object>> groups = new ArrayList<>(records.size());
    for (PostReportDeviceProcessData r : records) {
        if (StrUtil.isBlank(r.getDeviceCode())) {
            continue;
        }
        Map<String, Object> group = new LinkedHashMap<>();
        group.put("标题", r.getDeviceCode());
        group.put("Scada实际功率曲线图", r.getCurveImage1Key());
        group.put("Scada功率曲线表", r.getCurveTableJson());
        group.put("功率曲线对比图", r.getCurveImage2Key());
        group.put("功率曲线对比表", r.getCurveTableJson());
        group.put("机组发电量对比表", buildGenerationCompareTable(r));
        group.put("机组发电量对比图", r.getGenerationBarImageKey());
        groups.add(group);
    }
    return PostReviewParamItem.of("${scada_device_curve_info}", "Scada机组曲线信息",
            JsonUtils.toJsonString(groups));
}

    /**
     * 机组发电量对比表：单台风机，字段 = 风机编号 / 年平均风速 / 保证推算年发电量 / 实测推算年发电量。
     */
    private String buildGenerationCompareTable(PostReportDeviceProcessData r) {
        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList(
                "风机编号", "年平均风速(m/s)", "保证推算年发电量(MWh)", "实测推算年发电量(MWh)"));
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("风机编号", r.getDeviceCode());
        row.put("年平均风速(m/s)", r.getScadaAvgWindSpeed());
        row.put("保证推算年发电量(MWh)", r.getGuaranteedGeneration());
        row.put("实测推算年发电量(MWh)", r.getConvertedGeneration());
        table.put("数据", Collections.singletonList(row));
        return JsonUtils.toJsonString(table);
    }

    /**
     * null 转空字符串。
     */
    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    @Override
    public PostReviewParamItem calcNewSubstationDesc(PostReviewParamContext ctx) {
        // 升压站类型：模板已固定"新建"；如可研有 ${substation_type} 则优先使用
        String substationType = nullToEmpty(getReportParam(ctx, "${substation_type}"));
        // 升压站额定电压
        String voltage = nullToEmpty(getReportParam(ctx, "${proposed_connected_rated_voltage_substation}"));
        // 送出线路方式，取不到默认"架空线路"
        String lineType = StrUtil.blankToDefault(
                getReportParam(ctx, "${transmission_line_type}"), "架空线路");
        // 接入站名称
        String stationName = nullToEmpty(getReportParam(ctx, "${grid_station_name}"));
        // 集电线路铺设方式
        String layingMethod = nullToEmpty(getReportParam(ctx, "${method_laying_collector_lines}"));
        // 送出工程描述
        String sendProjectDesc = buildSendProjectDesc(ctx);
        // 集电线路长度描述
        String lineLengthDesc = buildCollectorLineLengthDesc(ctx);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("本项目%s新建1座%s升压站以一回%s%s接入%s。",
                substationType, voltage, voltage, lineType, stationName));
        if (StrUtil.isNotBlank(sendProjectDesc)) {
            sb.append(sendProjectDesc);
        }
        sb.append(String.format("本项目集电线路采用%s方式。", layingMethod));
        if (StrUtil.isNotBlank(lineLengthDesc)) {
            sb.append(lineLengthDesc);
            if (!lineLengthDesc.endsWith("。")) {
                sb.append("。");
            }
        }

        return PostReviewParamItem.of("${newSubDesc}", "新建升压站描述", sb.toString());
    }

    /**
     * 送出工程描述：【送出线路长度xxkm，送出工程费用为xxx万元】。
     * <p>送出工程费：优先取支持性文件 接入批复/接入意见/接入报告 的 accessApprovalInvestment，
     * 取不到再回退到可研 ${delivery_project}。
     * <p>送出线路长度：可研 ${grid_connection_distance}。
     * <p>两者都缺失时返回空字符串。
     */
    private String buildSendProjectDesc(PostReviewParamContext ctx) {
        String deliveryProject = null;
        if (ctx.getSupportFileMap() != null) {
            for (String tag : new String[]{"接入批复", "接入意见", "接入报告"}) {
                AiProjectFileRespDTO file = ctx.getSupportFileMap().get(tag);
                if (file != null && file.getRecognitionContent() != null
                        && StrUtil.isNotBlank(file.getRecognitionContent().getAccessApprovalInvestment())) {
                    deliveryProject = file.getRecognitionContent().getAccessApprovalInvestment();
                    break;
                }
            }
        }
        if (StrUtil.isBlank(deliveryProject)) {
            deliveryProject = getReportParam(ctx, "${delivery_project}");
        }
        String distance = getReportParam(ctx, "${grid_connection_distance}");

        List<String> parts = new ArrayList<>();
        if (StrUtil.isNotBlank(distance)) {
            parts.add("送出线路长度" + distance + "km");
        }
        if (StrUtil.isNotBlank(deliveryProject)) {
            parts.add("送出工程费用为" + deliveryProject + "万元");
        }
        if (parts.isEmpty()) {
            return "";
        }
        return "【" + String.join("，", parts) + "】";
    }

    /**
     * 集电线路长度描述：优先用可研 ${collector_line_length_description}。
     * <p>如需按"架空线路总长度 / 双回架空 / 单回架空 / 电缆直埋"4 段拆分拼接，
     * 请补充 4 个 key 后再调整本方法。
     */
    private String buildCollectorLineLengthDesc(PostReviewParamContext ctx) {
        String desc = getReportParam(ctx, "${collector_line_length_description}");
        return nullToEmpty(desc);
    }

    @Override
    public PostReviewParamItem calcConstructionOperation(PostReviewParamContext ctx) {
        AiProject project = ctx.getAiProject();
        if (project == null) {
            return PostReviewParamItem.of("${construction_operation}", "建设运营情况", null);
        }
        String progress = String.format(
                "建设进度。本项目%s开工建设，%s全容量并网发电，%s转商业运行。",
                formatYearMonth(project.getProjectConstructionTime()),
                formatYearMonth(project.getFullCapacityGridDate()),
                formatYearMonth(project.getCommercialOperationDate()));

        List<PostReviewCompletionSettlementReport> reports = ctx.getCompletionSettlementReportList();
        BigDecimal approvedTotal = findApprovedTotal(reports);
        BigDecimal settlementTotal = findSettlementTotal(reports);
        if (approvedTotal == null || settlementTotal == null) {
            return PostReviewParamItem.of("${construction_operation}", "建设运营情况",
                    progress + "\n造价控制。批准概算或竣工结算数据缺失。");
        }

        BigDecimal diff = approvedTotal.subtract(settlementTotal);
        BigDecimal rate = approvedTotal.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : diff.multiply(new BigDecimal("100")).divide(approvedTotal, 2, RoundingMode.HALF_UP);
        String diffWord = diff.compareTo(BigDecimal.ZERO) >= 0 ? "结余" : "超出";

        String cost = String.format(
                "造价控制。本项目财务决算%s万元，较决策投资%s万元%s%s万元，结余率%s％。",
                settlementTotal.stripTrailingZeros().toPlainString(),
                approvedTotal.stripTrailingZeros().toPlainString(),
                diffWord,
                diff.abs().stripTrailingZeros().toPlainString(),
                rate.stripTrailingZeros().toPlainString());

        StringBuilder sb = new StringBuilder();
        sb.append(progress).append("\n").append(cost);

        // 偏差原因：批准概算 == 竣工结算时返回空；不等时列出每大项差额
        if (diff.compareTo(BigDecimal.ZERO) != 0) {
            String deviation = buildCostDeviationDesc(reports);
            if (StrUtil.isNotBlank(deviation)) {
                sb.append(deviation);
            }
        }

        return PostReviewParamItem.of("${construction_operation}", "建设运营情况", sb.toString());
    }

    /**
     * 查找总投资（决策投资 / 批准概算）：
     * 优先 itemName = "工程动态投资" 的行；其次包含 "工程动态投资" 或 "总投资" 的行。
     */
    private BigDecimal findApprovedTotal(List<PostReviewCompletionSettlementReport> reports) {
        if (CollUtil.isEmpty(reports)) {
            return null;
        }
        for (PostReviewCompletionSettlementReport r : reports) {
            if ("工程动态投资".equals(r.getItemName()) && r.getApprovedTotal() != null) {
                return r.getApprovedTotal();
            }
        }
        for (PostReviewCompletionSettlementReport r : reports) {
            String name = r.getItemName();
            if (name != null
                    && (name.contains("工程动态投资") || name.contains("总投资"))
                    && r.getApprovedTotal() != null) {
                return r.getApprovedTotal();
            }
        }
        return null;
    }

    /**
     * 查找财务决算（竣工结算总投资）：
     * 与 findApprovedTotal 同口径，取同一行的 settlementTotal。
     */
    private BigDecimal findSettlementTotal(List<PostReviewCompletionSettlementReport> reports) {
        if (CollUtil.isEmpty(reports)) {
            return null;
        }
        for (PostReviewCompletionSettlementReport r : reports) {
            if ("工程动态投资".equals(r.getItemName()) && r.getSettlementTotal() != null) {
                return r.getSettlementTotal();
            }
        }
        for (PostReviewCompletionSettlementReport r : reports) {
            String name = r.getItemName();
            if (name != null
                    && (name.contains("工程动态投资") || name.contains("总投资"))
                    && r.getSettlementTotal() != null) {
                return r.getSettlementTotal();
            }
        }
        return null;
    }

    /**
     * 构造偏差原因：对每个中文序号大类，计算批准概算 - 竣工结算的差额，
     * 差值 > 0 说明结余，< 0 说明超出。
     * <p>跳过"工程动态投资"/"工程总投资合计"这类总计行。
     */
    private String buildCostDeviationDesc(List<PostReviewCompletionSettlementReport> reports) {
        if (CollUtil.isEmpty(reports)) {
            return null;
        }
        List<String> parts = new ArrayList<>();
        for (PostReviewCompletionSettlementReport r : reports) {
            if (r.getItemNo() == null || !r.getItemNo().matches("[一二三四五六七八九十]+")) {
                continue;
            }
            String name = r.getItemName();
            if (name == null || "工程动态投资".equals(name) || "工程总投资合计".equals(name)) {
                continue;
            }
            if (r.getApprovedTotal() == null || r.getSettlementTotal() == null) {
                continue;
            }
            BigDecimal diff = r.getApprovedTotal().subtract(r.getSettlementTotal());
            if (diff.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            String cleanName = name.replaceFirst("^[一二三四五六七八九十]+[、.．]?\\s*", "");
            String amount = diff.compareTo(BigDecimal.ZERO) > 0
                    ? "结余" + diff.abs().stripTrailingZeros().toPlainString() + "万元"
                    : "超出" + diff.abs().stripTrailingZeros().toPlainString() + "万元";
            parts.add(String.format("主要%s部分较决策时%s万元%s",
                    cleanName,
                    r.getApprovedTotal().stripTrailingZeros().toPlainString(),
                    amount));
        }
        if (parts.isEmpty()) {
            return null;
        }
        return String.join("，", parts) + "。";
    }

    @Override
    public PostReviewParamItem calcProjectInvestmentComparison(PostReviewParamContext ctx) {
        List<PostReviewCompletionSettlementReport> reports = ctx.getCompletionSettlementReportList();
        if (CollUtil.isEmpty(reports)) {
            return PostReviewParamItem.of("${project_investment_comparison_table}", "项目投资情况对比表", null);
        }
        // 一级目录：itemNo 为中文序号（一、二、三…），按中文序号转整数排序
        List<PostReviewCompletionSettlementReport> firstLevel = reports.stream()
                .filter(r -> r.getItemNo() != null && r.getItemNo().matches("[一二三四五六七八九十]+"))
                .sorted(Comparator.comparingInt(r -> chineseSeqToInt(r.getItemNo())))
                .collect(Collectors.toList());
        if (firstLevel.isEmpty()) {
            return PostReviewParamItem.of("${project_investment_comparison_table}", "项目投资情况对比表", null);
        }

        List<List<Object>> rows = new ArrayList<>(firstLevel.size());
        int seq = 1;
        for (PostReviewCompletionSettlementReport r : firstLevel) {
            BigDecimal approved = r.getApprovedTotal();
            BigDecimal settlement = r.getSettlementTotal();
            BigDecimal diff = null;
            String rateStr = null;
            if (approved != null && settlement != null) {
                diff = settlement.subtract(approved);
                if (approved.compareTo(BigDecimal.ZERO) == 0) {
                    rateStr = "0.00%";
                } else {
                    BigDecimal rate = diff.multiply(new BigDecimal("100"))
                            .divide(approved, 2, RoundingMode.HALF_UP);
                    rateStr = rate.toPlainString() + "%";
                }
            }
            String cleanName = r.getItemName() == null ? null
                    : r.getItemName().replaceFirst("^[一二三四五六七八九十]+[、.．]?\\s*", "");
            rows.add(Arrays.asList(
                    seq++,
                    cleanName,
                    approved == null ? null : approved.toPlainString(),
                    settlement == null ? null : settlement.toPlainString(),
                    diff == null ? null : diff.toPlainString(),
                    rateStr));
        }

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList("序号", "项目名称", "可研概算①", "工程结算②", "结余费用③=②-①", "结余率③/①"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${project_investment_comparison_table}", "项目投资情况对比表",
                JsonUtils.toJsonString(table));
    }

    /**
     * 中文序号转整数：一→1、十→10、十一→11、二十→20 等。
     * <p>无法解析时返回 Integer.MAX_VALUE（排序时落最后）。
     */
    private int chineseSeqToInt(String cn) {
        if (cn == null || cn.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        String nums = "零一二三四五六七八九";
        if ("十".equals(cn)) {
            return 10;
        }
        if (cn.startsWith("十")) {
            int idx = nums.indexOf(cn.charAt(1));
            return idx < 0 ? Integer.MAX_VALUE : 10 + idx;
        }
        if (cn.length() == 1) {
            int idx = nums.indexOf(cn.charAt(0));
            return idx < 0 ? Integer.MAX_VALUE : idx;
        }
        if (cn.contains("十")) {
            String[] parts = cn.split("十");
            if (parts.length == 0 || parts[0].isEmpty()) {
                return Integer.MAX_VALUE;
            }
            int tens = nums.indexOf(parts[0].charAt(0));
            int ones = 0;
            if (parts.length > 1 && !parts[1].isEmpty()) {
                ones = nums.indexOf(parts[1].charAt(0));
            }
            if (tens < 0 || ones < 0) {
                return Integer.MAX_VALUE;
            }
            return tens * 10 + ones;
        }
        return Integer.MAX_VALUE;
    }

    @Override
    public PostReviewParamItem calcProjectInvestmentComparisonTable(PostReviewParamContext ctx) {
        List<PostReviewInvestmentComparison> list = ctx.getInvestmentComparisonList();
        if (CollUtil.isEmpty(list)) {
            return PostReviewParamItem.of("${project_investment_fund_comparison_table}", "项目资金投入对比表", null);
        }
        // 按 itemNo 排序：1, 2, 3, 3.1, 3.2, 3.3, 4 等
        List<PostReviewInvestmentComparison> sorted = new ArrayList<>(list);
        sorted.sort((a, b) -> compareItemNo(
                a.getItemNo() == null ? "" : a.getItemNo(),
                b.getItemNo() == null ? "" : b.getItemNo()));

        List<List<Object>> rows = new ArrayList<>(sorted.size());
        for (PostReviewInvestmentComparison r : sorted) {
            rows.add(Arrays.asList(
                    r.getItemNo(),
                    r.getInvestmentSource(),
                    r.getPlannedFirstYear(),
                    r.getPlannedSecondYear(),
                    r.getPlannedSubtotal(),
                    r.getActualFirstYear(),
                    r.getActualSecondYear(),
                    r.getActualSubtotal(),
                    r.getDifferenceReason()));
        }

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList(
                "序号", "投资来源",
                "计划投融资-第一年", "计划投融资-第二年", "计划投融资-小计",
                "实际投融资-第一年", "实际投融资-第二年", "实际投融资-小计",
                "差异及原因说明"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${project_investment_fund_comparison_table}", "项目资金投入对比表",
                JsonUtils.toJsonString(table));
    }

    /**
     * itemNo 排序比较器：支持 1、1.1、2、3.1 等混合格式。
     * <p>先按点分割，逐段数值比较；纯数字比 x.y 优先（1 < 1.1），空串排最后。
     */
    private static int compareItemNo(String a, String b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            Integer va = i < pa.length ? parseIntSafe(pa[i]) : null;
            Integer vb = i < pb.length ? parseIntSafe(pb[i]) : null;
            if (va == null && vb == null) {
                String sa = i < pa.length ? pa[i] : "";
                String sb = i < pb.length ? pb[i] : "";
                int c = sa.compareTo(sb);
                if (c != 0) {
                    return c;
                }
            } else if (va == null) {
                return -1;
            } else if (vb == null) {
                return 1;
            } else {
                int c = Integer.compare(va, vb);
                if (c != 0) {
                    return c;
                }
            }
        }
        return 0;
    }

    private static Integer parseIntSafe(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public PostReviewParamItem calcActualLoanContractDetailTable(PostReviewParamContext ctx) {
        List<PostReviewLoanInfo> list = ctx.getLoanInfoList();
        if (CollUtil.isEmpty(list)) {
            return PostReviewParamItem.of("${actual_loan_contract_detail_table}", "实际贷款合同明细表", null);
        }
        // 按 itemNo 排序（1, 2, ...）
        List<PostReviewLoanInfo> sorted = new ArrayList<>(list);
        sorted.sort((a, b) -> compareItemNo(
                a.getItemNo() == null ? "" : a.getItemNo(),
                b.getItemNo() == null ? "" : b.getItemNo()));

        List<List<Object>> rows = new ArrayList<>(sorted.size());
        for (PostReviewLoanInfo r : sorted) {
            rows.add(Arrays.asList(
                    r.getItemNo(),
                    r.getSignDate() == null ? null : YMD_CN.format(r.getSignDate()),
                    r.getLoanInstitution(),
                    r.getLoanAmount() == null ? null : r.getLoanAmount().stripTrailingZeros().toPlainString(),
                    r.getLoanTerm() == null ? null : r.getLoanTerm().stripTrailingZeros().toPlainString(),
                    formatContractRate(r.getContractRate())));
        }

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList(
                "序号", "签订时间", "借款机构", "借款金额", "借款年限", "合同利率"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${actual_loan_contract_detail_table}", "实际贷款合同明细表",
                JsonUtils.toJsonString(table));
    }

    /**
     * 合同利率格式化：入参存小数（0.018），输出百分数（1.8%）。
     * <p>0.018 → "1.8%"；0.0295 → "2.95%"；null → null。
     */
    private String formatContractRate(BigDecimal contractRate) {
        if (contractRate == null) {
            return null;
        }
        BigDecimal percent = contractRate.multiply(new BigDecimal("100"));
        return percent.stripTrailingZeros().toPlainString() + "%";
    }

    private static final List<String> MAIN_ECONOMIC_NAMES = Arrays.asList(
            "装机容量", "年上网电量", "年利用小时", "弃风限电率",
            "结算电价（不含税）", "主营业务收入", "总成本费用", "利润总额", "资本金财务内部收益率");

    private static final Map<String, String> MAIN_ECONOMIC_DECISION_KEY_MAP = new LinkedHashMap<>();
    static {
        MAIN_ECONOMIC_DECISION_KEY_MAP.put("装机容量", "${projectSelectedDeviceInstallCapacity}");
        MAIN_ECONOMIC_DECISION_KEY_MAP.put("年上网电量", "${projectSelectedDeviceYearPower}");
        MAIN_ECONOMIC_DECISION_KEY_MAP.put("年利用小时", "${projectSelectedDeviceFullLoadHours}");
        MAIN_ECONOMIC_DECISION_KEY_MAP.put("结算电价（不含税）", "${net_electricity_price_excluding_value_added_tax}");
        MAIN_ECONOMIC_DECISION_KEY_MAP.put("主营业务收入", "${total_sales_revenue}");
        MAIN_ECONOMIC_DECISION_KEY_MAP.put("总成本费用", "${total_cost_expense}");
        MAIN_ECONOMIC_DECISION_KEY_MAP.put("利润总额", "${total_profit}");
        MAIN_ECONOMIC_DECISION_KEY_MAP.put("资本金财务内部收益率", "${equity_after_tax_internal_rate}");
    }

    private static final Map<String, String> MAIN_ECONOMIC_UNIT_MAP = new LinkedHashMap<>();
    static {
        MAIN_ECONOMIC_UNIT_MAP.put("装机容量", "MW");
        MAIN_ECONOMIC_UNIT_MAP.put("年上网电量", "MWh");
        MAIN_ECONOMIC_UNIT_MAP.put("年利用小时", "h");
        MAIN_ECONOMIC_UNIT_MAP.put("弃风限电率", "％");
        MAIN_ECONOMIC_UNIT_MAP.put("结算电价（不含税）", "元/MWh");
        MAIN_ECONOMIC_UNIT_MAP.put("主营业务收入", "万元/年");
        MAIN_ECONOMIC_UNIT_MAP.put("总成本费用", "万元/年");
        MAIN_ECONOMIC_UNIT_MAP.put("利润总额", "万元/年");
        MAIN_ECONOMIC_UNIT_MAP.put("资本金财务内部收益率", "%");
    }

    @Override
    public PostReviewParamItem calcProjectMainEconomicIndicatorTable(PostReviewParamContext ctx) {
        // 1. 年份列表：从场区月发电量的 statMonth 提取年份去重升序
        List<Integer> years = new ArrayList<>();
        if (CollUtil.isNotEmpty(ctx.getMonthlyPowerList())) {
            for (PostReviewMonthlyPowerGeneration m : ctx.getMonthlyPowerList()) {
                if (m.getStatMonth() != null) {
                    years.add(m.getStatMonth().getYear());
                }
            }
        }
        years = years.stream().distinct().sorted().collect(Collectors.toList());

        // 2. 按 itemName 索引 PostReviewMainOperationData
        Map<String, PostReviewMainOperationData> dataByName = new LinkedHashMap<>();
        if (CollUtil.isNotEmpty(ctx.getMainOperationDataList())) {
            for (PostReviewMainOperationData d : ctx.getMainOperationDataList()) {
                if (StrUtil.isNotBlank(d.getItemName())) {
                    dataByName.put(d.getItemName().trim(), d);
                }
            }
        }

        // 3. 表头：名称 / 单位 / 决策 / yyyy年 / yyyy年 ...
        List<String> header = new ArrayList<>();
        header.add("名称");
        header.add("单位");
        header.add("决策");
        for (Integer y : years) {
            header.add(y + "年");
        }

        // 4. 逐行组装 9 行
        List<List<Object>> rows = new ArrayList<>();
        for (String name : MAIN_ECONOMIC_NAMES) {
            PostReviewMainOperationData data = dataByName.get(name);
            List<Object> row = new ArrayList<>();

            // 名称
            row.add(name);

            // 单位：以 PostReviewMainOperationData.unit 为准，缺失时用固定映射兜底
            String unit = (data != null && StrUtil.isNotBlank(data.getUnit()))
                    ? data.getUnit()
                    : MAIN_ECONOMIC_UNIT_MAP.get(name);
            row.add(unit);

            // 决策：按名称映射取可研值；弃风限电率特殊处理
            row.add(resolveDecisionValue(ctx, name));

            // 年份值：从 yearDataJson 解析匹配
            Map<Integer, String> yearValues = (data == null)
                    ? Collections.emptyMap() : parseYearDataJson(data.getYearDataJson());
            for (Integer y : years) {
                row.add(yearValues.get(y));
            }
            rows.add(row);
        }

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", header);
        table.put("数据", rows);
        return PostReviewParamItem.of("${project_main_economic_indicator_table}", "项目主要经济指标对比表",
                JsonUtils.toJsonString(table));
    }

    /**
     * 决策列取值：
     * <ul>
     *     <li>弃风限电率：优先 ${curtailment_rate_single}，取不到 ${curtailment_rate_segmented}</li>
     *     <li>其它：从 MAIN_ECONOMIC_DECISION_KEY_MAP 取对应可研 key</li>
     * </ul>
     */
    private String resolveDecisionValue(PostReviewParamContext ctx, String name) {
        if ("弃风限电率".equals(name)) {
            String single = getReportParam(ctx, "${curtailment_rate_single}");
            if (StrUtil.isNotBlank(single)) {
                return single;
            }
            return getReportParam(ctx, "${curtailment_rate_segmented}");
        }
        String key = MAIN_ECONOMIC_DECISION_KEY_MAP.get(name);
        return key == null ? null : getReportParam(ctx, key);
    }

    /**
     * 解析 yearDataJson（[{"year":"2025年","value":123.45}]）为 year → value 字符串 Map。
     * <p>year 兼容 "2025年" 与 "2025" 两种格式；value 用 toString 原样输出。
     */
    private Map<Integer, String> parseYearDataJson(String yearDataJson) {
        if (StrUtil.isBlank(yearDataJson)) {
            return Collections.emptyMap();
        }
        Map<Integer, String> result = new LinkedHashMap<>();
        try {
            JSONArray arr =JSONUtil.parseArray(yearDataJson);
            if (arr == null) {
                return result;
            }
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String yearStr = obj.getStr("year");
                if (StrUtil.isBlank(yearStr)) {
                    continue;
                }
                String digits = yearStr.replaceAll("[^0-9]", "");
                if (digits.isEmpty()) {
                    continue;
                }
                try {
                    int year = Integer.parseInt(digits);
                    Object valueObj = obj.get("value");
                    if (valueObj == null) {
                        continue;
                    }
                    String value;
                    if (valueObj instanceof java.math.BigDecimal) {
                        value = ((java.math.BigDecimal) valueObj).stripTrailingZeros().toPlainString();
                    } else {
                        value = String.valueOf(valueObj);
                    }
                    result.put(year, value);
                } catch (NumberFormatException ignore) {
                    // skip
                }
            }
        } catch (Exception e) {
            log.warn("[参数计算] 解析 yearDataJson 失败: {}", StrUtil.sub(yearDataJson, 0, 100), e);
        }
        return result;
    }

    private static final Map<String, String> STAGE_NAME_MAP = new LinkedHashMap<>();
    static {
        STAGE_NAME_MAP.put("立项材料", "前期决策阶段");
        STAGE_NAME_MAP.put("立项上会", "前期决策阶段");
        STAGE_NAME_MAP.put("可研材料", "可研评审阶段");
        STAGE_NAME_MAP.put("可研审查", "可研评审阶段");
        STAGE_NAME_MAP.put("投决材料", "投资决策阶段");
        STAGE_NAME_MAP.put("投决上会", "投资决策阶段");
    }

    /**
     * 阶段展示顺序：按 STAGE_NAME_MAP 的阶段名顺序；未匹配到的阶段排最后。
     */
    private static final List<String> STAGE_ORDER = Arrays.asList(
            "前期决策阶段", "可研评审阶段", "投资决策阶段");

    /**
     * 程序名称（fileTypeTag）对应的"有关单位"。
     * <p>业务映射，可按需调整/补充；未匹配时输出 null。
     */
    private static final Map<String, String> RELATED_UNIT_MAP = new LinkedHashMap<>();
    static {
        RELATED_UNIT_MAP.put("立项批复", "直属单位");
        RELATED_UNIT_MAP.put("核准批复", "发改部门");
        RELATED_UNIT_MAP.put("用地预审", "自然资源部门");
        RELATED_UNIT_MAP.put("国土意见", "自然资源部门");
        RELATED_UNIT_MAP.put("水保批复", "水利部门");
        RELATED_UNIT_MAP.put("环保批复", "生态环境部门");
        RELATED_UNIT_MAP.put("接入批复", "电网公司");
        RELATED_UNIT_MAP.put("接入意见", "电网公司");
        RELATED_UNIT_MAP.put("接入报告", "电网公司");
        RELATED_UNIT_MAP.put("贷款意向", "金融机构");
    }

    @Override
    public PostReviewParamItem calcSupportFileTable(PostReviewParamContext ctx) {
        Map<String, AiProjectFileRespDTO> files = ctx.getSupportFileMap();
        if (files == null || files.isEmpty()) {
            return PostReviewParamItem.of("${support_file_table}", "支持性文件表", null);
        }

        // 1. 按阶段分组（阶段名 = firstBusinessTitle 映射）
        Map<String, List<AiProjectFileRespDTO>> byStage = new LinkedHashMap<>();
        for (AiProjectFileRespDTO f : files.values()) {
            if (f == null || StrUtil.isBlank(f.getFirstBusinessTitle())) {
                continue;
            }
            String stageName = resolveStageName(f.getFirstBusinessTitle());
            byStage.computeIfAbsent(stageName, k -> new ArrayList<>()).add(f);
        }
        if (byStage.isEmpty()) {
            return PostReviewParamItem.of("${support_file_table}", "支持性文件表", null);
        }

        // 2. 阶段排序
        List<String> orderedStages = new ArrayList<>(byStage.keySet());
        orderedStages.sort((a, b) -> {
            int ia = STAGE_ORDER.indexOf(a);
            int ib = STAGE_ORDER.indexOf(b);
            if (ia != ib) {
                return Integer.compare(ia < 0 ? Integer.MAX_VALUE : ia,
                        ib < 0 ? Integer.MAX_VALUE : ib);
            }
            return a.compareTo(b);
        });

        // 3. 组装表格行
        List<List<Object>> rows = new ArrayList<>();
        int seq = 1;
        for (String stage : orderedStages) {
            // 阶段标题行
            rows.add(Arrays.asList("", stage, "", "", "", ""));

            // 阶段内按 obtainDate 升序（null 排最后）
            List<AiProjectFileRespDTO> stageFiles = byStage.get(stage);
            stageFiles.sort((a, b) -> {
                LocalDateTime da = a.getRecognitionContent() == null
                        ? null : a.getRecognitionContent().getObtainDate();
                LocalDateTime db = b.getRecognitionContent() == null
                        ? null : b.getRecognitionContent().getObtainDate();
                if (da == null && db == null) return 0;
                if (da == null) return 1;
                if (db == null) return -1;
                return da.compareTo(db);
            });

            for (AiProjectFileRespDTO f : stageFiles) {
                FileContent c = f.getRecognitionContent();
                rows.add(Arrays.asList(
                        seq++,
                        c == null || c.getObtainDate() == null
                                ? null : YMD_CN.format(c.getObtainDate()),
                        f.getFileTypeTag(),
                        buildFileNameAndNo(c),
                        c == null ? null : c.getApprovalUnit(),
                        RELATED_UNIT_MAP.get(f.getFileTypeTag())));
            }
        }

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList(
                "序号", "时间", "程序名称", "取得文件名称和文号",
                "批复单位或承建单位", "有关单位"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${support_file_table}", "支持性文件表",
                JsonUtils.toJsonString(table));
    }

    /**
     * 阶段名映射：优先 STAGE_NAME_MAP，未匹配到原样返回。
     */
    private String resolveStageName(String firstBusinessTitle) {
        if (StrUtil.isBlank(firstBusinessTitle)) {
            return "";
        }
        String mapped = STAGE_NAME_MAP.get(firstBusinessTitle.trim());
        return mapped != null ? mapped : firstBusinessTitle;
    }

    /**
     * 组装"取得文件名称和文号"：文件标题 + 文号。
     * <p>都为空时返回 "/"（如"项目前期立项批复文件"这种没正式文件的场景）。
     */
    private String buildFileNameAndNo(FileContent c) {
        if (c == null) {
            return null;
        }
        String title = StrUtil.blankToDefault(c.getFixedFileTitle(), "");
        String no = StrUtil.blankToDefault(c.getDispatchNo(), "");
        if (title.isEmpty() && no.isEmpty()) {
            return "/";
        }
        if (no.isEmpty()) {
            return title;
        }
        if (title.isEmpty()) {
            return no;
        }
        return title + " " + no;
    }

    @Override
    public PostReviewParamItem calcProjectOperationTechIndicatorTable(PostReviewParamContext ctx) {
        List<PostReviewMonthlyPowerGeneration> raw = ctx.getMonthlyPowerList();
        if (CollUtil.isEmpty(raw)) {
            return PostReviewParamItem.of("${project_operation_tech_indicator_table}",
                    "项目运行技术指标一览表", null);
        }

        // 1. 按月聚合：同月多行（不同 station/scope）累加
        Map<LocalDate, PostReviewMonthlyPowerGeneration> byMonth = new TreeMap<>();
        for (PostReviewMonthlyPowerGeneration m : raw) {
            if (m.getStatMonth() == null) {
                continue;
            }
            PostReviewMonthlyPowerGeneration agg = byMonth.get(m.getStatMonth());
            if (agg == null) {
                agg = new PostReviewMonthlyPowerGeneration();
                agg.setStatMonth(m.getStatMonth());
                byMonth.put(m.getStatMonth(), agg);
            }
            agg.setGenerationPower(safeAdd(agg.getGenerationPower(), m.getGenerationPower()));
            agg.setOnlinePower(safeAdd(agg.getOnlinePower(), m.getOnlinePower()));
            agg.setPurchasedPower(safeAdd(agg.getPurchasedPower(), m.getPurchasedPower()));
        }
        List<PostReviewMonthlyPowerGeneration> monthly = new ArrayList<>(byMonth.values());
        if (monthly.isEmpty()) {
            return PostReviewParamItem.of("${project_operation_tech_indicator_table}",
                    "项目运行技术指标一览表", null);
        }

        int monthCount = monthly.size();
        BigDecimal buildCapacity = ctx.getPostReview() == null
                ? null : ctx.getPostReview().getBuildCapacity();

        // 2. 按 year-month 分组计算 SCADA 平均风速
        Map<String, BigDecimal> monthlyAvgWindSpeed = computeMonthlyAvgWindSpeed(ctx);

        // 3. 可研占位值（每月均一致）
        String reportYearPower = getReportParam(ctx, "${projectSelectedDeviceYearPower}");
        String reportFullLoadHours = getReportParam(ctx, "${projectSelectedDeviceFullLoadHours}");
        String reportWindSpeed = getReportParam(ctx, "${hubHeightRevisedAvgWindSpeedDesc}");

        // 4. 逐月组装
        List<List<Object>> rows = new ArrayList<>();
        BigDecimal totalGen = BigDecimal.ZERO;
        BigDecimal totalOnline = BigDecimal.ZERO;
        BigDecimal totalPurchased = BigDecimal.ZERO;
        BigDecimal totalWindSpeedSum = BigDecimal.ZERO;
        int windSpeedCount = 0;

        for (PostReviewMonthlyPowerGeneration m : monthly) {
            String ym = YM_CN.format(m.getStatMonth());
            String ymKey = m.getStatMonth().getYear() + "-" + m.getStatMonth().getMonthValue();

            BigDecimal gen = nvlZero(m.getGenerationPower());
            BigDecimal online = nvlZero(m.getOnlinePower());
            BigDecimal purchased = nvlZero(m.getPurchasedPower());
            totalGen = totalGen.add(gen);
            totalOnline = totalOnline.add(online);
            totalPurchased = totalPurchased.add(purchased);

            BigDecimal genHours = calcPowerUtilizationHours(gen, buildCapacity, monthCount);
            BigDecimal onlineHours = calcPowerUtilizationHours(online, buildCapacity, monthCount);
            BigDecimal windSpeed = monthlyAvgWindSpeed.get(ymKey);
            if (windSpeed != null) {
                totalWindSpeedSum = totalWindSpeedSum.add(windSpeed);
                windSpeedCount++;
            }

            rows.add(Arrays.asList(
                    ym,
                    gen.stripTrailingZeros().toPlainString(),
                    genHours == null ? null : format1(genHours),
                    reportYearPower,
                    reportFullLoadHours,
                    online.stripTrailingZeros().toPlainString(),
                    onlineHours == null ? null : format1(onlineHours),
                    purchased.stripTrailingZeros().toPlainString(),
                    windSpeed == null ? null : format1(windSpeed),
                    reportWindSpeed));
        }

        // 5. 合计行
        BigDecimal totalGenHours = calcPowerUtilizationHours(totalGen, buildCapacity, monthCount);
        BigDecimal totalOnlineHours = calcPowerUtilizationHours(totalOnline, buildCapacity, monthCount);
        BigDecimal totalWindSpeed = windSpeedCount == 0 ? null
                : totalWindSpeedSum.divide(new BigDecimal(windSpeedCount), 1, RoundingMode.HALF_UP);
        rows.add(Arrays.asList(
                "合计",
                totalGen.stripTrailingZeros().toPlainString(),
                totalGenHours == null ? null : format1(totalGenHours),
                reportYearPower,
                reportFullLoadHours,
                totalOnline.stripTrailingZeros().toPlainString(),
                totalOnlineHours == null ? null : format1(totalOnlineHours),
                totalPurchased.stripTrailingZeros().toPlainString(),
                totalWindSpeed == null ? null : format1(totalWindSpeed),
                reportWindSpeed));

        // 6. 返回
        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList(
                "年月", "实际发电量（万kWh）", "实际发电利用小时（h）",
                "可研上网电量（万kWh）", "可研上网利用小时（h）",
                "实际上网电量（万kWh）", "实际上网利用小时（h）",
                "下网电量（万kWh）", "实际风速（m/s）", "可研风速（m/s）"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${project_operation_tech_indicator_table}",
                "项目运行技术指标一览表", JsonUtils.toJsonString(table));
    }

    /**
     * 利用小时 = 发电量(万kWh) / 建设容量(MW) / (月数/12) / 1000
     * <p><b>⚠️ 严格按用户公式实现，保留 1 位小数。</b>
     * <p>注：万kWh/MW 的单位换算应为 ×10（1万kWh = 10⁴kWh，1MW = 10³kW → 10⁴/10³ = 10 小时）。
     * 用户给的公式里有 /1000，会让结果偏小 10000 倍；联调时如量级不对，将 {@code .divide(new BigDecimal("1000"))}
     * 改为 {@code .multiply(new BigDecimal("10"))} 即可。
     */
    private BigDecimal calcPowerUtilizationHours(BigDecimal power, BigDecimal capacity, int monthCount) {
        if (power == null || capacity == null
                || capacity.compareTo(BigDecimal.ZERO) == 0 || monthCount <= 0) {
            return null;
        }
        BigDecimal factor = new BigDecimal(monthCount)
                .divide(new BigDecimal("12"), 6, RoundingMode.HALF_UP);
        return power.divide(capacity, 6, RoundingMode.HALF_UP)
                .divide(factor, 6, RoundingMode.HALF_UP)
                .divide(new BigDecimal("1000"), 6, RoundingMode.HALF_UP);
    }

    /**
     * 按 year-month 计算 SCADA 平均风速：
     * 先按 (deviceCode, year-month) 求每风机该月平均风速，再全风机求平均。
     * <p>返回 key = "yyyy-M"（如 "2025-12"，与 {@code LocalDate.getYear()+"-"+getMonthValue()} 一致）。
     */
    private Map<String, BigDecimal> computeMonthlyAvgWindSpeed(PostReviewParamContext ctx) {
        List<PostReviewDeviceScadaData> data = ctx.getScadaDataList();
        if (CollUtil.isEmpty(data)) {
            return Collections.emptyMap();
        }
        // deviceMonth[deviceCode|yyyy-M] = [sum, count]
        Map<String, BigDecimal[]> deviceMonth = new HashMap<>();
        for (PostReviewDeviceScadaData d : data) {
            if (d.getDataTime() == null || d.getAvgWindSpeed() == null
                    || StrUtil.isBlank(d.getDeviceCode())) {
                continue;
            }
            String key = d.getDeviceCode() + "|"
                    + d.getDataTime().getYear() + "-" + d.getDataTime().getMonthValue();
            BigDecimal[] arr = deviceMonth.computeIfAbsent(key, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            arr[0] = arr[0].add(d.getAvgWindSpeed());
            arr[1] = arr[1].add(BigDecimal.ONE);
        }
        // month[yyyy-M] = [sum of device averages, device count]
        Map<String, BigDecimal[]> month = new HashMap<>();
        for (Map.Entry<String, BigDecimal[]> e : deviceMonth.entrySet()) {
            String[] parts = e.getKey().split("\\|");
            if (parts.length < 2) {
                continue;
            }
            BigDecimal sum = e.getValue()[0];
            BigDecimal count = e.getValue()[1];
            if (count.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            BigDecimal avg = sum.divide(count, 6, RoundingMode.HALF_UP);
            BigDecimal[] arr = month.computeIfAbsent(parts[1], k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            arr[0] = arr[0].add(avg);
            arr[1] = arr[1].add(BigDecimal.ONE);
        }
        // 每月的全风机平均（保留 6 位内部精度，最终输出 format1 保留 1 位）
        Map<String, BigDecimal> result = new HashMap<>();
        for (Map.Entry<String, BigDecimal[]> e : month.entrySet()) {
            BigDecimal sum = e.getValue()[0];
            BigDecimal count = e.getValue()[1];
            if (count.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            result.put(e.getKey(), sum.divide(count, 6, RoundingMode.HALF_UP));
        }
        return result;
    }

    private BigDecimal safeAdd(BigDecimal a, BigDecimal b) {
        return nvlZero(a).add(nvlZero(b));
    }

    private BigDecimal nvlZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private String format1(BigDecimal v) {
        return v.setScale(1, RoundingMode.HALF_UP).toPlainString();
    }

    @Override
    public PostReviewParamItem calcProjectOperationMaintenanceIndicatorTable(PostReviewParamContext ctx) {
        List<PostReviewMonthlyPowerGeneration> raw = ctx.getMonthlyPowerList();
        if (CollUtil.isEmpty(raw)) {
            return PostReviewParamItem.of("${project_operation_maintenance_indicator_table}",
                    "项目运行技术指标一览表(运维相关)", null);
        }

        // 1. 按月聚合：同月多行（不同 station/scope）累加
        Map<LocalDate, PostReviewMonthlyPowerGeneration> byMonth = new TreeMap<>();
        for (PostReviewMonthlyPowerGeneration m : raw) {
            if (m.getStatMonth() == null) {
                continue;
            }
            PostReviewMonthlyPowerGeneration agg = byMonth.get(m.getStatMonth());
            if (agg == null) {
                agg = new PostReviewMonthlyPowerGeneration();
                agg.setStatMonth(m.getStatMonth());
                byMonth.put(m.getStatMonth(), agg);
            }
            agg.setOnlinePower(safeAdd(agg.getOnlinePower(), m.getOnlinePower()));
            agg.setPlannedStopLossPower(safeAdd(agg.getPlannedStopLossPower(), m.getPlannedStopLossPower()));
            agg.setFaultLossPower(safeAdd(agg.getFaultLossPower(), m.getFaultLossPower()));
            agg.setIcingLossPower(safeAdd(agg.getIcingLossPower(), m.getIcingLossPower()));
            agg.setPeakShavingLossPower(safeAdd(agg.getPeakShavingLossPower(), m.getPeakShavingLossPower()));
            agg.setComprehensivePlantUsePower(safeAdd(agg.getComprehensivePlantUsePower(),
                    m.getComprehensivePlantUsePower()));
            // 厂用电率：同月多行取平均（若只有一个行相当于原值）
            agg.setPlantUseRate(weightedAverage(agg.getPlantUseRate(), m.getPlantUseRate()));
        }
        List<PostReviewMonthlyPowerGeneration> monthly = new ArrayList<>(byMonth.values());
        if (monthly.isEmpty()) {
            return PostReviewParamItem.of("${project_operation_maintenance_indicator_table}",
                    "项目运行技术指标一览表(运维相关)", null);
        }

        // 2. 逐月组装
        List<List<Object>> rows = new ArrayList<>();
        BigDecimal totalPlanned = BigDecimal.ZERO;
        BigDecimal totalFault = BigDecimal.ZERO;
        BigDecimal totalIcing = BigDecimal.ZERO;
        BigDecimal totalPeak = BigDecimal.ZERO;
        BigDecimal totalPlantUse = BigDecimal.ZERO;

        for (PostReviewMonthlyPowerGeneration m : monthly) {
            String ym = YM_CN.format(m.getStatMonth());

            BigDecimal planned = nvlZero(m.getPlannedStopLossPower());
            BigDecimal fault = nvlZero(m.getFaultLossPower());
            BigDecimal icing = nvlZero(m.getIcingLossPower());
            BigDecimal peak = nvlZero(m.getPeakShavingLossPower());
            BigDecimal plantUse = nvlZero(m.getComprehensivePlantUsePower());

            totalPlanned = totalPlanned.add(planned);
            totalFault = totalFault.add(fault);
            totalIcing = totalIcing.add(icing);
            totalPeak = totalPeak.add(peak);
            totalPlantUse = totalPlantUse.add(plantUse);

            rows.add(Arrays.asList(
                    ym,
                    planned.stripTrailingZeros().toPlainString(),
                    null, // 陪停：暂不取值
                    fault.stripTrailingZeros().toPlainString(),
                    icing.stripTrailingZeros().toPlainString(),
                    peak.stripTrailingZeros().toPlainString(),
                    calcCurtailmentRate(peak, m.getOnlinePower()),
                    plantUse.stripTrailingZeros().toPlainString(),
                    formatPlantUseRate(m.getPlantUseRate())));
        }

        // 3. 合计行：数值列累加，限电率/厂用电率写 "/"
        rows.add(Arrays.asList(
                "合计",
                totalPlanned.stripTrailingZeros().toPlainString(),
                null,
                totalFault.stripTrailingZeros().toPlainString(),
                totalIcing.stripTrailingZeros().toPlainString(),
                totalPeak.stripTrailingZeros().toPlainString(),
                "/",
                totalPlantUse.stripTrailingZeros().toPlainString(),
                "/"));

        // 4. 返回
        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList(
                "月份",
                "预防性维护停机损失电量（万kwh）",
                "陪停损失电量（万kwh）",
                "故障停机损失电量（万kwh）",
                "自然灾害损失电量（万kwh）",
                "限功率损失电量（万kwh）",
                "限电率%",
                "综合厂用电量（万kwh）",
                "综合厂用电率"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${project_operation_maintenance_indicator_table}",
                "项目运行技术指标一览表(运维相关)", JsonUtils.toJsonString(table));
    }

    /**
     * 限电率 = 调峰限电损失 × 100 / 上网电量，保留 2 位小数 + "%"。
     * <p>上网电量为空或为 0 时返回 null。
     */
    private String calcCurtailmentRate(BigDecimal peakShavingLoss, BigDecimal onlinePower) {
        if (peakShavingLoss == null || onlinePower == null
                || onlinePower.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        BigDecimal rate = peakShavingLoss.multiply(new BigDecimal("100"))
                .divide(onlinePower, 2, RoundingMode.HALF_UP);
        return rate.toPlainString() + "%";
    }

    /**
     * 综合厂用电率：源字段 {@code plantUseRate} 输出原值 + "%"。
     * <p>若值为 null 直接返回 null。
     */
    private String formatPlantUseRate(BigDecimal plantUseRate) {
        if (plantUseRate == null) {
            return null;
        }
        return plantUseRate.stripTrailingZeros().toPlainString() + "%";
    }

    /**
     * 两个 BigDecimal 取平均（都 null 时 null，一侧 null 时取另一侧）。
     */
    private BigDecimal weightedAverage(BigDecimal a, BigDecimal b) {
        if (a == null && b == null) {
            return null;
        }
        if (a == null) {
            return b;
        }
        if (b == null) {
            return a;
        }
        return a.add(b).divide(new BigDecimal("2"), 6, RoundingMode.HALF_UP);
    }

    @Override
    public PostReviewParamItem calcWindSpeedPowerComparisonTable(PostReviewParamContext ctx) {
        // 1. 实际风机：从过程数据取 scadaAvgWindSpeed + convertedGeneration
        Map<String, ReportTurbineRow> actualMap = new LinkedHashMap<>();
        if (CollUtil.isNotEmpty(ctx.getProcessDataList())) {
            for (PostReportDeviceProcessData r : ctx.getProcessDataList()) {
                if (StrUtil.isBlank(r.getDeviceCode())) {
                    continue;
                }
                String key = normalizeTurbineCode(r.getDeviceCode());
                ReportTurbineRow row = new ReportTurbineRow();
                row.deviceCode = r.getDeviceCode();
                row.windSpeed = r.getScadaAvgWindSpeed() == null ? null
                        : r.getScadaAvgWindSpeed().setScale(2, RoundingMode.HALF_UP).toPlainString();
                row.gridEnergy = r.getConvertedGeneration() == null ? null
                        : r.getConvertedGeneration().setScale(2, RoundingMode.HALF_UP).toPlainString();
                actualMap.put(key, row);
            }
        }

        // 2. 可研风机：解析 ${average_wind_speed} / ${final_on_grid_energy}
        String avgWindSpeedStr = getReportParam(ctx, "${average_wind_speed}");
        String gridEnergyStr = getReportParam(ctx, "${final_on_grid_energy}");
        Map<String, ReportTurbineRow> reportMap = parseReportTurbines(avgWindSpeedStr, gridEnergyStr);

        // 3. 合并编号（并集）并按编号自然排序
        Set<String> allKeys = new LinkedHashSet<>();
        allKeys.addAll(actualMap.keySet());
        allKeys.addAll(reportMap.keySet());
        List<String> sortedKeys = new ArrayList<>(allKeys);
        sortedKeys.sort(this::compareTurbineCode);

        // 4. 组装 6 列
        List<List<Object>> rows = new ArrayList<>(sortedKeys.size());
        for (String key : sortedKeys) {
            ReportTurbineRow a = actualMap.get(key);
            ReportTurbineRow r = reportMap.get(key);
            rows.add(Arrays.asList(
                    a == null ? null : a.deviceCode,
                    a == null ? null : a.windSpeed,
                    a == null ? null : a.gridEnergy,
                    r == null ? null : r.deviceCode,
                    r == null ? null : r.windSpeed,
                    r == null ? null : r.gridEnergy));
        }

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("分组", Arrays.asList(
                "实际风机", "实际风机", "实际风机",
                "投资决策可研报告", "投资决策可研报告", "投资决策可研报告"));
        table.put("标题", Arrays.asList(
                "风机编号", "代表年风速（m/s）", "预期电量（MWh）",
                "风机编号", "代表年风速（m/s）", "预期电量（MWh）"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${wind_speed_power_comparison_table}", "风机风速发电量对比表",
                JsonUtils.toJsonString(table));
    }

    /**
     * 风机组装行（内部结构，仅用于对比表）。
     */
    private static class ReportTurbineRow {
        String deviceCode;
        String windSpeed;
        String gridEnergy;
    }

    /**
     * 解析可研风机列表：
     * <ul>
     *     <li>优先 JSON 数组：每项是 {@code {"deviceCode":"#1","value":5.38}} 或纯数值</li>
     *     <li>兜底按逗号分隔：按序号对应 {@code #1}、{@code #2}…</li>
     * </ul>
     * 两列 {@code average_wind_speed} / {@code final_on_grid_energy} 按同一 key 合并到一行。
     */
    private Map<String, ReportTurbineRow> parseReportTurbines(String avgWindSpeedStr, String gridEnergyStr) {
        Map<String, ReportTurbineRow> map = new LinkedHashMap<>();
        fillReportTurbines(map, avgWindSpeedStr, true);
        fillReportTurbines(map, gridEnergyStr, false);
        return map;
    }

    private void fillReportTurbines(Map<String, ReportTurbineRow> map, String str, boolean isWindSpeed) {
        if (StrUtil.isBlank(str)) {
            return;
        }
        String trimmed = str.trim();
        // 1. 尝试 JSON 数组
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                JSONArray arr = JSONUtil.parseArray(trimmed);
                for (int i = 0; i < arr.size(); i++) {
                    Object item = arr.get(i);
                    String code;
                    String val;
                    if (item instanceof JSONObject) {
                        JSONObject obj = (JSONObject) item;
                        code = firstNonBlank(
                                obj.getStr("deviceCode"),
                                obj.getStr("name"),
                                obj.getStr("turbineNo"),
                                obj.getStr("code"));
                        val = firstNonBlank(
                                obj.getStr("value"),
                                obj.getStr("actualValue"),
                                obj.getStr("windSpeed"),
                                obj.getStr("gridEnergy"),
                                obj.getStr("energy"));
                    } else {
                        code = "#" + (i + 1);
                        val = item == null ? null : String.valueOf(item);
                    }
                    if (StrUtil.isBlank(code)) {
                        code = "#" + (i + 1);
                    }
                    String key = normalizeTurbineCode(code);
                    String finalCode = code;
                    ReportTurbineRow row = map.computeIfAbsent(key, k -> {
                        ReportTurbineRow r = new ReportTurbineRow();
                        r.deviceCode = finalCode;
                        return r;
                    });
                    if (isWindSpeed) {
                        row.windSpeed = val;
                    } else {
                        row.gridEnergy = val;
                    }
                }
                return;
            } catch (Exception e) {
                log.warn("[风机风速发电量对比表] JSON 解析失败，回退逗号分隔: {}",
                        StrUtil.sub(trimmed, 0, 100), e);
            }
        }
        // 2. 逗号分隔：按序号对应 #1、#2…
        String[] parts = trimmed.split("[,，;；]");
        for (int i = 0; i < parts.length; i++) {
            String val = parts[i].trim();
            if (val.isEmpty()) {
                continue;
            }
            String code = "#" + (i + 1);
            String key = normalizeTurbineCode(code);
            ReportTurbineRow row = map.computeIfAbsent(key, k -> {
                ReportTurbineRow r = new ReportTurbineRow();
                r.deviceCode = code;
                return r;
            });
            if (isWindSpeed) {
                row.windSpeed = val;
            } else {
                row.gridEnergy = val;
            }
        }
    }

    /**
     * 风机编号归一化：#1 / 001# / 1# 都归一化成 "1"，便于按数字比较。
     */
    private String normalizeTurbineCode(String code) {
        if (code == null) {
            return "";
        }
        String digits = code.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return code.trim().toLowerCase();
        }
        try {
            return String.valueOf(Integer.parseInt(digits));
        } catch (NumberFormatException e) {
            return digits;
        }
    }

    /**
     * 风机编号比较：能转整数按整数比，否则按字符串比。
     */
    private int compareTurbineCode(String a, String b) {
        try {
            return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }

    private String firstNonBlank(String... values) {
        for (String v : values) {
            if (StrUtil.isNotBlank(v)) {
                return v;
            }
        }
        return null;
    }

@Override
public PostReviewParamItem calcWindSpeedComparisonChart(PostReviewParamContext ctx) {
    List<PostReviewDevice> userDevices = ctx.getDevices();
    if (CollUtil.isEmpty(userDevices)) {
        return PostReviewParamItem.of("${wind_speed_comparison_chart}", "风速对比图", null);
    }

    // 1. 用户风机风速：processData 按 deviceCode 索引
    Map<String, String> userWindSpeedByCode = new HashMap<>();
    if (CollUtil.isNotEmpty(ctx.getProcessDataList())) {
        for (PostReportDeviceProcessData r : ctx.getProcessDataList()) {
            if (StrUtil.isNotBlank(r.getDeviceCode()) && r.getScadaAvgWindSpeed() != null) {
                userWindSpeedByCode.put(r.getDeviceCode(),
                        r.getScadaAvgWindSpeed().setScale(2, RoundingMode.HALF_UP).toPlainString());
            }
        }
    }

    // 2. 可研风机坐标列表
    AiProject project = ctx.getAiProject();
    List<WindTurbinePointDTO> reportPoints = project == null ? null : project.getWindTurbinePoints();

    // 3. 可研风机风速数组
    List<WindSpeedPoint> reportWindSpeeds = parseWindSpeeds(
            getReportParam(ctx, "${average_wind_speed}"));

    // 4. X 轴 / 两条折线数据
    List<String> xAxis = new ArrayList<>(userDevices.size());
    List<String> userSeries = new ArrayList<>(userDevices.size());
    List<String> reportSeries = new ArrayList<>(userDevices.size());

    for (PostReviewDevice userDev : userDevices) {
        String userCode = userDev.getDeviceCode();
        xAxis.add(userCode);
        userSeries.add(userWindSpeedByCode.get(userCode));
        reportSeries.add(matchReportWindSpeed(userDev, reportPoints, reportWindSpeeds));
    }

    // 5. 画折线图并上传 OSS
    String imageKey = drawComparisonLineChart(ctx, "风速对比图", "风速（m/s）",
            xAxis, userSeries, reportSeries, "wind_speed_comparison");

    // 6. 组装结果 JSON（保留数据 + imageKey）
    Map<String, Object> chart = new LinkedHashMap<>();
    chart.put("imageKey", imageKey);
    chart.put("xAxis", xAxis);
    chart.put("yAxis", "风速（m/s）");
    List<Map<String, Object>> series = new ArrayList<>();
    Map<String, Object> s1 = new LinkedHashMap<>();
    s1.put("name", "用户上传风机风速");
    s1.put("data", userSeries);
    series.add(s1);
    Map<String, Object> s2 = new LinkedHashMap<>();
    s2.put("name", "可研报告风机风速");
    s2.put("data", reportSeries);
    series.add(s2);
    chart.put("series", series);

    return PostReviewParamItem.of("${wind_speed_comparison_chart}", "风速对比图",
            JsonUtils.toJsonString(chart));
}

    /**
     * 可研风机风速点（内部结构，仅用于风速对比图）。
     */
    private static class WindSpeedPoint {
        String deviceCode;
        String value;
    }

    /**
     * 对单台用户风机：在可研风机坐标里找最近的一台，返回其风速。
     * <p>匹配逻辑：
     * <ol>
     *     <li>坐标都用 {@code Double} 解析；解析失败直接返回 null</li>
     *     <li>距离 = 欧氏距离 √((lng1-lng2)² + (lat1-lat2)²)，不按纬度缩放（数据量级相同、业务上足够）</li>
     *     <li>取到最近的可研风机后，优先用其 deviceCode 在 {@code reportWindSpeeds} 里按 deviceCode 匹配；
     *         匹配不到再按 index 兜底</li>
     * </ol>
     */
    private String matchReportWindSpeed(PostReviewDevice userDev,
                                        List<WindTurbinePointDTO> reportPoints,
                                        List<WindSpeedPoint> reportWindSpeeds) {
        if (CollUtil.isEmpty(reportPoints)) {
            return null;
        }
        Double userLng = parseDoubleOrNull(userDev.getLongitude());
        Double userLat = parseDoubleOrNull(userDev.getLatitude());
        if (userLng == null || userLat == null) {
            return null;
        }
        int nearestIdx = -1;
        double minDist = Double.MAX_VALUE;
        for (int i = 0; i < reportPoints.size(); i++) {
            WindTurbinePointDTO pt = reportPoints.get(i);
            Double rLng = getDoubleField(pt, "longitude", "lng", "lon", "x");
            Double rLat = getDoubleField(pt, "latitude", "lat", "y");
            if (rLng == null || rLat == null) {
                continue;
            }
            double dist = Math.sqrt(Math.pow(userLng - rLng, 2) + Math.pow(userLat - rLat, 2));
            if (dist < minDist) {
                minDist = dist;
                nearestIdx = i;
            }
        }
        if (nearestIdx < 0) {
            return null;
        }
        // 优先按可研风机 deviceCode 匹配风速
        WindTurbinePointDTO matched = reportPoints.get(nearestIdx);
        String matchedCode = getStringField(matched, "deviceCode", "code", "name", "number", "tag");
        if (StrUtil.isNotBlank(matchedCode) && CollUtil.isNotEmpty(reportWindSpeeds)) {
            for (WindSpeedPoint p : reportWindSpeeds) {
                if (matchedCode.equals(p.deviceCode)) {
                    return p.value;
                }
            }
        }
        // 兜底：按最近匹配的下标从风速数组取
        if (CollUtil.isNotEmpty(reportWindSpeeds) && nearestIdx < reportWindSpeeds.size()) {
            return reportWindSpeeds.get(nearestIdx).value;
        }
        return null;
    }

    /**
     * 解析 ${average_wind_speed}：
     * <ul>
     *     <li>JSON 数组 + 对象：{@code [{"deviceCode":"#1","value":5.38}]}</li>
     *     <li>JSON 数组 + 数值：{@code [5.38, 5.06, 5.10]}</li>
     *     <li>逗号分隔字符串：{@code "5.38, 5.06, 5.10"}</li>
     * </ul>
     */
    private List<WindSpeedPoint> parseWindSpeeds(String str) {
        List<WindSpeedPoint> list = new ArrayList<>();
        if (StrUtil.isBlank(str)) {
            return list;
        }
        String trimmed = str.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                JSONArray arr = JSONUtil.parseArray(trimmed);
                if (arr != null) {
                    for (int i = 0; i < arr.size(); i++) {
                        Object item = arr.get(i);
                        WindSpeedPoint p = new WindSpeedPoint();
                        if (item instanceof JSONObject) {
                            JSONObject obj = (JSONObject) item;
                            p.deviceCode = firstNonBlank(
                                    obj.getStr("deviceCode"),
                                    obj.getStr("name"),
                                    obj.getStr("turbineNo"),
                                    obj.getStr("code"));
                            p.value = firstNonBlank(
                                    obj.getStr("value"),
                                    obj.getStr("actualValue"),
                                    obj.getStr("windSpeed"),
                                    obj.getStr("averageWindSpeed"));
                        } else {
                            p.value = item == null ? null : String.valueOf(item);
                        }
                        list.add(p);
                    }
                    return list;
                }
            } catch (Exception e) {
                log.warn("[风速对比图] average_wind_speed JSON 解析失败，回退逗号分隔: {}",
                        StrUtil.sub(trimmed, 0, 100), e);
            }
        }
        // 逗号分隔
        String[] parts = trimmed.split("[,，;；]");
        for (String part : parts) {
            String v = part.trim();
            if (!v.isEmpty()) {
                WindSpeedPoint p = new WindSpeedPoint();
                p.value = v;
                list.add(p);
            }
        }
        return list;
    }

    /**
     * String → Double；解析失败返回 null（兼容带空白、中文逗号等脏数据）。
     */
    private Double parseDoubleOrNull(String s) {
        if (StrUtil.isBlank(s)) {
            return null;
        }
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 反射按候选字段名取 Double：兼容不同 DTO 命名（longitude/lng/lon/x）。
     */
    private Double getDoubleField(Object obj, String... fieldNames) {
        if (obj == null || fieldNames == null) {
            return null;
        }
        for (String field : fieldNames) {
            try {
                Object val = cn.hutool.core.bean.BeanUtil.getProperty(obj, field);
                if (val != null) {
                    String text = String.valueOf(val).trim();
                    if (!text.isEmpty()) {
                        try {
                            return Double.parseDouble(text);
                        } catch (NumberFormatException ignored) {
                            // 试下一字段
                        }
                    }
                }
            } catch (Exception ignored) {
                // 试下一字段
            }
        }
        return null;
    }

    /**
     * 反射按候选字段名取 String：兼容不同 DTO 命名。
     */
    private String getStringField(Object obj, String... fieldNames) {
        if (obj == null || fieldNames == null) {
            return null;
        }
        for (String field : fieldNames) {
            try {
                Object val = cn.hutool.core.bean.BeanUtil.getProperty(obj, field);
                if (val != null) {
                    String text = String.valueOf(val).trim();
                    if (!text.isEmpty()) {
                        return text;
                    }
                }
            } catch (Exception ignored) {
                // 试下一字段
            }
        }
        return null;
    }

@Override
public PostReviewParamItem calcPowerGenerationComparisonChart(PostReviewParamContext ctx) {
    List<PostReviewDevice> userDevices = ctx.getDevices();
    if (CollUtil.isEmpty(userDevices)) {
        return PostReviewParamItem.of("${power_generation_comparison_chart}", "发电量对比图", null);
    }

    // 1. 用户风机发电量：processData 按 deviceCode 索引
    Map<String, String> userPowerByCode = new HashMap<>();
    if (CollUtil.isNotEmpty(ctx.getProcessDataList())) {
        for (PostReportDeviceProcessData r : ctx.getProcessDataList()) {
            if (StrUtil.isNotBlank(r.getDeviceCode()) && r.getConvertedGeneration() != null) {
                userPowerByCode.put(r.getDeviceCode(),
                        r.getConvertedGeneration().setScale(2, RoundingMode.HALF_UP).toPlainString());
            }
        }
    }

    // 2. 可研风机坐标列表
    AiProject project = ctx.getAiProject();
    List<WindTurbinePointDTO> reportPoints = project == null ? null : project.getWindTurbinePoints();

    // 3. 可研风机发电量数组
    List<WindSpeedPoint> reportPower = parseWindSpeeds(
            getReportParam(ctx, "${final_on_grid_energy}"));

    // 4. X 轴 / 两条折线数据
    List<String> xAxis = new ArrayList<>(userDevices.size());
    List<String> userSeries = new ArrayList<>(userDevices.size());
    List<String> reportSeries = new ArrayList<>(userDevices.size());

    for (PostReviewDevice userDev : userDevices) {
        String userCode = userDev.getDeviceCode();
        xAxis.add(userCode);
        userSeries.add(userPowerByCode.get(userCode));
        reportSeries.add(matchReportWindSpeed(userDev, reportPoints, reportPower));
    }

    // 5. 画折线图并上传 OSS
    String imageKey = drawComparisonLineChart(ctx, "发电量对比图", "发电量（MWh）",
            xAxis, userSeries, reportSeries, "power_generation_comparison");

    // 6. 组装结果 JSON（保留数据 + imageKey）
    Map<String, Object> chart = new LinkedHashMap<>();
    chart.put("imageKey", imageKey);
    chart.put("xAxis", xAxis);
    chart.put("yAxis", "发电量（MWh）");
    List<Map<String, Object>> series = new ArrayList<>();
    Map<String, Object> s1 = new LinkedHashMap<>();
    s1.put("name", "用户上传风机发电量");
    s1.put("data", userSeries);
    series.add(s1);
    Map<String, Object> s2 = new LinkedHashMap<>();
    s2.put("name", "可研报告风机发电量");
    s2.put("data", reportSeries);
    series.add(s2);
    chart.put("series", series);

    return PostReviewParamItem.of("${power_generation_comparison_chart}", "发电量对比图",
            JsonUtils.toJsonString(chart));
}

    @Resource
    private ChartRpcDomain chartRpcDomain;

    @Resource
    private FileManageApi fileManageApi;

    /**
     * 画折线对比图并上传 OSS，返回 objectKey。
     * <p>两条线：用户上传（蓝色）、可研报告（橙色）。
     * <p>失败返回 null 不抛异常，不影响其它参数计算。
     */
private String drawComparisonLineChart(PostReviewParamContext ctx,
                                       String chartTitle,
                                       String yAxisLabel,
                                       List<String> xAxis,
                                       List<String> userSeries,
                                       List<String> reportSeries,
                                       String objectKeySuffix) {
    if (CollUtil.isEmpty(xAxis)) {
        return null;
    }
    try {
        List<KVReqDTO<Integer>> userValues = new ArrayList<>(xAxis.size());
        List<KVReqDTO<Integer>> reportValues = new ArrayList<>(xAxis.size());
        for (int i = 0; i < xAxis.size(); i++) {
            // X 轴用序号 1-based，与 xAxis 列表下标对应
            Integer seq = i + 1;
            userValues.add(toKvInt(seq, parseBigDecimalOrNull(userSeries.get(i))));
            reportValues.add(toKvInt(seq, parseBigDecimalOrNull(reportSeries.get(i))));
        }

        SeriesReqDTO<Integer> s1 = new SeriesReqDTO<>();
        s1.setName("用户上传");
        s1.setColor("#1890FF");
        s1.setValues(userValues);

        SeriesReqDTO<Integer> s2 = new SeriesReqDTO<>();
        s2.setName("可研报告");
        s2.setColor("#FA8C16");
        s2.setValues(reportValues);

        CurveChartReqDTO req = new CurveChartReqDTO();
        req.setXLabel("风机编号");
        req.setYLabel(yAxisLabel);
        req.setShowLegend(true);
        req.setSeries(List.of(s1, s2));

        ChartRespDTO resp = chartRpcDomain.drawCurveChart(req);
        if (resp == null || StrUtil.isBlank(resp.getImage())) {
            log.warn("[参数-图] 图表服务返回空, chartTitle={}", chartTitle);
            return null;
        }
        Long postReviewId = ctx.getPostReviewId() != null ? ctx.getPostReviewId() : 0L;
        String objectKey = "fd/postReview/chart/" + postReviewId
                + "/" + objectKeySuffix + ".png";
        uploadChartImage(resp.getImage(), objectKey);
        log.info("[参数-图] 生成并上传成功, chartTitle={}, objectKey={}, 风机数={}",
                chartTitle, objectKey, xAxis.size());
        return objectKey;
    } catch (Exception e) {
        log.error("[参数-图] 画图失败, chartTitle={}", chartTitle, e);
        return null;
    }
}

/**
 * Integer 类型 K 的 KV 构造，供曲线图使用（CurveChartReqDTO 的 X 轴类型）。
 */
private KVReqDTO<Integer> toKvInt(Integer k, BigDecimal v) {
    KVReqDTO<Integer> kv = new KVReqDTO<>();
    kv.setK(k);
    kv.setV(v);
    return kv;
}

    private KVReqDTO<String> toKvStr(String k, BigDecimal v) {
        KVReqDTO<String> kv = new KVReqDTO<>();
        kv.setK(k);
        kv.setV(v);
        return kv;
    }

    private BigDecimal parseBigDecimalOrNull(String s) {
        if (StrUtil.isBlank(s)) {
            return null;
        }
        try {
            return new BigDecimal(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 图表 base64 上传 OSS。
     * <p>兼容 {@code data:image/png;base64,} 前缀。
     */
    private void uploadChartImage(String imageBase64, String objectKey) {
        if (StrUtil.isBlank(imageBase64)) {
            throw new RuntimeException("图表base64为空, objectKey=" + objectKey);
        }
        String pure = imageBase64;
        int comma = imageBase64.indexOf(',');
        if (imageBase64.startsWith("data:") && comma > 0) {
            pure = imageBase64.substring(comma + 1);
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(pure);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("图表base64解码失败, objectKey=" + objectKey, e);
        }
        try {
            org.springframework.web.multipart.MultipartFile file =
                    new ByteArrayMultipartFile("file", "chart.png", "image/png", bytes);
            fileManageApi.uploadFileToObsMultipartFile(objectKey, file);
        } catch (Exception e) {
            throw new RuntimeException("图表上传失败, objectKey=" + objectKey, e);
        }
    }

    /**
     * 轻量 MultipartFile 实现（避免依赖 spring-test 的 MockMultipartFile）。
     * <p>与 {@code PostReportCurveImageServiceImpl.ByteArrayMultipartFile} 等价。
     */
    private static class ByteArrayMultipartFile
            implements org.springframework.web.multipart.MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        ByteArrayMultipartFile(String name, String originalFilename,
                               String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content == null || content.length == 0;
        }

        @Override
        public long getSize() {
            return content == null ? 0 : content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public java.io.InputStream getInputStream() {
            return new java.io.ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(java.io.File dest) {
            throw new UnsupportedOperationException("transferTo 不支持");
        }
    }

    @Override
    public PostReviewParamItem calcWindTurbineDistanceComparisonTable(PostReviewParamContext ctx) {
        // 1. 两侧数据
        List<TurbineCoordItem> scadaItems = buildScadaCoordItems(ctx);
        List<TurbineCoordItem> reportItems = buildReportCoordItems(ctx);

        if (CollUtil.isEmpty(scadaItems) && CollUtil.isEmpty(reportItems)) {
            return PostReviewParamItem.of("${wind_turbine_distance_comparison_table}",
                    "风机距离对比表", null);
        }

        // 2. 各自算最近距离（互不干扰）
        List<TurbineDistanceRow> scadaRows = computeNearestDistances(scadaItems);
        List<TurbineDistanceRow> reportRows = computeNearestDistances(reportItems);

        // 3. 行对齐：行数取两侧最大值，缺的侧留 null
        int rowCount = Math.max(scadaRows.size(), reportRows.size());
        List<List<Object>> rows = new ArrayList<>(rowCount + 1);
        for (int i = 0; i < rowCount; i++) {
            TurbineDistanceRow sr = i < scadaRows.size() ? scadaRows.get(i) : null;
            TurbineDistanceRow rr = i < reportRows.size() ? reportRows.get(i) : null;
            rows.add(Arrays.asList(
                    rr == null ? null : rr.deviceCode,
                    rr == null ? null : rr.windSpeed,
                    rr == null || rr.nearestDistanceM == null
                            ? null : String.format("%.2f", rr.nearestDistanceM),
                    sr == null ? null : sr.deviceCode,
                    sr == null ? null : sr.windSpeed,
                    sr == null || sr.nearestDistanceM == null
                            ? null : String.format("%.2f", sr.nearestDistanceM)));
        }

        // 4. 平均值行（两侧各自平均）
        rows.add(Arrays.asList(
                "平均值",
                averageString(reportRows.stream().map(r -> r.windSpeed).collect(Collectors.toList())),
                averageDistanceString(reportRows),
                "平均值",
                averageString(scadaRows.stream().map(r -> r.windSpeed).collect(Collectors.toList())),
                averageDistanceString(scadaRows)));

        // 5. 返回
        Map<String, Object> table = new LinkedHashMap<>();
        table.put("分组", Arrays.asList(
                "投资决策", "投资决策", "投资决策",
                "实际建设", "实际建设", "实际建设"));
        table.put("标题", Arrays.asList(
                "风机编号", "风速m/s", "最近风机距离m",
                "风机编号", "风速m/s", "最近风机距离m"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${wind_turbine_distance_comparison_table}",
                "风机距离对比表", JsonUtils.toJsonString(table));
    }

    /**
     * 实际建设侧：devices（坐标+编号）+ processData（风速）。
     * <p>风速按 deviceCode 匹配；坐标解析失败时 lat/lng 为 null（该风机最近距离会为 null）。
     */
    private List<TurbineCoordItem> buildScadaCoordItems(PostReviewParamContext ctx) {
        List<PostReviewDevice> devices = ctx.getDevices();
        if (CollUtil.isEmpty(devices)) {
            return Collections.emptyList();
        }
        Map<String, String> windSpeedByCode = new HashMap<>();
        if (CollUtil.isNotEmpty(ctx.getProcessDataList())) {
            for (PostReportDeviceProcessData r : ctx.getProcessDataList()) {
                if (StrUtil.isNotBlank(r.getDeviceCode()) && r.getScadaAvgWindSpeed() != null) {
                    windSpeedByCode.put(r.getDeviceCode(),
                            r.getScadaAvgWindSpeed().setScale(2, RoundingMode.HALF_UP).toPlainString());
                }
            }
        }
        List<TurbineCoordItem> items = new ArrayList<>(devices.size());
        for (PostReviewDevice d : devices) {
            TurbineCoordItem item = new TurbineCoordItem();
            item.deviceCode = d.getDeviceCode();
            item.lat = parseDoubleOrNull(d.getLatitude());
            item.lng = parseDoubleOrNull(d.getLongitude());
            item.windSpeed = windSpeedByCode.get(d.getDeviceCode());
            items.add(item);
        }
        return items;
    }

    /**
     * 投资决策侧：windTurbinePoints（坐标+反射取编号）+ ${average_wind_speed}（风速）。
     * <p>风速按 deviceCode 匹配；匹配不到按 index 兜底。
     */
    private List<TurbineCoordItem> buildReportCoordItems(PostReviewParamContext ctx) {
        AiProject project = ctx.getAiProject();
        if (project == null || CollUtil.isEmpty(project.getWindTurbinePoints())) {
            return Collections.emptyList();
        }
        List<WindSpeedPoint> windSpeedPoints = parseWindSpeeds(
                getReportParam(ctx, "${average_wind_speed}"));
        List<TurbineCoordItem> items = new ArrayList<>(project.getWindTurbinePoints().size());
        for (int i = 0; i < project.getWindTurbinePoints().size(); i++) {
            WindTurbinePointDTO pt = project.getWindTurbinePoints().get(i);
            TurbineCoordItem item = new TurbineCoordItem();
            item.deviceCode = getStringField(pt, "deviceCode", "code", "name", "number", "tag");
            if (StrUtil.isBlank(item.deviceCode)) {
                item.deviceCode = "#" + (i + 1);
            }
            item.lat = getDoubleField(pt, "latitude", "lat", "y");
            item.lng = getDoubleField(pt, "longitude", "lng", "lon", "x");
            // 风速按 deviceCode 匹配，匹配不到用 index 兜底
            String windSpeed = null;
            for (WindSpeedPoint p : windSpeedPoints) {
                if (item.deviceCode.equals(p.deviceCode)) {
                    windSpeed = p.value;
                    break;
                }
            }
            if (windSpeed == null && i < windSpeedPoints.size()) {
                windSpeed = windSpeedPoints.get(i).value;
            }
            item.windSpeed = windSpeed;
            items.add(item);
        }
        return items;
    }

    /**
     * 计算每台风机到其他风机的最近距离（Haversine，米）。
     * <p>只有 1 台风机、或坐标缺失时，最近距离为 null。
     */
    private List<TurbineDistanceRow> computeNearestDistances(List<TurbineCoordItem> items) {
        List<TurbineDistanceRow> rows = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++) {
            TurbineCoordItem self = items.get(i);
            TurbineDistanceRow row = new TurbineDistanceRow();
            row.deviceCode = self.deviceCode;
            row.windSpeed = self.windSpeed;
            if (self.lat == null || self.lng == null || items.size() <= 1) {
                row.nearestDistanceM = null;
            } else {
                double minDist = Double.MAX_VALUE;
                for (int j = 0; j < items.size(); j++) {
                    if (i == j) continue;
                    TurbineCoordItem other = items.get(j);
                    if (other.lat == null || other.lng == null) continue;
                    double dist = haversineMeters(self.lat, self.lng, other.lat, other.lng);
                    if (dist < minDist) {
                        minDist = dist;
                    }
                }
                row.nearestDistanceM = minDist == Double.MAX_VALUE ? null : minDist;
            }
            rows.add(row);
        }
        return rows;
    }

    /**
     * Haversine 公式计算两点距离（米）。地球平均半径 R=6371000m。
     */
    private double haversineMeters(double lat1, double lng1, double lat2, double lng2) {
        final double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * 字符串数值列表求算术平均，保留 2 位小数。空列表返回 null。
     */
    private String averageString(List<String> values) {
        if (CollUtil.isEmpty(values)) {
            return null;
        }
        List<BigDecimal> nums = new ArrayList<>();
        for (String v : values) {
            BigDecimal bd = parseBigDecimalOrNull(v);
            if (bd != null) {
                nums.add(bd);
            }
        }
        if (nums.isEmpty()) {
            return null;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal bd : nums) {
            sum = sum.add(bd);
        }
        return sum.divide(new BigDecimal(nums.size()), 2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 距离列表求算术平均，保留 2 位小数。空列表返回 null。
     */
    private String averageDistanceString(List<TurbineDistanceRow> rows) {
        if (CollUtil.isEmpty(rows)) {
            return null;
        }
        List<Double> dists = new ArrayList<>();
        for (TurbineDistanceRow r : rows) {
            if (r.nearestDistanceM != null) {
                dists.add(r.nearestDistanceM);
            }
        }
        if (dists.isEmpty()) {
            return null;
        }
        double sum = 0;
        for (double d : dists) {
            sum += d;
        }
        return String.format("%.2f", sum / dists.size());
    }

    /**
     * 风机坐标 + 风速（内部结构，仅用于距离对比表）。
     */
    private static class TurbineCoordItem {
        String deviceCode;
        Double lat;
        Double lng;
        String windSpeed;
    }

    /**
     * 风机距离行（内部结构，仅用于距离对比表）。
     */
    private static class TurbineDistanceRow {
        String deviceCode;
        String windSpeed;
        Double nearestDistanceM;
    }

    @Override
    public PostReviewParamItem calcScadaAvgWindSpeed(PostReviewParamContext ctx) {
        List<PostReviewDeviceScadaData> data = ctx.getScadaDataList();
        if (CollUtil.isEmpty(data)) {
            return PostReviewParamItem.of("${scada_avg_wind_speed}", "Scada风机平均风速", null);
        }
        LocalDate fullStart = ctx.getFullYearStart();
        LocalDate fullEnd = ctx.getFullYearEnd();
        boolean filterByFullYear = fullStart != null && fullEnd != null;

        // 完整年区间内、所有风机的所有数据点直接求平均
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (PostReviewDeviceScadaData d : data) {
            if (d.getAvgWindSpeed() == null) {
                continue;
            }
            LocalDateTime t = d.getDataTime();
            if (filterByFullYear && t != null) {
                LocalDate date = t.toLocalDate();
                if (date.isBefore(fullStart) || date.isAfter(fullEnd)) {
                    continue;
                }
            }
            sum = sum.add(d.getAvgWindSpeed());
            count++;
        }
        if (count == 0) {
            log.warn("[Scada风机平均风速] 完整年区间内无有效风速数据, fullYear=[{}, {}], postReviewId={}",
                    fullStart, fullEnd, ctx.getPostReviewId());
            return PostReviewParamItem.of("${scada_avg_wind_speed}", "Scada风机平均风速", null);
        }
        BigDecimal avg = sum.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
        return PostReviewParamItem.of("${scada_avg_wind_speed}", "Scada风机平均风速",
                avg.toPlainString() + "m/s");
    }

    @Override
    public PostReviewParamItem calcReportAvgWindSpeed(PostReviewParamContext ctx) {
        // 解析 ${average_wind_speed}（兼容 JSON 对象数组 / JSON 数值数组 / 逗号分隔）
        List<WindSpeedPoint> windSpeeds = parseWindSpeeds(
                getReportParam(ctx, "${average_wind_speed}"));
        if (CollUtil.isEmpty(windSpeeds)) {
            return PostReviewParamItem.of("${report_avg_wind_speed}", "可研风机平均风速", null);
        }
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (WindSpeedPoint p : windSpeeds) {
            BigDecimal v = parseBigDecimalOrNull(p.value);
            if (v != null) {
                sum = sum.add(v);
                count++;
            }
        }
        if (count == 0) {
            log.warn("[可研风机平均风速] average_wind_speed 无有效数值, postReviewId={}",
                    ctx.getPostReviewId());
            return PostReviewParamItem.of("${report_avg_wind_speed}", "可研风机平均风速", null);
        }
        BigDecimal avg = sum.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
        return PostReviewParamItem.of("${report_avg_wind_speed}", "可研风机平均风速",
                avg.toPlainString() + "m/s");
    }

    @Override
    public PostReviewParamItem calcTurbinePowerRatioTable(PostReviewParamContext ctx) {
        List<PostReportDeviceProcessData> records = ctx.getProcessDataList();
        if (CollUtil.isEmpty(records)) {
            return PostReviewParamItem.of("${turbine_power_ratio_table}",
                    "风机实际功率与保证功率对比表", null);
        }

        // 1. 收集有效记录：deviceCode 非空
        List<PostReportDeviceProcessData> valid = records.stream()
                .filter(r -> StrUtil.isNotBlank(r.getDeviceCode()))
                .collect(Collectors.toList());
        if (valid.isEmpty()) {
            return PostReviewParamItem.of("${turbine_power_ratio_table}",
                    "风机实际功率与保证功率对比表", null);
        }

        // 2. 按 deviceCode 自然排序（#1, #2, #10 按数字顺序）
        valid.sort((a, b) -> compareTurbineCode(
                normalizeTurbineCode(a.getDeviceCode()),
                normalizeTurbineCode(b.getDeviceCode())));

        // 3. 组装 2 列：机位号 / K值
        List<List<Object>> rows = new ArrayList<>(valid.size());
        for (PostReportDeviceProcessData r : valid) {
            rows.add(Arrays.asList(
                    r.getDeviceCode(),
                    formatKRatio(r.getKRatio())));
        }

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList("机位号", "K值"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${turbine_power_ratio_table}",
                "风机实际功率与保证功率对比表", JsonUtils.toJsonString(table));
    }

    /**
     * K 值格式化：源字段存百分数值（如 109.08），输出保留 2 位小数 + "%"。
     * <p>109.08 → "109.08%"；null → null。
     */
    private String formatKRatio(BigDecimal kRatio) {
        if (kRatio == null) {
            return null;
        }
        return kRatio.setScale(2, RoundingMode.HALF_UP).toPlainString() + "%";
    }

    private static final BigDecimal K_VALUE_THRESHOLD = new BigDecimal("98");

    @Override
    public PostReviewParamItem calcPowerGenerationKValueAnalysis(PostReviewParamContext ctx) {
        // 1. 复用已有的 Scada 数据范围 + 台数
        String scadaDataRange = calcScadaDataTimeRange(ctx).getValue();
        String scadaDeviceCount = calcScadaDeviceCount(ctx).getValue();

        // 2. 取 processDataList 里带 kRatio 的机组
        List<PostReportDeviceProcessData> records = ctx.getProcessDataList();
        if (CollUtil.isEmpty(records)) {
            return PostReviewParamItem.of("${power_generation_k_value_analysis}",
                    "发电量K值分析", null);
        }
        List<PostReportDeviceProcessData> valid = records.stream()
                .filter(r -> StrUtil.isNotBlank(r.getDeviceCode()) && r.getKRatio() != null)
                .collect(Collectors.toList());
        if (valid.isEmpty()) {
            return PostReviewParamItem.of("${power_generation_k_value_analysis}",
                    "发电量K值分析", null);
        }

        // 3. 找出所有 <= 98% 的机组
        List<PostReportDeviceProcessData> belowThreshold = valid.stream()
                .filter(r -> r.getKRatio().compareTo(K_VALUE_THRESHOLD) <= 0)
                .sorted((a, b) -> compareTurbineCode(
                        normalizeTurbineCode(a.getDeviceCode()),
                        normalizeTurbineCode(b.getDeviceCode())))
                .collect(Collectors.toList());

        // 4. 组装 K 值比较文案
        String kValueDesc;
        if (belowThreshold.isEmpty()) {
            kValueDesc = "大于98%，满足合同要求。";
        } else {
            List<String> parts = new ArrayList<>();
            for (PostReportDeviceProcessData r : belowThreshold) {
                String clean = r.getDeviceCode().replace("#", "");
                String kVal = r.getKRatio().stripTrailingZeros().toPlainString();
                parts.add("#" + clean + "机组" + kVal + "%");
            }
            kValueDesc = "存在未超过98%的机组，" + String.join("、", parts) + "，不满足合同要求。";
        }

        // 5. 按模板拼接
        String template = String.format(
                "经过与业主和风电机组制造商确认数据真实性和有效性，对本项目%s台机组%s的scada数据进行功率曲线计算，功率曲线计算分析的结果为%s台风电机组折算发电量/保证发电量的比值K%s",
                scadaDeviceCount, scadaDataRange, scadaDeviceCount, kValueDesc);

        return PostReviewParamItem.of("${power_generation_k_value_analysis}",
                "发电量K值分析", template);
    }

    @Override
    public PostReviewParamItem calcBuildCapacity(PostReviewParamContext ctx) {
        BigDecimal capacity = ctx.getPostReview() == null
                ? null : ctx.getPostReview().getBuildCapacity();
        if (capacity == null) {
            return PostReviewParamItem.of("${build_capacity}", "建设容量", null);
        }
        return PostReviewParamItem.of("${build_capacity}", "建设容量",
                capacity.stripTrailingZeros().toPlainString() + "MW");
    }

    @Override
    public PostReviewParamItem calcComprehensivePlantUseRateAnalysis(PostReviewParamContext ctx) {
        // 1. 完整年区间过滤月发电量
        List<PostReviewMonthlyPowerGeneration> monthly = filterMonthlyPower(
                ctx, ctx.getFullYearStart(), ctx.getFullYearEnd());
        if (CollUtil.isEmpty(monthly)) {
            return PostReviewParamItem.of("${comprehensive_plant_use_rate_analysis}",
                    "综合厂用电率分析", null);
        }

        // 2. 外购电量 = 用网电量合计
        BigDecimal purchasedPowerSum = sumBigDecimal(monthly,
                PostReviewMonthlyPowerGeneration::getPurchasedPower);

        // 3. 综合厂用电率 = 厂用电率平均值（保留 2 位）
        List<BigDecimal> plantUseRates = monthly.stream()
                .map(PostReviewMonthlyPowerGeneration::getPlantUseRate)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (plantUseRates.isEmpty()) {
            return PostReviewParamItem.of("${comprehensive_plant_use_rate_analysis}",
                    "综合厂用电率分析", null);
        }
        BigDecimal rateSum = plantUseRates.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal comprehensiveRate = rateSum.divide(
                new BigDecimal(plantUseRates.size()), 2, RoundingMode.HALF_UP);

        // 4. 可研线损及自用电损耗：若空取 98%
        String reportLossStr = getReportParam(ctx, "${line_loss_self_use_rate}");
        BigDecimal reportLossRate;
        if (StrUtil.isBlank(reportLossStr)) {
            reportLossRate = new BigDecimal("98");
        } else {
            String cleaned = reportLossStr.replace("%", "").trim();
            reportLossRate = parseBigDecimalOrNull(cleaned);
            if (reportLossRate == null) {
                reportLossRate = new BigDecimal("98");
            }
        }

        // 5. 可研综合厂用电率 = (可研年上网电量 * 可研线损%/100 + 外购电量) * 100 / 可研年上网电量
        BigDecimal yearPower = parseBigDecimalOrNull(
                getReportParam(ctx, "${projectSelectedDeviceYearPower}"));
        BigDecimal reportComprehensiveRate = null;
        if (yearPower != null && yearPower.compareTo(BigDecimal.ZERO) > 0) {
            reportComprehensiveRate = yearPower
                    .multiply(reportLossRate).divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP)
                    .add(purchasedPowerSum)
                    .multiply(new BigDecimal("100"))
                    .divide(yearPower, 2, RoundingMode.HALF_UP);
        }

        // 6. 外购电量文案：>0 时前缀"叠加外购电量XX万kwh，"，否则空
        String purchasedDesc = purchasedPowerSum.compareTo(BigDecimal.ZERO) > 0
                ? "叠加外购电量" + purchasedPowerSum.stripTrailingZeros().toPlainString() + "万kwh，"
                : "";

        // 7. 判断结论
        String conclusion;
        if (reportComprehensiveRate == null) {
            conclusion = "";
        } else if (comprehensiveRate.compareTo(reportComprehensiveRate) <= 0) {
            conclusion = "本项目综合厂用电率在可研参考范围内。";
        } else {
            conclusion = "本项目综合厂用电率超出可研估算范围。";
        }

        // 8. 拼装
        String template = String.format(
                "结合项目已运行年数据，本项目综合厂用电率为%s%%，投资决策可研线损及自用电损耗为%s%%，%s综合厂用电率为%s%%。%s",
                comprehensiveRate.stripTrailingZeros().toPlainString(),
                reportLossRate.stripTrailingZeros().toPlainString(),
                purchasedDesc,
                reportComprehensiveRate == null
                        ? "—"
                        : reportComprehensiveRate.stripTrailingZeros().toPlainString(),
                conclusion);

        return PostReviewParamItem.of("${comprehensive_plant_use_rate_analysis}",
                "综合厂用电率分析", template);
    }

    @Override
    public PostReviewParamItem calcMesoscale20yAvgWindSpeedTable(PostReviewParamContext ctx) {
        // 1. 从过程数据里找第一条 mesoAvgWindSpeed20yYearlyJson 非空的记录
        String yearlyJson = null;
        if (CollUtil.isNotEmpty(ctx.getProcessDataList())) {
            for (PostReportDeviceProcessData r : ctx.getProcessDataList()) {
                if (StrUtil.isNotBlank(r.getMesoAvgWindSpeed20yYearlyJson())) {
                    yearlyJson = r.getMesoAvgWindSpeed20yYearlyJson();
                    break;
                }
            }
        }
        if (StrUtil.isBlank(yearlyJson)) {
            return PostReviewParamItem.of("${mesoscale_20y_avg_wind_speed_table}",
                    "中尺度20年平均风速表", null);
        }

        // 2. 解析 JSON
        JSONObject obj;
        try {
            obj = JSONUtil.parseObj(yearlyJson);
        } catch (Exception e) {
            log.warn("[中尺度20年平均风速表] 解析 JSON 失败: {}",
                    StrUtil.sub(yearlyJson, 0, 100), e);
            return PostReviewParamItem.of("${mesoscale_20y_avg_wind_speed_table}",
                    "中尺度20年平均风速表", null);
        }
        if (obj == null || obj.isEmpty()) {
            return PostReviewParamItem.of("${mesoscale_20y_avg_wind_speed_table}",
                    "中尺度20年平均风速表", null);
        }

        // 3. 排序：数字 key 降序 + 非数字 key（20年风速均值）放最后
        List<String> numKeys = new ArrayList<>();
        List<String> otherKeys = new ArrayList<>();
        for (String key : obj.keySet()) {
            if (key != null && key.matches("\\d+")) {
                numKeys.add(key);
            } else if (StrUtil.isNotBlank(key)) {
                otherKeys.add(key);
            }
        }
        numKeys.sort((a, b) -> Integer.compare(Integer.parseInt(b), Integer.parseInt(a)));
        List<String> sortedKeys = new ArrayList<>(numKeys.size() + otherKeys.size());
        sortedKeys.addAll(numKeys);
        sortedKeys.addAll(otherKeys);

        // 4. 组装行：年份加"年"后缀，值保留 3 位小数
        List<List<Object>> rows = new ArrayList<>(sortedKeys.size());
        for (String key : sortedKeys) {
            Object val = obj.get(key);
            String yearLabel = key.matches("\\d+") ? key + "年" : key;
            String valueStr;
            if (val == null) {
                valueStr = null;
            } else if (val instanceof Number) {
                BigDecimal bd = new BigDecimal(String.valueOf(val));
                valueStr = bd.setScale(3, RoundingMode.HALF_UP).toPlainString();
            } else {
                valueStr = String.valueOf(val);
            }
            rows.add(Arrays.asList(yearLabel, valueStr));
        }

        Map<String, Object> table = new LinkedHashMap<>();
        table.put("标题", Arrays.asList("年份", "风速（m/s）"));
        table.put("数据", rows);
        return PostReviewParamItem.of("${mesoscale_20y_avg_wind_speed_table}",
                "中尺度20年平均风速表", JsonUtils.toJsonString(table));
    }

    private static final BigDecimal WIND_YEAR_POS_THRESHOLD = new BigDecimal("0.02");
    private static final BigDecimal WIND_YEAR_NEG_THRESHOLD = new BigDecimal("-0.02");

    @Override
    public PostReviewParamItem calcWindYearClassification(PostReviewParamContext ctx) {
        List<PostReportDeviceProcessData> records = ctx.getProcessDataList();
        if (CollUtil.isEmpty(records)) {
            return PostReviewParamItem.of("${wind_year_classification}", "大小风年判定", null);
        }

        // 1. 优先从已落库的 windYearType 字段读（step5AnalyzeMesoscale 已算好）
        for (PostReportDeviceProcessData r : records) {
            if (StrUtil.isNotBlank(r.getWindYearType())) {
                log.info("[大小风年判定] 复用已落库字段, windYearType={}, postReviewId={}",
                        r.getWindYearType(), ctx.getPostReviewId());
                return PostReviewParamItem.of("${wind_year_classification}", "大小风年判定",
                        r.getWindYearType());
            }
        }

        // 2. 兜底：用新公式 (avg20y - samePeriod) / avg20y 重算
        BigDecimal avg20y = null;
        BigDecimal samePeriod = null;
        for (PostReportDeviceProcessData r : records) {
            if (avg20y == null && r.getMesoAvgWindSpeed20y() != null) {
                avg20y = r.getMesoAvgWindSpeed20y();
            }
            if (samePeriod == null && r.getMesoscaleSamePeriodAvgWindSpeed() != null) {
                samePeriod = r.getMesoscaleSamePeriodAvgWindSpeed();
            }
            if (avg20y != null && samePeriod != null) {
                break;
            }
        }
        if (avg20y == null || samePeriod == null
                || avg20y.compareTo(BigDecimal.ZERO) == 0) {
            log.warn("[大小风年判定] 缺数据无法判定, avg20y={}, samePeriod={}, postReviewId={}",
                    avg20y, samePeriod, ctx.getPostReviewId());
            return PostReviewParamItem.of("${wind_year_classification}", "大小风年判定", null);
        }

        // deviation = (avg20y - samePeriod) / avg20y（小数形式，如 0.03 = 3%）
        BigDecimal deviation = avg20y.subtract(samePeriod)
                .divide(avg20y, 6, RoundingMode.HALF_UP);
        String windYear;
        if (deviation.compareTo(WIND_YEAR_NEG_THRESHOLD) <= 0) {
            windYear = "大风年";
        } else if (deviation.compareTo(WIND_YEAR_POS_THRESHOLD) >= 0) {
            windYear = "小风年";
        } else {
            windYear = "平风年";
        }
        log.info("[大小风年判定] 重算, avg20y={}, samePeriod={}, deviation={}, 结论={}",
                avg20y, samePeriod, deviation, windYear);
        return PostReviewParamItem.of("${wind_year_classification}", "大小风年判定", windYear);
    }
}