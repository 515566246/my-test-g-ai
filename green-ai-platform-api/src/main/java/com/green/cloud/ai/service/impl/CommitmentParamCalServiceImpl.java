package com.green.cloud.ai.service.impl;

import com.green.cloud.ai.api.dto.req.CommitmentCalReqDto;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.enums.ProjectStageFileEnum;
import com.green.cloud.ai.service.*;
import com.green.cloud.product.wind.api.project.ProjectDetailApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
@Slf4j
@Service
public class CommitmentParamCalServiceImpl implements CommitmentParamCalService {

    @Autowired
    private AiProjectFileService aiProjectFileService;

    @Autowired
    private ProjectDetailApi projectDetailApi; // Feign客户端

    @Resource
    private ReportSxResultApi reportSxResultApi;


    @Override
    public Map<String, Object> calcProjectCommitment(CommitmentCalReqDto params) {
        Long aiProjectId = params.getAiProjectId();

        Long fsProjectId = params.getFsProjectId();

        String constructProjectName = params.getConstructProjectName();

        Map<String, Object> resultMap = new HashMap<>();

        //获取可研报告参数
        Map<String, String> fsReportParams = reportSxResultApi.listReportParamResult(fsProjectId).getCheckedData();

        String projectName = fsReportParams.get("${project_name}");
        resultMap.put("${project_name}", projectName);

        String equityAfterTaxInternalRate = fsReportParams.get("${equity_after_tax_internal_rate}");
        resultMap.put("${equity_after_tax_internal_rate}", equityAfterTaxInternalRate);

        String projectFundingRatio = fsReportParams.get("${project_funding_ratio}");
        resultMap.put("${project_funding_ratio}", projectFundingRatio);

        String installCapacityStr = fsReportParams.get("${project_selected_device_install_capacity}");
        double projectInstallCapacity = parseDouble(installCapacityStr, 0.0) / 10.0;
        resultMap.put("${projectCapacity}", projectInstallCapacity);

        if(constructProjectName != null){
            resultMap.put("${construct_project_name}", constructProjectName);
        }else{
            constructProjectName = fsReportParams.get("${construct_project_name}");
            resultMap.put("${construct_project_name}", constructProjectName);
        }

        // 项目承诺
        List<AiProjectFileRespDTO> listProjectFileResp =
                Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(
                                aiProjectId, ProjectStageFileEnum.INVESTMENT_DECISION_MATERIALS.getCode()))
                        .orElse(Collections.emptyList());

        // 特殊措辞映射：可研审查 -> 已取得可研审查意见
        Map<String, String> specialDesc = Map.of(
                "可研审查", "已取得可研审查意见"
        );

