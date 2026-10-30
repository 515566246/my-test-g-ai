package com.green.cloud.ai.api.dto.req.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 立项申请报告 - 参数组装请求 VO
 * <p>
 * 字段来源：
 * <ul>
 *     <li>可研获取：项目名称、装机容量等（通过 reportProjectId 拉取）</li>
 *     <li>陕西项目获取：地垒类型、地貌特征、是否涉敏等（通过 aiProjectId 查询）</li>
 *     <li>前端填写：流程节点、前期工作安排、前期费用计划</li>
 * </ul>
 */
@Data
@Schema(name = "SxInitiationReportParamReqVO", description = "立项申请报告-参数组装请求")
public class SxInitiationReportParamReqVO {

    @Schema(description = "AI项目ID（陕西项目）", required = true, example = "1001")
    @NotNull(message = "AI项目ID不能为空")
    private Long aiProjectId;

    @Schema(description = "可研报告项目ID，用于拉取可研参数", required = true, example = "2001")
    @NotNull(message = "可研报告项目ID不能为空")
    private Long reportProjectId;

    @Schema(description = "申请公司ID", required = true, example = "2001")
    @NotNull(message = "申请公司ID不能为空")
    private Long applyCompanyId;

    @Schema(description = "申请公司名字", required = true, example = "2001")
    @NotBlank(message = "申请公司名字不能为空")
    private String applyCompanyName;

    @Schema(description = "请示公司ID", required = true, example = "2001")
    @NotNull(message = "请示公司ID不能为空")
    private Long requestCompanyId;

    @Schema(description = "请示公司名字", required = true, example = "2001")
    @NotBlank(message = "请示公司名字不能为空")
    private String requestCompanyName;

    @Schema(description = "流程节点，用于区分公司意见/具体意见/附件内容。可选值：to新能源公司、to陕西公司、to集团",
            required = true, example = "to陕西公司",
            allowableValues = {"to新能源公司", "to陕西公司", "to集团"})
    @NotBlank(message = "流程节点不能为空")
    private String toNode;

    @Schema(description = "计划取得项目核准时间（前端填写，如：2026年11月）", example = "2026年11月")
    private String planApprovalTime;

    @Schema(description = "计划取得可研审查意见时间（前端填写，如：2026年12月）", example = "2026年12月")
    private String planFeasibilityTime;

    @Schema(description = "计划完成投资决策时间（前端填写，如：2027年3月）", example = "2027年3月")
    private String planInvestmentDecisionTime;

    @Schema(description = "拟申请前期费（单位：万元）", example = "500.00")
    private BigDecimal applyEarlyCost;

    @Schema(description = "本年预计发生前期费（单位：万元）", example = "300.00")
    private BigDecimal thisYearEarlyCost;

    @Schema(description = "联系人名字；前端传则覆盖后端登录用户昵称", example = "张三")
    private String contactName;
    @Schema(description = "联系人电话；前端传则覆盖后端登录用户手机号", example = "13800138000")
    private String contactPhone;
}