package com.green.cloud.ai.api.dto.resp.report;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报告上传解析详情 VO
 */
@Data
@Builder
public class ReportUploadDetailVO {

    /** 三方回调原始 JSON */
    private Object parseResultJson;

    /** 提取后结构化 JSON，可编辑 */
    private Object parsedDataJson;

    /** 解析状态，对应 ReportParseStatusEnum */
    private String parseStatus;

    /** 解析时间（暂取 updateTime，解析时间字段后续扩展） */
    private LocalDateTime parseTime;

    /** 解析失败原因 */
    private String parseErrorMsg;

    /** 文件URL */
    private String fileUrl;

    /** 文件名称 */
    private String fileName;

    /** 备注 */
    private String remark;
}
