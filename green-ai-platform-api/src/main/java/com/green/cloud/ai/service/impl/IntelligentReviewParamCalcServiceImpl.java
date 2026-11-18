package com.green.cloud.ai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.green.cloud.ai.api.dto.req.ai.FileContent;
import com.green.cloud.ai.api.dto.resp.GeologyInfoGroupRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProjectGeologyInfoFile;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.ReviewRelation;
import com.green.cloud.ai.enums.geography.GeologyFileTypeTagEnum;
import com.green.cloud.ai.service.*;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.product.wind.enums.project.ProjectStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
@Service
@Slf4j
public class IntelligentReviewParamCalcServiceImpl implements IntelligentReviewParamCalcService {
    private static final DecimalFormat DF2 = new DecimalFormat("#.##");
    private static final DecimalFormat DF3 = new DecimalFormat("#.###");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Autowired
    private ReviewRelationService reviewRelationService;

    @Autowired
    private AiProjectFileService aiProjectFileService;

    @Resource
    private AiProjectReportService reportService;

    @Autowired
    private ProjectRelationService projectRelationService;
    @Autowired
    private AiProjectGeologyInfoFileService aiProjectGeologyInfoFileService;

    // ==================================================================
    // 概算单价类参数配置：中文名 -> 英文变量
    // ==================================================================
    private static final Map<String, String> EQUIPMENT_PRICE_MAP = new LinkedHashMap<>();

