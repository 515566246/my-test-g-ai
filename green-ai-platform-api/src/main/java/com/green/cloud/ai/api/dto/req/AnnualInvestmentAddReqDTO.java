package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 投资概况新增请求DTO
 */
@Data
@Schema(name = "AnnualInvestmentAddReqDTO", description = "投资概况新增请求")
public class AnnualInvestmentAddReqDTO {

    @Schema(description = "行政区划代码")
    @NotBlank(message = "行政区划代码不能为空")
    private String cityCode;

    @Schema(description = "行政区划名称")
    @NotBlank(message = "行政区划名称不能为空")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    @NotNull(message = "区划级别不能为空")
    private Integer cityLevel;

    @Schema(description = "父级区划代码（全国/省级默认0）")
    private String parentCityCode;

    @Schema(description = "年度（如2026）")
    @NotNull(message = "年度不能为空")
    private Integer targetYear;

    @Schema(description = "投资类别: 1建设投资 2乡村振兴")
    @NotNull(message = "投资类别不能为空")
    private Integer investCategory;

    @Schema(description = "项目名称（年计划口径/风电项目/帮扶项目等）")
    @NotBlank(message = "项目名称不能为空")
    private String itemName;

    @Schema(description = "本年计划（万元）")
    private BigDecimal planAmount;

    @Schema(description = "本年完成（万元）")
    private BigDecimal completedAmount;
}
