package com.green.cloud.ai.service.param.split.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.service.param.split.ParamSplitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 示例拆分器：可研报告大参数 → 小参数
 * <p>
 * 仅系统生成可研场景使用，一次成型不重算。
 * <p>
 * 拆分规则：
 * 1. capitalFinancialRate → preTaxIrr + afterTaxIrr
 * 2. coordinate → coordinateCentroidLng + coordinateCentroidLat + coordinatePointCount
 */
@Slf4j
@Component
public class FeasibilityStudySplitter implements ParamSplitter {

    private static final String KEY_CAPITAL_RATE = "capitalFinancialRate";
    private static final String KEY_PRE_TAX = "preTaxIrr";
    private static final String KEY_AFTER_TAX = "afterTaxIrr";
    private static final String KEY_COORDINATE = "coordinate";
    private static final String KEY_CENTROID_LNG = "coordinateCentroidLng";
    private static final String KEY_CENTROID_LAT = "coordinateCentroidLat";
    private static final String KEY_POINT_COUNT = "coordinatePointCount";

    @Override
    public String supportReportType() {
        return "FEASIBILITY_STUDY";
    }

    @Override
    public Map<String, Object> split(Map<String, Object> sourceParams) {
        Map<String, Object> splitResult = new LinkedHashMap<>();
        if (sourceParams == null || sourceParams.isEmpty()) {
            return splitResult;
        }
        splitFinancialRate(sourceParams, splitResult);
        splitCoordinate(sourceParams, splitResult);
        appendCustomParams(sourceParams, splitResult);
        return splitResult;
    }

    /**
     * 财务内部收益率拆分：资本金财务内部收益率 → 税前 / 税后
     */
    private void splitFinancialRate(Map<String, Object> sourceParams, Map<String, Object> splitResult) {
        BigDecimal capitalRate = toBigDecimal(sourceParams.get(KEY_CAPITAL_RATE));
        if (capitalRate == null) {
            return;
        }
        splitResult.put(KEY_PRE_TAX, capitalRate);
        BigDecimal afterTax = capitalRate.multiply(BigDecimal.valueOf(0.85))
                .setScale(2, RoundingMode.HALF_UP);
        splitResult.put(KEY_AFTER_TAX, afterTax);
    }

    /**
     * 场区坐标拆分：多边形点集 → 中心点经纬度 + 点数
     */
    private void splitCoordinate(Map<String, Object> sourceParams, Map<String, Object> splitResult) {
        Object coordinate = sourceParams.get(KEY_COORDINATE);
        if (coordinate == null) {
            return;
        }
        try {
            JSONArray array = toJsonArray(coordinate);
            if (array == null || array.isEmpty()) {
                return;
            }
            double sumLng = 0D;
            double sumLat = 0D;
            int count = 0;
            for (Object obj : array) {
                if (!(obj instanceof JSONObject)) {
                    continue;
                }
                JSONObject point = (JSONObject) obj;
                BigDecimal lng = toBigDecimal(point.get("longitude"));
                BigDecimal lat = toBigDecimal(point.get("latitude"));
                if (lng == null || lat == null) {
                    continue;
                }
                sumLng += lng.doubleValue();
                sumLat += lat.doubleValue();
                count++;
            }
            if (count == 0) {
                return;
            }
            splitResult.put(KEY_CENTROID_LNG,
                    BigDecimal.valueOf(sumLng / count).setScale(6, RoundingMode.HALF_UP));
            splitResult.put(KEY_CENTROID_LAT,
                    BigDecimal.valueOf(sumLat / count).setScale(6, RoundingMode.HALF_UP));
            splitResult.put(KEY_POINT_COUNT, count);
        } catch (Exception e) {
            log.warn("[参数拆分] coordinate 拆分失败", e);
        }
    }

    private JSONArray toJsonArray(Object coordinate) {
        if (coordinate instanceof JSONArray) {
            return (JSONArray) coordinate;
        }
        if (coordinate instanceof String) {
            String text = ((String) coordinate).trim();
            if (text.isEmpty()) {
                return null;
            }
            return JSONUtil.parseArray(text);
        }
        return JSONUtil.parseArray(JSONUtil.toJsonStr(coordinate));
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void appendCustomParams(Map<String, Object> sourceParams, Map<String, Object> splitResult) {
        String projectName = sourceParams.get("${project_name}").toString();
        String windFarmName = sourceParams.get("${wind_farm_name}").toString();
        if (StrUtil.isEmpty(projectName) && StrUtil.isNotEmpty(windFarmName)) {
            splitResult.put("${project_name}", windFarmName);
        }
    }
}