package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 道路类型更新请求DTO
 */
@Data
@Schema(description = "道路类型更新请求")
public class DesignRoadTypeUpdateReqDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "道路类型")
    private Integer roadType;

    @Schema(description = "新建场内道路路面宽度（m）")
    private BigDecimal roadWidth;

    @Schema(description = "新建场内道路路基宽度（m）")
    private BigDecimal baseWidth;

    @Schema(description = "道路中心线")
    private String roadCenterLine;

    @Schema(description = "道路纵断高程海拔")
    private List<com.green.cloud.ai.api.dto.req.RoadProfileElevationImportDTO> verticalElevationStr;

    @Schema(description = "土石方总量")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    @Schema(description = "检修道路路面宽度（m）")
    private BigDecimal maintenanceRoadWidth;

    @Schema(description = "文件集合")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> roadFiles;

    @Schema(description = "施工工序配置")
    private List<com.green.cloud.ai.api.dto.req.ConstructionSequenceDTO> constructionSequence;

}
