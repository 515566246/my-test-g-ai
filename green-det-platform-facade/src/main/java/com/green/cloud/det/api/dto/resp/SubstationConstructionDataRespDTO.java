package com.green.cloud.det.api.dto.resp;

import com.green.cloud.det.api.dto.req.MonthlyVolumeDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 升压站施工数据响应DTO
 */
@Data
@Schema(description = "升压站施工数据响应")
public class SubstationConstructionDataRespDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目id")
    private Long projectId;

    @Schema(description = "设计数据-升压站类型表ID")
    private Long designSubstationTypeId;

    @Schema(description = "建筑物名称")
    private String buildingName;

    @Schema(description = "建筑物类型: 1综合楼 2生产楼 3附属用房 4站内道路 5废弃房间")
    private Integer substationRelaType;

    @Schema(description = "建筑主体高度(m)")
    private BigDecimal buildingMainHeight;

    @Schema(description = "设计挖方量")
    private BigDecimal designExcavationVolume;

    @Schema(description = "设计填方量")
    private BigDecimal designFillVolume;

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
