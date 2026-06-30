package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 风机基础方案更新请求DTO
 */
@Data
@Schema(description = "风机基础方案更新请求")
public class DesignTurbineFoundationTypeUpdateReqDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "方案名称")
    private String schemeName;

    @Schema(description = "方案排序序号")
    private Integer schemeOrder;

    @Schema(description = "关键数据")
    private com.green.cloud.ai.api.dto.req.KeyDataDTO keyData;

    @Schema(description = "土石方总量str")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    @Schema(description = "土石方情况：ROCK-岩质 SOIL-土质")
    private String soilCondition;

    @Schema(description = "文件集合(JSON)")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> turbineFiles;

    @Schema(description = "施工工序配置(JSON)")
    private List<com.green.cloud.ai.api.dto.req.ConstructionSequenceDTO> constructionSequence;

}
