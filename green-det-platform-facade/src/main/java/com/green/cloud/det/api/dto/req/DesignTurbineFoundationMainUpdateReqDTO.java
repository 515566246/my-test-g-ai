package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 风机基础主表更新请求DTO
 */
@Data
@Schema(description = "风机基础主表更新请求")
public class DesignTurbineFoundationMainUpdateReqDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "施工图纸文件集合(JSON)")
    private String constructionFiles;

}
