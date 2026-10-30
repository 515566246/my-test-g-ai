package com.green.cloud.ai.api.dto.req.configdata;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "适用阶段项")
public class StageItemDTO {

    @Schema(description = "阶段ID (作为新类型的parentId)", required = true, example = "1")
    private Long id;

    @Schema(description = "阶段名称", example = "项目立项")
    private String name;

    @Schema(description = "阶段标识", example = "project_init")
    private String stage;
}