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
 * <p>
 * 企业项目业绩表
 * </p>
 *
 * @author glei
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "company_project_performance", autoResultMap = true)
@Schema(name = "CompanyProjectPerformance", description = "企业项目业绩实体")
public class CompanyProjectPerformance extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "企业ID（业务编码）")
    private Long companyId;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "类型")
    private String projectType;

    @Schema(description = "装机容量(万kW)")
    private BigDecimal installedCapacity;

    @Schema(description = "装机容量单位")
    private String installedCapacityUnit;

    @Schema(description = "电力业务许可证编号")
    private String electricityBusinessLicenseNo;

    @Schema(description = "并网协议编号")
    private String gridConnectionAgreementNo;

    @Schema(description = "购售合同编号")
    private String purchaseSalesContractNo;

    @Schema(description = "项目所在地")
    private String projectLocation;

    @Schema(description = "投产/运营日期")
    private LocalDate operationDate;
    
}