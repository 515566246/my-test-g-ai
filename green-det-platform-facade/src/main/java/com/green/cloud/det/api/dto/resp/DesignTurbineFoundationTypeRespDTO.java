package com.green.cloud.det.api.dto.resp;

import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.req.KeyDataDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 风机基础方案响应DTO
 */
@Data
@Schema(description = "风机基础方案响应")
public class DesignTurbineFoundationTypeRespDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "方案名称")
    private String schemeName;

    @Schema(description = "方案排序序号")
    private Integer schemeOrder;

    @Schema(description = "关键数据")
    private KeyDataDTO keyData;

    @Schema(description = "土石方总量str")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    @Schema(description = "土石方情况")
    private String soilCondition;

    @Schema(description = "土石方情况描述")
    private String soilConditionDesc;

    @Schema(description = "文件集合")
    private List<CommonFileDTO> turbineFiles;

    @Schema(description = "施工工序配置")
    private List<ConstructionSequenceDTO> constructionSequence;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
