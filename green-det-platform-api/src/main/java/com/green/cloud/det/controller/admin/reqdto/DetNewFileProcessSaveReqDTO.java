package com.green.cloud.det.controller.admin.reqdto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 华电新增文件处理记录表
 */
@Data

public class DetNewFileProcessSaveReqDTO {


    @ApiModelProperty(notes = "项目id")
    private Long projectId;
    @ApiModelProperty(notes = "ProjectProcessTypeEnum见枚举  ")
    private Integer fileType;
    @ApiModelProperty(notes = "文件管理系统内的文件夹路径")
    private String filePath;
    @ApiModelProperty(notes = "文件名")
    private String fileName;

}
