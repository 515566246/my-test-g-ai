package com.green.cloud.ai.api.dto.req;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("申报情况分页查询请求DTO")
public class DeclarationSituationPageReqVO extends PageParam {

    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty("申报级别: province-省, city-市")
    private String declarationLevel;

    @ApiModelProperty("申报年份")
    private Integer declarationYear;

    @ApiModelProperty("申报年份-开始")
    private Integer declarationYearStart;

    @ApiModelProperty("申报年份-结束")
    private Integer declarationYearEnd;
}