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
 * 年度目标表（按行政区划）
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "annual_target", autoResultMap = true)
@Schema(name = "AnnualTarget", description = "年度目标实体")
public class AnnualTarget extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "父级区划代码（全国/省级默认0）")
    private String parentCityCode;

    @Schema(description = "年度（如2026）")
    private Integer targetYear;

    @Schema(description = "类型: 1开发 2投产")
    private Integer targetType;

    @Schema(description = "确保目标（MW）")
    private BigDecimal ensureTargetMw;

    @Schema(description = "已完成（MW）")
    private BigDecimal completedMw;
}
