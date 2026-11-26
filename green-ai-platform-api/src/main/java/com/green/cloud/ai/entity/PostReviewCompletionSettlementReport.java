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
 * 后评价竣工结算总表（附表3）
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_completion_settlement_report")
@Schema(name = "PostReviewCompletionSettlementReport", description = "后评价竣工结算总表实体")
public class PostReviewCompletionSettlementReport extends BaseEntity {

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

    @Schema(description = "批准概算-设备购置费")
    private BigDecimal approvedEquipmentCost;

    @Schema(description = "批准概算-安装工程费")
    private BigDecimal approvedInstallationCost;

    @Schema(description = "批准概算-建筑工程费")
    private BigDecimal approvedConstructionCost;

    @Schema(description = "批准概算-其他费用")
    private BigDecimal approvedOtherCost;

    @Schema(description = "批准概算-合计")
    private BigDecimal approvedTotal;

    @Schema(description = "竣工结算-设备购置费")
    private BigDecimal settlementEquipmentCost;

    @Schema(description = "竣工结算-安装工程费")
    private BigDecimal settlementInstallationCost;

    @Schema(description = "竣工结算-建筑工程费")
    private BigDecimal settlementConstructionCost;

    @Schema(description = "竣工结算-其他费用")
    private BigDecimal settlementOtherCost;

    @Schema(description = "竣工结算-合计")
    private BigDecimal settlementTotal;
}
