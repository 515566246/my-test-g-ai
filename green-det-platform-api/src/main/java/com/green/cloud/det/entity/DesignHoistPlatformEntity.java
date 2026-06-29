package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 设计数据-吊装平台表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_design_hoist_platform", autoResultMap = true)
public class DesignHoistPlatformEntity extends BaseEntity {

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
     * 土石方情况：ROCK-岩质 SOIL-土质
     */
    private String soilCondition;

    /**
     * 平台边界数据
     */
    private String hoistRange;

    /**
     * 土石方总量
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    /**
     * 文件集合
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<CommonFileDTO> hoistFiles;

}
