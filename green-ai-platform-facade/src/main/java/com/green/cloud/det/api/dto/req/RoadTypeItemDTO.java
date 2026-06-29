package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 道路类型项DTO（用于道路设计创建/更新时提交的道路类型数据）
 */
@Data
@Schema(description = "道路类型项")
public class RoadTypeItemDTO {

    @Schema(description = "主键ID（更新已有记录时传入）")
    private Long id;

    @Schema(description = "道路类型 1 新建厂内道路 2 新建进站道路 3 改扩建道路 4 检修道路", required = true)
    @NotNull(message = "道路类型不能为空")
    private Integer roadType;

    @Schema(description = "新建场内道路路面宽度（m）")
    private BigDecimal roadWidth;

    @Schema(description = "新建场内道路路基宽度（m）")
    private BigDecimal baseWidth;

    @Schema(description = "道路长度（m）")
    private BigDecimal roadLength;

    @Schema(description = "道路中心线")
    private String roadCenterLine;

    @Schema(description = "道路纵断高程海拔")
    private List<com.green.cloud.ai.api.dto.req.RoadProfileElevationImportDTO> verticalElevationStr;

//    @Schema(description = "土石方总量str excel上传的数据")
//    private String earthworkVolumeStr;

    @Schema(description = "检修道路路面宽度（m）")
    private BigDecimal maintenanceRoadWidth;

    @Schema(description = "文件集合")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> roadFiles;

    @Schema(description = "施工工序配置")
    private List<com.green.cloud.ai.api.dto.req.ConstructionSequenceDTO> constructionSequence;

//    @Schema(description = "道路纵断高程海拔")
//    private Object verticalElevationStr;

    @Schema(description = "土石方总量")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

}
