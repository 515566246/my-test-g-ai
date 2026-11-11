package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author: leigao
 * @Date: 2026/11/05
 * @Description:
 */
@Data
public class InvestDecisionCalReqDto {

    @Schema(description = "陕西项目id")
    @NotNull(message = "陕西项目id不能为空")
    private Long aiProjectId;

    @Schema(description = "引用的项目id")
    @NotNull(message = "引用的项目id不能为空")
    private Long fsProjectId;

    @Schema(description = "节点")
    @NotBlank(message = "节点不能为空")
    private String toNode;

    @Schema(description = "申请公司名称")
    @NotBlank(message = "申请公司名称不能为空")
    private String companyName;//默认用户的公司名称

    @Schema(description = "请求公司ID")
    @NotBlank(message = "请求公司ID不能为空")
    private String requestCompanyId;

    @Schema(description = "请求公司名称")
    @NotBlank(message = "请求公司名称不能为空")
    private String requestCompanyName;

    @Schema(description = "联系人")
    @NotBlank(message = "联系人不能为空")
    private String nickname;

    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    private String mobile;
}
