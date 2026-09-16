package com.green.cloud.ai.api.dto.req.report;

import com.green.cloud.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 报告统一分页请求 VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReportPageReqVO extends PageParam {

    /** AI项目ID（必填，所有查询强制过滤） */
    @NotNull(message = "aiProjectId 不能为空")
    private Long aiProjectId;

    /** 报告大类，对应 ReportTypeEnum */
    private String reportType;

    /** 报告来源，对应 ReportSourceTypeEnum：UPLOAD_PARSE / SYSTEM_GENERATE */
    private String sourceType;

    /** 统一业务状态，对应 ReportStatusEnum */
    private String status;

    /** 文件名称，模糊匹配 */
    private String fileName;
}
