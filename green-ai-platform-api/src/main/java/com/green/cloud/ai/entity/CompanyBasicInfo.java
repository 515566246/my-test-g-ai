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
import java.time.LocalDateTime;

/**
 * <p>
 * 企业基本信息表
 * </p>
 *
 * @author glei
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "company_basic_info",autoResultMap = true)
@Schema(name = "CompanyBasicInfo", description = "企业基本信息实体")
public class CompanyBasicInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "企业ID（业务编码）")
    private Long companyId;

    @Schema(description = "企业名称")
    private String enterpriseName;

    @Schema(description = "统一社会信用代码")
    private String unifiedSocialCreditCode;

    @Schema(description = "法定代表人姓名")
    private String legalRepresentative;

    @Schema(description = "注册地址")
    private String registeredAddress;

    @Schema(description = "成立和/或注册日期")
    private LocalDateTime registrationDate;

    @Schema(description = "实收注册资本")
    private BigDecimal paidUpCapital;

    @Schema(description = "实收注册资本单位", example = "亿元")
    private String paidUpCapitalUnit;

    @Schema(description = "所属最高级母公司名称")
    private String ultimateParentCompanyName;

    @Schema(description = "最高级母公司占申报企业股权比例")
    private String ultimateParentEquityRatio;

    @Schema(description = "申报企业股东构成")
    private String shareholderStructure;

    @Schema(description = "资产负债截止日期")
    private LocalDateTime financialDate;

    @Schema(description = "固定资产")
    private BigDecimal fixedAssets;

    @Schema(description = "固定资产单位", example = "亿元")
    private String fixedAssetsUnit;

    @Schema(description = "总资产")
    private BigDecimal totalAssets;

    @Schema(description = "总资产单位", example = "亿元")
    private String totalAssetsUnit;

    @Schema(description = "净资产")
    private BigDecimal netAssets;

    @Schema(description = "净资产单位", example = "亿元")
    private String netAssetsUnit;

    @Schema(description = "企业简介")
    private String companyProfile;

}