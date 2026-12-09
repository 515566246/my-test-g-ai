package com.green.cloud.ai.service.sxreport.builder;

import com.green.cloud.ai.api.dto.req.ai.WindTurbinePointDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.service.sxreport.tian.TianDituQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * 项目地址 Builder
 * <p>
 * 输出格式：省+市+县区+乡镇，多乡镇用"、"连接。
 * <p>
 * 示例：陕西省咸阳市淳化县官庄镇、十里塬镇
 * <p>
 * 数据源：AiProject.windTurbinePoints（风机点位），逐点调天地图反查行政区划。
 */
@Slf4j
@Component
public class SxProjectAddressBuilder {

    @Resource
    private TianDituQueryService tianDituQueryService;

    /**
     * 构建"省+市+县区+乡镇"格式的地址
     *
     * @param project AI 项目
     * @return 地址字符串；无风机点位或全部反查失败时返回空字符串
     */
    public String buildProvinceCityDistrictTown(AiProject project) {
        return buildProvinceCityDistrictTown(project, null);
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

    public String buildProvinceCityDistrictTown(AiProject project, String userInput) {
        StringBuilder sb = new StringBuilder();
        if (project != null) {
            List<WindTurbinePointDTO> points = project.getWindTurbinePoints();
            if (points != null && !points.isEmpty()) {
                // 结构：省 -> 市 -> 区县 -> LinkedHashSet<乡镇>（保持顺序且去重）
                Map<String, Map<String, Map<String, LinkedHashSet<String>>>> tree = new LinkedHashMap<>();
                for (WindTurbinePointDTO p : points) {
                    if (p == null || p.getLongitude() == null || p.getLatitude() == null) {
                        continue;
                    }
                    TianDituQueryService.SxTianDituResult r =
                            tianDituQueryService.reverse(p.getLongitude(), p.getLatitude());
                    if (r == null) {
                        continue;
                    }
                    tree.computeIfAbsent(nvl(r.province), k -> new LinkedHashMap<>())
                            .computeIfAbsent(nvl(r.city), k -> new LinkedHashMap<>())
                            .computeIfAbsent(nvl(r.district), k -> new LinkedHashSet<>())
                            .add(nvl(r.town));
                }
                // 省、市只输出一次；同省市下多个县区用"、"连接；不同省市之间用"、"连接
                List<String> provinceCitySegments = new ArrayList<>();
                for (Map.Entry<String, Map<String, Map<String, LinkedHashSet<String>>>> pE : tree.entrySet()) {
                    for (Map.Entry<String, Map<String, LinkedHashSet<String>>> cE : pE.getValue().entrySet()) {
                        List<String> districtParts = new ArrayList<>();
                        for (Map.Entry<String, LinkedHashSet<String>> dE : cE.getValue().entrySet()) {
                            StringBuilder districtSb = new StringBuilder();
                            districtSb.append(dE.getKey());
                            List<String> towns = new ArrayList<>(dE.getValue());
                            towns.removeIf(String::isEmpty);
                            if (!towns.isEmpty()) {
                                districtSb.append(String.join("、", towns));
                            }
                            districtParts.add(districtSb.toString());
                        }
                        if (!districtParts.isEmpty()) {
                            provinceCitySegments.add(
                                    pE.getKey() + cE.getKey() + String.join("、", districtParts));
                        }
                    }
                }
                sb.append(String.join("、", provinceCitySegments));
            }
        }
        if (userInput != null && !userInput.trim().isEmpty()) {
            if (sb.length() > 0) {
                sb.append("、");
            }
            sb.append(userInput.trim());
        }
        return sb.toString();
    }

    public String buildDistrictTown(AiProject project) {
        if (project == null) {
            return "";
        }
        List<WindTurbinePointDTO> points = project.getWindTurbinePoints();
        if (points == null || points.isEmpty()) {
            return "";
        }
        // 结构：县区 -> LinkedHashSet<乡镇>（保持顺序且去重）
        Map<String, LinkedHashSet<String>> districtTownMap = new LinkedHashMap<>();
        for (WindTurbinePointDTO p : points) {
            if (p == null || p.getLongitude() == null || p.getLatitude() == null) {
                continue;
            }
            TianDituQueryService.SxTianDituResult r =
                    tianDituQueryService.reverse(p.getLongitude(), p.getLatitude());
            if (r == null) {
                continue;
            }
            String district = nvl(r.district);
            if (district.isEmpty()) {
                continue;
            }
            districtTownMap.computeIfAbsent(district, k -> new LinkedHashSet<>()).add(nvl(r.town));
        }
        List<String> segments = new ArrayList<>();
        for (Map.Entry<String, LinkedHashSet<String>> e : districtTownMap.entrySet()) {
            List<String> towns = new ArrayList<>(e.getValue());
            towns.removeIf(String::isEmpty);
            if (towns.isEmpty()) {
                segments.add(e.getKey());
            } else {
                segments.add(e.getKey() + String.join("、", towns));
            }
        }
        return String.join("、", segments);
    }
}