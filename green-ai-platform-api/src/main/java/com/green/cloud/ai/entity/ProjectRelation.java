package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定
 * </p>
 *
 * @author xq
 * @since 2026-07-14
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("project_relation")
public class ProjectRelation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * AI项目主键ID
     */
    private Long aiProjectId;

    /**
     * 可研项目在原系统中的ID
     */
    private Long reportProjectId;

    /**
     * 可研项目项目编号
     */
    private String reportProjectCode;

    /**
     * 可研项目项目名称（冗余存储）
     */
    private String reportProjectName;

    /**
     * 创建的项目类型对应reporti.item_type：1-光伏，2-风电等
     */
    private Short reportItemType;

    /**
     * 创建源：0-系统自动创建，1-人工关联
     */
    private Short createType;
}