        // 已取得的支持性文件类型，按取得时间由早到晚
        List<String> obtainedTypes = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)   // 已取得
                .sorted(Comparator.comparing(
                        f -> f.getRecognitionContent().getObtainDate(),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .distinct().toList();

        // 生成"支持性材料描述"：可研审查特殊，其余统一 已取得{类型}
        String supDocDesc = obtainedTypes.stream()
                .map(tag -> specialDesc.getOrDefault(tag, "已取得" + tag))
                .collect(Collectors.joining("；"));

        // 拼进投资决策模板
        String investDecision = String.format(
                "本项目%s投资决策边界条件已落实。该项目为保障性并网项目，无配套建设的储能等项目；针对项目风险已制定有效的防范措施。",
                supDocDesc.isEmpty() ? "" : supDocDesc + "，");

        resultMap.put("${investDecision}", investDecision);

        //建设内容
        String totalTurbineCount = (String) fsReportParams.get("${total_turbine_count}");
        String ratedPower = (String) fsReportParams.get("${rated_power}");
        String boosterStationConstructionType = (String) fsReportParams.get("${booster_station_construction_type}");
        String proposedVoltageSubstation = (String) fsReportParams.get("${proposed_connected_rated_voltage_substation}");
        String mainTransformerNum = (String) fsReportParams.get("${main_transformer_num}");
        String gridStationName = (String) fsReportParams.get("${grid_station_name}");

        // 例：8台单机容量5MW风电机组
        String fanInfo = totalTurbineCount + "台单机容量" + ratedPower + "MW风电机组";

        // 例：新建110kV升压站1座，新增1台主变和1个间隔
        // 升压站数量默认 1，间隔数 = 主变数
        String boosterInfo = boosterStationConstructionType + proposedVoltageSubstation
                + "kV升压站1座，新增" + mainTransformerNum + "台主变和" + mainTransformerNum + "个间隔";

        String accessStation = gridStationName == null ? "" : gridStationName;

        String buildCon = "本项目拟布置" + fanInfo
                + "，装机容量" + projectInstallCapacity + "MW，"
                + boosterInfo
                + "，就近接入" + accessStation + "。";

        resultMap.put("${buildCon}",buildCon);



        // ========== 1. 限电率 ==========
        // 单个值：根据接入系统批复，本项目弃电率为xxx%。
        //TODO: 多个值（分段）：根据接入系统批复，本项目弃电率第1～x年为xxx%，第x+1～X年为xxx%。
        String curtailmentRateSingle = (String) fsReportParams.get("${curtailment_rate_single}");
        String curtailmentRateSegmented = (String) fsReportParams.get("${curtailment_rate_segmented}");
        String curtailmentDesc = buildCurtailmentDesc(curtailmentRateSingle, curtailmentRateSegmented);

        // ========== 2. 上网电价 ==========
        // 单个值：0.345元/kWh
        // 多个值：第1～13年按0.345元/kWh，第14～20年按0.326元/kWh
        String gridFeedInTariff = (String) fsReportParams.get("${grid_feed_in_tariff}");
        String tariffDesc = buildTariffDesc(gridFeedInTariff);

        //      ========== 3. 年等效满负荷小时 ==========
        //      有限电取限电后的，无限电取满发小时数
        String curtailmentHours = (String) fsReportParams.get("${curtailment_equivalent_full_load_hours}");
        String normalHours = (String) fsReportParams.get("${equivalent_full_hours}");
        String fullLoadHours = (curtailmentHours != null && !curtailmentHours.trim().isEmpty())
                ? curtailmentHours.trim()
                : (normalHours == null ? "" : normalHours.trim());

        //      ========== 4. 长期贷款利率 ==========
        String longTermLoanRate = (String) fsReportParams.get("${long_term_loan_rate}");

        //      ========== 5. 投资描述 ==========
        String investmentDesc = buildInvestmentDesc(fsReportParams);

        //      ========== 6. 资本金内部收益率 ==========
        //      取最终（考虑送出等）的资本金财务内部收益率
        String equityIrr = (String) fsReportParams.get("${equity_internal_return_rate}");
        if (equityIrr == null || equityIrr.trim().isEmpty()) {
            equityIrr = (String) fsReportParams.get("${equity_after_tax_internal_rate}");
        }

        //      ========== 7. 是否满足 ==========
        String isSatisfied;
        try {
            double irrValue = Double.parseDouble(equityIrr == null ? "0" : equityIrr.trim());
            isSatisfied = irrValue >= 6.5 ? "满足" : "不满足";
        } catch (NumberFormatException e) {
            isSatisfied = "不满足";
        }

        //         ========== 8. 拼接模板 ==========
        String invest = curtailmentDesc
                + "根据陕西省现行电价政策和中长期市场交易情况，并参照陕西省" + getCurrentYear()
                + "增量新能源项目机制电价竞价结果，本项目上网电价按照" + tariffDesc
                + "，长期贷款利率" + longTermLoanRate + "%，资本金占比" + projectFundingRatio
                + "%、年等效满负荷利用小时数" + fullLoadHours + "h等边界条件测算，"
                + investmentDesc
                + "项目资金内部收益率为" + equityIrr + "%，" + isSatisfied + "集团公司投资收益要求。";
        resultMap.put("${invest}", invest);


        //TODO ${ROETable} 净资产收益率表，待完善
        resultMap.put("${ROETable}", "");


        return resultMap;
    }


    /** 字符串转 double：为空或格式非法时返回默认值 */
    private static double parseDouble(String value, double defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            log.warn("数值参数解析失败, value={}", value);
            return defaultValue;
        }
    }




    private static String getCurrentYear() {
        return String.valueOf(java.time.Year.now().getValue());
    }

    /** 限电率描述：空返回空；单值；分段值 */
    private static String buildCurtailmentDesc(String single, String segmented) {
        boolean hasSingle = single != null && !single.trim().isEmpty();
        boolean hasSegmented = segmented != null && !segmented.trim().isEmpty();

        if (!hasSingle && !hasSegmented) {
            return "";
        }
        if (hasSegmented) {
            // segmented 已经是完整分段描述，如"第1～13年为5%，第14～20年为8%"
            return "根据接入系统批复，本项目弃电率" + segmented.trim() + "。";
        }
        return "根据接入系统批复，本项目弃电率为" + single.trim() + "%。";
    }

    /** 上网电价描述：单值 / 分段值 */
    private static String buildTariffDesc(String tariff) {
        if (tariff == null || tariff.trim().isEmpty()) {
            return "";
        }
        // 若传入的是分段描述（含"第"和"年"），直接使用
        if (tariff.contains("年")) {
            return tariff.trim();
        }
        // 单值，补单位
        return tariff.trim() + "元/kWh";
    }

    /** 投资描述：能区分含/不含送出，则用带送出版本；否则用不带送出版本 */
    private static String buildInvestmentDesc(java.util.Map<String, String> p) {
        String staticNoDelivery  = str(p.get("${static_investment}"));          // 静态(不含送出)
        String dynamicNoDelivery = str(p.get("${dynamic_investment}"));         // 动态(不含送出)
        String staticPerKwNo     = str(p.get("${static_investment_per_kw}"));   // 单位静态(不含送出)
        String dynamicPerKwNo    = str(p.get("${dynamic_investment_per_kw}"));  // 单位动态(不含送出)

        String staticTotal   = str(p.get("${project_static_investment}"));      // 静态(含送出)
        String dynamicTotal  = str(p.get("${project_dynamic_investment}"));     // 动态(含送出)
        String staticPerKw   = str(p.get("${unit_kw_static_investment}"));      // 单位静态(含送出)
        String dynamicPerKw  = str(p.get("${unit_kw_dynamic_investment}"));     // 单位动态(含送出)

        boolean hasWithDelivery = !staticTotal.isEmpty() && !dynamicTotal.isEmpty();
        boolean hasWithoutDelivery = !staticNoDelivery.isEmpty() && !dynamicNoDelivery.isEmpty();

        if (hasWithDelivery && hasWithoutDelivery) {
            // 检测到含送出 + 不含送出，用完整版
            return "本工程可研概算静态投资" + staticNoDelivery + "万元(不含送出)，单位静态投资"
                    + staticPerKwNo + "元/kW；工程动态投资" + dynamicNoDelivery + "万元(不含送出)，单位动态投资"
                    + dynamicPerKwNo + "元/kW。考虑送出工程分摊、智慧生产管理平台、配套产业投资等投资后，"
                    + "本项目静态总投资" + staticTotal + "万元(含送出)，单位千瓦静态投资" + staticPerKw
                    + "元/kW；动态总投资" + dynamicTotal + "万元(含送出)，单位千瓦动态投资"
                    + dynamicPerKw + "元/kW，";
        }
        if (hasWithoutDelivery) {
            // 检测不出含送出，用简版
            return "本工程可研概算静态投资" + staticNoDelivery + "万元，单位静态投资" + staticPerKwNo
                    + "元/kW；工程动态投资" + dynamicNoDelivery + "万元，单位动态投资"
                    + dynamicPerKwNo + "元/kW。";
        }
        return "";
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }
}
