package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 风机基础响应DTO
 */
@Data
@Schema(description = "风机基础响应")
public class DesignTurbineFoundationRespDTO {

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "风机基础方案列表（按schemeOrder排序）")
    private List<com.green.cloud.ai.api.dto.resp.DesignTurbineFoundationTypeRespDTO> turbineFoundationTypes;

}
