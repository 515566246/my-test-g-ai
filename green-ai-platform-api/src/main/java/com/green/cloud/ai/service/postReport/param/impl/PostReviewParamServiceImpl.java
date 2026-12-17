package com.green.cloud.ai.service.postReport.param.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.green.cloud.ai.api.dto.req.report.PostReviewParamCalcReq;
import com.green.cloud.ai.api.dto.req.report.PostReviewParamItem;
import com.green.cloud.ai.controller.dto.PostReviewParamContext;
import com.green.cloud.ai.controller.dto.PostReviewParamReq;
import com.green.cloud.ai.entity.*;
import com.green.cloud.ai.service.sxreport.PostReviewParamLoadService;
import com.green.cloud.ai.service.sxreport.PostReviewParamService;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.product.basic.api.device.dto.resp.DeviceInfoRespDTO;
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

        items.add(calcProjectName(ctx));
        items.add(calcYearOnlinePower(ctx));
        items.add(calcEquivalentFullLoadHours(ctx));

        items.add(calcScadaDeviceCoordinateTable(ctx));
        items.add(calcScadaDeviceHubHeightList(ctx));
        items.add(calcScadaDeviceCount(ctx));
        items.add(calcScadaDataTimeRange(ctx));
        items.add(calcScadaDataIntervalMinutes(ctx));
        items.add(calcScadaDeviceModel(ctx));
        items.add(calcScadaWheelDiameter(ctx));
        items.add(calcScadaDeviceCapacity(ctx));
        items.add(calcScadaDeviceCurveImageKey(ctx));
        items.add(calcScadaDeviceCurveTableJson(ctx));
        items.add(calcScadaDeviceModelParamTable(ctx));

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
        items.add(calcConstructionProgress(ctx));

        return items;
    }

    // ==================== 可研参数 ====================

    @Override
    public PostReviewParamItem calcProjectName(PostReviewParamContext ctx) {
        return PostReviewParamItem.of("project_name", "项目名称",
                getReportParam(ctx, "${project_name}"));
    }

    @Override
    public PostReviewParamItem calcYearOnlinePower(PostReviewParamContext ctx) {
        return PostReviewParamItem.of("projectSelectedDeviceYearPower", "年上网电量",
                getReportParam(ctx, "${projectSelectedDeviceYearPower}"));
    }

    @Override
    public PostReviewParamItem calcEquivalentFullLoadHours(PostReviewParamContext ctx) {
        return PostReviewParamItem.of("projectSelectedDeviceFullLoadHours", "等效满负荷小时数",
                getReportParam(ctx, "${projectSelectedDeviceFullLoadHours}"));
    }

    // ==================== SCADA 参数 ====================

    @Override
    public PostReviewParamItem calcScadaDeviceCoordinateTable(PostReviewParamContext ctx) {
        List<PostReviewDevice> devices = ctx.getDevices();
        if (CollUtil.isEmpty(devices)) {
            return PostReviewParamItem.of("scada_device_coordinate_table", "Scada风机坐标表", null);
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
        return PostReviewParamItem.of("scada_device_coordinate_table", "Scada风机坐标表",
                JsonUtils.toJsonString(table));
    }

    @Override
    public PostReviewParamItem calcScadaDeviceHubHeightList(PostReviewParamContext ctx) {
        List<PostReviewDevice> devices = ctx.getDevices();
        if (CollUtil.isEmpty(devices)) {
            return PostReviewParamItem.of("scada_device_hub_height_list", "Scada风机轮毂高度", null);
        }
        Map<String, Object> map = new LinkedHashMap<>();
        for (PostReviewDevice d : devices) {
            map.put(d.getDeviceCode(), d.getHubHeight());
        }
        return PostReviewParamItem.of("scada_device_hub_height_list", "Scada风机轮毂高度",
                JsonUtils.toJsonString(map));
    }

    @Override
    public PostReviewParamItem calcScadaDeviceCount(PostReviewParamContext ctx) {
        int count = ctx.getDevices() == null ? 0 : ctx.getDevices().size();
        return PostReviewParamItem.of("scada_device_count", "Scada风机台数", String.valueOf(count));
    }

    @Override
    public PostReviewParamItem calcScadaDataTimeRange(PostReviewParamContext ctx) {
        List<PostReviewDeviceScadaData> data = ctx.getScadaDataList();
        if (CollUtil.isEmpty(data)) {
            return PostReviewParamItem.of("scada_data_time_range", "Scada数据范围", null);
        }
        LocalDateTime min = data.stream().map(PostReviewDeviceScadaData::getDataTime)
                .filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
        LocalDateTime max = data.stream().map(PostReviewDeviceScadaData::getDataTime)
                .filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null);
        if (min == null || max == null) {
            return PostReviewParamItem.of("scada_data_time_range", "Scada数据范围", null);
        }
        return PostReviewParamItem.of("scada_data_time_range", "Scada数据范围",
                DT_FMT.format(min) + " ~ " + DT_FMT.format(max));
    }

    @Override
    public PostReviewParamItem calcScadaDataIntervalMinutes(PostReviewParamContext ctx) {
        List<PostReviewDeviceScadaData> data = ctx.getScadaDataList();
        if (CollUtil.isEmpty(data)) {
            return PostReviewParamItem.of("scada_data_interval_minutes", "Scada数据时间间隔", null);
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
            return PostReviewParamItem.of("scada_data_interval_minutes", "Scada数据时间间隔", null);
        }
        int mode = diffCount.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .map(e -> e.getKey().intValue()).orElse(0);
        return PostReviewParamItem.of("scada_data_interval_minutes", "Scada数据时间间隔",
                mode > 0 ? mode + "分钟" : null);
    }

    @Override
    public PostReviewParamItem calcScadaDeviceModel(PostReviewParamContext ctx) {
        String model = ctx.getPostReview() == null ? null : ctx.getPostReview().getDeviceCode();
        return PostReviewParamItem.of("scada_device_model", "Scada机型", model);
    }

    @Override
    public PostReviewParamItem calcScadaWheelDiameter(PostReviewParamContext ctx) {
        DeviceInfoRespDTO info = ctx.getDeviceInfo();
        String value = info != null && info.getWheelDiameter() != null
                ? info.getWheelDiameter() + "m" : null;
        return PostReviewParamItem.of("scada_wheel_diameter", "Scada叶轮直径", value);
    }

    @Override
    public PostReviewParamItem calcScadaDeviceCapacity(PostReviewParamContext ctx) {
        DeviceInfoRespDTO info = ctx.getDeviceInfo();
        String value = info != null && info.getDeviceCapacity() != null
                ? info.getDeviceCapacity().stripTrailingZeros().toPlainString() + "MW" : null;
        return PostReviewParamItem.of("scada_device_capacity", "Scada风机单机容量", value);
    }

    @Override
    public PostReviewParamItem calcScadaDeviceCurveImageKey(PostReviewParamContext ctx) {
        List<PostReportDeviceProcessData> records = ctx.getProcessDataList();
        if (CollUtil.isEmpty(records)) {
            return PostReviewParamItem.of("scada_device_curve_image_key", "Scada机组曲线图", null);
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (PostReportDeviceProcessData r : records) {
            if (StrUtil.isNotBlank(r.getDeviceCode())) {
                map.put(r.getDeviceCode(), r.getPowerThrustImageKey());
            }
        }
        return PostReviewParamItem.of("scada_device_curve_image_key", "Scada机组曲线图",
                JsonUtils.toJsonString(map));
    }

    @Override
    public PostReviewParamItem calcScadaDeviceCurveTableJson(PostReviewParamContext ctx) {
        List<PostReportDeviceProcessData> records = ctx.getProcessDataList();
        if (CollUtil.isEmpty(records)) {
            return PostReviewParamItem.of("scada_device_curve_table_json", "Scada机组曲线表", null);
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (PostReportDeviceProcessData r : records) {
            if (StrUtil.isNotBlank(r.getDeviceCode())) {
                map.put(r.getDeviceCode(), r.getPowerThrustDataJson());
            }
        }
        return PostReviewParamItem.of("scada_device_curve_table_json", "Scada机组曲线表",
                JsonUtils.toJsonString(map));
    }

    @Override
    public PostReviewParamItem calcScadaDeviceModelParamTable(PostReviewParamContext ctx) {
        DeviceInfoRespDTO info = ctx.getDeviceInfo();
        if (info == null) {
            return PostReviewParamItem.of("scada_device_model_param_table", "Scada机型参数表", null);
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
        return PostReviewParamItem.of("scada_device_model_param_table", "Scada机型参数表",
                JsonUtils.toJsonString(table));
    }

    // ==================== 场区月发电量参数 ====================

    @Override
    public PostReviewParamItem calcScadaYearOnlinePower(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
        BigDecimal sum = sumBigDecimal(filterMonthlyPower(ctx, startMonth, endMonth),
                PostReviewMonthlyPowerGeneration::getOnlinePower);
        return PostReviewParamItem.of("scada_year_online_power", "Scada年上网电量",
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
                        "②陪停损失电量为0万kwh：(暂无)%n" +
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

        return PostReviewParamItem.of("power_loss_detail", "发电量损失情况", template);
    }

    @Override
    public PostReviewParamItem calcScadaEquivalentFullLoadHours(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
        BigDecimal sum = sumBigDecimal(filterMonthlyPower(ctx, startMonth, endMonth),
                PostReviewMonthlyPowerGeneration::getOnlinePower);
        BigDecimal capacity = ctx.getPostReview() == null ? null : ctx.getPostReview().getBuildCapacity();
        if (capacity == null || capacity.compareTo(BigDecimal.ZERO) == 0) {
            return PostReviewParamItem.of("scada_equivalent_full_load_hours", "Scada等效满负荷小时数", null);
        }
        BigDecimal hours = sum.divide(capacity, 1, RoundingMode.HALF_UP);
        return PostReviewParamItem.of("scada_equivalent_full_load_hours", "Scada等效满负荷小时数",
                hours.stripTrailingZeros().toPlainString() + "小时");
    }

    @Override
    public PostReviewParamItem calcActualLimitedPower(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
        BigDecimal sum = sumBigDecimal(filterMonthlyPower(ctx, startMonth, endMonth),
                PostReviewMonthlyPowerGeneration::getLimitLoadPower);
        return PostReviewParamItem.of("actual_limited_power", "实际运行限电量",
                sum.stripTrailingZeros().toPlainString() + "万kWh");
    }

    @Override
    public PostReviewParamItem calcProjectUtilizationHours(PostReviewParamContext ctx, LocalDate startMonth, LocalDate endMonth) {
        List<PostReviewMonthlyPowerGeneration> filtered = filterMonthlyPower(ctx, startMonth, endMonth);
        BigDecimal onlineSum = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getOnlinePower);
        BigDecimal limitSum = sumBigDecimal(filtered, PostReviewMonthlyPowerGeneration::getLimitLoadPower);
        BigDecimal capacity = ctx.getPostReview() == null ? null : ctx.getPostReview().getBuildCapacity();
        if (capacity == null || capacity.compareTo(BigDecimal.ZERO) == 0) {
            return PostReviewParamItem.of("project_utilization_hours", "项目利用小时数", null);
        }
        BigDecimal hours = onlineSum.add(limitSum)
                .divide(capacity, 4, RoundingMode.HALF_UP)
                .divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);
        return PostReviewParamItem.of("project_utilization_hours", "项目利用小时数",
                hours.stripTrailingZeros().toPlainString() + "小时");
    }

    @Override
    public PostReviewParamItem calcFullYearPeriod(PostReviewParamContext ctx) {
        LocalDate start = ctx.getFullYearStart();
        LocalDate end = ctx.getFullYearEnd();
        if (start == null || end == null) {
            return PostReviewParamItem.of("full_year_period", "截取完整年周期", null);
        }
        return PostReviewParamItem.of("full_year_period", "截取完整年周期",
                YMD_CN.format(start) + "～" + YMD_CN.format(end));
    }

    // ==================== 陕西项目 ====================

    @Override
    public PostReviewParamItem calcConstructionProgress(PostReviewParamContext ctx) {
        AiProject project = ctx.getAiProject();
        if (project == null) {
            return PostReviewParamItem.of("construction_progress", "建设进度", null);
        }
        String template = String.format("本项目%s开工建设，%s全容量并网发电，%s转商业运行。",
                formatYearMonth(project.getProjectConstructionTime()),
                formatYearMonth(project.getFullCapacityGridDate()),
                formatYearMonth(project.getCommercialOperationDate()));
        return PostReviewParamItem.of("construction_progress", "建设进度", template);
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
}