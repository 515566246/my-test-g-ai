package com.green.cloud.ai.api.dto.req.report;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 触发报告生成请求 VO
 */
@Data
public class GenerateReportReqVO {

    /** AI项目ID */
    @NotNull(message = "aiProjectId 不能为空")
    private Long aiProjectId;

    /** 报告大类，对应 ReportTypeEnum */
    @NotBlank(message = "reportType 不能为空")
    private String reportType;

    /** 参数源可研报告 ID（ReportTypeMeta.needCommonParams=true 时必填） */
    private Long paramSourceReportId;

    /** 生成前表单数据（key 对应 schema 字段定义） */
    private Map<String, Object> formData;

    /** AI项目文件 ID（可空，流程内生成时传入复用，否则自动创建载体） */
    private Long aiProjectFileId;
}
