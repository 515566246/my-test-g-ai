package com.green.cloud.det.controller.admin.reqdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ProjectRoadShowReq {
    @ApiModelProperty("项目 id")
    private Long projectId;
    @ApiModelProperty("道路类型")
    private Integer roadType;
    @ApiModelProperty("路段名称")
    private String roadSectionName;
    @ApiModelProperty("工序 code")
    private Integer processCode;
    @ApiModelProperty("是否需要输出上一工序的数据 默认：否")
    private Boolean previousProcessFlag = false;
}
