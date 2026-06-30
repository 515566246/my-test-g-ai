package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 升压站类型项DTO（用于升压站设计创建/更新时提交的升压站类型数据）
 */
@Data
@Schema(description = "升压站类型项")
public class SubstationTypeItemDTO {

    @Schema(description = "主键ID（更新已有记录时传入）")
    private Long id;

    @Schema(description = "类型 1 综合楼  2 生产楼 3 附属用房 4 升压站站内道路 5 废弃房间", required = true)
    @NotNull(message = "升压站类型不能为空")
    private Integer substationRelaType;

    @Schema(description = "建筑主体高度(m)")
    private BigDecimal buildingMainHeight;

    @Schema(description = "建筑主体范围")
    private String buildingMainRange;

    @Schema(description = "土石方情况：1=岩质，2=土质")
    private Integer earthworkCondition;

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

    @Schema(description = "施工工序配置")
    private List<com.green.cloud.ai.api.dto.req.ConstructionSequenceDTO> constructionSequence;

    @Schema(description = "文件集合")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> constructionFiles;

}