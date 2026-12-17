package com.green.cloud.ai.api.dto.req.report;

import com.green.cloud.ai.controller.dto.PostReviewParamReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 后评价参数计算入参。
 * <p>基础 4 个 ID 同 {@link PostReviewParamReq}；
 * <p>月发电量相关参数按 startMonth ~ endMonth 过滤，不传则取场区月发电量 stat_month 的 min/max。
 */
@Data
@Schema(name = "PostReviewParamCalcReq", description = "后评价参数计算入参")
public class PostReviewParamCalcReq {

    @Schema(description = "可研报告ID（ai_project_report.id）")
    private Long aiReportId;

    @Schema(description = "五环可研项目ID（project_relation.report_project_id）")
    private Long reportProjectId;

    @Schema(description = "后评价ID（post_review.id）")
    private Long postReviewId;

    @Schema(description = "陕西项目ID（ai_project.id）")
    private Long aiProjectId;

    @Schema(description = "场区月发电量统计开始年月（含），传月初日期；不传则取场区月发电量最小 stat_month")
    private LocalDate startMonth;

    @Schema(description = "场区月发电量统计结束年月（含），传月初日期；不传则取场区月发电量最大 stat_month")
    private LocalDate endMonth;
}