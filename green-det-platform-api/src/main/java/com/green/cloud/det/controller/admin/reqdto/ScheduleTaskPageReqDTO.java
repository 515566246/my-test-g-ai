package com.green.cloud.det.controller.admin.reqdto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 调度任务分页查询请求DTO（道路/吊装平台/升压站/风机基础共用）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "调度任务分页查询请求")
public class ScheduleTaskPageReqDTO extends PageParam {

    @ApiModelProperty(value = "项目ID", required = true)
    private Long projectId;


    @ApiModelProperty(value = "任务状态", notes = "值范围: com.green.cloud.det.enums.ProjectStatusEnum")
    private String status;

    @ApiModelProperty(value = "创建时间开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeStart;

    @ApiModelProperty(value = "创建时间结束")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeEnd;
}
