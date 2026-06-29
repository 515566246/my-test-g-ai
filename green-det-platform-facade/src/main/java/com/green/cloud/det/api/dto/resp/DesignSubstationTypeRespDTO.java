package com.green.cloud.det.api.dto.resp;

import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 升压站类型响应DTO
 */
@Data
@Schema(description = "升压站类型响应")
public class DesignSubstationTypeRespDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "升压站表ID")
    private Long designSubstationMainId;

    @Schema(description = "类型")
    private Integer substationRelaType;

    @Schema(description = "类型描述")
    private String substationRelaTypeDesc;

    @Schema(description = "建筑主体高度(m)")
    private BigDecimal buildingMainHeight;

    @Schema(description = "建筑主体范围")
    private String buildingMainRange;

    @Schema(description = "土石方情况")
    private Integer earthworkCondition;

    @Schema(description = "土石方情况描述")
    private String earthworkConditionDesc;

    @Schema(description = "新建场内道路路面宽度（m）")
    private BigDecimal roadWidth;

    @Schema(description = "新建场内道路路基宽度（m）")
    private BigDecimal baseWidth;

    @Schema(description = "道路中心线")
    private String roadCenterLine;

    @Schema(description = "道路纵断高程海拔")
    private List<RoadProfileElevationImportDTO> verticalElevationStr;

    @Schema(description = "土石方总量")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    @Schema(description = "施工工序配置")
    private List<ConstructionSequenceDTO> constructionSequence;

    @Schema(description = "文件集合")
    private List<CommonFileDTO> constructionFiles;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
