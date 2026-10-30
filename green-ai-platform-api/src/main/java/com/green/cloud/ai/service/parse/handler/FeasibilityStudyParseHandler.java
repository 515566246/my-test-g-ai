package com.green.cloud.ai.service.parse.handler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.resp.report.ParsedDataDTO;
import com.green.cloud.ai.service.parse.ReportParseResultHandler;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 可研报告解析结果提取策略
 */
@Component
public class FeasibilityStudyParseHandler implements ReportParseResultHandler {

    private static final String[] TOTAL_CAPACITY_KEYS = {"totalCapacityMw", "total_capacity_mw", "totalCapacity"};
    private static final String[] CURRENT_CAPACITY_KEYS = {"currentCapacityMw", "current_capacity_mw", "currentCapacity"};
    private static final String[] RATE_KEYS = {"capitalFinancialRate", "capital_financial_rate", "internalRateReturn"};
    private static final String[] UNIT_KEYS = {"declaringUnit", "declaring_unit", "declareUnit"};

    @Override
    public String supportReportType() {
        return "FEASIBILITY_STUDY";
    }

    @Override
    public ParsedDataDTO extract(String rawJson) throws Exception {
        JSONObject json = JSONUtil.parseObj(rawJson);
        Map<String, Object> parsedData = new LinkedHashMap<>();
        parsedData.put("reportSummary", json.getStr("summary", null));
        parsedData.put("rawKeys", json.keySet());
        return ParsedDataDTO.builder()
                .parsedData(parsedData)
                .totalCapacityMw(getBigDecimal(json, TOTAL_CAPACITY_KEYS))
                .currentCapacityMw(getBigDecimal(json, CURRENT_CAPACITY_KEYS))
                .capitalFinancialRate(getBigDecimal(json, RATE_KEYS))
                .declaringUnit(getStr(json, UNIT_KEYS))
                .build();
    }

    BigDecimal getBigDecimal(JSONObject json, String... keys) {
        for (String key : keys) {
            String value = json.getStr(key, null);
            if (StrUtil.isNotBlank(value)) {
                try {
                    return new BigDecimal(value.trim());
                } catch (NumberFormatException ignore) {
                    // 非数字继续尝试下一个 key
                }
            }
        }
        return null;
    }

    String getStr(JSONObject json, String... keys) {
        for (String key : keys) {
            String value = json.getStr(key, null);
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }
}
