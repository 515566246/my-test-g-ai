package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 后评价项目电量电价（财务报表）
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_power_price_financial")
@Schema(name = "PostReviewPowerPriceFinancial", description = "后评价项目电量电价（财务报表）实体")
public class PostReviewPowerPriceFinancial extends BaseEntity {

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

    @Schema(description = "动态年份数据JSON，每年一个值，如[{\"year\":\"2025年\",\"value\":123}]")
    private String yearDataJson;
}
