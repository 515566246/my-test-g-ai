package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 设计数据-升压站关联表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_design_substation_type", autoResultMap = true)
public class DesignSubstationTypeEntity extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 升压站表ID
     */
    private Long designSubstationMainId;

    /**
     * 类型 1 综合楼  2 生产楼 3 附属用房 4 升压站站内道路 5 废弃房间
     */
    private Integer substationRelaType;

    /**
     * 建筑主体高度(m)
     */
    private BigDecimal buildingMainHeight;

    /**
     * 建筑主体范围
     */
    private String buildingMainRange;

    /**
     * 土石方情况：1=岩质，2=土质
     */
    private Integer earthworkCondition;

    /**
     * 新建场内道路路面宽度（m）
     */
    private BigDecimal roadWidth;

    /**
     * 新建场内道路路基宽度（m）
     */
    private BigDecimal baseWidth;

    /**
     * 道路中心线
     */
    private String roadCenterLine;

    /**
     * 道路纵断高程海拔
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<RoadProfileElevationImportDTO> verticalElevationStr;

    /**
     * 土石方总量
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    /**
     * 施工工序配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<ConstructionSequenceDTO> constructionSequence;

    /**
     * 文件集合
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<CommonFileDTO> constructionFiles;

}
