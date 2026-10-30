package com.green.cloud.ai.api.dto.req.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "上传报告请求DTO")
public class UploadReportReqDTO {

    /** AI项目ID */
    @NotNull(message = "aiProjectId 不能为空")
    @Schema(description = "AI项目ID")
    private Long aiProjectId;

    /** 报告大类，对应 ReportTypeEnum */
    @NotBlank(message = "reportType 不能为空")
    @Schema(description = "报告大类，对应 ReportTypeEnum")
    private String reportType;

    /** 文件名称 */
    @NotBlank(message = "fileName 不能为空")
    @Schema(description = "文件名称")
    private String fileName;

    /** 文件URL */
    @NotBlank(message = "fileUrl 不能为空")
    @Schema(description = "文件URL")
    private String fileUrl;

    /** 文件后缀 */
    @Schema(description = "文件后缀")
    private String fileSuffix;

    /** 文件大小（字节） */
    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;
}
