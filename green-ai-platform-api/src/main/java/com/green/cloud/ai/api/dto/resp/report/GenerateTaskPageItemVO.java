package com.green.cloud.ai.api.dto.resp.report;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 生成任务分页列表项 VO
 */
@Data
public class GenerateTaskPageItemVO {

    /** 任务ID */
    private Long id;

    /** 任务编号 */
    private String taskNo;

    /** 生成类型（语义兼容 reportType） */
    private String generateType;

    /** AI项目ID */
    private Long aiProjectId;

    /** AI项目文件ID */
    private Long projectFileId;

    /** 任务状态 */
    private String status;

    /** 重试次数 */
    private Integer retryCount;

    /** 生成参数 JSON（含 formData + paramSourceReportId） */
    private String params;

    /** 结果文件列表 JSON */
    private String resultFileList;

    /** 错误信息 */
    private String errorMsg;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
