package com.green.cloud.ai.service.parse.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.resp.report.ParsedDataDTO;
import com.green.cloud.ai.service.parse.ReportParseResultHandler;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 风资源评估解析结果提取策略
 */
@Component
public class WindResourceAssessmentParseHandler implements ReportParseResultHandler {

    private static final String[] TOTAL_CAPACITY_KEYS = {"totalCapacityMw", "total_capacity_mw", "totalCapacity"};
    private static final String[] WIND_SPEED_KEYS = {"averageWindSpeed", "average_wind_speed", "windSpeed"};
    private static final String[] DENSITY_KEYS = {"airDensity", "air_density"};

    @Override
    public String supportReportType() {
        return "WIND_RESOURCE_ASSESSMENT";
    }

    @Override
    public ParsedDataDTO extract(String rawJson) throws Exception {
        JSONObject json = JSONUtil.parseObj(rawJson);
        Map<String, Object> parsedData = new LinkedHashMap<>();
        parsedData.put("averageWindSpeed", getNumber(json, WIND_SPEED_KEYS));
        parsedData.put("airDensity", getNumber(json, DENSITY_KEYS));
        parsedData.put("assessmentConclusion", json.getStr("conclusion", null));
        return ParsedDataDTO.builder()
                .parsedData(parsedData)
                .totalCapacityMw(getNumber(json, TOTAL_CAPACITY_KEYS))
                .build();
    }

    private BigDecimal getNumber(JSONObject json, String... keys) {
        for (String key : keys) {
            String value = json.getStr(key, null);
            if (value != null && !value.trim().isEmpty()) {
                try {
                    return new BigDecimal(value.trim());
                } catch (NumberFormatException ignore) {
                    // 非数字继续尝试下一个 key
                }
            }
        }
        return null;
    }
}
