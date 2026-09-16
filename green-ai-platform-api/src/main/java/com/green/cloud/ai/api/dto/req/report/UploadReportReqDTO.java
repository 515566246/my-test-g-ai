package com.green.cloud.ai.api.dto.req.report;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 用户上传报告请求 DTO
 */
@Data
public class UploadReportReqDTO {

    /** AI项目ID */
    @NotNull(message = "aiProjectId 不能为空")
    private Long aiProjectId;

    /** 报告大类，对应 ReportTypeEnum */
    @NotBlank(message = "reportType 不能为空")
    private String reportType;

    /** 文件名称 */
    @NotBlank(message = "fileName 不能为空")
    private String fileName;

    /** 文件URL */
    @NotBlank(message = "fileUrl 不能为空")
    private String fileUrl;

    /** 文件后缀 */
    private String fileSuffix;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 备注 */
    private String remark;
}
