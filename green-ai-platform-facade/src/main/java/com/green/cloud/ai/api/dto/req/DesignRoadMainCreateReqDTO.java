package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 道路主表创建请求DTO
 */
@Data
@Schema(description = "道路主表创建请求")
public class DesignRoadMainCreateReqDTO {

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "施工图纸文件集合(JSON)")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> constructionFiles;

}
