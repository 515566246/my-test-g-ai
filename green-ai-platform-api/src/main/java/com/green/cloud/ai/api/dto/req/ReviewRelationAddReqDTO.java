package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("智能评审报告关联新增请求DTO")
public class ReviewRelationAddReqDTO {

    @NotNull(message = "陕西项目id不能为空")
    @ApiModelProperty("陕西项目id")
    private Long aiProjectId;

    @NotNull(message = "原报告id不能为空")
    @ApiModelProperty("原报告id")
    private Long originalProjectId;

    @NotNull(message = "智能评审项目id不能为空")
    @ApiModelProperty("智能评审项目id")
    private Long reviewProjectId;
}