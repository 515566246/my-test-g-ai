package com.green.cloud.ai.api.dto.resp.report;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 报告生成详情 VO
 * 数据来源：ai_file_generate_task（按 ai_project_file_id 关联取最近一次任务）
 */
@Data
@Builder
public class ReportGenerateDetailVO {

    /** 生成任务编号（ai_file_generate_task.task_no） */
    private String taskNo;

    /** 创建表单数据（从 ai_file_generate_task.params 解析） */
    private Map<String, Object> formFields;

    /** 生成结果文件列表（解析自 task.resultFileList） */
    private Object resultFileList;

    /** 生成状态，对应 AiGenerateStatusEnum / ReportStatusEnum */
    private String generateStatus;

    /** 生成完成时间 */
    private LocalDateTime generatedTime;

    /** 生成错误信息 */
    private String generateErrorMsg;

    /** 本报告生成时引用的可研报告ID（来自 task.params 中的 paramSourceReportId） */
    private Long paramSourceReportId;

    /** 是否可终止计算 */
    private Boolean canTerminate;

    private Object fileList;

    /** 生成时间（取自任务回写时间） */
    private LocalDateTime generateTime;
}
