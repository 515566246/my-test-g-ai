package com.green.cloud.ai.api.dto.resp.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 报告生成详情 VO
 * 数据来源：ai_file_generate_task（按 ai_project_file_id 关联取最近一次任务）
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportGenerateDetailVO {

    private String taskNo;

    private Map<String, Object> formFields;

    private Object parseResultJson;

    private List<CommonReportParamVO.ParamItemVO> paramList;

    private Object fileList;

    private Object resultFileList;

    private String generateStatus;

    private LocalDateTime generateTime;

    private LocalDateTime generatedTime;

    private String generateErrorMsg;

    private Long paramSourceReportId;
}
