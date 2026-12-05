package com.green.cloud.ai.service.postReport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 发电量柱状图预览请求（单台风机，模拟数据）。
 */
@Data
@Schema(name = "GenerationBarPreviewReq", description = "发电量柱状图预览请求")
public class GenerationBarPreviewReq {

    @Schema(description = "风机编号", example = "003#")
    private String deviceCode;

    @Schema(description = "年平均风速(m/s)", example = "6.5")
    private BigDecimal scadaAvgWindSpeed;

    @Schema(description = "实测推算年发电量(MWh)", example = "10500")
    private BigDecimal convertedGeneration;

    @Schema(description = "保证推算年发电量(MWh)", example = "11200")
    private BigDecimal guaranteedGeneration;
}