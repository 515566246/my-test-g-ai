package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 月度施工方量DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "月度施工方量")
public class MonthlyVolumeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "统计月份(格式: 2026-01)")
    private String yearMonth;

    @Schema(description = "本月填方量(m³)")
    private BigDecimal totalFillVolume;

    @Schema(description = "本月挖方量(m³)")
    private BigDecimal totalExcavationVolume;

}
