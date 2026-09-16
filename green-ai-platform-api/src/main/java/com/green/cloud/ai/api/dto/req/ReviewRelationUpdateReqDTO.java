package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("智能评审报告关联更新请求DTO")
public class ReviewRelationUpdateReqDTO {

    @NotNull(message = "主键ID不能为空")
    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("陕西项目id")
    private Long aiProjectId;

    @ApiModelProperty("原报告id")
    private Long originalProjectId;

    @ApiModelProperty("智能评审项目id")
    private Long reviewProjectId;
}