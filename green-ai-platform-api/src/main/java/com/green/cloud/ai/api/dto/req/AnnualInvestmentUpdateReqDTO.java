package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 投资概况更新请求DTO
 */
@Data
@Schema(name = "AnnualInvestmentUpdateReqDTO", description = "投资概况更新请求")
public class AnnualInvestmentUpdateReqDTO {

    @Schema(description = "主键ID")
    @NotNull(message = "主键ID不能为空")
    private Long id;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "父级区划代码（全国/省级默认0）")
    private String parentCityCode;

    @Schema(description = "年度（如2026）")
    private Integer targetYear;

    @Schema(description = "投资类别: 1建设投资 2乡村振兴")
    private Integer investCategory;

    @Schema(description = "项目名称")
    private String itemName;

    @Schema(description = "本年计划（万元）")
    private BigDecimal planAmount;

    @Schema(description = "本年完成（万元）")
    private BigDecimal completedAmount;
}
