package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 投资概况表（按行政区划 + 投资类别）
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "annual_investment", autoResultMap = true)
@Schema(name = "AnnualInvestment", description = "投资概况实体")
public class AnnualInvestment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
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

    @Schema(description = "项目名称（年计划口径/风电项目/帮扶项目等）")
    private String itemName;

    @Schema(description = "本年计划（万元）")
    private BigDecimal planAmount;

    @Schema(description = "本年完成（万元）")
    private BigDecimal completedAmount;
}
