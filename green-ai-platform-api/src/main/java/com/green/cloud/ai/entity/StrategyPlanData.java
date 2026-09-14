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
import java.time.LocalDateTime;

/**
 * 战略规划数据表（指标+完成结构合并，外部系统同步，增量 upsert）
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "strategy_plan_data", autoResultMap = true)
@Schema(name = "StrategyPlanData", description = "战略规划数据实体")
public class StrategyPlanData extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "规划期，如「十五五」")
    private String planPeriod;

    @Schema(description = "数据类型: 1指标 2完成结构")
    private Integer dataType;

    @Schema(description = "行政区划代码（暂固定全国/集团级0）")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "父级区划代码")
    private String parentCityCode;

    @Schema(description = "条目编码：指标编码或能源类型（1火电 2风电 3光伏）")
    private String itemCode;

    @Schema(description = "条目名称：指标名称或能源类型名称")
    private String itemName;

    @Schema(description = "单位：万kW / %")
    private String unit;

    @Schema(description = "目标值")
    private BigDecimal targetValue;

    @Schema(description = "完成值（指标）/实际完成（结构）")
    private BigDecimal completedValue;

    @Schema(description = "子项名称（如户用光伏），结构类型专用")
    private String subItemName;

    @Schema(description = "子项数值，结构类型专用")
    private BigDecimal subItemValue;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "来源系统标识")
    private String sourceSystem;

    @Schema(description = "同步批次号")
    private String syncBatchNo;

    @Schema(description = "同步时间")
    private LocalDateTime syncTime;
}
