package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author: leigao
 * @Date: 2026/08/29
 * @Description:
 */
@Data
@Schema(description = "基本创建请求")
public class BasicInfoAddReqDTO {

    @Schema(description = "企业ID（业务编码）")
    @NotNull(message = "企业ID不能为空")
    private Long companyId;

    @Schema(description = "企业名称")
    @NotBlank(message = "企业名称不能为空")
    private String enterpriseName;

    @Schema(description = "统一社会信用代码")
    @NotBlank(message = "统一社会信用代码不能为空")
    private String unifiedSocialCreditCode;

    @Schema(description = "法定代表人姓名")
    @NotBlank(message = "法定代表人姓名不能为空")
    private String legalRepresentative;

    @Schema(description = "注册地址")
    @NotBlank(message = "注册地址不能为空")
    private String registeredAddress;

    @Schema(description = "成立和/或注册日期")
    @NotNull(message = "成立和/或注册日期不能为空")
    private LocalDateTime registrationDate;

    @Schema(description = "实收注册资本")
    @NotBlank(message = "实收注册资本不能为空")
    private BigDecimal paidUpCapital;

    @Schema(description = "实收注册资本单位", example = "亿元")
    @NotBlank(message = "实收注册资本单位不能为空")
    private String paidUpCapitalUnit;

    @Schema(description = "所属最高级母公司名称")
    @NotBlank(message = "所属最高级母公司名称不能为空")
    private String ultimateParentCompanyName;

    @Schema(description = "最高级母公司占申报企业股权比例")
    @NotBlank(message = "最高级母公司占申报企业股权比例不能为空")
    private String ultimateParentEquityRatio;

    @Schema(description = "申报企业股东构成")
    @NotBlank(message = "申报企业股东构成不能为空")
    private String shareholderStructure;

    @Schema(description = "资产负债截止日期")
    @NotNull(message = "资产负债截止日期不能为空")
    private LocalDateTime financialDate;

    @Schema(description = "固定资产")
    @NotBlank(message = "固定资产不能为空")
    private BigDecimal fixedAssets;

    @Schema(description = "固定资产单位", example = "亿元")
    @NotBlank(message = "固定资产单位不能为空")
    private String fixedAssetsUnit;

    @Schema(description = "总资产")
    @NotBlank(message = "总资产不能为空")
    private BigDecimal totalAssets;

    @Schema(description = "总资产单位", example = "亿元")
    @NotBlank(message = "总资产单位不能为空")
    private String totalAssetsUnit;

    @Schema(description = "净资产")
    @NotBlank(message = "净资产不能为空")
    private BigDecimal netAssets;

    @Schema(description = "净资产单位", example = "亿元")
    @NotBlank(message = "净资产单位不能为空")
    private String netAssetsUnit;

    @Schema(description = "企业简介")
    @NotBlank(message = "企业简介不能为空")
    private String companyProfile;

    @Schema(description = "企业文件")
    @NotBlank(message = "企业文件不能为空")
    private CompanyFileReqDTO  companyFileReqDTO;
}
