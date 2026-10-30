package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 投资概况分页/列表查询请求
 */
@Data
@Schema(name = "AnnualInvestmentPageReqVO", description = "投资概况查询请求")
public class AnnualInvestmentPageReqVO {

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

    @Schema(description = "投资类别: 1建设投资 2乡村振兴")
    private Integer investCategory;

    @Schema(description = "项目名称（模糊匹配）")
    private String itemName;
}
