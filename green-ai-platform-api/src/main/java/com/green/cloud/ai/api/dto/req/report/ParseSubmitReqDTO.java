package com.green.cloud.ai.api.dto.req.report;

import lombok.Builder;
import lombok.Data;

/**
 * 三方解析提交请求 DTO
 */
@Data
@Builder
public class ParseSubmitReqDTO {

    /** 业务ID，即 ai_project_report.id，三方回调时原样带回 */
    private Long reportId;

    /** 报告大类，对应 ReportTypeEnum */
    private String reportType;

    /** 文件URL */
    private String fileUrl;

    /** 文件名称 */
    private String fileName;

    /** 解析结果回调地址 */
    private String callbackUrl;
}
