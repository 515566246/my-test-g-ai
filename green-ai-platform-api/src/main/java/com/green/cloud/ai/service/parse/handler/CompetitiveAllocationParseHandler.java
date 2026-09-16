package com.green.cloud.ai.service.parse.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.resp.report.ParsedDataDTO;
import com.green.cloud.ai.service.parse.ReportParseResultHandler;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 竞配申请文件解析结果提取策略
 * 提取各审查请示文件的通过状态清单
 */
@Component
public class CompetitiveAllocationParseHandler implements ReportParseResultHandler {

    private static final List<String> REVIEW_DOC_KEYS = Arrays.asList(
            "OVERBURDEN_MINERAL", "FORESTRY", "CULTURAL_RELIC", "MILITARY",
            "WATER_SOIL_CONSERVATION", "LAND_USE", "ENVIRONMENT",
            "EARLY_STAGE_WORK", "SAFETY", "LAND_NATURAL_RESOURCE");

    @Override
    public String supportReportType() {
        return "COMPETITIVE_ALLOCATION";
    }

    @Override
    public ParsedDataDTO extract(String rawJson) throws Exception {
        JSONObject json = JSONUtil.parseObj(rawJson);
        Map<String, Object> parsedData = new LinkedHashMap<>();
        Map<String, Object> reviewStatus = new LinkedHashMap<>();
        for (String key : REVIEW_DOC_KEYS) {
            Object status = json.get(key);
            if (status != null) {
                reviewStatus.put(key, status);
            }
        }
        parsedData.put("reviewStatus", reviewStatus);
        parsedData.put("missingDocs", REVIEW_DOC_KEYS.stream()
                .filter(key -> json.get(key) == null)
                .collect(Collectors.toList()));
        return ParsedDataDTO.builder()
                .parsedData(parsedData)
                .build();
    }
}
