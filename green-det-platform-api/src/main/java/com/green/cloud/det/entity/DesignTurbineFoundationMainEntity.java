package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设计数据-风机基础表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_design_turbine_foundation_mian", autoResultMap = true)
public class DesignTurbineFoundationMainEntity extends BaseEntity {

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
    private String constructionFiles;

}
