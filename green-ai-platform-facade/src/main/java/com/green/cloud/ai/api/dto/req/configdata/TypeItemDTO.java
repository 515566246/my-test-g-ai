package com.green.cloud.ai.api.dto.req.configdata;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "类型名称项")
public class TypeItemDTO {

    @Schema(description = "类型名称", required = true, example = "技术方案")
    private String name;

    @Schema(description = "显示详细名称", example = "风电项目技术方案")
    private String detailName;

    @Schema(description = "排序号", example = "10")
    private Integer sortOrder;
}