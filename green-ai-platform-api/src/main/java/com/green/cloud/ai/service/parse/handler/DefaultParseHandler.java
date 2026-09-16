package com.green.cloud.ai.service.parse.handler;

import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.resp.report.ParsedDataDTO;
import com.green.cloud.ai.service.parse.ReportParseResultHandler;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 默认解析结果提取策略
 * 未注册专属策略的报告类型使用，仅保存顶层摘要，原始 JSON 由主流程完整落库
 */
@Component
public class DefaultParseHandler implements ReportParseResultHandler {

    /** 工厂兜底用的注册 key */
    public static final String SUPPORT_KEY = "__DEFAULT__";

    @Override
    public String supportReportType() {
        return SUPPORT_KEY;
    }

    @Override
    public ParsedDataDTO extract(String rawJson) throws Exception {
        Map<String, Object> parsedData = new LinkedHashMap<>();
        parsedData.put("rawKeys", JSONUtil.parseObj(rawJson).keySet());
        return ParsedDataDTO.builder()
                .parsedData(parsedData)
                .build();
    }
}
