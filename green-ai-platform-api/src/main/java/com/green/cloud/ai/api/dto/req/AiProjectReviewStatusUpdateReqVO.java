package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 项目审查状态更新请求
 */
@Data
public class AiProjectReviewStatusUpdateReqVO {

    @ApiModelProperty(value = "项目ID", required = true)
    @NotNull(message = "项目ID不能为空")
    private Long id;

    @ApiModelProperty(value = "审查阶段：initiation-立项审查 feasibility-可研审查 investment-投资决策审查", required = true)
    @NotNull(message = "审查阶段不能为空")
    private String reviewStage;

    @ApiModelProperty(value = "审查状态：0-待审核 1-审核通过 2-审核不通过", required = true)
    @NotNull(message = "审查状态不能为空")
    private Byte reviewStatus;
}
