package com.green.cloud.ai.api.dto.req;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("智能评审报告关联分页查询请求DTO")
public class ReviewRelationPageReqVO extends PageParam {

    @ApiModelProperty("项目名称（模糊查询）")
    private String projectName;

    @ApiModelProperty("项目编号（模糊查询）")
    private String projectCode;

}