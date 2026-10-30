package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 作为回调 - 审批状态更新请求
 */
@Data
@Schema(description = "作为回调-审批状态更新请求")
public class ZwApprovalCallbackReqVO {

    @Schema(description = "AI项目ID", required = true, example = "100")
    @NotNull(message = "项目ID不能为空")
    private Long id;

    @Schema(description = "审批状态：APPROVED-审批通过 REJECTED-审批不通过", required = true, example = "APPROVED")
    @NotBlank(message = "审批状态不能为空")
    private String approvalStatus;
}