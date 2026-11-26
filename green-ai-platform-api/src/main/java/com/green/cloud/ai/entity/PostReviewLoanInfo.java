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
import java.time.LocalDate;

/**
 * 后评价贷款合同明细
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_loan_info")
@Schema(name = "PostReviewLoanInfo", description = "后评价贷款合同明细实体")
public class PostReviewLoanInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联后评价ID")
    private Long postReviewId;

    @Schema(description = "序号")
    private String itemNo;

    @Schema(description = "签订时间")
    private LocalDate signDate;

    @Schema(description = "借款机构")
    private String loanInstitution;

    @Schema(description = "借款金额")
    private BigDecimal loanAmount;

    @Schema(description = "借款年限")
    private BigDecimal loanTerm;

    @Schema(description = "合同利率，存小数形式如0.018")
    private BigDecimal contractRate;
}
