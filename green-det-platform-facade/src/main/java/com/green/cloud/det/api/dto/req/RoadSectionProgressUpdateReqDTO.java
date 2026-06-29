package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 道路路段月度进度更新请求DTO
 */
@Data
@Schema(description = "道路路段月度进度更新请求")
public class RoadSectionProgressUpdateReqDTO {

    private Long projectId;

    private String roadSection;

    @NotBlank(message = "统计月份不能为空")
    @Schema(description = "统计月份(格式: 2026-01)", required = true)
    private String yearMonth;

    @Schema(description = "本月填方量(m³)")
    private BigDecimal totalFillVolume;

    @Schema(description = "本月挖方量(m³)")
    private BigDecimal totalExcavationVolume;

}
