package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 华电新增文件处理记录表
 */
@Data
@Accessors(chain = true)
@TableName("det_project_new_file_process")
@ApiModel(value = "DetNewFileProcessPO", description = "华电新增文件处理记录表")
public class DetNewFileProcessPO extends BaseEntity {

    @ApiModelProperty(value = "自增id")
    @TableId("id")
    private Long id;

    @TableField("project_id")
    @ApiModelProperty(notes = "项目id")
    private Long projectId;

    @TableField("file_path")
    @ApiModelProperty(notes = "文件管理系统内的文件夹路径")
    private String filePath;

    @TableField("file_name")
    @ApiModelProperty(notes = "文件名")
    private String fileName;

    @TableField("file_type")
    @ApiModelProperty(notes = "ProjectProcessTypeEnum见枚举  ")
    private Integer fileType;

    @TableField("process_status")
    @ApiModelProperty(notes = "处理状态：0-待处理，1-处理中，2-已处理，3-处理失败")
    private Integer processStatus;

}
