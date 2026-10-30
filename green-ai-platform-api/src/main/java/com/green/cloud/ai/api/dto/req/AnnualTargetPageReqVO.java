package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 年度目标分页/列表查询请求
 */
@Data
@Schema(name = "AnnualTargetPageReqVO", description = "年度目标查询请求")
public class AnnualTargetPageReqVO {

    @Schema(description = "页码，从1开始")
    private Integer pageNo = 1;

    @Schema(description = "每页条数")
    private Integer pageSize = 10;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "父级区划代码")
    private String parentCityCode;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "年度")
    private Integer targetYear;

    @Schema(description = "类型: 1开发 2投产")
    private Integer targetType;
}
