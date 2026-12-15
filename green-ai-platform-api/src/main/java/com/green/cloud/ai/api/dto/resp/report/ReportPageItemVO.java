package com.green.cloud.ai.api.dto.resp.report;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 报告统一分页列表项 VO
 * 通用字段 + 通用业务字段 + 按 ReportTypeMeta.listColumns 动态组装的 extraFields
 */
@Data
public class ReportPageItemVO {

    // ==================== 通用字段 ====================

    /** 报告ID */
    private Long id;

    /** 报告大类编码，对应 ReportTypeEnum */
    private String reportType;

    /** 报告大类中文名 */
    private String reportTypeDesc;

    /** 报告来源编码，对应 ReportSourceTypeEnum */
    private String sourceType;

    /** 报告来源中文名 */
    private String sourceTypeDesc;

    /** 统一业务状态编码，对应 ReportStatusEnum */
    private String status;

    /** 统一业务状态中文名 */
    private String statusDesc;

    /** 文件名称 */
    private String fileName;

    /** 文件URL */
    private String fileUrl;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    // ==================== 通用业务字段 ====================

    /** 总规划容量（MW） */
    private BigDecimal totalCapacityMw;

    /** 本期规划容量（MW） */
    private BigDecimal currentCapacityMw;

    /** 资本金财务内部收益率 */
    private BigDecimal capitalFinancialRate;

    /** 申报单位 */
    private String declaringUnit;

    // ==================== 动态字段 ====================

    /** 按 ReportTypeMeta.listColumns 动态填充的扩展字段 */
    private Map<String, Object> extraFields;

    private Long projectRelationId;
    private Long reportProjectId;
    private String reportProjectCode;
    private String reportProjectName;

    // ========== 创建来源（来自 project_relation.create_type） ==========
    // 0-智能选址 1-界面创建 2-手动上传关联 3-智能评审
    private Integer createType;
    private String createTypeDesc;

    // ========== 可研计算状态（来自 project_relation.report_project_status） ==========
    // 注意：与报告生成状态 status 区分，status 是报告生成/解析状态
    private Integer reportProjectStatus;
    private String reportProjectStatusDesc;

    // 别名，语义更清晰，前端展示"可研计算状态"使用这两个字段
    private Integer calculationStatus;
    private String calculationStatusDesc;

    private String statusType;

    /**
     * 前端展示状态值，根据 statusType 取 status 或 calculationStatus
     */
    private String displayStatus;

    /**
     * 前端展示状态描述
     */
    private String displayStatusDesc;

    /** 关联后评价ID(post_review.id) */
    private Long postReviewId;
}
