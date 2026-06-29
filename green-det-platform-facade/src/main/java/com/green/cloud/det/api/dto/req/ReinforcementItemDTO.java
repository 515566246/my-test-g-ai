package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 钢筋信息DTO - 翼缘径向筋
 */
@Data
@Schema(description = "钢筋信息DTO - 翼缘径向筋")
public class ReinforcementItemDTO {

    @Schema(description = "钢筋直径(mm)")
    private BigDecimal barDiameter;

    @Schema(description = "根数")
    private Integer barCount;

    @Schema(description = "单根长度")
    private BigDecimal singleBarLength;

}
