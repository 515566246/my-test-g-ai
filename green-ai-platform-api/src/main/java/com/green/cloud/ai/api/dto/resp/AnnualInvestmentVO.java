package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 投资概况VO
 */
@Data
@Schema(name = "AnnualInvestmentVO", description = "投资概况响应")
public class AnnualInvestmentVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "父级区划代码")
    private String parentCityCode;

    @Schema(description = "年度")
    private Integer targetYear;

    @Schema(description = "投资类别: 1建设投资 2乡村振兴")
    private Integer investCategory;

    @Schema(description = "项目名称")
    private String itemName;

    @Schema(description = "本年计划（万元）")
    private BigDecimal planAmount;

    @Schema(description = "本年完成（万元）")
    private BigDecimal completedAmount;

    @Schema(description = "完成率（0-1，计划为空或0时为null）")
    private BigDecimal completionRate;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
