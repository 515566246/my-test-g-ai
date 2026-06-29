package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 升压站施工数据创建请求DTO
 */
@Data
@Schema(description = "升压站施工数据创建请求")
public class SubstationConstructionDataCreateReqDTO {

    @NotNull(message = "项目ID不能为空")
    @Schema(description = "项目id", required = true)
    private Long projectId;

    @NotNull(message = "升压站类型ID不能为空")
    @Schema(description = "设计数据-升压站类型表ID", required = true)
    private Long designSubstationTypeId;

    @NotBlank(message = "建筑物名称不能为空")
    @Schema(description = "建筑物名称", required = true)
    private String buildingName;

    @Schema(description = "建筑物类型: 1综合楼 2生产楼 3附属用房 4站内道路 5废弃房间")
    private Integer substationRelaType;

    @Schema(description = "建筑主体高度(m)")
    private BigDecimal buildingMainHeight;

    @Schema(description = "设计挖方量")
    private BigDecimal designExcavationVolume;

    @Schema(description = "设计填方量")
    private BigDecimal designFillVolume;

}
