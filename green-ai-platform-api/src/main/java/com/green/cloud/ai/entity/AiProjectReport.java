package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * AI项目报告主表实体
 * 对应表 ai_project_report
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "ai_project_report", autoResultMap = true)
public class AiProjectReport extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** AI项目ID */
    private Long aiProjectId;

    /** 项目关联ID，仅系统生成的可研报告写入 */
    private Long projectRelationId;

    /** AI项目文件ID，仅流程生成写入 */
    private Long aiProjectFileId;

    /** 报告大类，对应 ReportTypeEnum */
    private String reportType;

    /** 报告来源：UPLOAD_PARSE-上传解析 / SYSTEM_GENERATE-系统生成，对应 ReportSourceTypeEnum */
    private String sourceType;

    /** 文件名称 */
    private String fileName;

    /** 文件URL */
    private String fileUrl;

    /** 文件后缀 */
    private String fileSuffix;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 统一业务状态，对应 ReportStatusEnum */
    private String status;

    /** 解析状态，对应 ReportParseStatusEnum */
    private String parseStatus;

    /** 解析任务ID */
    private String parseTaskId;

    /** 解析请求JSON */
    private String parseRequestJson;

    /** 三方回调原始JSON */
    private String parseResultJson;


    /** 解析失败原因 */
    private String parseErrorMsg;

    /** 总规划容量（MW） */
    private BigDecimal totalCapacityMw;

    /** 本期规划容量（MW） */
    private BigDecimal currentCapacityMw;

    /** 资本金财务内部收益率 */
    private BigDecimal capitalFinancialRate;

    /** 申报单位 */
    private String declaringUnit;

    /** 备注 */
    private String remark;

    /** 是否定稿，仅可研报告有意义，默认false */
    private Boolean isSelected;

    /** 本报告生成时引用的可研报告ID */
    private Long paramSourceReportId;

    /** 关联后评价ID(post_review.id) */
    private Long postReviewId;
}
