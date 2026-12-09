package com.green.cloud.ai.api.dto.req.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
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

    @Schema(description = "aiProjectReport 表的主键id 传入的是可研报告项目ID，用于拉取可研参数（如 project_name、projectSelectedDeviceInstallCapacity 等）", required = true, example = "2001")
    @NotNull(message = "可研报告项目ID不能为空")
    private Long aiProjectReportId;


    @Schema(description = "请示文件类型列表；N个元素则生成N份请示文件（其他参数相同，仅 ${SX_request_doc_type} 与 ${SX_request_doc_content} 不同）",
            required = true)
    @NotEmpty(message = "请示文件类型列表不能为空")
    @Valid
    private List<RequestDocTypeItem> requestDocTypes;
    @Schema(description = "联系人名字；前端传则覆盖后端登录用户昵称", example = "张三")
    private String contactName;
    @Schema(description = "联系人电话；前端传则覆盖后端登录用户手机号", example = "13800138000")
    private String contactPhone;
    @Schema(description = "装机容量（万kW）；前端传则覆盖可研推算值", example = "10")
    private BigDecimal projectCapacity;
    @Schema(description = "项目选址类型（简写/详细），对应 ${SX_site_selection_type}", example = "详细")
    private String siteSelectionType;
    @Schema(description = "项目选址内容，对应 ${SX_project_detailed_address}；前端传则覆盖自动生成值",
            example = "陕西省榆林市榆阳区...。申请用地面积（约300亩），涉及风机点位10个。")
    private String siteSelectionContent;
    @Schema(description = "落款日期，对应 ${SX_sign_date}；未填默认当天", example = "2026-10-29")
    private LocalDate signDate;

    @Schema(description = "项目总投资（单位：元）；前端填写优先；未填则取可研 ${total_investment_in_project}", example = "85000000")
    private BigDecimal totalInvestment;

    @Schema(description = "对接政府部门（如：陕西省自然资源厅、陕西省水利厅）", example = "陕西省自然资源厅")
    private String dockingDepartment;

    @Schema(description = "并网项目年份（如：2026）", example = "2026")
    private Integer gridYear;

    @Schema(description = "投资方；未填则默认\"陕西华电新能源发电有限公司\"", example = "陕西华电新能源发电有限公司")
    private String investor;

    @Data
    @Schema(name = "SxRequestDocumentParamReqVO.RequestDocTypeItem", description = "请示文件类型项")
    public static class RequestDocTypeItem {
        @Schema(description = "请示文件类型，对应 ${SX_request_doc_type}", required = true, example = "文物审查请示")
        @NotBlank(message = "请示文件类型不能为空")
        private String type;
        @Schema(description = "请示文件内容，对应 ${SX_request_doc_content}", example = "用地预审")
        private String content;
    }

    @Schema(description = "项目地址（用户输入，追加到平台计算结果末尾，用顿号连接）", example = "宜君县太安镇")
    private String projectAddress;
}