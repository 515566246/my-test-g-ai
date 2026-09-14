package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 战略规划数据分页查询请求
 */
@Data
@Schema(name = "StrategyPlanPageReqVO", description = "战略规划查询请求")
public class StrategyPlanPageReqVO {

    @Schema(description = "页码，从1开始")
    private Integer pageNo = 1;

    @Schema(description = "每页条数")
    private Integer pageSize = 10;

    @Schema(description = "规划期，如「十五五」")
    private String planPeriod;

    @Schema(description = "行政区划代码（默认0）")
    private String cityCode;

    @Schema(description = "指标编码（指标表查询用）")
    private String indicatorCode;

    @Schema(description = "能源类型: 1火电 2风电 3光伏（结构表查询用）")
    private Integer energyType;
}
