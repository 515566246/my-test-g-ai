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
 * 后评价项目资金投入对比
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_investment_comparison")
@Schema(name = "PostReviewInvestmentComparison", description = "后评价项目资金投入对比实体")
public class PostReviewInvestmentComparison extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联后评价ID")
    private Long postReviewId;

    @Schema(description = "序号")
    private String itemNo;

    @Schema(description = "投资来源")
    private String investmentSource;

    @Schema(description = "计划投融资-第一年（万元）")
    private BigDecimal plannedFirstYear;

    @Schema(description = "计划投融资-第二年（万元）")
    private BigDecimal plannedSecondYear;

    @Schema(description = "计划投融资-小计（万元）")
    private BigDecimal plannedSubtotal;

    @Schema(description = "实际投融资-第一年（万元）")
    private BigDecimal actualFirstYear;

    @Schema(description = "实际投融资-第二年（万元）")
    private BigDecimal actualSecondYear;

    @Schema(description = "实际投融资-小计（万元）")
    private BigDecimal actualSubtotal;

    @Schema(description = "差异及原因说明")
    private String differenceReason;
}
