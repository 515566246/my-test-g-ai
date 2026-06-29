package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 钢筋笼信息DTO
 */
@Data
@Schema(description = "钢筋笼信息DTO")
public class ReinforcementCageDTO {

    @Schema(description = "钢筋笼信息名称", required = true)
    @NotBlank(message = "钢筋笼信息名称不能为空")
    private String name;

    @Schema(description = "钢筋直径(mm)", required = true)
    @NotNull(message = "钢筋直径不能为空")
    private BigDecimal barDiameter;

    @Schema(description = "起始角度(°)")
    private BigDecimal startAngle;

    @Schema(description = "相隔角度(°)")
    private BigDecimal spacingAngle;

    @Schema(description = "相隔间距(mm)")
    private BigDecimal spacingDistance;

    @Schema(description = "单根长度")
    private BigDecimal singleBarLength;

    @Schema(description = "总根数")
    private BigDecimal totalBarCount;

    @Schema(description = "总圈数", required = true)
    @NotNull(message = "总圈数不能为空")
    private BigDecimal totalCircles;

}
