package com.green.cloud.det.controller.admin.respdto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 调度任务分页查询响应DTO（道路/吊装平台/升压站/风机基础共用）
 */
@Data
@ApiModel(description = "调度任务分页查询响应")
public class ScheduleTaskRespDTO {

    @ApiModelProperty(value = "计算ID")
    private Long id;

    @ApiModelProperty(value = "参与计算数据文件名列表")
    private List<String> fileNames;

    @ApiModelProperty(value = "计算开始时间")
    private String startDate;

    @ApiModelProperty(value = "计算完成时间")
    private String endDate;

    @ApiModelProperty(value = "失败原因")
    private String failReason;
}
