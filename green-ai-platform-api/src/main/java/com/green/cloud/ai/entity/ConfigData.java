package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 通用配置表
 * </p>
 *
 * @author xq
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("config_data")
@Schema(name = "ConfigData", description = "通用配置实体")
public class ConfigData extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "父级配置项id (0为根节点)", example = "0")
    private Long parentId;

    @Schema(description = "业务场景类型: 用于区分不同业务线(如 project_init, project_reserve)的配置隔离", example = "project_init")
    private String bizScenarioType;

    @Schema(description = "显示名称", example = "项目初始化配置")
    private String name;

    @Schema(description = "显示详细名称", example = "风电项目初始化配置")
    private String detailName;

    @Schema(description = "排序号", example = "10")
    private Integer sortOrder;

    @Schema(description = "备注", example = "此配置用于项目初始化阶段")
    private String notes;
}
