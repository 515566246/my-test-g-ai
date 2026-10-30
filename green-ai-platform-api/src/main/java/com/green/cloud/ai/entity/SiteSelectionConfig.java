package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * <p>
 * 站点选址配置表
 * </p>
 *
 * @author xq
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("site_selection_config")
@Schema(name = "SiteSelectionConfig", description = "站点选址配置实体")
public class SiteSelectionConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 年度
     */
    @Schema(description = "年度", example = "2026")
    private Integer year;

    /**
     * 开发容量(MW)
     */
    @Schema(description = "开发容量(MW)", example = "2000.00")
    private BigDecimal capacity;

    /**
     * 策略类型
     */
    @Schema(description = "策略类型", example = "风电项目优先选址")
    private String strategyType;

    /**
     * 已规划风电项目不能规划光伏
     */
    @Schema(description = "已规划风电项目不能规划光伏", example = "1")
    private Byte excludePlannedWind;

    /**
     * 已分配项目
     */
    @Schema(description = "已分配项目", example = "1")
    private Byte excludeAssigned;

    /**
     * 已核查项目
     */
    @Schema(description = "已核查项目", example = "1")
    private Byte excludeVerified;

    /**
     * 风电风速要求(m/s)
     */
    @Schema(description = "风电风速要求(m/s)", example = "4.5")
    private BigDecimal windSpeedRequirement;

    /**
     * 风电资本金财务内部收益率(%)
     */
    @Schema(description = "风电资本金财务内部收益率(%)", example = "6.5")
    private BigDecimal windInternalRate;

    /**
     * 光伏资本金财务内部收益率(%)
     */
    @Schema(description = "光伏资本金财务内部收益率(%)", example = "6.5")
    private BigDecimal solarInternalRate;

    /**
     * 优先计算区域
     */
    @Schema(description = "优先计算区域", example = "榆林市,汉中市")
    private String priorityAreaCode;
}
