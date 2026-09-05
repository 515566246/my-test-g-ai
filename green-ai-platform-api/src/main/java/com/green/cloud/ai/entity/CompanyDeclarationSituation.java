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
 * <p>
 * 申报情况表
 * </p>
 *
 * @author glei
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "company_declaration_situation", autoResultMap = true)
@Schema(name = "CompanyDeclarationSituation", description = "申报情况实体")
public class CompanyDeclarationSituation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "企业ID（业务编码）")
    private Long companyId;

    @Schema(description = "申报级别: province-省, city-市")
    private String declarationLevel;

    @Schema(description = "申报年份")
    private Integer declarationYear;

    @Schema(description = "风电指标规模（万千瓦）")
    private BigDecimal windPowerQuota;

    @Schema(description = "光伏指标规模（万千瓦）")
    private BigDecimal photovoltaicQuota;

    @Schema(description = "基地项目指标规模（万千瓦）")
    private BigDecimal baseProjectQuota;

    @Schema(description = "风电并网规模（万千瓦）")
    private BigDecimal windPowerGridConnected;

    @Schema(description = "光伏并网规模（万千瓦）")
    private BigDecimal photovoltaicGridConnected;

    @Schema(description = "备注")
    private String remark;

}