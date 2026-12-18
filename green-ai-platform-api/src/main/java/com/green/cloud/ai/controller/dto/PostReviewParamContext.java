package com.green.cloud.ai.controller.dto;

import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.*;
import com.green.cloud.product.basic.api.device.dto.resp.DeviceInfoRespDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 后评价参数上下文：装载第一阶段所有"准备数据"。
 * <p>后续每个参数的计算方法统一以本对象作为入参，不再重复查库。
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PostReviewParamContext", description = "后评价参数上下文")
public class PostReviewParamContext {

    // ---------- 解析后的标识 ----------
    @Schema(description = "陕西项目ID（ai_project.id）")
    private Long aiProjectId;

    @Schema(description = "可研报告ID（ai_project_report.id）")
    private Long aiReportId;

    @Schema(description = "五环可研项目ID（project_relation.report_project_id）")
    private Long reportProjectId;

    @Schema(description = "后评价ID（post_review.id）")
    private Long postReviewId;

    // ---------- 陕西项目 ----------
    @Schema(description = "陕西项目（ai_project）")
    private AiProject aiProject;

    // ---------- 可研报告 + 参数 ----------
    @Schema(description = "可研报告（ai_project_report）")
    private AiProjectReport aiReport;

    /**
     * 可研参数（parseResultJson 经 getAdjustedParams 解析后的 Map）。
     * <p>双 key 索引：原 key 与去 ${} 后的 plain key 都存在。
     */
    @Schema(description = "可研参数（key 同时支持 ${xxx} 与 xxx）")
    private Map<String, String> reportParams;

    // ---------- 后评价 ----------
    @Schema(description = "后评价主表")
    private PostReview postReview;

    @Schema(description = "风机设备列表（post_review_device）")
    private List<PostReviewDevice> devices;

    @Schema(description = "风机 SCADA 数据列表（post_review_device_scada_data）")
    private List<PostReviewDeviceScadaData> scadaDataList;

    @Schema(description = "场区月发电量列表（post_review_monthly_power_generation）")
    private List<PostReviewMonthlyPowerGeneration> monthlyPowerList;

    @Schema(description = "过程数据列表（post_report_device_process_data）")
    private List<PostReportDeviceProcessData> processDataList;

    // ---------- 机型库 ----------
    @Schema(description = "机型库基本信息（按 post_review.device_code 查询）")
    private DeviceInfoRespDTO deviceInfo;

    // ---------- 支持性文件 ----------
    /**
     * 支持性文件按 fileTypeTag 索引（重复 key 覆盖，取后到的）。
     */
    @Schema(description = "支持性文件，key = fileTypeTag")
    private Map<String, AiProjectFileRespDTO> supportFileMap;

    // ---------- 完整年区间（由场区月发电量 statMonth 推出） ----------
    @Schema(description = "全场统一完整年区间起点（含）")
    private LocalDate fullYearStart;

    @Schema(description = "全场统一完整年区间终点（含）")
    private LocalDate fullYearEnd;

    @Schema(description = "竣工结算总表列表（post_review_completion_settlement_report）")
    private List<PostReviewCompletionSettlementReport> completionSettlementReportList;

    @Schema(description = "项目资金投入对比列表（post_review_investment_comparison）")
    private List<PostReviewInvestmentComparison> investmentComparisonList;

    @Schema(description = "贷款合同明细列表（post_review_loan_info）")
    private List<PostReviewLoanInfo> loanInfoList;

    @Schema(description = "主要经营数据列表（post_review_main_operation_data）")
    private List<PostReviewMainOperationData> mainOperationDataList;
}