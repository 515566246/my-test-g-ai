package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 道路路段施工数据更新请求DTO
 */
@Data
@Schema(description = "道路路段施工数据更新请求")
public class RoadSectionConstructionDataUpdateReqDTO {

    private Long projectId;

    @Schema(description = "路段名称")
    private String roadSection;

    @Schema(description = "本次填方量")
    private BigDecimal fillVolume;

    @Schema(description = "本次挖方量")
    private BigDecimal excavationVolume;

    @NotBlank(message = "统计月份不能为空")
    @Schema(description = "统计月份(格式: 2026-01)", required = true)
    private String yearMonth;
}
