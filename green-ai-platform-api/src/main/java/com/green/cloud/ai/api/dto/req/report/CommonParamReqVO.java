package com.green.cloud.ai.api.dto.req.report;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 可研报告公共参数获取请求 VO
 * 不做默认参数源，paramSourceReportId 必须由前端传入
 */
@Data
public class CommonParamReqVO {

    /** AI项目ID */
    @NotNull(message = "aiProjectId 不能为空")
    private Long aiProjectId;

    /** 参数源可研报告 ID（用户实时选择，必传） */
    @NotNull(message = "paramSourceReportId 不能为空")
    private Long paramSourceReportId;
}
