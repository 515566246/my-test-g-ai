package com.green.cloud.ai.api.dto.resp.report;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 可研报告公共参数 VO
 * 一次请求只走一个 provider，不合并两个来源
 */
@Data
@Builder
public class CommonReportParamVO {

    /** 参数源报告ID */
    private Long sourceReportId;

    /** 参数来源类型，对应 ReportSourceTypeEnum：UPLOAD_PARSE / SYSTEM_GENERATE */
    private String sourceType;

    /** 总规划容量（MW） */
    private BigDecimal totalCapacityMw;

    /** 本期规划容量（MW） */
    private BigDecimal currentCapacityMw;

    /** 资本金财务内部收益率 */
    private BigDecimal capitalFinancialRate;
    /** 资本金财务内部收益率 */
    private String declaringUnit;

    /** 其他公共参数 */
    private Map<String, Object> extraParams;

    /** 原始参数列表，便于前端展示 */
    @Builder.Default
    private List<ParamItemVO> rawParams = new ArrayList<>();

    /**
     * 原始参数条目
     */
    @Data
    @Builder
    public static class ParamItemVO {

        /** 参数名 */
        private String paramName;

        /** 参数值 */
        private String paramValue;
    }
}
