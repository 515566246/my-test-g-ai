package com.green.cloud.det.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 风机基础主表响应DTO
 */
@Data
@Schema(description = "风机基础主表响应")
public class DesignTurbineFoundationMainRespDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "施工图纸文件集合")
    private String constructionFiles;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
