package com.green.cloud.ai.api.dto.req.report;

import com.green.cloud.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 生成任务分页请求 VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GenerateTaskPageReqVO extends PageParam {

    /** AI项目ID */
    private Long aiProjectId;

    /** AI项目文件ID */
    private Long projectFileId;

    /** 生成类型（语义兼容 reportType） */
    private String generateType;

    /** 任务状态，对应 AiGenerateStatusEnum */
    private String status;
}
