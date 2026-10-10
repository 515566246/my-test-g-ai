package com.green.cloud.ai.service.sxreport.builder;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 道路描述 Builder
 * <p>
 * 三段内容，长度为 0 或空则不显示该段：
 * <ul>
 *     <li>{新建场内道路长度} ${new_road_length}：新建场内道路长度约xxkm</li>
 *     <li>{扩建道路长度} ${road_reconstruction_length}：扩建道路长度约xxkm</li>
 *     <li>{新建进站道路长度} ${length_entrance_road_booster_station}：新建进站道路长度约xxkm</li>
 * </ul>
 * 模板：本项目{新建场内道路长度}{扩建道路长度}{新建进站道路长度}。
 */
@Slf4j
@Component
public class SxRoadBuilder {

    /**
     * 构建道路描述
     *
     * @param fs 可研参数 Map
     * @return 道路描述；三段全为 0 时返回空字符串
     */
    public String build(Map<String, String> fs) {
        if (fs == null) {
            return "";
        }
        String inner = nvl(fs.get("new_road_length"));
        String expand = nvl(fs.get("road_reconstruction_length"));
        String entrance = nvl(fs.get("length_entrance_road_booster_station"));
        StringBuilder sb = new StringBuilder("本项目");
        boolean any = false;
        if (isPositive(inner)) {
            sb.append("新建场内道路长度约").append(inner).append("km，");
            any = true;
        }
        if (isPositive(expand)) {
            sb.append("扩建道路长度约").append(expand).append("km，");
            any = true;
        }
        if (isPositive(entrance)) {
            sb.append("新建进站道路长度约").append(entrance).append("km，");
            any = true;
        }
        if (!any) {
            return "";
        }
        // 去掉末尾的逗号，替换为句号
        sb.setLength(sb.length() - 1);
        sb.append("。");
        return sb.toString();
    }

    /**
     * 判断字符串是否为正数
     *
     * @param s 字符串
     * @return true 表示非空且数值 > 0
     */
    private boolean isPositive(String s) {
        if (s == null || s.trim().isEmpty()) {
            return false;
        }
        try {
            return new BigDecimal(s.trim()).compareTo(BigDecimal.ZERO) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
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