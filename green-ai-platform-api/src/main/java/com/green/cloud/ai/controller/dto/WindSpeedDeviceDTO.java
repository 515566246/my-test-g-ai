package com.green.cloud.ai.controller.dto;

import com.green.cloud.ai.infrastructure.enums.WindSpeedDeviceEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "可选风机机型配置")
public class WindSpeedDeviceDTO {

    @Schema(description = "机型编码", example = "Fe00texz")
    private String deviceCode;

    @Schema(description = "适用最低风速(m/s)", example = "0.1")
    private BigDecimal minWindSpeed;

    @Schema(description = "适用最高风速(m/s)，为空表示无上限", example = "4.8")
    private BigDecimal maxWindSpeed;

    @Schema(description = "单机容量(MW)", example = "5")
    private BigDecimal ratedPowerMw;

    public static WindSpeedDeviceDTO of(WindSpeedDeviceEnum e) {
        if (e == null) {
            return null;
        }
        return new WindSpeedDeviceDTO(
                e.getDeviceCode(),
                e.getMinWindSpeed(),
                e.getMaxWindSpeed(),
                e.getRatedPowerMw());
    }

    public static List<WindSpeedDeviceDTO> all() {
        return Arrays.stream(WindSpeedDeviceEnum.values())
                .map(WindSpeedDeviceDTO::of)
                .toList();
    }
}