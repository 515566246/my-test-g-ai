package com.green.cloud.ai.api.dto.resp.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(name = "ProvinceStatisticsRespVO", description = "省-市统计响应 VO")
public class ProvinceStatisticsRespVO {

    @Schema(description = "城市编码", example = "610800")
    private String regionCode; // 对应市编码

    @Schema(description = "城市名称", example = "榆林市")
    private String regionName;

    @Schema(description = "该城市总规划容量", example = "1200.00")
    private BigDecimal totalCapacity;
}
