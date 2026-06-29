package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 风机基础创建请求DTO（多个方案一起提交）
 */
@Data
@Schema(description = "风机基础创建请求")
public class DesignTurbineFoundationCreateReqDTO {

    @Schema(description = "项目ID", required = true)
    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @Schema(description = "风机基础方案列表", required = true)
    @NotEmpty(message = "风机基础方案不能为空")
    @Valid
    private List<com.green.cloud.ai.api.dto.req.TurbineFoundationItemDTO> turbineFoundationTypes;

}
