package com.green.cloud.ai.api.dto.req;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("项目业绩分页查询请求DTO")
public class ProjectPerformancePageReqVO extends PageParam {

    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty("项目名称（模糊查询）")
    private String projectName;

    @ApiModelProperty("类型")
    private String projectType;

}