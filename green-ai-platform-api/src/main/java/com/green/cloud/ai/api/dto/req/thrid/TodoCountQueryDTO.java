package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 个人待办数量查询内部入参 DTO
 */
@Data
public class TodoCountQueryDTO {

    /** 用户ID */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    /** 排除的流程定义 Key */
    @NotBlank(message = "排除的流程Key不能为空")
    private String excludeProcessDefinitionKey;
}