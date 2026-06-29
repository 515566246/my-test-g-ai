package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.det.api.dto.req.MonthlyVolumeDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 道路路段实际施工数据表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_road_section_construction_data", autoResultMap = true)
public class RoadSectionConstructionDataPO extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目id
     */
    private Long projectId;

    /**
     * 道路表类型详细表id
     */
    private Long designRoadTypeId;

    /**
     * 路段名称
     */
    private String roadSection;

    /**
     * 设计挖方量
     */
    private BigDecimal designExcavationVolume;

    /**
     * 设计填方量
     */
    private BigDecimal designFillVolume;

    /**
     * 设计新建场内道路路面宽度
     */
    private BigDecimal designRoadWidth;

    /**
     * 设计新建场内道路路基宽度
     */
    private BigDecimal designRoadBaseWidth;

    /**
     * 完工状态（0待启动 1施工中 2完工）
     */
    private Integer constructionStatus;

    /**
     * 开始施工时间
     */
    private LocalDateTime startConstructionTime;

    /**
     * 施工完成时间
     */
    private LocalDateTime finishConstructionTime;

    /**
     * 实际施工累计的总填方量
     */
    private BigDecimal totalFillVolume;

    /**
     * 实际施工累计的总挖方量
     */
    private BigDecimal totalExcavationVolume;

    /**
     * 月度施工进度JSON
     * 格式: [{"yearMonth":"2026-01","totalFillVolume":100,"totalExcavationVolume":100}]
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<MonthlyVolumeDTO> monthlyProgressList;

}
