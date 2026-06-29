package com.green.cloud.det.controller.admin.respdto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 华电新增文件处理记录表
 */
@Data

public class DetNewFileProcessRespDTO {
    private Long id;
    @ApiModelProperty(notes = "项目id")
    private Long projectId;
    @ApiModelProperty(notes = "ProjectProcessTypeEnum见枚举  ")
    private Integer fileType;
    @ApiModelProperty(notes = "文件管理系统内的文件夹路径")
    private String filePath;
    @ApiModelProperty(notes = "文件名")
    private String fileName;
    @ApiModelProperty(notes = "处理状态：0-待处理，1-处理中，2-已处理，3-处理失败")
    private Integer processStatus;
    @ApiModelProperty(notes = "创建时间")
    private LocalDateTime createTime;
}
