package com.green.cloud.ai.api.dto.resp.report;

import lombok.Builder;
import lombok.Data;

/**
 * 报告统一详情 VO
 * 按 sourceType 返回对应 detail，另一个置 null
 */
@Data
@Builder
public class ReportDetailVO {

    /** 报告ID */
    private Long reportId;

    /** 报告大类编码，对应 ReportTypeEnum */
    private String reportType;

    /** 报告来源编码，对应 ReportSourceTypeEnum */
    private String sourceType;

    /** 详情类型：GENERATED-系统生成 / UPLOADED-上传解析 */
    private String detailType;

    /** 生成详情（仅 detailType=GENERATED 时返回） */
    private ReportGenerateDetailVO generateDetail;

    /** 上传解析详情（仅 detailType=UPLOADED 时返回） */
    private ReportUploadDetailVO uploadDetail;

    /** 是否可终止计算 */
    private Boolean canTerminate;

    /** 是否可编辑 */
    private Boolean canEdit;
}
