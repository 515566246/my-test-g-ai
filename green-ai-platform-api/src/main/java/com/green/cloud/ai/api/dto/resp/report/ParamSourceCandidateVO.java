package com.green.cloud.ai.api.dto.resp.report;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 参数源候选列表项 VO
 * 候选条件：report_type = 可研报告 且 status = COMPLETED
 */
@Data
public class ParamSourceCandidateVO {

    /** 报告ID */
    private Long id;

    /** 报告来源，对应 ReportSourceTypeEnum */
    private String sourceType;

    /** 文件名称 */
    private String fileName;

    /** 总规划容量（MW） */
    private BigDecimal totalCapacityMw;

    /** 本期规划容量（MW） */
    private BigDecimal currentCapacityMw;

    /** 资本金财务内部收益率 */
    private BigDecimal capitalFinancialRate;

    /** 是否定稿 */
    private Boolean isSelected;
}
