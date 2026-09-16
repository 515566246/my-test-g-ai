package com.green.cloud.ai.service.parse;

import com.green.cloud.ai.api.dto.resp.report.ParsedDataDTO;

/**
 * 报告解析结果提取策略接口
 * 按 reportType 路由，从三方原始 JSON 中提取关键字段
 */
public interface ReportParseResultHandler {

    /**
     * 支持的报告大类编码，对应 ReportTypeEnum
     *
     * @return 报告大类编码
     */
    String supportReportType();

    /**
     * 从三方原始 JSON 中提取关键字段
     *
     * @param rawJson 三方回调原始 JSON
     * @return 提取后的结构化数据
     * @throws Exception 提取失败时抛出，由调用方统一置为 FAILED
     */
    ParsedDataDTO extract(String rawJson) throws Exception;
}
