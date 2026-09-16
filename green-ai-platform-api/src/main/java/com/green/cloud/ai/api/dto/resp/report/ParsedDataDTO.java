package com.green.cloud.ai.api.dto.resp.report;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 解析结果提取后的结构化数据 DTO
 */
@Data
@Builder
public class ParsedDataDTO {

    /** 提取后结构化 JSON（写入 parsed_data_json，可被后续编辑覆盖） */
    private Map<String, Object> parsedData;

    /** 总规划容量（MW） */
    private BigDecimal totalCapacityMw;

    /** 本期规划容量（MW） */
    private BigDecimal currentCapacityMw;

    /** 资本金财务内部收益率 */
    private BigDecimal capitalFinancialRate;

    /** 申报单位 */
    private String declaringUnit;
}
