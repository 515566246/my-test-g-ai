package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.req.KeyDataDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 设计数据-风机基础方案表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_design_turbine_foundation_type", autoResultMap = true)
public class DesignTurbineFoundationTypeEntity extends BaseEntity {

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
     * 方案名称，如"基础方案1"、"7.5MW风机基础"
     */
    private String schemeName;

    /**
     * 方案排序序号
     */
    private Integer schemeOrder;

    /**
     * 关键数据
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private KeyDataDTO keyData;

    /**
     * 土石方总量str excel上传的数据
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    /**
     * 土石方情况：ROCK-岩质 SOIL-土质
     */
    private String soilCondition;

    /**
     * 文件集合
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<CommonFileDTO> turbineFiles;

    /**
     * 施工工序配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private  List<ConstructionSequenceDTO> constructionSequence;

}
