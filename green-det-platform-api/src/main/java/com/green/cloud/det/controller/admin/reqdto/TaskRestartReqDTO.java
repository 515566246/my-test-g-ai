package com.green.cloud.det.controller.admin.reqdto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 调度任务分页查询请求DTO（道路/吊装平台/升压站/风机基础共用）
 */
@Data
@ApiModel(description = "重新计算dto")
public class TaskRestartReqDTO {

    @ApiModelProperty(value = "计算ID")
    @NotNull(message = "计算ID")
    private Long id;

    @ApiModelProperty(value = "任务类型", notes = "road、windTurbine、platform、substation")
    @NotNull(message = "任务类型不能为空")
    private String type;


}
