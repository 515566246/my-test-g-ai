package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "OverviewStatisticsReqVO", description = "多维概览统计查询请求 VO")
public class OverviewStatisticsReqVO {

    @Schema(description = "区域类型 (PROVINCE-省级, CITY-市级)", required = true, example = "PROVINCE")
    private String regionType;

    @Schema(description = "区域编码 (省级传省编码，市级传市编码)", required = true, example = "610000")
    private String regionCode;

    @Schema(description = "项目阶段编码 (ProjectStageEnum)", required = true, example = "PRELIMINARY_SELECTION")
    private String projectStage;
}
