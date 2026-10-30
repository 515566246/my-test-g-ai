package com.green.cloud.ai.service.sxreport.builder;

import com.green.cloud.ai.api.dto.req.ai.AccessSubstationPointDTO;
import com.green.cloud.ai.api.dto.req.ai.BoosterStationLocationDTO;
import com.green.cloud.ai.api.dto.req.ai.WindTurbinePointDTO;
import com.green.cloud.ai.entity.AiProject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * 接入距离描述 Builder
 * <p>
 * 分支逻辑：
 * <ul>
 *     <li>新建：升压站到接入站的直线距离 × 1.3（单位 km，保留 2 位小数）
 *         模板："本项目升压站距接入站{接入站名称}{距离}km。"</li>
 *     <li>改扩建：所有风机到改建升压站的最近距离（单位 km，保留 2 位小数）
 *         模板："本项目拟布机区域距{改建升压站名称}xxkm。"
 *         改建升压站名称无值时默认"已有升压站"</li>
 * </ul>
 */
@Slf4j
@Component
public class SxAccessDistanceBuilder {

    /** 升压站类型：新建 */
    private static final String TYPE_NEW = "新建";

    /** 直线距离放大系数 */
    private static final double FACTOR = 1.3;

    /** 地球半径（米） */
    private static final double EARTH_RADIUS_M = 6371393.0;

    /**
     * 构建接入距离描述
     *
     * @param project AI 项目
     * @param fs      可研参数 Map
     * @return 接入距离描述；缺数据时返回空字符串
     */
    public String build(AiProject project, Map<String, String> fs) {
        if (project == null || fs == null) {
            return "";
        }
        String type = nvl(fs.get("booster_station_construction_type"));
        String gridStationName = nvl(fs.get("grid_station_name"));

        if (type.contains(TYPE_NEW) && !gridStationName.isEmpty()) {
            // 新建：升压站 - 接入站 直线距离 × 1.3
            BigDecimal dist = calcStationToGridDistance(project);
            if (dist == null) {
                return "";
            }
            BigDecimal finalDist = dist.multiply(BigDecimal.valueOf(FACTOR))
                    .setScale(2, RoundingMode.HALF_UP);
            return String.format("本项目升压站距接入站%s%skm。",
                    gridStationName, finalDist.toPlainString());
        }

        // 改扩建：所有风机到站的最近距离
        String expandedName = nvl(fs.get("expanded_booster_station"));
        if (expandedName.isEmpty()) {
            expandedName = "已有升压站";
        }
        BigDecimal dist = calcTurbineToStationNearest(project);
        if (dist == null) {
            return "";
        }
        BigDecimal finalDist = dist.setScale(2, RoundingMode.HALF_UP);
        return String.format("本项目拟布机区域距%s%skm。",
                expandedName, finalDist.toPlainString());
    }

    /**
     * 计算升压站到接入站的直线距离（单位 km）
     * <p>
     * 升压站取 isBest=1 的位置；若无则取第一个。
     * 接入站取第一个。
     *
     * @param project AI 项目
     * @return 距离（km）；缺数据返回 null
     */
    private BigDecimal calcStationToGridDistance(AiProject project) {
        List<BoosterStationLocationDTO> boosters = project.getBoosterStationLocations();
        List<AccessSubstationPointDTO> accessPoints = project.getAccessSubstationPoints();
        if (boosters == null || boosters.isEmpty()
                || accessPoints == null || accessPoints.isEmpty()) {
            return null;
        }
        // 优先取 isBest=1
        BoosterStationLocationDTO best = null;
        for (BoosterStationLocationDTO b : boosters) {
            if (b == null) {
                continue;
            }
            if (best == null) {
                best = b;
            }
            if (b.getIsBest() != null && b.getIsBest() == 1) {
                best = b;
                break;
            }
        }
        if (best == null || best.getLng() == null || best.getLat() == null) {
            return null;
        }
        AccessSubstationPointDTO access = accessPoints.get(0);
        if (access == null || access.getLng() == null || access.getLat() == null) {
            return null;
        }
        double meters = haversine(
                best.getLng().doubleValue(), best.getLat().doubleValue(),
                access.getLng().doubleValue(), access.getLat().doubleValue());
        return BigDecimal.valueOf(meters / 1000.0);
    }

    /**
     * 计算所有风机点位到改建升压站的最近距离（单位 km）
     * <p>
     * 改建升压站位置从 AiProject.boosterStationLocations 取（若无则取风机中心点）。
     *
     * @param project AI 项目
     * @return 最近距离（km）；缺数据返回 null
     */
    private BigDecimal calcTurbineToStationNearest(AiProject project) {
        List<WindTurbinePointDTO> turbines = project.getWindTurbinePoints();
        List<BoosterStationLocationDTO> boosters = project.getBoosterStationLocations();
        if (turbines == null || turbines.isEmpty()) {
            return null;
        }
        // 改建站的参考点：优先 isBest=1，否则取第一个；都没有则用第一个风机
        BoosterStationLocationDTO ref = null;
        if (boosters != null) {
            for (BoosterStationLocationDTO b : boosters) {
                if (b == null || b.getLng() == null || b.getLat() == null) {
                    continue;
                }
                if (ref == null) {
                    ref = b;
                }
                if (b.getIsBest() != null && b.getIsBest() == 1) {
                    ref = b;
                    break;
                }
            }
        }
        if (ref == null) {
            // 兜底：用第一个风机
            WindTurbinePointDTO first = turbines.get(0);
            if (first == null || first.getLongitude() == null || first.getLatitude() == null) {
                return null;
            }
            ref = new BoosterStationLocationDTO()
                    .setLng(first.getLongitude())
                    .setLat(first.getLatitude());
        }

        double minMeters = Double.MAX_VALUE;
        for (WindTurbinePointDTO t : turbines) {
            if (t == null || t.getLongitude() == null || t.getLatitude() == null) {
                continue;
            }
            double m = haversine(
                    ref.getLng().doubleValue(), ref.getLat().doubleValue(),
                    t.getLongitude().doubleValue(), t.getLatitude().doubleValue());
            if (m < minMeters) {
                minMeters = m;
            }
        }
        if (minMeters == Double.MAX_VALUE) {
            return null;
        }
        return BigDecimal.valueOf(minMeters / 1000.0);
    }

    /**
     * Haversine 公式计算两点间球面距离（单位：米）
     *
     * @param lng1 经度1
     * @param lat1 纬度1
     * @param lng2 经度2
     * @param lat2 纬度2
     * @return 距离（米）
     */
    private double haversine(double lng1, double lat1, double lng2, double lat2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double deltaLat = radLat1 - radLat2;
        double deltaLng = Math.toRadians(lng1 - lng2);
        double a = Math.pow(Math.sin(deltaLat / 2), 2)
                + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(deltaLng / 2), 2);
        double c = 2 * Math.asin(Math.sqrt(a));
        return c * EARTH_RADIUS_M;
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