package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "ProvinceStatisticsReqVO", description = "省-市统计查询请求 VO")
public class ProvinceStatisticsReqVO {

    @Schema(description = "省份编码 (如 610000)", required = true, example = "610000")
    private String provinceCode;

    @Schema(description = "项目阶段 (可选，不传则统计所有阶段)", example = "PRELIMINARY_SELECTION")
    private String projectStage;
}
