package com.green.cloud.ai.service.parse.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.resp.report.ParsedDataDTO;
import com.green.cloud.ai.service.parse.ReportParseResultHandler;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 项目建议书解析结果提取策略
 */
@Component
public class ProjectProposalParseHandler implements ReportParseResultHandler {

    private static final String[] TOTAL_CAPACITY_KEYS = {"totalCapacityMw", "total_capacity_mw", "totalCapacity"};
    private static final String[] CURRENT_CAPACITY_KEYS = {"currentCapacityMw", "current_capacity_mw", "currentCapacity"};
    private static final String[] UNIT_KEYS = {"declaringUnit", "declaring_unit", "declareUnit"};

    @Override
    public String supportReportType() {
        return "PROJECT_PROPOSAL";
    }

    @Override
    public ParsedDataDTO extract(String rawJson) throws Exception {
        JSONObject json = JSONUtil.parseObj(rawJson);
        Map<String, Object> parsedData = new LinkedHashMap<>();
        parsedData.put("proposalTitle", json.getStr("title", null));
        parsedData.put("proposalAbstract", json.getStr("abstract", null));
        return ParsedDataDTO.builder()
                .parsedData(parsedData)
                .totalCapacityMw(getSharedHandler().getBigDecimal(json, TOTAL_CAPACITY_KEYS))
                .currentCapacityMw(getSharedHandler().getBigDecimal(json, CURRENT_CAPACITY_KEYS))
                .declaringUnit(getSharedHandler().getStr(json, UNIT_KEYS))
                .build();
    }

    private FeasibilityStudyParseHandler getSharedHandler() {
        return new FeasibilityStudyParseHandler();
    }
}
