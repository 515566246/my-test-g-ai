package com.green.cloud.ai.api.dto.req.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 请示文件报告 - 参数组装请求 VO
 * <p>
 * 支持的字段：
 * <ul>
 *     <li>前端填写：项目总投资、对接政府部门、并网项目年份、投资方、请示文件类型</li>
 *     <li>前端传参：AI项目ID、可研报告项目ID（后端据此拉取可研参数）</li>
 * </ul>
 */
@Data
@Schema(name = "SxRequestDocumentParamReqVO", description = "请示文件-参数组装请求")
public class SxRequestDocumentParamReqVO {

    @Schema(description = "AI项目ID（陕西项目），用于查询风机点位、核查信息等", required = true, example = "1001")
    @NotNull(message = "AI项目ID不能为空")
    private Long aiProjectId;

    @Schema(description = "可研报告项目ID，用于拉取可研参数（如 project_name、projectSelectedDeviceInstallCapacity 等）", required = true, example = "2001")
    @NotNull(message = "可研报告项目ID不能为空")
    private Long reportProjectId;

    @Schema(description = "请示文件类型列表；N个类型则生成N份请示文件（其他参数相同，仅 ${SX_request_doc_type} 不同）",
            required = true, example = "[\"用地预审\",\"水土保持\",\"环评\"]")
    @NotEmpty(message = "请示文件类型列表不能为空")
    private List<String> requestDocTypes;

    @Schema(description = "项目总投资（单位：元）；前端填写优先；未填则取可研 ${total_investment_in_project}", example = "85000000")
    private BigDecimal totalInvestment;

    @Schema(description = "对接政府部门（如：陕西省自然资源厅、陕西省水利厅）", example = "陕西省自然资源厅")
    private String dockingDepartment;

    @Schema(description = "并网项目年份（如：2026）", example = "2026")
    private Integer gridYear;

    @Schema(description = "投资方；未填则默认\"陕西华电新能源发电有限公司\"", example = "陕西华电新能源发电有限公司")
    private String investor;
}