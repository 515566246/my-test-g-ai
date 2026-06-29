package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 道路路段施工数据创建请求DTO
 */
@Data
@Schema(description = "道路路段施工数据创建请求")
public class RoadSectionConstructionDataCreateReqDTO {

    @NotNull(message = "项目ID不能为空")
    @Schema(description = "项目id", required = true)
    private Long projectId;

    @NotNull(message = "道路类型ID不能为空")
    @Schema(description = "道路表类型详细表id", required = true)
    private Long designRoadTypeId;

    @NotBlank(message = "路段名称不能为空")
    @Schema(description = "路段名称", required = true)
    private String roadSection;

    @Schema(description = "设计挖方量")
    private BigDecimal designExcavationVolume;

    @Schema(description = "设计填方量")
    private BigDecimal designFillVolume;

    @Schema(description = "设计新建场内道路路面宽度")
    private BigDecimal designRoadWidth;

    @Schema(description = "设计新建场内道路路基宽度")
    private BigDecimal designRoadBaseWidth;

}
