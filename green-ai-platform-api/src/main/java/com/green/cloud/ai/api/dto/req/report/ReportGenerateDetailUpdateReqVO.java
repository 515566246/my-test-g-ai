package com.green.cloud.ai.api.dto.req.report;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 生成详情编辑保存请求 VO
 */
@Data
public class ReportGenerateDetailUpdateReqVO {

    /** 报告ID */
    @NotNull(message = "报告ID不能为空")
    private Long reportId;

    /** 文件名称 */
    private String fileName;

    /** 创建表单数据（合并写入 ai_project_report.parse_request_json） */
    private Map<String, Object> formFields;

    /** 备注 */
    private String remark;

    private Long aiProjectId;

    /** 允许编辑的业务字段白名单：declaringUnit / fileName 等业务属性，不含生成结果文件与生成状态 */
    private Map<String, Object> businessFields;
}
