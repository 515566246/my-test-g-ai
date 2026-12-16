package com.green.cloud.ai.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.req.CommitmentCalReqDto;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.enums.ProjectStageFileEnum;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.CommitmentParamCalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 投资项目责任承诺书参数计算。
 * <p>
 * 模板占位符：${project_name}、${construct_project_name}、${buildCon}、${invest}、
 * ${investDecision}、${equity_after_tax_internal_rate}、${project_funding_ratio}、${ROETable}。
 */
@Slf4j
@Service
public class CommitmentParamCalServiceImpl implements CommitmentParamCalService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TEN = BigDecimal.TEN;
    private static final BigDecimal IRR_THRESHOLD = new BigDecimal("6.5");
    private static final DateTimeFormatter CN_DATE = DateTimeFormatter.ofPattern("yyyy年M月d日");
    private static final Pattern CURTAILMENT_SEGMENT = Pattern.compile(
            "第?\\s*(\\d+)\\s*年?\\s*[~～\\-—到至]+\\s*第?\\s*(\\d+)\\s*年?\\s*(?:为|按|按照)?\\s*(\\d+(?:\\.\\d+)?)\\s*%?");
    private static final Pattern PERCENT_NUMBER = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*%");

    /** 资产负债表：序号、项目、建设期，其后为运行期逐年 */
    private static final int BALANCE_OPERATION_START = 3;
    /** 利润与利润分配表：序号、项目、合计、建设期，其后为运行期逐年 */
    private static final int PROFIT_OPERATION_START = 4;
    private static final int ROE_YEAR_COUNT = 3;

    @Autowired
    private AiProjectFileService aiProjectFileService;

    @Autowired
    private AiProjectService aiProjectService;

    @Resource
    private ReportSxResultApi reportSxResultApi;

    @Override
    public Map<String, Object> calcProjectCommitment(CommitmentCalReqDto params) {
        Map<String, String> fs = loadReportParams(params.getFsProjectId());
        AiProject project = aiProjectService.getAiProject(params.getAiProjectId());

        Map<String, Object> result = new LinkedHashMap<>();

        String projectName = firstNonBlank(get(fs, "${project_name}"),
                project == null ? "" : project.getProjectName());
        result.put("${project_name}", projectName);

        String capacityMw = firstNonBlank(get(fs, "${projectSelectedDeviceInstallCapacity}"),
                get(fs, "${project_selected_device_install_capacity}"));
        result.put("${projectCapacity}", toWanKw(capacityMw));

        String constructName = resolveConstructName(params, project, fs);
        result.put("${construct_project_name}", constructName);

        String buildCon = buildConstructionContent(fs, capacityMw);
        result.put("${buildCon}", buildCon);
        result.put("${建设内容}", buildCon);

        String fundingRatio = percentPoints(firstNonBlank(get(fs, "${project_funding_ratio}"),
                get(fs, "${capital_ratio}")));
        String equityIrr = percentPoints(firstNonBlank(get(fs, "${equity_after_tax_internal_rate}"),
                get(fs, "${project_capital_irr}")));
        String investIrr = percentPoints(firstNonBlank(get(fs, "${equity_internal_return_rate}"),
                equityIrr));

        String invest = buildInvest(fs, fundingRatio, investIrr, project);
        result.put("${invest}", invest);
        result.put("${投资情况}", invest);

        String investDecision = buildInvestDecision(params.getAiProjectId());
        result.put("${investDecision}", investDecision);
        result.put("${主要投资决策条件}", investDecision);

        result.put("${equity_after_tax_internal_rate}", equityIrr);
        result.put("${project_funding_ratio}", fundingRatio);

        List<List<String>> roeTable = buildRoeTable(fs);
        result.put("${ROETable}", roeTable);
        result.put("${净资产收益率表}", roeTable);

        result.put("${生成日期}", LocalDate.now().format(CN_DATE));
        return result;
    }

    private Map<String, String> loadReportParams(Long fsProjectId) {
        if (fsProjectId == null) {
            return Collections.emptyMap();
        }
        Map<String, String> data = reportSxResultApi.listReportParamResult(fsProjectId).getCheckedData();
        return data == null ? Collections.emptyMap() : data;
    }

    /**
     * 责任单位：用户调整值优先，否则当前用户所属公司，再否则可研建设公司、项目建设单位。
     */
    private String resolveConstructName(CommitmentCalReqDto params, AiProject project, Map<String, String> fs) {
        String name = firstNonBlank(params.getConstructProjectName(), params.getCompanyName());
        if (!name.isEmpty()) {
            return name;
        }
        name = get(fs, "${construct_project_name}");
        if (!name.isEmpty()) {
            return name;
        }
        if (project == null) {
            return "";
        }
        return firstNonBlank(project.getConstructionUnit(), project.getManagerCompany());
    }

    /**
     * 本项目拟布置{风机信息}，装机容量{兆瓦}MW，{升压站信息}，就近接入{接入站}。
     * 正文里的装机容量用兆瓦；单独的 ${projectCapacity} 才是万千瓦。
     */
    private String buildConstructionContent(Map<String, String> fs, String capacityMw) {
        String turbineCount = get(fs, "${total_turbine_count}");
        String ratedPower = stripUnit(get(fs, "${rated_power}"), "MW", "mw", "兆瓦");
        String fanInfo = turbineCount + "台单机容量" + ratedPower + "MW风电机组";

        String boosterType = get(fs, "${booster_station_construction_type}");
        String voltage = stripUnit(get(fs, "${proposed_connected_rated_voltage_substation}"), "kV", "kv", "KV");
        String transformerNum = get(fs, "${main_transformer_num}");
        String boosterInfo = boosterType + voltage + "kV升压站1座，新增"
                + transformerNum + "台主变和" + transformerNum + "个间隔";

        String accessStation = firstNonBlank(get(fs, "${grid_station_name}"),
                get(fs, "${access_substation_info}"));

        return "本项目拟布置" + fanInfo
                + "，装机容量" + plainNumber(capacityMw) + "MW，"
                + boosterInfo
                + "，就近接入" + accessStation + "。";
    }

    /**
     * 上会申请书同一套边界：限电、电价、贷款利率、资本金、利用小时、投资、收益率。
     */
    private String buildInvest(Map<String, String> fs, String fundingRatio, String equityIrr, AiProject project) {
        String curtailmentDesc = buildCurtailmentDesc(fs);
        String tariffDesc = buildTariffDesc(firstNonBlank(
                get(fs, "${grid_feed_in_tariff}"),
                get(fs, "${net_electricity_price_including_value_added_tax}"),
                get(fs, "${grid_price}"),
                get(fs, "${electricity_price}"),
                get(fs, "${on_grid_electricity_price}"),
                get(fs, "${feed_in_tariff}"),
                get(fs, "${tariff}"),
                get(fs, "${on_grid_price}")));
        String loanRate = percentPoints(firstNonBlank(get(fs, "${long_term_loan_rate}"),
                get(fs, "${long_term_interest_rate}")));
        String hours = resolveFullLoadHours(fs, project);
        String investmentDesc = buildInvestmentDesc(fs);
        String satisfied = satisfyText(equityIrr);

        return curtailmentDesc
                + "根据陕西省现行电价政策和中长期市场交易情况，并参照陕西省"
                + LocalDate.now().getYear() + "年增量新能源项目机制电价竞价结果，本项目上网电价按照"
                + tariffDesc + "，长期贷款利率" + loanRate + "%，资本金占比" + fundingRatio
                + "%、年等效满负荷利用小时数" + hours + "h等边界条件测算，"
                + investmentDesc
                + "项目资金内部收益率为" + equityIrr + "%，" + satisfied + "集团公司投资收益要求。";
    }

    private String buildCurtailmentDesc(Map<String, String> fs) {
        String preset = get(fs, "${限电描述}");
        if (preset.startsWith("根据接入系统批复")) {
            return preset.endsWith("。") ? preset : preset + "。";
        }
        List<CurtailmentSegment> segments = parseCurtailment(fs);
        if (segments.isEmpty() || allZero(segments)) {
            return "";
        }
        if (segments.size() == 1 && !segments.get(0).ranged) {
            return "根据接入系统批复，本项目弃电率为" + plain(segments.get(0).rate) + "%。";
        }
        boolean ranged = true;
        for (CurtailmentSegment segment : segments) {
            if (!segment.ranged) {
                ranged = false;
                break;
            }
        }
        if (!ranged) {
            List<String> rates = new ArrayList<>();
            for (CurtailmentSegment segment : segments) {
                rates.add(plain(segment.rate) + "%");
            }
            return "根据接入系统批复，本项目弃电率为" + String.join("、", rates) + "。";
        }
        List<String> parts = new ArrayList<>();
        for (CurtailmentSegment segment : segments) {
            parts.add("第" + segment.startYear + "～" + segment.endYear + "年为" + plain(segment.rate) + "%");
        }
        return "根据接入系统批复，本项目弃电率" + String.join("，", parts) + "。";
    }

    private String buildTariffDesc(String tariff) {
        if (tariff.isEmpty()) {
            return "";
        }
        if (tariff.contains("年") && (tariff.contains("按") || tariff.contains("元"))) {
            return tariff;
        }
        String segmented = formatTariffSegments(tariff);
        if (!segmented.isEmpty()) {
            return segmented;
        }
        if (tariff.contains("元")) {
            return tariff;
        }
        return tariff + "元/kWh";
    }

    private String formatTariffSegments(String raw) {
        if (!JSONUtil.isTypeJSONArray(raw)) {
            return "";
        }
        try {
            JSONArray array = JSONUtil.parseArray(raw);
            List<String> parts = new ArrayList<>();
            for (int i = 0; i < array.size(); i++) {
                if (!(array.get(i) instanceof JSONObject)) {
                    return "";
                }
                JSONObject obj = array.getJSONObject(i);
                Integer start = jsonInt(obj, "start", "startYear", "from", "yearStart");
                Integer end = jsonInt(obj, "end", "endYear", "to", "yearEnd");
                String price = jsonStr(obj, "price", "tariff", "value", "gridPrice");
                if (start == null || end == null || price.isEmpty()) {
                    return "";
                }
                if (!price.contains("元")) {
                    price = price + "元/kWh";
                }
                parts.add("第" + start + "～" + end + "年按" + price);
            }
            return String.join("，", parts);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 有限电取限电后满发小时，否则取满发小时。
     */
    private String resolveFullLoadHours(Map<String, String> fs, AiProject project) {
        String after = firstNonBlank(get(fs, "${curtailment_equivalent_full_load_hours}"),
                get(fs, "${full_load_hours_after_curtailment}"),
                get(fs, "${curtailment_full_load_hours}"));
        String normal = firstNonBlank(get(fs, "${projectSelectedDeviceFullLoadHours}"),
                get(fs, "${equivalent_full_hours}"));
        List<CurtailmentSegment> segments = parseCurtailment(fs);
        boolean curtailed = !segments.isEmpty() && !allZero(segments);
        if (!after.isEmpty()) {
            return plainNumber(after);
        }
        BigDecimal base = toDecimal(normal);
        if (base == null) {
            return normal;
        }
        if (!curtailed) {
            return plain(base);
        }
        int operatingYears = project != null && "GF".equalsIgnoreCase(project.getItemType()) ? 25 : 20;
        return plain(afterCurtailment(base, segments, operatingYears));
    }

    private BigDecimal afterCurtailment(BigDecimal base, List<CurtailmentSegment> segments, int operatingYears) {
        if (segments.size() == 1 && !segments.get(0).ranged) {
            BigDecimal factor = BigDecimal.ONE.subtract(segments.get(0).rate.divide(HUNDRED, 8, RoundingMode.HALF_UP));
            return base.multiply(factor);
        }
        boolean missingYears = false;
        for (CurtailmentSegment segment : segments) {
            if (!segment.ranged) {
                missingYears = true;
                break;
            }
        }
        if (missingYears) {
            BigDecimal factorSum = BigDecimal.ZERO;
            for (CurtailmentSegment segment : segments) {
                factorSum = factorSum.add(BigDecimal.ONE.subtract(segment.rate.divide(HUNDRED, 8, RoundingMode.HALF_UP)));
            }
            return base.multiply(factorSum).divide(BigDecimal.valueOf(segments.size()), 8, RoundingMode.HALF_UP);
        }
        BigDecimal sum = BigDecimal.ZERO;
        int covered = 0;
        for (CurtailmentSegment segment : segments) {
            int years = segment.years();
            if (years <= 0) {
                continue;
            }
            BigDecimal factor = BigDecimal.ONE.subtract(segment.rate.divide(HUNDRED, 8, RoundingMode.HALF_UP));
            sum = sum.add(base.multiply(BigDecimal.valueOf(years)).multiply(factor));
            covered += years;
        }
        if (covered <= 0) {
            return base;
        }
        int divisor = operatingYears;
        if (covered < operatingYears) {
            sum = sum.add(base.multiply(BigDecimal.valueOf(operatingYears - covered)));
        } else if (covered > operatingYears) {
            divisor = covered;
        }
        return sum.divide(BigDecimal.valueOf(divisor), 8, RoundingMode.HALF_UP);
    }

    /**
     * 能同时取出不含送出和含送出时用完整描述，否则只用一套数字、不写送出。
     */
    private String buildInvestmentDesc(Map<String, String> fs) {
        String staticPart = get(fs, "${static_investment}");
        String dynamicPart = get(fs, "${dynamic_investment}");
        String staticPerKwPart = get(fs, "${static_investment_per_kw}");
        String dynamicPerKwPart = get(fs, "${dynamic_investment_per_kw}");

        String staticTotal = get(fs, "${project_static_investment}");
        String dynamicTotal = get(fs, "${project_dynamic_investment}");
        String staticPerKwTotal = get(fs, "${unit_kw_static_investment}");
        String dynamicPerKwTotal = get(fs, "${unit_kw_dynamic_investment}");

        boolean hasPart = !staticPart.isEmpty() || !dynamicPart.isEmpty();
        boolean hasTotal = !staticTotal.isEmpty() || !dynamicTotal.isEmpty();

        if (hasPart && hasTotal) {
            return "本工程可研概算静态投资" + staticPart + "万元(不含送出)，单位静态投资"
                    + staticPerKwPart + "元/kW；工程动态投资" + dynamicPart + "万元(不含送出)，单位动态投资"
                    + dynamicPerKwPart + "元/kW。考虑送出工程分摊、智慧生产管理平台、配套产业投资等投资后，"
                    + "本项目静态总投资" + staticTotal + "万元(含送出)，单位千瓦静态投资" + staticPerKwTotal
                    + "元/kW；动态总投资" + dynamicTotal + "万元(含送出)，单位千瓦动态投资"
                    + dynamicPerKwTotal + "元/kW，";
        }
        String staticValue = hasPart ? staticPart : staticTotal;
        String dynamicValue = hasPart ? dynamicPart : dynamicTotal;
        String staticPerKw = hasPart ? staticPerKwPart : staticPerKwTotal;
        String dynamicPerKw = hasPart ? dynamicPerKwPart : dynamicPerKwTotal;
        if (staticValue.isEmpty() && dynamicValue.isEmpty()) {
            return "";
        }
        return "本工程可研概算静态投资" + staticValue + "万元，单位静态投资" + staticPerKw
                + "元/kW；工程动态投资" + dynamicValue + "万元，单位动态投资" + dynamicPerKw + "元/kW。";
    }

    private String satisfyText(String equityIrr) {
        BigDecimal value = toDecimal(equityIrr);
        if (value == null) {
            return "不满足";
        }
        return value.compareTo(IRR_THRESHOLD) >= 0 ? "满足" : "不满足";
    }

    /**
     * 已取得的支持性文件按取得时间由早到晚描述。可研审查写成“已取得可研审查意见”。
     */
    private String buildInvestDecision(Long aiProjectId) {
        List<AiProjectFileRespDTO> files = Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(
                        aiProjectId, ProjectStageFileEnum.INVESTMENT_DECISION_MATERIALS.getCode()))
                .orElse(Collections.emptyList());

        List<String> obtainedTypes = files.stream()
                .filter(f -> f.getRecognitionContent() != null)
                .sorted(Comparator.comparing(
                        f -> f.getRecognitionContent().getObtainDate(),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        StringBuilder desc = new StringBuilder("本项目");
        if (!obtainedTypes.isEmpty()) {
            List<String> parts = new ArrayList<>();
            for (String tag : obtainedTypes) {
                parts.add("可研审查".equals(tag) ? "已取得可研审查意见" : "已取得" + tag);
            }
            desc.append(String.join("；", parts)).append("；");
        }
        desc.append("投资决策边界条件已落实。该项目为保障性并网项目，无配套建设的储能等项目；针对项目风险已制定有效的防范措施。");
        return desc.toString();
    }

    /**
     * 净资产收益率表只出运行期 3 年。
     * 优先用资产负债表里的净资产收益率；没有则用净利润 / 所有者权益。
     * 运行期第 1 年为 0 时改取第 2、3、4 年，表头仍写成第 1、2、3 年。
     */
    private List<List<String>> buildRoeTable(Map<String, String> fs) {
        List<List<String>> balanceRows = parseTemplateRows(get(fs, "${balance_sheet_table}"));
        List<String> roeRow = findRow(balanceRows, name -> name.contains("净资产收益率"));
        List<BigDecimal> rates;
        if (roeRow != null) {
            rates = pickThreeYears(readSeries(roeRow, BALANCE_OPERATION_START));
        } else {
            List<String> equityRow = findRow(balanceRows, this::isOwnerEquity);
            if (equityRow == null) {
                equityRow = findRow(balanceRows, this::isOwnerEquityTotal);
            }
            if (equityRow == null) {
                return Collections.emptyList();
            }
            List<List<String>> profitRows = parseTemplateRows(get(fs, "${profit_profit_distribution_table}"));
            List<String> profitRow = findRow(profitRows, this::isNetProfit);
            if (profitRow == null) {
                return Collections.emptyList();
            }
            List<BigDecimal> equitySeries = readSeries(equityRow, BALANCE_OPERATION_START);
            List<BigDecimal> profitSeries = readSeries(profitRow, PROFIT_OPERATION_START);
            int size = Math.min(equitySeries.size(), profitSeries.size());
            List<BigDecimal> calculated = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                calculated.add(roePercent(profitSeries.get(i), equitySeries.get(i)));
            }
            rates = pickThreeYears(calculated);
        }
        if (rates.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> header = new ArrayList<>();
        List<String> values = new ArrayList<>();
        header.add("项目");
        values.add("净资产收益率（%）");
        for (int i = 0; i < ROE_YEAR_COUNT; i++) {
            header.add("第" + (i + 1) + "年");
            values.add(i < rates.size() && rates.get(i) != null ? formatRate(rates.get(i)) : "");
        }
        List<List<String>> table = new ArrayList<>();
        table.add(header);
        table.add(values);
        return table;
    }

    /** 名称以“净利润”开头，排除“净利润率”。 */
    private boolean isNetProfit(String name) {
        return name.startsWith("净利润") && (name.length() == 3 || name.charAt(3) != '率');
    }

    /** 所有者权益，排除总额和“负债及所有者权益”。 */
    private boolean isOwnerEquity(String name) {
        return name.startsWith("所有者权益") && !name.contains("总额") && !name.contains("负债");
    }

    /** 所有者权益总额，排除“负债及所有者权益总额”。 */
    private boolean isOwnerEquityTotal(String name) {
        return name.contains("所有者权益总额") && !name.contains("负债");
    }

    /**
     * 逐年净资产收益率% = 逐年净利润 × 100 / 当年所有者权益，保留 2 位小数并直接截断。
     * 所有者权益取该运行年的所有者权益（总额）。
     */
    private BigDecimal roePercent(BigDecimal netProfit, BigDecimal equity) {
        if (netProfit == null || equity == null || equity.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return netProfit.multiply(HUNDRED).divide(equity, 2, RoundingMode.DOWN);
    }

    /** 运行期第 1 年为 0 时从下一年开始，最多取 3 年。 */
    private List<BigDecimal> pickThreeYears(List<BigDecimal> series) {
        if (series == null || series.isEmpty()) {
            return Collections.emptyList();
        }
        int start = 0;
        if (series.get(0) == null || series.get(0).compareTo(BigDecimal.ZERO) == 0) {
            start = 1;
        }
        if (start >= series.size()) {
            return Collections.emptyList();
        }
        int end = Math.min(series.size(), start + ROE_YEAR_COUNT);
        return new ArrayList<>(series.subList(start, end));
    }

    private List<BigDecimal> readSeries(List<String> row, int start) {
        List<BigDecimal> series = new ArrayList<>();
        for (int i = start; i < row.size(); i++) {
            series.add(toDecimal(row.get(i)));
        }
        while (!series.isEmpty() && series.get(series.size() - 1) == null) {
            series.remove(series.size() - 1);
        }
        return series;
    }

    private List<String> findRow(List<List<String>> rows, java.util.function.Predicate<String> matcher) {
        for (List<String> row : rows) {
            String name = rowName(row);
            if (matcher.test(name)) {
                return row;
            }
        }
        return null;
    }

    private String rowName(List<String> row) {
        if (row == null || row.size() < 2 || row.get(1) == null) {
            return "";
        }
        return row.get(1).replace(" ", "").replace("　", "").trim();
    }

    private List<List<String>> parseTemplateRows(String json) {
        if (json.isEmpty() || !JSONUtil.isTypeJSONArray(json)) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = JSONUtil.parseArray(json);
            List<List<String>> rows = new ArrayList<>();
            for (int i = 0; i < array.size(); i++) {
                Object item = array.get(i);
                if (item instanceof JSONArray) {
                    rows.add(toCellList((JSONArray) item));
                } else if (item instanceof JSONObject) {
                    Object rowData = ((JSONObject) item).get("rowData");
                    if (rowData instanceof JSONArray) {
                        rows.add(toCellList((JSONArray) rowData));
                    }
                }
            }
            return rows;
        } catch (Exception e) {
            log.warn("解析财务表格失败", e);
            return Collections.emptyList();
        }
    }

    private List<String> toCellList(JSONArray array) {
        List<String> cells = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            Object cell = array.get(i);
            cells.add(cell == null || "null".equals(String.valueOf(cell)) ? "" : String.valueOf(cell).trim());
        }
        return cells;
    }

    private List<CurtailmentSegment> parseCurtailment(Map<String, String> fs) {
        String segmentedRaw = firstNonBlank(get(fs, "${curtailment_rate_segmented}"),
                get(fs, "${explanation_power_limitation_calculation}"),
                get(fs, "${限电描述}"));
        List<CurtailmentSegment> segmented = parseCurtailmentText(segmentedRaw);
        if (segmented.size() > 1) {
            return segmented;
        }
        String singleRaw = firstNonBlank(get(fs, "${curtailment_rate_single}"),
                get(fs, "${限电比例}"),
                get(fs, "${power_rationing_ratio}"));
        List<CurtailmentSegment> single = parseCurtailmentText(singleRaw);
        if (!single.isEmpty()) {
            return single;
        }
        return segmented;
    }

    private List<CurtailmentSegment> parseCurtailmentText(String raw) {
        if (raw.isEmpty()) {
            return Collections.emptyList();
        }
        List<CurtailmentSegment> fromJson = parseCurtailmentJson(raw);
        if (!fromJson.isEmpty()) {
            return fromJson;
        }
        List<CurtailmentSegment> fromText = new ArrayList<>();
        Matcher matcher = CURTAILMENT_SEGMENT.matcher(raw);
        while (matcher.find()) {
            int start = Integer.parseInt(matcher.group(1));
            int end = Integer.parseInt(matcher.group(2));
            if (end < start) {
                int tmp = start;
                start = end;
                end = tmp;
            }
            BigDecimal rate = toDecimal(matcher.group(3));
            if (rate != null) {
                fromText.add(new CurtailmentSegment(start, end, rate, true));
            }
        }
        if (!fromText.isEmpty()) {
            return fromText;
        }
        BigDecimal single = toDecimal(percentPoints(raw));
        if (single == null) {
            Matcher percentMatcher = PERCENT_NUMBER.matcher(raw);
            if (percentMatcher.find()) {
                single = toDecimal(percentMatcher.group(1));
                if (percentMatcher.find()) {
                    single = null;
                }
            }
        }
        if (single != null) {
            return Collections.singletonList(new CurtailmentSegment(1, 1, single, false));
        }
        return Collections.emptyList();
    }

    private List<CurtailmentSegment> parseCurtailmentJson(String text) {
        if (!JSONUtil.isTypeJSONArray(text)) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = JSONUtil.parseArray(text);
            List<CurtailmentSegment> segments = new ArrayList<>();
            for (int i = 0; i < array.size(); i++) {
                if (!(array.get(i) instanceof JSONObject)) {
                    return Collections.emptyList();
                }
                JSONObject obj = array.getJSONObject(i);
                BigDecimal rate = toDecimal(percentPoints(jsonStr(obj, "rate", "ratio", "value",
                        "curtailmentRate", "powerRationingRatio", "限电比例")));
                if (rate == null) {
                    continue;
                }
                Integer start = jsonInt(obj, "startYear", "start", "from", "yearStart", "begin");
                Integer end = jsonInt(obj, "endYear", "end", "to", "yearEnd");
                if (start == null || end == null) {
                    segments.add(new CurtailmentSegment(1, 1, rate, false));
                } else {
                    int s = start;
                    int e = end;
                    if (e < s) {
                        int tmp = s;
                        s = e;
                        e = tmp;
                    }
                    segments.add(new CurtailmentSegment(s, e, rate, true));
                }
            }
            return segments;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private boolean allZero(List<CurtailmentSegment> segments) {
        for (CurtailmentSegment segment : segments) {
            if (segment.rate.compareTo(BigDecimal.ZERO) != 0) {
                return false;
            }
        }
        return true;
    }

    /** 万千瓦 = 兆瓦 / 10。 */
    private String toWanKw(String mw) {
        BigDecimal value = toDecimal(mw);
        if (value == null) {
            return "";
        }
        return plain(value.divide(TEN, 2, RoundingMode.HALF_UP));
    }

    private String percentPoints(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        String trimmed = raw.trim();
        boolean hasPercent = trimmed.contains("%") || trimmed.contains("％");
        String num = trimmed.replace("%", "").replace("％", "").replace(",", "").replace("，", "").trim();
        BigDecimal value = toDecimal(num);
        if (value == null) {
            return "";
        }
        if (!hasPercent && value.abs().compareTo(BigDecimal.ZERO) > 0
                && value.abs().compareTo(BigDecimal.ONE) <= 0) {
            value = value.multiply(HUNDRED);
        }
        return plain(value);
    }

    private String plainNumber(String raw) {
        BigDecimal value = toDecimal(raw);
        return value == null ? (raw == null ? "" : raw.trim()) : plain(value);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private String formatRate(BigDecimal value) {
        return value.setScale(2, RoundingMode.DOWN).toPlainString();
    }

    private BigDecimal toDecimal(String raw) {
        if (raw == null) {
            return null;
        }
        String text = raw.trim().replace("%", "").replace("％", "").replace(",", "").replace("，", "");
        if (text.isEmpty() || !text.matches("-?\\d+(\\.\\d+)?")) {
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return "";
    }

    private String get(Map<String, String> map, String key) {
        if (map == null) {
            return "";
        }
        String value = map.get(key);
        return value == null ? "" : value.trim();
    }

    private String stripUnit(String raw, String... units) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String text = raw.trim();
        for (String unit : units) {
            if (text.endsWith(unit)) {
                text = text.substring(0, text.length() - unit.length()).trim();
                break;
            }
        }
        return text;
    }

    private String jsonStr(JSONObject obj, String... keys) {
        for (String key : keys) {
            Object value = obj.get(key);
            if (value != null && !String.valueOf(value).trim().isEmpty() && !"null".equals(String.valueOf(value))) {
                return String.valueOf(value).trim();
            }
        }
        return "";
    }

    private Integer jsonInt(JSONObject obj, String... keys) {
        String text = jsonStr(obj, keys);
        if (!text.matches("\\d+")) {
            return null;
        }
        return Integer.parseInt(text);
    }

    private static final class CurtailmentSegment {
        private final int startYear;
        private final int endYear;
        private final BigDecimal rate;
        private final boolean ranged;

        private CurtailmentSegment(int startYear, int endYear, BigDecimal rate, boolean ranged) {
            this.startYear = startYear;
            this.endYear = endYear;
            this.rate = rate;
            this.ranged = ranged;
        }

        private int years() {
            return Math.max(0, endYear - startYear + 1);
        }
    }
}
