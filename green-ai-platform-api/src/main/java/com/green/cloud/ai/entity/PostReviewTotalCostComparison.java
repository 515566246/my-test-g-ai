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
 * 后评价项目总成本费用对比
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_total_cost_comparison")
@Schema(name = "PostReviewTotalCostComparison", description = "后评价项目总成本费用对比实体")
public class PostReviewTotalCostComparison extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联后评价ID")
    private Long postReviewId;

    @Schema(description = "序号")
    private String itemNo;

    @Schema(description = "项目名称")
    private String itemName;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "决策值")
    private BigDecimal decisionValue;

    @Schema(description = "动态年份数据JSON，格式 [{\"year\":\"2025年\",\"value\":123.45}]")
    private String yearDataJson;
}
