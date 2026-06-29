package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 升压站设计更新请求DTO（主表+子表一起提交）
 */
@Data
@Schema(description = "升压站设计更新请求")
public class DesignSubstationUpdateReqDTO {

    @Schema(description = "升压站主表ID", required = true)
    @NotNull(message = "升压站主表ID不能为空")
    private Long id;

    @Schema(description = "施工图纸文件集合")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> constructionFiles;

    @Schema(description = "升压站类型列表")
    @Valid
    private List<com.green.cloud.ai.api.dto.req.SubstationTypeItemDTO> substationTypes;

}