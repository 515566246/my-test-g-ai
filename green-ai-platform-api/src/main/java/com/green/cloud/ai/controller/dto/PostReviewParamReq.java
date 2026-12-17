package com.green.cloud.ai.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后评价参数上下文加载入参。
 * <p>四个 ID 至少传一个：aiReportId / aiProjectId / postReviewId / reportProjectId。
 * <p>优先级：aiReportId → postReviewId → reportProjectId → aiProjectId。
 */
@Data
@Schema(name = "PostReviewParamReq", description = "后评价参数上下文加载入参")
public class PostReviewParamReq {

    @Schema(description = "可研报告ID（ai_project_report.id）")
    private Long aiReportId;

    @Schema(description = "五环可研项目ID（project_relation.report_project_id）")
    private Long reportProjectId;

    @Schema(description = "后评价ID（post_review.id）")
    private Long postReviewId;

    @Schema(description = "陕西项目ID（ai_project.id）")
    private Long aiProjectId;
}