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
 * <p>
 * 财务审计信息表
 * </p>
 *
 * @author glei
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "company_financial_audit", autoResultMap = true)
@Schema(name = "CompanyFinancialAudit", description = "财务审计信息实体")
public class CompanyFinancialAudit extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "企业ID（业务编码）")
    private Long companyId;

    @Schema(description = "财务年份")
    private Integer financialYear;

    @Schema(description = "审计公司")
    private String auditFirm;

    @Schema(description = "审计批号")
    private String auditBatchNo;

}