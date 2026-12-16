package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author: leigao
 * @Date: 2026/11/05
 * @Description:
 */
@Data
public class CommitmentCalReqDto {

    @Schema(description = "陕西项目id")
    @NotNull(message = "陕西项目id不能为空")
    private Long aiProjectId;

    @Schema(description = "引用的项目id")
    @NotNull(message = "引用的项目id不能为空")
    private Long fsProjectId;

    @Schema(description = "建设公司名称。用户调整后的责任单位，优先于当前用户所属公司")
    private String constructProjectName;

    @Schema(description = "当前用户所属公司。建设公司未填时，作为责任单位默认值")
    private String companyName;

}