    static {
        EQUIPMENT_PRICE_MAP.put("风机单价", "${wind_turbine_unit_price}");
        EQUIPMENT_PRICE_MAP.put("塔筒单价", "${wind_turbine_tower_unit_price}");
        EQUIPMENT_PRICE_MAP.put("风机（含塔筒）单价", "${turbine_tower_unit_price}");
        EQUIPMENT_PRICE_MAP.put("预应力锚栓单价", "${anchor_bolt_unit_price}");
        EQUIPMENT_PRICE_MAP.put("箱变单价", "${container_substation_unit_price}");
        EQUIPMENT_PRICE_MAP.put("电缆分支箱单价", "${cable_branch_box_unit_price}");
        EQUIPMENT_PRICE_MAP.put("隔离开关单价", "${disconnector_switch_unit_price}");
        EQUIPMENT_PRICE_MAP.put("避雷器HY5WZ单价", "${hy5wz_arrester_unit_price}");
        EQUIPMENT_PRICE_MAP.put("主变单价", "${main_transformer_unit_price}");
        EQUIPMENT_PRICE_MAP.put("主变中性点设备单价", "${neutral_point_equipment_unit_price}");
        EQUIPMENT_PRICE_MAP.put("主变整套单价", "${transformer_complete_set_unit_price}");
        EQUIPMENT_PRICE_MAP.put("中压侧中性点接地电阻装置单价", "${mv_neutral_grounding_unit_price}");
        EQUIPMENT_PRICE_MAP.put("端子箱单价", "${terminal_box_unit_price}");
        EQUIPMENT_PRICE_MAP.put("检修箱单价", "${maintenance_box_unit_price}");
        EQUIPMENT_PRICE_MAP.put("电压互感器单价", "${voltage_transformer_unit_price}");
        EQUIPMENT_PRICE_MAP.put("氧化锌避雷器单价", "${zinc_oxide_arrester_unit_price}");
        EQUIPMENT_PRICE_MAP.put("线变组开关间隔单价", "${line_transformer_switch_bay_unit_price}");
        EQUIPMENT_PRICE_MAP.put("进线柜单价", "${incoming_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("出线柜单价", "${outgoing_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("无功补偿柜单价", "${reactive_compensation_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("母线设备柜单价", "${bus_equipment_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("站用变柜单价", "${station_transformer_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("穿墙套管单价", "${wall_bushing_unit_price}");
        EQUIPMENT_PRICE_MAP.put("封闭母线桥单价", "${enclosed_bus_bridge_unit_price}");
        EQUIPMENT_PRICE_MAP.put("铜排单价", "${copper_busbar_unit_price}");
        EQUIPMENT_PRICE_MAP.put("支柱绝缘子单价", "${post_insulator_unit_price}");
        EQUIPMENT_PRICE_MAP.put("无功补偿装置单价", "${reactive_compensation_device_unit_price}");
        EQUIPMENT_PRICE_MAP.put("站用变压器单价", "${station_transformer_unit_price}");
        EQUIPMENT_PRICE_MAP.put("低压交流屏单价", "${low_voltage_ac_panel_unit_price}");
        EQUIPMENT_PRICE_MAP.put("配电箱单价", "${distribution_box_unit_price}");
        EQUIPMENT_PRICE_MAP.put("风电场计算机监控系统单价", "${wind_farm_monitoring_unit_price}");
        EQUIPMENT_PRICE_MAP.put("操作员工作站单价", "${operator_workstation_unit_price}");
        EQUIPMENT_PRICE_MAP.put("主机兼操作员站", "${host_operator_station_unit_price}");
        EQUIPMENT_PRICE_MAP.put("微机五防工作站单价", "${five_prevention_workstation_unit_price}");
        EQUIPMENT_PRICE_MAP.put("远动通讯柜单价", "${remote_communication_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("网络设备柜单价", "${network_equipment_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("公用测控柜单价", "${common_control_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("时间同步系统柜单价", "${time_sync_system_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("网络交换机单价", "${network_switch_unit_price}");
        EQUIPMENT_PRICE_MAP.put("网络打印机单价", "${network_printer_unit_price}");
        EQUIPMENT_PRICE_MAP.put("线路保护柜单价", "${line_protection_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("线路测控柜单价", "${line_control_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("线路测控装置单价", "${line_control_device_unit_price}");
        EQUIPMENT_PRICE_MAP.put("线路保护测控装置单价", "${line_protection_control_device_unit_price}");
        EQUIPMENT_PRICE_MAP.put("SVG进线保护测控装置单价", "${svg_incoming_protection_device_unit_price}");
        EQUIPMENT_PRICE_MAP.put("站用变保护测控装置单价", "${station_transformer_protection_device_unit_price}");
        EQUIPMENT_PRICE_MAP.put("母线差动保护柜单价", "${bus_differential_protection_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("故障录波柜单价", "${fault_recorder_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("继电保护试验电源柜单价", "${protection_test_power_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("主变压器保护柜单价", "${main_transformer_protection_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("主变压器测控柜单价", "${main_transformer_control_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("安全稳定控制柜单价", "${security_stability_control_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("主变压器微机保护屏单价", "${transformer_microcomputer_protection_unit_price}");
        EQUIPMENT_PRICE_MAP.put("智能高频开关电源柜单价", "${high_frequency_switch_power_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("直流馈线柜单价", "${dc_feeder_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("蓄电池单价", "${battery_unit_price}");
        EQUIPMENT_PRICE_MAP.put("蓄电池在线监测装置单价", "${battery_monitoring_device_unit_price}");
        EQUIPMENT_PRICE_MAP.put("UPS交流不停电电源柜单价", "${ups_power_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("调度数据专网柜单价", "${dispatch_data_network_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("同步相量测量装置单价", "${phasor_measurement_unit_price}");
        EQUIPMENT_PRICE_MAP.put("风电功率预测系统单价", "${wind_power_forecast_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("电能质量监测屏单价", "${power_quality_monitoring_panel_unit_price}");
        EQUIPMENT_PRICE_MAP.put("AGC/AVC自动控制系统单价", "${agc_avc_control_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("双细则考核管理系统单价", "${dual_rules_management_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("调度管理系统(OMS)单价", "${oms_dispatch_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("安全防护设备单价", "${security_protection_equipment_unit_price}");
        EQUIPMENT_PRICE_MAP.put("一次调频系统单价", "${primary_frequency_control_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("交换机及材料单价", "${switch_materials_unit_price}");
        EQUIPMENT_PRICE_MAP.put("关口计量柜单价", "${metering_cabinet_unit_price}");
        EQUIPMENT_PRICE_MAP.put("三相四线制多功能电度表单价", "${multifunctional_energy_meter_unit_price}");
        EQUIPMENT_PRICE_MAP.put("图像监控系统单价", "${image_monitoring_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("火灾报警系统单价", "${fire_alarm_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("SF6环境监测仪单价", "${sf6_environment_monitor_unit_price}");
        EQUIPMENT_PRICE_MAP.put("保护及故障信息管理子系统单价", "${protection_fault_management_unit_price}");
        EQUIPMENT_PRICE_MAP.put("光端机单价", "${optical_terminal_unit_price}");
        EQUIPMENT_PRICE_MAP.put("数据通信网接入路由器单价", "${communication_access_router_unit_price}");
        EQUIPMENT_PRICE_MAP.put("调度IAD设备单价", "${dispatch_iad_equipment_unit_price}");
        EQUIPMENT_PRICE_MAP.put("综合配线架单价", "${integrated_wiring_frame_unit_price}");
        EQUIPMENT_PRICE_MAP.put("国网通信管理系统（TMS）终端单价", "${tms_terminal_unit_price}");
        EQUIPMENT_PRICE_MAP.put("智能高频开关电源屏单价", "${high_frequency_switch_power_panel_unit_price}");
        EQUIPMENT_PRICE_MAP.put("蓄电池组单价", "${battery_bank_unit_price}");
        EQUIPMENT_PRICE_MAP.put("无线对讲机单价", "${wireless_radio_unit_price}");
        EQUIPMENT_PRICE_MAP.put("程控调度交换机单价", "${program_dispatch_switch_unit_price}");
        EQUIPMENT_PRICE_MAP.put("一次设备预制舱单价", "${primary_equipment_prefab_cabin_unit_price}");
        EQUIPMENT_PRICE_MAP.put("采暖通风及空调系统单价", "${hvac_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("消防及给排水系统单价", "${fire_water_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("室外照明系统单价", "${outdoor_lighting_system_unit_price}");
        EQUIPMENT_PRICE_MAP.put("劳动安全与职业卫生设备单价", "${occupational_safety_equipment_unit_price}");
        EQUIPMENT_PRICE_MAP.put("生产运维车辆单价", "${operation_maintenance_vehicle_unit_price}");
    }

    @Override
    public Map<String, Object> calcIntelligentReview(Long aiProjectId, Long reviewProjectId) {
        Map<String, Object> result = new HashMap<>();
        //获取关联表中的id
        ReviewRelation reviewRelation = reviewRelationService.getReviewRelationByReviewProjectId(reviewProjectId);
        Long originalProjectId = reviewRelation.getOriginalProjectId();//原引用报告项目id，这个是原来上传的id

        //报告识别的参数
        AiProjectReport aiProjectReport = reportService.getReport(originalProjectId);
        String parseResultJson = aiProjectReport.getParseResultJson();
        Map<String, Object> platformParams = JsonUtil.json2map(parseResultJson);

        //平台跑的返回参数
        ProjectRelationRespDTO projectRelationResp = projectRelationService.getByReportProjectId(reviewProjectId);

        String reportParamResult = projectRelationResp.getReportParamResult();
        Map<String, Object> reportParams = JsonUtil.json2map(reportParamResult);

        // ---------- 风资源评审 ----------
        List<String> windItems = new ArrayList<>();
        windItems.add(compareWindTowerHubHeight(platformParams, reportParams));
        windItems.add(compareWindPowerLevel(platformParams, reportParams));
        windItems.add(compareAirDensity(platformParams, reportParams));
        windItems.add(compareTurbulence(platformParams, reportParams));
        windItems.add(compareWindFarmType(platformParams, reportParams));
        windItems.add(compareWindShear(platformParams, reportParams));
        result.put("${windResourceReview}", joinWithIndex(windItems));

        // ---------- 发电量评审 ----------
        List<String> powerItems = new ArrayList<>();
        powerItems.add(comparePowerGeneration(platformParams, reportParams));
        result.put("${powerGenerationReview}", joinWithIndex(powerItems));

        // ---------- 电气评审 ----------
        List<String> elecItems = new ArrayList<>();
        elecItems.add(compareMainTransformerLine(platformParams, reportParams));
        elecItems.add(compareSvg(platformParams, reportParams));
        elecItems.add(compareMainTransformer(platformParams, reportParams));
        elecItems.add(compareGis(platformParams, reportParams));
        elecItems.add(compareGroundingTransformer(platformParams, reportParams));
        elecItems.add(compareBoxTransformer(platformParams, reportParams));
        elecItems.add(compareStationBattery(platformParams, reportParams));
        elecItems.add(compareLightningRod(platformParams, reportParams));
        elecItems.add(compareCommunicationPower(platformParams, reportParams));
        elecItems.add(compareCollectorLine(platformParams, reportParams));
        result.put("${electricalReview}", joinWithIndex(elecItems));

        // ---------- 土建评审 ----------
        List<String> civilItems = new ArrayList<>();
        civilItems.add(compareTurbineFoundation(platformParams, reportParams));
        civilItems.add(compareEntranceRoad(platformParams, reportParams));
        civilItems.add(compareInternalRoad(platformParams, reportParams));
        result.put("${civilEngineeringReview}", joinWithIndex(civilItems));

        // ---------- 施工组织评审 ----------
        List<String> constItems = new ArrayList<>();
        constItems.add(compareLandArea(platformParams, reportParams));
        constItems.add(compareEarthwork(platformParams, reportParams));
        result.put("${constructionOrganizationReview}", joinWithIndex(constItems));

        // ---------- 环保水保评审 ----------
        List<String> envItems = new ArrayList<>();
        envItems.add(compareEnvironmental(platformParams, reportParams));
        result.put("${environmentalWaterConservationReview}", joinWithIndex(envItems));

        // ---------- 概算评审 ----------
        List<String> estItems = new ArrayList<>();
        estItems.add(compareCompilationBasis(platformParams, reportParams));
        estItems.add(compareEquipmentPrice(platformParams, reportParams));
        estItems.add(compareEstimate(platformParams, reportParams));
        result.put("${budgetEstimateReview}", joinWithIndex(estItems));

        // ---------- 财务评审 ----------
        List<String> finItems = new ArrayList<>();
        finItems.add(compareFinance(platformParams, reportParams));
        result.put("${financialReview}", joinWithIndex(finItems));

        // ---------- 通用顶层参数 ----------
        LocalDateTime createTime = reviewRelation.getCreateTime();
        result.put("${reportName}", buildReportName(reportParams));
        result.put("${projectCreateDate}", createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        result.put("${design_unit_name}", getStr(reportParams, "${design_unit_name}"));

        result.put("aiProjectId", aiProjectId);

        result.put("${collecting_info_desc}", buildCollectingInfoDesc(aiProjectId));

        return result;
    }

    // ==================================================================
    // 风资源评审
    // ==================================================================

    private String buildCollectingInfoDesc(Long aiProjectId) {
        StringBuilder info = new StringBuilder();
        info.append("风机机型资料");
        List<AiProjectFileRespDTO> listByProjectIdAndStage = aiProjectFileService.getListByProjectIdAndStage(aiProjectId, null);
        FileContent accept = findFileContent(listByProjectIdAndStage, "核准批复");
        if (Objects.nonNull(accept)) {
            info.append("、核准批复");
        }
        FileContent landUse = findFileContent(listByProjectIdAndStage, "用地预审批复");
        if (Objects.nonNull(landUse)) {
            info.append("、用地预审批复");
        }
        List<GeologyInfoGroupRespDTO> geologyInfoGroupRespDTOS = aiProjectGeologyInfoFileService.listGroupedByProject(aiProjectId);
        geologyInfoGroupRespDTOS.forEach(geologyInfoGroupRespDTO -> {
            if (!CollectionUtils.isEmpty(geologyInfoGroupRespDTO.getFileList())) {
                for (AiProjectGeologyInfoFile aiProjectGeologyInfoFile : geologyInfoGroupRespDTO.getFileList()) {
                    if (aiProjectGeologyInfoFile.getFileTypeTag().equals(GeologyFileTypeTagEnum.GEOLOGY_REPORT.getTag())) {
                        info.append("、地勘报告");
                    }
                    if (aiProjectGeologyInfoFile.getFileTypeTag().equals(GeologyFileTypeTagEnum.SITE_TERRAIN_MAP.getTag())) {
                        info.append("、地形图");
                    }
                }
            }
        });
        return info.toString();
    }


    /**
     * 测风塔轮毂高度风速风功率密度对比
     */
    private String compareWindTowerHubHeight(Map<String, Object> platform, Map<String, Object> report) {
        Map<String, double[]> pMap = parseTowerWind(platform);
        Map<String, double[]> rMap = parseTowerWind(report);
        if (pMap.isEmpty()) return "";

        String hubHeight = getStr(platform, "${hub_height}");
        List<String> parts = new ArrayList<>();

        for (Map.Entry<String, double[]> e : pMap.entrySet()) {
            String tower = e.getKey();
            double pSpeed = e.getValue()[0];
            double pPower = e.getValue()[1];

            String head = "#" + tower + "测风塔轮毂高度处" + hubHeight + "m的年平均风速为"
                    + pSpeed + "m/s，相应风功率密度为" + pPower + "W/m²";

            if (!rMap.containsKey(tower)) {
                parts.add("经平台测算，" + head + "；未在可研报告中找到该塔号数据，请复核输入数据。");
                continue;
            }
            double rSpeed = rMap.get(tower)[0];
            double rPower = rMap.get(tower)[1];
            double diff = Math.abs(pSpeed - rSpeed);

            String conclusion;
            if (diff == 0) conclusion = "与可研报告结论一致。";
            else if (diff <= 0.1) conclusion = "基本同意可研计算结果。";
            else if (diff < 0.2) conclusion = "存在一定偏差，建议复核。";
            else conclusion = "存在较大偏差，建议重新计算。";

            if (diff == 0) {
                parts.add("经平台测算，" + head + "，" + conclusion);
            } else {
                parts.add("经平台测算，" + head + "；可研报告给出的对应数值分别为"
                        + rSpeed + "m/s和" + rPower + "W/m²。" + conclusion);
            }
        }
        return String.join("", parts);
    }

    /**
     * 风功率密度等级对比
     */
    private String compareWindPowerLevel(Map<String, Object> platform, Map<String, Object> report) {
        String p = getStr(platform, "${windPowerLevel}");
        String r = getStr(report, "${windPowerLevel}");
        if (p.isEmpty() || r.isEmpty()) return "";

        String pn = p.replace("-", "").toUpperCase();
        String rn = r.replace("-", "").toUpperCase();

        StringBuilder sb = new StringBuilder("经平台测算，风电场风功率密度等级为").append(p).append("级");
        if (pn.equals(rn)) sb.append("，与可研报告结论一致。");
        else sb.append("；可研报告给出的值为").append(r).append("。存在偏差，建议复核。");
        return sb.toString();
    }

    /**
     * 空气密度对比
     */
    private String compareAirDensity(Map<String, Object> platform, Map<String, Object> report) {
        String p = getStr(platform, "${air_density}");
        String r = getStr(report, "${air_density}");
        if (p.isEmpty() || r.isEmpty()) return "";

        double pv = parseDoubleSafe(p);
        double rv = parseDoubleSafe(r);
        double diff = Math.abs(pv - rv);

        String height = getStr(platform, "${hub_height}");
        String desc = "经平台测算，场址区" + height + "m高度处的空气密度为"
                + p + "kg/m³；可研报告给出的对应数值为" + r + "kg/m³。";

        if (diff == 0) return desc + "与可研报告结论一致。";
        if (diff < 0.015) return desc + "基本同意可研计算结果。";
        if (diff < 0.03) return desc + "存在一定偏差，建议复核。";
        return desc + "存在较大偏差，建议重新计算。";
    }

    /**
     * 湍流对比
     */
    private String compareTurbulence(Map<String, Object> platform, Map<String, Object> report) {
        Map<String, Map<Integer, TurbulenceRow>> pMap =
                parseTurbulence(platform.get("${eachTierHeightTurbulenceTableList}"));
        Map<String, Map<Integer, TurbulenceRow>> rMap =
                parseTurbulence(report.get("${eachTierHeightTurbulenceTableList}"));

        if (pMap.isEmpty()) return "";

        List<String> parts = new ArrayList<>();

        for (Map.Entry<String, Map<Integer, TurbulenceRow>> towerEntry : pMap.entrySet()) {
            String tower = towerEntry.getKey();
            Map<Integer, TurbulenceRow> pH = towerEntry.getValue();
            Map<Integer, TurbulenceRow> rH = rMap.getOrDefault(tower, Collections.emptyMap());

            List<Integer> heights = new ArrayList<>(pH.keySet());
            heights.sort(Comparator.reverseOrder());

            List<Integer> commonHeights = new ArrayList<>();
            for (Integer h : heights) {
                if (rH.containsKey(h)) commonHeights.add(h);
            }
            if (commonHeights.isEmpty()) continue;

            StringBuilder pAvg = new StringBuilder();
            StringBuilder pRep = new StringBuilder();
            for (Integer h : commonHeights) {
                TurbulenceRow row = pH.get(h);
                pAvg.append(DF3.format(row.avgValue)).append("、");
                pRep.append(DF3.format(row.repValue)).append("、");
            }
            String pAvgStr = trimTrailing(pAvg.toString());
            String pRepStr = trimTrailing(pRep.toString());

            StringBuilder rAvg = new StringBuilder();
            StringBuilder rRep = new StringBuilder();
            for (Integer h : commonHeights) {
                TurbulenceRow row = rH.get(h);
                rAvg.append(DF3.format(row.avgValue)).append("、");
                rRep.append(DF3.format(row.repValue)).append("、");
            }
            String rAvgStr = trimTrailing(rAvg.toString());
            String rRepStr = trimTrailing(rRep.toString());

            int highest = commonHeights.get(0);
            String windSpeedLabel = extractWindSpeedLabel(pH.get(highest).windSpeedRange);

            String pIec = iecClass(pH.get(highest).repValue);
            String rIec = iecClass(rH.get(highest).repValue);

            String heightStr = joinHeights(commonHeights);

            String desc = "#" + tower + "测风塔" + heightStr + "m高度" + windSpeedLabel
                    + "风速区间平均湍流强度分别为" + pAvgStr + "，代表湍流强度分别为" + pRepStr
                    + "，根据IEC等级判定，#" + tower + "测风塔" + highest + "m高度处湍流强度为IEC "
                    + pIec + "类；可研报告给出的对应的平均湍流强度和代表湍流强度数值分别为"
                    + rAvgStr + "、" + rRepStr
                    + "，#" + tower + "测风塔" + highest + "m高度处湍流强度为IEC " + rIec + "类。";

            String conclusion;
            boolean sameTurbulence = pAvgStr.equals(rAvgStr) && pRepStr.equals(rRepStr);
            int gap = Math.abs(iecIndex(pIec) - iecIndex(rIec));

            if (sameTurbulence && pIec.equalsIgnoreCase(rIec)) {
                conclusion = "与可研报告结论一致。";
            } else if (pIec.equalsIgnoreCase(rIec)) {
                conclusion = "基本同意可研计算结果。";
            } else if (gap == 1) {
                conclusion = "存在一定偏差，建议复核。";
            } else {
                conclusion = "存在较大偏差，建议重新计算。";
            }

            parts.add("经平台测算，" + desc + conclusion);
        }
        return String.join("", parts);
    }

    /**
     * 风场类型对比
     */
    private String compareWindFarmType(Map<String, Object> platform, Map<String, Object> report) {
        String pSpeed = getStr(platform, "${50_year_maximum_wind_speed}");
        String rSpeed = getStr(report, "${50_year_maximum_wind_speed}");
        String pType = getStr(platform, "${wind_farm_type}");
        String rType = getStr(report, "${wind_farm_type}");

        if (pSpeed.isEmpty() && pType.isEmpty()) return "";
        if (rSpeed.isEmpty() && rType.isEmpty()) return "";

        StringBuilder compare = new StringBuilder("本工程场址区轮毂高度处标准空气密度下50年一遇最大风速为")
                .append(pSpeed).append("m/s");
        if (!pType.isEmpty()) compare.append("，属于").append(pType).append("风场");
        compare.append("；可研报告给出的对应数值为").append(rSpeed).append("m/s");
        if (!rType.isEmpty()) compare.append("、").append(rType).append("风场");
        compare.append("。");

        String conclusion;
        if (!pType.isEmpty() && !rType.isEmpty()) {
            String pRoman = extractRoman(pType);
            String rRoman = extractRoman(rType);
            conclusion = pRoman.equals(rRoman) ? "与可研报告结论一致。" : "存在一定偏差，建议复核。";
        } else {
            double diff = Math.abs(parseDoubleSafe(pSpeed) - parseDoubleSafe(rSpeed));
            if (diff == 0) conclusion = "与可研报告结论一致。";
            else if (diff <= 2) conclusion = "存在一定偏差，建议复核。";
            else conclusion = "存在较大偏差，建议重新计算。";
        }
        return "经平台测算，" + compare + conclusion;
    }

    /**
     * 风切变对比
     */
    private String compareWindShear(Map<String, Object> platform, Map<String, Object> report) {
        Map<String, Double> pMap = parseTowerValue(platform, "${combinedWindShear}");
        Map<String, Double> rMap = parseTowerValue(report, "${combinedWindShear}");
        if (pMap.isEmpty()) return "";

        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Double> e : pMap.entrySet()) {
            String tower = e.getKey();
            double pv = e.getValue();
            if (!rMap.containsKey(tower)) continue;
            double rv = rMap.get(tower);
            double diff = Math.abs(pv - rv);

            String conclusion;
            if (diff == 0) conclusion = "与可研报告结论一致。";
            else if (diff < 0.01) conclusion = "基本同意可研计算结果。";
            else if (diff < 0.02) conclusion = "存在一定偏差，建议复核。";
            else conclusion = "存在较大偏差，建议重新计算。";

            if (diff == 0) {
                parts.add("经平台测算，#" + tower + "测风塔综合风切变指数为" + pv
                        + "，与可研报告结论一致。");
            } else {
                parts.add("经平台测算，#" + tower + "测风塔综合风切变指数为" + pv
                        + "；可研报告给出的对应数值为" + rv + "。" + conclusion);
            }
        }
        return String.join("", parts);
    }

    // ==================================================================
    // 发电量评审
    // ==================================================================

    private String comparePowerGeneration(Map<String, Object> platform, Map<String, Object> report) {
        String pCount = getStr(platform, "${total_turbine_count}");
        String pCap = getStr(platform, "${rated_power}");
        String pHub = getStr(platform, "${hub_height}");
        String rCount = getStr(report, "${total_turbine_count}");
        String rCap = getStr(report, "${rated_power}");

        if (pCount.isEmpty() && pCap.isEmpty()) return "";

        StringBuilder sb = new StringBuilder("本工程安装").append(pCount)
                .append("台单机容量为").append(pCap).append("kW的风力发电机组，轮毂高度")
                .append(pHub).append("m，");

        boolean baseDiff = !pCount.equals(rCount) || !pCap.equals(rCap);
        if (baseDiff) {
            sb.append("与可研报告中的风机台数、单机容量不一致，请复核输入数据是否一致。");
        }

        String pYearPower = getStr(platform, "${projectSelectedDeviceYearPower}");
        String pHours = getStr(platform, "${projectSelectedDeviceFullLoadHours}");
        String rHours = getStr(report, "${projectSelectedDeviceFullLoadHours}");
        if (pYearPower.isEmpty() || pHours.isEmpty()) return sb.toString();

        String pHoursStr = "经平台测算，本项目年理论发电量为37177.93万kWh，平均尾流影响为5.0%，"
                + "按照综合折减73.65%（不含尾流折减），本工程年上网电量" + pYearPower
                + "万kWh，年等效满负荷小时数" + pHours + "h，容量系数0.271；";

        if (rHours.isEmpty()) return sb + pHoursStr + "基本同意可研计算结果。";

        String rHoursStr = "可研报告测算，本项目年理论发电量为37177.93万kWh，平均尾流影响为5.0%，"
                + "按照综合折减73.65%（不含尾流折减），本工程年上网电量" + pYearPower
                + "万kWh，年等效满负荷小时数" + rHours + "h，容量系数0.271。";

        double diff = Math.abs(parseDoubleSafe(pHours) - parseDoubleSafe(rHours));
        String conclusion;
        if (diff == 0) conclusion = "与可研报告结论一致。";
        else if (diff <= 100) conclusion = "基本同意可研计算结果。";
        else if (diff < 200) conclusion = "存在一定偏差，建议复核。";
        else conclusion = "存在较大偏差，建议重新计算。";

        return sb + pHoursStr + rHoursStr + conclusion;
    }


    //电气评审
    private String compareMainTransformerLine(Map<String, Object> platform, Map<String, Object> report) {
        String basis = hasAccessApproval(platform) ? "根据接入系统报告，" : "根据可研报告，";
        String voltage = getStr(platform, "${proposed_connected_rated_voltage_substation}");
        String wireType = getStr(platform, "${wire_type}");
        String currentOut = getStr(platform, "${current_outgoing_line_circuits}");
        String futureOut = getStr(platform, "${substation_future_outgoing_circuits}");
        String mainNum = getStr(platform, "${main_transformer_num}");
        String mainCap = getStr(platform, "${main_transformer_rated_capacity}");

        if (voltage.isEmpty() || wireType.isEmpty()) return "";

        String currentPart = currentOut.isEmpty() ? "，本期出线1回" : "，本期出线" + currentOut + "回";
        String futurePart = futureOut.isEmpty() ? "" : "，远期出线" + futureOut + "回";
        String mainPart = mainNum.isEmpty() ? "" : "。本工程升压站内规划安装" + mainNum + "台"
                + mainCap + "MVA的主变。";

        return basis + "本工程风电场升压站内" + voltage + "采用" + wireType + "方案"
                + currentPart + futurePart + mainPart + "基本同意可研设计方案。";
    }

    private String compareSvg(Map<String, Object> platform, Map<String, Object> report) {
        String svg = getStr(platform, "${svg_reactive_compensation_device}");
        String voltage = getStr(platform, "${collector_line_voltage}");
        if (svg.isEmpty()) return "";

        String basis = hasAccessApproval(platform) ? "根据接入系统报告，" : "根据可研报告，";
        return basis + "本工程每段" + voltage + "kV母线采用1组SVG型无功补偿装置，规格为"
                + svg + "。基本同意可研设计方案。";
    }

    private String compareMainTransformer(Map<String, Object> platform, Map<String, Object> report) {
        String num = getStr(report, "${main_transformer_num}");
        String type = getStr(report, "${main_transformer_type}");
        String cap = getStr(report, "${main_transformer_rated_capacity}");
        String model = getStr(report, "${main_transformer_model}");
        if (num.isEmpty() && type.isEmpty() && cap.isEmpty()) return "";

        double totalCap = parseDoubleSafe(num) * parseDoubleSafe(cap);
        double installCap = parseDoubleSafe(getStr(platform, "${projectSelectedDeviceInstallCapacity}"));
        String conclusion = "基本同意可研设计方案。";
        if (installCap > 0) {
            double dev = Math.abs(totalCap - installCap) / installCap;
            if (dev > 0.1) {
                conclusion = totalCap < installCap ? "主变容量过小，建议复核。" : "主变容量过大，建议复核。";
            }
        }

        return "可研报告中，本工程本期采用 " + num + "台" + type + "主变压器，容量分别为"
                + cap + "MVA，额定电压比：" + model + "。" + conclusion;
    }

    private String compareGis(Map<String, Object> platform, Map<String, Object> report) {
        String gisType = getStr(report, "${gis_type}");
        String gisModel = getStr(report, "${gis_model_information}");
        if (gisType.isEmpty() && gisModel.isEmpty()) return "";
        String voltage = getStr(report, "${proposed_connected_rated_voltage_substation}");
        return "可研报告中，本工程" + voltage + "配电装置采用" + gisType + "GIS，" + gisModel
                + "。基本同意可研设计方案。";
    }

    private String compareGroundingTransformer(Map<String, Object> platform, Map<String, Object> report) {
        String gModel = getStr(report, "${grounding_station_transformer_model}");
        String gVoltage = getStr(report, "${grounding_station_transformer_voltage}");
        String gQty = getStr(report, "${grounding_station_transformer_quantity}");
        String gRes = getStr(report, "${grounding_station_transformer_resistance}");
        String sModel = getStr(report, "${station_service_transformer}");
        if (gModel.isEmpty() && sModel.isEmpty()) return "";

        StringBuilder sb = new StringBuilder("可研报告中，本工程");
        if (!gModel.isEmpty()) {
            sb.append("35kV接地变兼站用采用").append(gQty).append("套 ").append(gModel)
                    .append("，").append(gVoltage).append("，接地电阻").append(gRes).append("。");
        }
        if (!sModel.isEmpty()) {
            sb.append("10kV站用变采用1套").append(sModel).append("。");
        }
        sb.append("基本同意可研设计方案。");
        return sb.toString();
    }

    private String compareBoxTransformer(Map<String, Object> platform, Map<String, Object> report) {
        String type = getStr(report, "${box_transformer_type}");
        String cap = getStr(report, "${box_transformer_capacity}");
        String high = getStr(report, "${high_voltage_side_configuration}");
        String low = getStr(report, "${low_voltage_side_configuration}");
        if (type.isEmpty() && cap.isEmpty()) return "";

        double boxCap = parseDoubleSafe(cap);
        double turbineCap = parseDoubleSafe(getStr(platform, "${rated_power}"));
        String conclusion = boxCap >= turbineCap ? "基本同意可研设计方案。"
                : "箱变容量小于风机容量，建议复核。";

        return "可研报告中，本工程机组升压箱变采用 " + type + "箱变，箱变容量为" + cap + "，"
                + high + low + conclusion;
    }

    private String compareStationBattery(Map<String, Object> platform, Map<String, Object> report) {
        String batteryQty = getStr(report, "${dc_battery_quantity_value}");
        String batteryUnit = getStr(report, "${dc_battery_unit_type}");
        String batteryDesc = getStr(report, "${configuration_groups_transformer_booster_station}");
        String upsQty = getStr(report, "${ups_power_quantity_value}");
        String upsUnit = getStr(report, "${ups_power_unit_type}");
        String upsModel = getStr(report, "${ups_power_model_specification}");

        if (batteryDesc.isEmpty() && upsModel.isEmpty()) return "";

        StringBuilder sb = new StringBuilder("可研报告中，本工程");
        if (!batteryDesc.isEmpty()) {
            sb.append("升压站设置").append(batteryQty).append(batteryUnit).append(batteryDesc).append("。");
        }
        if (!upsModel.isEmpty()) {
            sb.append("采用").append(upsQty).append(upsUnit).append("型号为").append(upsModel).append("。");
        }
        sb.append("基本同意可研设计方案。");
        return sb.toString();
    }

    private String compareLightningRod(Map<String, Object> platform, Map<String, Object> report) {
        String sCount = getStr(report, "${structure_lightning_rod_count}");
        String sHeight = getStr(report, "${structure_lightning_rod_height}");
        String iCount = getStr(report, "${standalone_lightning_rod_count}");
        String iHeight = getStr(report, "${standalone_lightning_rod_height}");
        if (sCount.isEmpty() && iCount.isEmpty()) return "";

        List<String> parts = new ArrayList<>();
        if (!sCount.isEmpty()) parts.add(sCount + "颗" + sHeight + "m高构架避雷针");
        if (!iCount.isEmpty()) parts.add(iCount + "颗" + iHeight + "m高独立避雷针");

        return "可研报告中，升压站考虑设置" + String.join("和", parts)
                + "联合作为防直击雷方案。基本同意可研设计方案。";
    }

    private String compareCommunicationPower(Map<String, Object> platform, Map<String, Object> report) {
        String desc = getStr(report, "${communication_power_supply_settings}");
        if (desc.isEmpty()) return "";
        return "可研报告中，本工程" + desc + "基本同意可研设计方案。";
    }

    private String compareCollectorLine(Map<String, Object> platform, Map<String, Object> report) {
        String voltage = getStr(platform, "${collector_line_voltage}");
        String loops = getStr(platform, "${circuits_collector_box_loops_desc}");
        String stationVoltage = getStr(platform, "${proposed_connected_rated_voltage_substation}");
        String method = getStr(platform, "${method_laying_collector_lines}");

        String pOverhead = getStr(platform, "${new_overhead_line_length}");
        String pDouble = getStr(platform, "${double_circuit_overhead_line_length}");
        String pSingle = getStr(platform, "${single_circuit_overhead_line_length}");
        String pCable = getStr(platform, "${buried_cable_length}");
        String rOverhead = getStr(report, "${new_overhead_line_length}");
        String rDouble = getStr(report, "${double_circuit_overhead_line_length}");
        String rSingle = getStr(report, "${single_circuit_overhead_line_length}");
        String rCable = getStr(report, "${buried_cable_length}");

        if (pOverhead.isEmpty() && pCable.isEmpty()) return "";

        String pDesc = buildCollectorLineDesc(pOverhead, pDouble, pSingle, pCable);
        String rDesc = buildCollectorLineDesc(rOverhead, rDouble, rSingle, rCable);

        double pTotal = parseDoubleSafe(pOverhead) + parseDoubleSafe(pCable);
        double rTotal = parseDoubleSafe(rOverhead) + parseDoubleSafe(rCable);
        double diff = Math.abs(pTotal - rTotal);
        String conclusion = diff <= 5 ? "基本同意设计方案" : "建议复核设计方案";

        return "本工程拟采用一机一变方式，经由箱变升压至" + voltage + "kV电压等级，经" + loops
                + "回" + voltage + "kV集电线路接入" + stationVoltage + "kV风电场升压站的"
                + voltage + "kV母线，本阶段集电线路拟采用" + method + "的敷设方案，按变截面方式设计。"
                + "经平台测算，" + pDesc + "可研报告中，" + rDesc + conclusion + "。";
    }

    // ==================================================================
    // 土建评审
    // ==================================================================

    private String compareTurbineFoundation(Map<String, Object> platform, Map<String, Object> report) {
        String pType = getStr(platform, "${wind_turbine_foundation_type}");
        String pDiameter = getStr(platform, "${bottom_diameter_fan_foundation}");
        String pBurial = getStr(platform, "${burial_depth_fan_foundation}");
        String rType = getStr(report, "${wind_turbine_foundation_type}");
        String rDiameter = getStr(report, "${bottom_diameter_fan_foundation}");
        String rBurial = getStr(report, "${burial_depth_fan_foundation}");
        if (pType.isEmpty() && pDiameter.isEmpty()) return "";

        String pDesc = buildFoundationDesc(platform, pType);
        String rDesc = buildFoundationDesc(report, rType);

        double dDev = Math.abs(parseDoubleSafe(pDiameter) - parseDoubleSafe(rDiameter));
        double bDev = Math.abs(parseDoubleSafe(pBurial) - parseDoubleSafe(rBurial));
        String conclusion;
        if (dDev <= 1 && bDev <= 1) conclusion = "基本同意可研设计方案";
        else if (dDev > 1) conclusion = "底板直径偏差较大，建议复核";
        else conclusion = "埋深偏差较大，建议复核";

        return "经平台测算，风机基础采用" + pDesc + "。可研报告测算采用" + rDesc + "。" + conclusion + "。";
    }

    private String compareEntranceRoad(Map<String, Object> platform, Map<String, Object> report) {
        String pLen = getStr(platform, "${length_entrance_road_booster_station}");
        String pSurf = getStr(platform, "${entrance_road_surface_width}");
        String pSub = getStr(platform, "${entrance_road_subgrade_width}");
        String rLen = getStr(report, "${length_entrance_road_booster_station}");
        if (pLen.isEmpty() && rLen.isEmpty()) return "";

        double p = parseDoubleSafe(pLen);
        double r = parseDoubleSafe(rLen);
        double dev = r == 0 ? 0 : Math.abs(p - r) / r;
        String conclusion;
        if (dev <= 0.2) conclusion = "同意设计方案";
        else if (dev < 0.5) conclusion = "基本同意设计方案";
        else conclusion = "道路长度偏差较大，建议复核设计方案";

        return "本工程进站道路按路面" + pSurf + "m，路基" + pSub
                + "m考虑。经平台测算，本工程新建进站道路长度" + pLen + "km。可研报告中，本工程进场道路新建进站道路长度"
                + rLen + "km。" + conclusion + "。";
    }

    private String compareInternalRoad(Map<String, Object> platform, Map<String, Object> report) {
        String pNew = getStr(platform, "${new_road_length}");
        String pPave = getStr(platform, "${pavement_width}");
        String pSub = getStr(platform, "${width_of_subgrade}");
        String rNew = getStr(report, "${new_road_length}");
        if (pNew.isEmpty() && rNew.isEmpty()) return "";

        double p = parseDoubleSafe(pNew);
        double r = parseDoubleSafe(rNew);
        double dev = r == 0 ? 0 : Math.abs(p - r) / r;
        String conclusion;
        if (dev <= 0.2) conclusion = "同意设计方案";
        else if (dev < 0.5) conclusion = "基本同意设计方案";
        else conclusion = "道路长度偏差较大，建议复核设计方案";

        return "本工程新建道路按路面" + pPave + "m，路基" + pSub
                + "m考虑。经平台测算，本工程新建场内道路长度" + pNew + "km。可研报告中，本工程场内道路新建道路长度"
                + rNew + "km。" + conclusion + "。";
    }

    // ==================================================================
    // 施工组织评审
    // ==================================================================

    private String compareLandArea(Map<String, Object> platform, Map<String, Object> report) {
        String perm = getStr(report, "${permanent_land_wind_farms}");
        String longTerm = getStr(report, "${long_term_leasing_wind_farms}");
        String temp = getStr(report, "${temporary_lease_wind_farm_land}");
        if (perm.isEmpty() && longTerm.isEmpty() && temp.isEmpty()) return "";

        return "本工程永久征地面积" + perm + "m²，长期征地面积" + longTerm + "m²，临时占地面积"
                + temp + "m²。基本同意设计方案。";
    }

    private String compareEarthwork(Map<String, Object> platform, Map<String, Object> report) {
        String dig = getStr(report, "${total_excavation}");
        String fill = getStr(report, "${total_backfill}");
        if (dig.isEmpty() && fill.isEmpty()) return "";

        double d = parseDoubleSafe(dig);
        double f = parseDoubleSafe(fill);
        String balance;
        if (d - f > 0) balance = "经土石方平衡，弃方量为" + DF2.format(d - f) + "m³";
        else if (d - f < 0) balance = "经土石方平衡，需购入土石方量" + DF2.format(f - d) + "m³";
        else balance = "场区土石方平衡";

        String wasteNum = getStr(report, "${waste_disposal_sites_num}");
        String wasteArea = getStr(report, "${waste_disposal_site_total_land_area}");
        String waste = wasteNum.isEmpty() ? "" : "弃渣场" + wasteNum + "个，面积为" + wasteArea + "m²。";

        return "可研报告中，本工程总开挖量" + dig + "m³，总回填量" + fill + "m³，" + balance + "。"
                + waste + "基本同意设计方案。";
    }

    /**
     * 从文件列表中查找指定 fileTypeTag 的文件识别内容
     *
     * @param listProjectFileResp 项目文件列表
     * @param fileTypeTag         文件类型标签，如 "环评批复"、"水保批复"
     * @return 匹配到的 FileContent，找不到返回 null
     */
    private FileContent findFileContent(List<AiProjectFileRespDTO> listProjectFileResp, String fileTypeTag) {
        if (listProjectFileResp == null || listProjectFileResp.isEmpty()) {
            return null;
        }
        for (AiProjectFileRespDTO dto : listProjectFileResp) {
            if (dto == null) continue;

            // fileTypeTag 匹配
            if (!fileTypeTag.equals(dto.getFileTypeTag())) continue;

            // fileUrlList 为空 -> 没有上传过该类型文件
            if (dto.getFileUrlList() == null || dto.getFileUrlList().isEmpty()) continue;

            // recognitionContent 为空 -> 没有识别内容
            if (dto.getRecognitionContent() == null) continue;

            return dto.getRecognitionContent();
        }
        return null;
    }

    /**
     * 判断是否有环评批复文件，并返回环评投资费用（万元）
     *
     * @return 费用字符串，如 "500.00"；没有环评批复返回 null
     */
    private String getEnvApprovalFee(Map<String, Object> params) {
        Long aiProjectId = (Long) params.get("${aiProjectId}");
        List<AiProjectFileRespDTO> listProjectFileResp =
                Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(aiProjectId, null))
                        .orElse(Collections.emptyList());

        FileContent content = findFileContent(listProjectFileResp, "环评批复");
        if (content == null) return null;

        // 取环保投资
        String fee = content.getEnvironmentalProtectionInvestment();
        return (fee == null || fee.trim().isEmpty()) ? null : fee.trim();
    }

    /**
     * 判断是否有水保批复文件，并返回水保投资费用（万元）
     * 水保费用 = 水土保持投资 + 水土保持补偿费
     *
     * @return 费用字符串，如 "123.70"；没有水保批复返回 null
     */
    private String getSwApprovalFee(Map<String, Object> params) {
        Long aiProjectId = (Long) params.get("${aiProjectId}");
        List<AiProjectFileRespDTO> listProjectFileResp =
                Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(aiProjectId, null))
                        .orElse(Collections.emptyList());

        FileContent content = findFileContent(listProjectFileResp, "水保批复");
        if (content == null) return null;

        // 水保投资 + 水土保持补偿费
        double total = 0;
        boolean hasValue = false;

        String investment = content.getWaterConservationInvestment();
        if (investment != null && !investment.trim().isEmpty()) {
            total += parseDoubleSafe(investment);
            hasValue = true;
        }

        String fee = content.getSoilWaterConservationFee();
        if (fee != null && !fee.trim().isEmpty()) {
            total += parseDoubleSafe(fee);
            hasValue = true;
        }

        return hasValue ? DF2.format(total) : null;
    }

    private String compareEnvironmental(Map<String, Object> platform, Map<String, Object> report) {
        // 1. 优先从批复文件取费用
        String envApprovalFee = getEnvApprovalFee(report);
        String swApprovalFee = getSwApprovalFee(report);

        // 2. 可研报告中的费用（兜底）
        String envReportFee = getStr(report, "${investment_amount_environmental_protection}");
        String swReportFee = getStr(report, "${investment_amount_soil_water_protection}");

        // 3. 最终费用：批复优先，可研兜底
        String envFee = envApprovalFee != null ? envApprovalFee : envReportFee;
        String swFee = swApprovalFee != null ? swApprovalFee : swReportFee;

        if (envFee.isEmpty() && swFee.isEmpty()) return "";

        // 4. 依据措辞
        String envBasis = envApprovalFee != null ? "依据环评批复文件，" : "根据环评报告，";
        String swBasis = swApprovalFee != null ? "依据水保批复文件，" : "根据水保报告，";

        StringBuilder sb = new StringBuilder();
        if (!envFee.isEmpty()) {
            sb.append(envBasis).append("本项目的环评措施费为").append(envFee).append("万元。");
        }
        if (!swFee.isEmpty()) {
            sb.append(swBasis).append("本项目的水保措施费为").append(swFee).append("万元。");
        }
        sb.append("基本同意可研报告环评、水保费用。");
        return sb.toString();
    }

    // ==================================================================
    // 概算评审
    // ==================================================================

    private String compareCompilationBasis(Map<String, Object> platform, Map<String, Object> report) {
        String cost = getStr(report, "${cost_standard}");
        String quota = getStr(report, "${quota_system}");
        String price = getStr(report, "${price_level}");
        if (cost.isEmpty() && quota.isEmpty() && price.isEmpty()) return "";

        List<String> parts = new ArrayList<>();
        if (!cost.isEmpty()) parts.add("费用标准采用" + cost);
        if (!quota.isEmpty()) parts.add("定额体系采用" + quota);
        if (!price.isEmpty()) parts.add("静态投资价格水平年为" + price);

        return "可研报告中，本次概算的编制原则及依据，" + String.join("，", parts) + "。同意可研方案。";
    }

    /**
     * 概算单价对比
     * 遍历所有"概算单价"变量，两个报告各自取值，逐个对比。
     * 偏差 > 10% 记为偏差较大。
     */
    private String compareEquipmentPrice(Map<String, Object> platform, Map<String, Object> report) {
        List<String> bigDev = new ArrayList<>();
        List<String> compared = new ArrayList<>();

        for (Map.Entry<String, String> entry : EQUIPMENT_PRICE_MAP.entrySet()) {
            String cnName = entry.getKey();
            String key = entry.getValue();

            String platformVal = getStr(platform, key);
            String reportVal = getStr(report, key);

            if (platformVal.isEmpty() || reportVal.isEmpty()) continue;

            double pv = parseDoubleSafe(platformVal);
            double rv = parseDoubleSafe(reportVal);
            if (rv == 0) continue;

            compared.add(cnName);

            double dev = Math.abs(pv - rv) / rv;
            if (dev > 0.1) {
                bigDev.add(cnName);
            }
        }

        if (compared.isEmpty()) return "";
        if (bigDev.isEmpty()) return "所有设备价格均在10%以内，基本同意价格水平。";

        return "部分设备如" + String.join("、", bigDev) + "与平台取费偏差较大，建议复核。";
    }

    private String compareEstimate(Map<String, Object> platform, Map<String, Object> report) {
        String pStatic = getStr(platform, "${static_investment}");
        String pDynamic = getStr(platform, "${dynamic_investment}");
        String pStaticKw = getStr(platform, "${static_investment_per_kw}");
        String pDynamicKw = getStr(platform, "${dynamic_investment_per_kw}");
        String rStatic = getStr(report, "${static_investment}");
        String rDynamic = getStr(report, "${dynamic_investment}");
        String rStaticKw = getStr(report, "${static_investment_per_kw}");
        String rDynamicKw = getStr(report, "${dynamic_investment_per_kw}");
        if (pStatic.isEmpty() && rStatic.isEmpty()) return "";

        double diff = Math.abs(parseDoubleSafe(pStaticKw) - parseDoubleSafe(rStaticKw));
        String conclusion = diff > 500 ? "建议复核概算投资水平。" : "基本同意概算投资水平。";

        return "经平台测算，本工程可研概算静态投资" + pStatic + "万元，单位千瓦静态投资" + pStaticKw
                + "元/kW；工程动态投资" + pDynamic + "万元，单位千瓦动态投资" + pDynamicKw
                + "元/kW。可研报告中，本工程可研概算静态投资" + rStatic + "万元，单位千瓦静态投资"
                + rStaticKw + "元/kW；工程动态投资" + rDynamic + "万元，单位千瓦动态投资"
                + rDynamicKw + "元/kW。" + conclusion;
    }

    // ==================================================================
    // 财务评审
    // ==================================================================

    private String compareFinance(Map<String, Object> platform, Map<String, Object> report) {
        String ratio = getStr(report, "${project_funding_ratio}");
        String tariff = getStr(report, "${net_electricity_price_including_value_added_tax}");
        String curtailSingle = getStr(report, "${curtailment_rate_single}");
        String curtailSeg = getStr(report, "${curtailment_rate_segmented}");
        String irr = getStr(report, "${equity_after_tax_internal_rate}");

        StringBuilder sb = new StringBuilder("资本金比例按 " + ratio + "%考虑。");
        if (!tariff.isEmpty()) sb.append("上网电价按照").append(tariff).append("元/kWh。");
        if (!curtailSingle.isEmpty()) sb.append("弃电率按照").append(curtailSingle).append("%考虑。");
        else if (!curtailSeg.isEmpty()) sb.append("弃电率按照").append(curtailSeg).append("考虑。");

        sb.append("经平台测算，本项目项目资本金内部收益率为")
                .append(getStr(platform, "${equity_after_tax_internal_rate}"))
                .append("；可研报告中，本项目项目资本金内部收益率为").append(irr)
                .append("。建议按调整后的投资概算进行重新分析财务效益。");
        return sb.toString();
    }

    // ==================================================================
    // 湍流数据结构与解析
    // ==================================================================

    public static class TurbulenceRow {
        String towerNo;
        int height;
        int isHubTier;
        double avgValue;
        double repValue;
        String windSpeedRange;
        double specificAvgValue;
    }

    /**
     * 解析 ${eachTierHeightTurbulenceTableList}
     * 返回：塔号 -> 高度 -> TurbulenceRow
     */
    public Map<String, Map<Integer, TurbulenceRow>> parseTurbulence(Object raw) {
        Map<String, Map<Integer, TurbulenceRow>> result = new LinkedHashMap<>();
        if (raw == null) return result;

        try {
            JsonNode root = MAPPER.readTree(raw.toString());
            if (!root.isArray()) return result;

            for (JsonNode table : root) {
                JsonNode dataList = table.get("dataList");
                if (dataList == null || !dataList.isArray()) continue;

                for (JsonNode row : dataList) {
                    TurbulenceRow tr = new TurbulenceRow();
                    tr.towerNo = row.path("windTowerSeq").asText("").replace("#", "").trim();
                    tr.height = row.path("tierHeight").asInt(0);
                    tr.isHubTier = row.path("isHubTier").asInt(0);
                    tr.avgValue = row.path("avgValue").asDouble(0);
                    tr.repValue = row.path("repValue").asDouble(0);
                    tr.windSpeedRange = row.path("specificWindSpeed").asText("").trim();
                    tr.specificAvgValue = row.path("specificAvgValue").asDouble(0);

                    if (tr.towerNo.isEmpty() || tr.height == 0) continue;

                    result.computeIfAbsent(tr.towerNo, k -> new LinkedHashMap<>())
                            .put(tr.height, tr);
                }
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    // ==================================================================
    // 通用工具
    // ==================================================================

    private String joinWithIndex(List<String> items) {
        List<String> nonEmpty = new ArrayList<>();
        for (String s : items) {
            if (s != null && !s.trim().isEmpty()) nonEmpty.add(s.trim());
        }
        if (nonEmpty.isEmpty()) return "";
        if (nonEmpty.size() == 1) return nonEmpty.get(0);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nonEmpty.size(); i++) {
            sb.append(i + 1).append("、").append(nonEmpty.get(i));
            if (i < nonEmpty.size() - 1) sb.append("\n");
        }
        return sb.toString();
    }

    private String getStr(Map<String, Object> params, String key) {
        if (params == null) return "";
        Object o = params.get(key);
        return o == null ? "" : o.toString().trim();
    }

    private double parseDoubleSafe(String s) {
        if (s == null || s.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(s.replaceAll("[^0-9.\\-]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private String trimTrailing(String s) {
        if (s == null) return "";
        return s.replaceAll("[、，,]+$", "");
    }

    private String buildReportName(Map<String, Object> params) {
        String name = getStr(params, "${project_name}");
        if (name.isEmpty()) return "";
        if (name.contains("可行性研究报告") || name.contains("报告")) return name;
        return name + "可行性研究报告";
    }

    private boolean hasAccessApproval(Map<String, Object> params) {
        Long aiProjectId = (Long) params.get("${aiProjectId}");
        List<AiProjectFileRespDTO> listProjectFileResp =
                Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(aiProjectId, null))
                        .orElse(Collections.emptyList());

        FileContent content = findFileContent(listProjectFileResp, "接入批复");
        if (content == null) return false;
        return true;
    }


    private String iecClass(double repValue) {
        if (repValue >= 0.16) return "A";
        if (repValue >= 0.14) return "B";
        return "C";
    }

    private int iecIndex(String iec) {
        if ("A".equalsIgnoreCase(iec)) return 1;
        if ("B".equalsIgnoreCase(iec)) return 2;
        if ("C".equalsIgnoreCase(iec)) return 3;
        return 0;
    }

    private String extractRoman(String s) {
        if (s == null) return "";
        Matcher m = Pattern.compile("[ⅠⅡⅢⅣⅤ]+").matcher(s);
        return m.find() ? m.group() : "";
    }

    private String extractWindSpeedLabel(String range) {
        if (range == null || range.isEmpty()) return "15m/s";
        Matcher m = Pattern.compile("(\\d+(?:\\.\\d+)?\\s*m/s)").matcher(range);
        return m.find() ? m.group(1).replaceAll("\\s+", "") : "15m/s";
    }

    private String joinHeights(List<Integer> heights) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < heights.size(); i++) {
            sb.append(heights.get(i));
            if (i < heights.size() - 1) sb.append("、");
        }
        return sb.toString();
    }

    private Map<String, double[]> parseTowerWind(Map<String, Object> params) {
        Map<String, double[]> map = new LinkedHashMap<>();
        Object noObj = params.get("${wind_tower_number}");
        Object spObj = params.get("${hubHeightRevisedAvgWindSpeedDesc}");
        Object pwObj = params.get("${hubHeightRevisedAvgWindPowerDesc}");
        if (noObj == null) return map;
        String[] nos = noObj.toString().split("[,，;；]");
        String[] sps = spObj == null ? new String[0] : spObj.toString().split("[,，;；]");
        String[] pws = pwObj == null ? new String[0] : pwObj.toString().split("[,，;；]");
        for (int i = 0; i < nos.length; i++) {
            String tower = nos[i].replace("#", "").trim();
            double sp = i < sps.length ? parseDoubleSafe(sps[i]) : 0;
            double pw = i < pws.length ? parseDoubleSafe(pws[i]) : 0;
            map.put(tower, new double[]{sp, pw});
        }
        return map;
    }

    private Map<String, Double> parseTowerValue(Map<String, Object> params, String key) {
        Map<String, Double> map = new LinkedHashMap<>();
        Object o = params.get(key);
        if (o == null) return map;
        String[] arr = o.toString().split("[,，;；]");
        for (String s : arr) {
            String[] kv = s.split("[:：]");
            if (kv.length == 2) {
                map.put(kv[0].replace("#", "").trim(), parseDoubleSafe(kv[1]));
            }
        }
        return map;
    }

    private String buildCollectorLineDesc(String overhead, String dbl, String single, String cable) {
        if (overhead.isEmpty() && cable.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        if (!overhead.isEmpty()) {
            sb.append("架空线路径总长度约为").append(overhead).append("km，");
            if (!dbl.isEmpty() && !single.isEmpty()) {
                sb.append("其中双回架空线路路径长约").append(dbl).append("km，单回架空线路路径长约")
                        .append(single).append("km，");
            }
        }
        if (!cable.isEmpty()) {
            sb.append("直埋电缆线路总长度约").append(cable).append("km，电缆段采用铝芯材质。");
        }
        return sb.toString();
    }

    private String buildFoundationDesc(Map<String, Object> p, String type) {
        StringBuilder sb = new StringBuilder(type).append("，");
        appendIfNotEmpty(sb, "底板直径", p, "${bottom_diameter_fan_foundation}", "m");
        appendIfNotEmpty(sb, "翼缘高度", p, "${flange_height_value}", "m");
        appendIfNotEmpty(sb, "上部台柱直径", p, "${upper_pedestal_column_radius}", "m");
        appendIfNotEmpty(sb, "台柱高度", p, "${pedestal_column_height}", "m");
        appendIfNotEmpty(sb, "基础埋深", p, "${burial_depth_fan_foundation}", "m");
        appendIfNotEmpty(sb, "单台风机基础开挖工程量为", p, "${turbine_foundation_excavation_volume}", "m³");
        appendIfNotEmpty(sb, "回填工程量为", p, "${turbine_foundation_backfill_volume}", "m³");
        appendIfNotEmpty(sb, "C15混凝土为", p, "${turbine_foundation_c15_concrete}", "m³");
        appendIfNotEmpty(sb, "C20混凝土为", p, "${turbine_foundation_c20_concrete}", "m³");
        appendIfNotEmpty(sb, "C40混凝土为", p, "${turbine_foundation_c40_concrete}", "m³");
        String result = trimTrailing(sb.toString());
        return result.replaceAll("，{2,}", "，");
    }

    private void appendIfNotEmpty(StringBuilder sb, String label, Map<String, Object> p, String key, String unit) {
        String v = getStr(p, key);
        if (!v.isEmpty()) sb.append(label).append(v).append(unit).append("，");
    }
}
