package com.green.cloud.ai.service.sxreport.builder;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 升压站描述 Builder
 * <p>
 * 分支逻辑：
 * <ul>
 *     <li>新建：新建 {电压}kV 升压站 1 座</li>
 *     <li>改扩建：扩建 {升压站名称}</li>
 * </ul>
 * 模板：{类型}，新增{电压}主变{台数}台，容量为{容量}MVA。
 * <p>
 * 数据源：可研参数
 * <ul>
 *     <li>${booster_station_construction_type} - 升压站类型（新建/改扩建）</li>
 *     <li>${proposed_connected_rated_voltage_substation} - 升压站额定电压</li>
 *     <li>${main_transformer_num} - 主变台数</li>
 *     <li>${main_transformer_rated_capacity} - 主变容量（MVA）</li>
 *     <li>${expanded_booster_station} - 改扩建升压站名称（仅改扩建时用）</li>
 * </ul>
 */
@Slf4j
@Component
public class SxBoosterStationBuilder {

    /** 升压站类型：新建 */
    private static final String TYPE_NEW = "新建";

    /**
     * 构建升压站描述
     *
     * @param fs 可研参数 Map
     * @return 升压站描述；关键参数缺失时返回空字符串
     */
    public String build(Map<String, String> fs) {
        if (fs == null) {
            return "";
        }
        String type = nvl(fs.get("booster_station_construction_type"));
        String voltage = nvl(fs.get("proposed_connected_rated_voltage_substation"));
        String mainNum = nvl(fs.get("main_transformer_num"));
        String mainCap = nvl(fs.get("main_transformer_rated_capacity"));
        if (type.isEmpty() && voltage.isEmpty()) {
            return "";
        }
        String typePart;
        if (type.contains(TYPE_NEW)) {
            typePart = "新建";
        } else {
            String expanded = nvl(fs.get("expanded_booster_station"));
            typePart = "扩建" + expanded;
        }
        return String.format("%s，新增%s主变%s台，容量为%sMVA。",
                typePart, voltage, mainNum, mainCap);
    }

    /**
     * 空值转空字符串
     *
     * @param s 原字符串
     * @return null 时返回 ""
     */
    private String nvl(String s) {
        return s == null ? "" : s;
    }
}