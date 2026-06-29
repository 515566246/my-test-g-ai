package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import java.util.List;

/**
 * 风机基础更新请求DTO
 */
@Data
@Schema(description = "风机基础更新请求")
public class DesignTurbineFoundationUpdateReqDTO {

    @Schema(description = "风机基础方案ID（更新时必填）")
    private Long id;

    @Schema(description = "方案名称，如\"基础方案1\"、\"7.5MW风机基础\"")
    private String schemeName;

    @Schema(description = "方案排序序号")
    private Integer schemeOrder;

    @Schema(description = "关键数据(JSON)")
    private com.green.cloud.ai.api.dto.req.KeyDataDTO keyData;

    @Schema(description = "土石方总量str")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    @Schema(description = "土石方情况：ROCK-岩质 SOIL-土质")
    private String soilCondition;

    @Schema(description = "文件集合(JSON)")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> turbineFiles;

    @Schema(description = "施工工序配置(JSON)")
    private  List<com.green.cloud.ai.api.dto.req.ConstructionSequenceDTO> constructionSequence;

    @Schema(description = "风机基础方案列表（批量更新时使用，将替换原有所有方案）")
    @Valid
    private List<com.green.cloud.ai.api.dto.req.TurbineFoundationItemDTO> turbineFoundationTypes;

}
