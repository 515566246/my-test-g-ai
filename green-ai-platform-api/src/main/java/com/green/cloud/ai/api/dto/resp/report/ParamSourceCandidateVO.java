package com.green.cloud.ai.api.dto.resp.report;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 参数源候选列表项 VO
 * 候选条件：report_type = 可研报告 且 status = COMPLETED
 */
@Data
public class ParamSourceCandidateVO {
    private Long id;
    private String sourceType;
    private String fileName;
    private BigDecimal totalCapacityMw;
    private BigDecimal currentCapacityMw;
    private BigDecimal capitalFinancialRate;
    private Boolean isSelected;
    private Boolean hasAdjustedParams;
}
