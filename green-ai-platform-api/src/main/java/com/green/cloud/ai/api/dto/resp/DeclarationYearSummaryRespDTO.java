package com.green.cloud.ai.api.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel("申报情况年份汇总响应DTO")
public class DeclarationYearSummaryRespDTO {

    @ApiModelProperty("申报年份")
    private Integer declarationYear;

    @ApiModelProperty("风电指标规模合计（万千瓦）")
    private BigDecimal totalWindPowerQuota;

    @ApiModelProperty("光伏指标规模合计（万千瓦）")
    private BigDecimal totalPhotovoltaicQuota;

    @ApiModelProperty("基地项目指标规模合计（万千瓦）")
    private BigDecimal totalBaseProjectQuota;

    @ApiModelProperty("风电并网规模合计（万千瓦）")
    private BigDecimal totalWindPowerGridConnected;

    @ApiModelProperty("光伏并网规模合计（万千瓦）")
    private BigDecimal totalPhotovoltaicGridConnected;

    @ApiModelProperty("该年份下的详细列表")
    private List<DeclarationSituationVO> detailList;
}