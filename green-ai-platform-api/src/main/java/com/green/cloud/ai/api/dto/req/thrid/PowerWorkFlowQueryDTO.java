package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
public class PowerWorkFlowQueryDTO {

    /** 
     * 当前页码 (数字类型)
     */
    @NotNull(message = "当前页码不能为空")
    private Integer current;

    /** 
     * 每页条数 (数字类型)
     */
    @NotNull(message = "每页条数不能为空")
    private Integer size;

    /** 
     * 排除的流程定义 Key
     */
    @NotBlank(message = "排除的流程Key不能为空")
    private String excludeProcessDefinitionKey;
}