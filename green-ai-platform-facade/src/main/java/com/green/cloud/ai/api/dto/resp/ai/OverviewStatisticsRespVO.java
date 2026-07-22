package com.green.cloud.ai.api.dto.resp.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(name = "OverviewStatisticsRespVO", description = "多维概览统计响应 VO")
public class OverviewStatisticsRespVO {

    @Schema(description = "总规划容量", example = "5000.00")
    private BigDecimal totalCapacity;

    @Schema(description = "总项目数量", example = "20")
    private Integer totalCount;

    // 风电统计
    @Schema(description = "风电项目总容量", example = "3000.00")
    private BigDecimal windCapacity;

    @Schema(description = "风电项目数量", example = "12")
    private Integer windCount;

    // 光伏统计
    @Schema(description = "光伏项目总容量", example = "2000.00")
    private BigDecimal solarCapacity;

    @Schema(description = "光伏项目数量", example = "8")
    private Integer solarCount;
}
