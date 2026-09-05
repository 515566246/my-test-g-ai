package com.green.cloud.ai.api.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("申报情况响应VO")
public class DeclarationSituationVO {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty("申报级别: province-省, city-市")
    private String declarationLevel;

    @ApiModelProperty("申报级别名称")
    private String declarationLevelName;

    @ApiModelProperty("申报年份")
    private Integer declarationYear;

    @ApiModelProperty("风电指标规模（万千瓦）")
    private BigDecimal windPowerQuota;

    @ApiModelProperty("光伏指标规模（万千瓦）")
    private BigDecimal photovoltaicQuota;

    @ApiModelProperty("基地项目指标规模（万千瓦）")
    private BigDecimal baseProjectQuota;

    @ApiModelProperty("风电并网规模（万千瓦）")
    private BigDecimal windPowerGridConnected;

    @ApiModelProperty("光伏并网规模（万千瓦）")
    private BigDecimal photovoltaicGridConnected;

    @ApiModelProperty("备注")
    private String remark;

}