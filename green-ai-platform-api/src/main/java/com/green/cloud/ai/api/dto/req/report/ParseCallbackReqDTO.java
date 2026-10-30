package com.green.cloud.ai.api.dto.req.report;

import lombok.Data;

/**
 * 三方解析结果回调请求 DTO
 */
@Data
public class ParseCallbackReqDTO {

    /** 业务ID，即 ai_project_report.id */
    private Long reportId;

    /** 解析任务ID（三方返回） */
    private String parseTaskId;

    /** 解析状态：SUCCESS / FAILED */
    private String parseStatus;

    /** 三方原始 JSON（完整保存，不丢字段） */
    private String rawData;

    /** 失败原因 */
    private String errorMsg;
}
