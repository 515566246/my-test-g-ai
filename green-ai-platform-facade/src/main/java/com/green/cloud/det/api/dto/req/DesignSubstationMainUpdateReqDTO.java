package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 升压站主表更新请求DTO
 */
@Data
@Schema(description = "升压站主表更新请求")
public class DesignSubstationMainUpdateReqDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "施工图纸文件集合")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> constructionFiles;

}
