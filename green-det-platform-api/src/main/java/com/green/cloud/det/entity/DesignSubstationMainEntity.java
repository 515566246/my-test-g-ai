package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 设计数据-升压站表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_design_substation_mian", autoResultMap = true)
public class DesignSubstationMainEntity extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 施工图纸文件集合
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<CommonFileDTO> constructionFiles;

}
