package com.green.cloud.ai.service.postReport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 功率-推力对比图预览请求（模拟数据）。
 */
@Data
@Schema(name = "PowerThrustChartPreviewReq", description = "功率-推力对比图预览请求")
public class PowerThrustChartPreviewReq {

    @Schema(description = "功率曲线点：ws=风速，val=功率(kW)")
    private List<CurvePoint> powerCurve;

    @Schema(description = "推力曲线点：ws=风速，val=推力系数")
    private List<CurvePoint> thrustCurve;

    @Schema(description = "风机编号", example = "003#")
    private String deviceCode;

    @Data
    @Schema(name = "PowerThrustChartPreviewReq.CurvePoint", description = "曲线点")
    public static class CurvePoint {

        @Schema(description = "风速（整数）", example = "8")
        private BigDecimal ws;

        @Schema(description = "功率(kW) 或 推力系数", example = "1950")
        private BigDecimal val;
    }
}