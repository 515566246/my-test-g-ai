package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 设计数据-道路表类型详细表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_design_road_type", autoResultMap = true)
public class DesignRoadTypeEntity extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 道路类型 1 新建厂内道路 2 新建进站道路 3 改扩建道路 4 检修道路
     */
    private Integer roadType;

    /**
     * 设计数据 - 道路主表
     */
    private Long designRoadMainId;

    /**
     * 新建场内道路路面宽度（m）
     */
    private BigDecimal roadWidth;

    /**
     * 新建场内道路路基宽度（m）
     */
    private BigDecimal baseWidth;
    /**
     * 道路长度（m） -kml解析得到-前端传入
     */
    private BigDecimal roadLength;

    /**
     * 道路中心线
     */
    private String roadCenterLine;

    /**
     * 道路纵断高程海拔
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<RoadProfileElevationImportDTO> verticalElevationStr;

//    /**
//     * 土石方总量str excel上传的数据
//     */
//    private String earthworkVolumeStr;

    /**
     * 检修道路路面宽度（m）
     */
    private BigDecimal maintenanceRoadWidth;

    /**
     * 文件集合
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<CommonFileDTO> roadFiles;

    /**
     * 施工工序配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<ConstructionSequenceDTO> constructionSequence;

//    /**
//     * 道路纵断高程海拔
//     */
//    @TableField(typeHandler = JacksonTypeHandler.class)
//    private Object verticalElevationStr;

    /**
     * 土石方总量
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

}
