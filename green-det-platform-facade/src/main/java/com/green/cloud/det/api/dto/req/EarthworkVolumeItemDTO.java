package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 土石方量项DTO
 */
@Data
@Schema(description = "土石方量项")
public class EarthworkVolumeItemDTO {

    @Schema(description = "名称", required = true)
    private String name;

    @Schema(description = "挖方量", required = true)
    private BigDecimal excavationVolume;

    @Schema(description = "填方量", required = true)
    private BigDecimal fillVolume;

}
