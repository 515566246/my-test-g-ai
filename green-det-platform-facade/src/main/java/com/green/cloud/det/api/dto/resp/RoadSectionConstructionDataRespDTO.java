package com.green.cloud.det.api.dto.resp;

import com.green.cloud.det.api.dto.req.MonthlyVolumeDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 道路路段施工数据响应DTO
 */
@Data
@Schema(description = "道路路段施工数据响应")
public class RoadSectionConstructionDataRespDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目id")
    private Long projectId;

    @Schema(description = "道路表类型详细表id")
    private Long designRoadTypeId;

    @Schema(description = "路段名称")
    private String roadSection;

    @Schema(description = "设计挖方量")
    private BigDecimal designExcavationVolume;

    @Schema(description = "设计填方量")
    private BigDecimal designFillVolume;

    @Schema(description = "设计新建场内道路路面宽度")
    private BigDecimal designRoadWidth;

    @Schema(description = "设计新建场内道路路基宽度")
    private BigDecimal designRoadBaseWidth;

    @Schema(description = "完工状态（0待启动 1施工中 2完工）")
    private Integer constructionStatus;

    @Schema(description = "完工状态描述")
    private String constructionStatusDesc;

    @Schema(description = "开始施工时间")
    private LocalDateTime startConstructionTime;

    @Schema(description = "施工完成时间")
    private LocalDateTime finishConstructionTime;

    @Schema(description = "实际施工累计的总填方量")
    private BigDecimal totalFillVolume;

    @Schema(description = "实际施工累计的总挖方量")
    private BigDecimal totalExcavationVolume;

    @Schema(description = "月度施工进度列表")
    private List<MonthlyVolumeDTO> monthlyProgressList;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
