package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 基坑信息DTO
 */
@Data
@Schema(description = "基坑信息DTO")
public class PitInfoDTO {

    @Schema(description = "基坑半径(m)", required = true)
    @NotNull(message = "基坑半径不能为空")
    private BigDecimal pitRadius;

    @Schema(description = "基坑深度(m)", required = true)
    @NotNull(message = "基坑深度不能为空")
    private BigDecimal pitDepth;

    @Schema(description = "垫层混凝土厚度(m)", required = true)
    @NotNull(message = "垫层混凝土厚度不能为空")
    private BigDecimal cushionThickness;

}
