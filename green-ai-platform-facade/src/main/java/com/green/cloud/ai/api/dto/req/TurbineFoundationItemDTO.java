package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 风机基础方案项DTO
 */
@Data
@Schema(description = "风机基础方案项DTO")
public class TurbineFoundationItemDTO {

    @Schema(description = "主键ID（更新时必填）")
    private Long id;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "方案名称，如\"基础方案1\"、\"7.5MW风机基础\"", required = true)
    @NotBlank(message = "方案名称不能为空")
    private String schemeName;

    @Schema(description = "方案排序序号", required = true)
    @NotNull(message = "方案排序序号不能为空")
    private Integer schemeOrder;



    @Schema(description = "土石方情况：ROCK-岩质 SOIL-土质")
    private String soilCondition;

    @Schema(description = "关键数据(JSON)")
    private com.green.cloud.ai.api.dto.req.KeyDataDTO keyData;


    @Schema(description = "土石方总量str")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;


    @Schema(description = "文件集合(JSON)")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> turbineFiles;

    @Schema(description = "施工工序配置(JSON)")
    private List<com.green.cloud.ai.api.dto.req.ConstructionSequenceDTO> constructionSequence;

}
