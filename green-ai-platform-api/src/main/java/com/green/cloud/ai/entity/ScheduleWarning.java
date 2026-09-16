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
 * 进度预警表（按行政区划 + 前期阶段）
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "schedule_warning", autoResultMap = true)
@Schema(name = "ScheduleWarning", description = "进度预警实体")
public class ScheduleWarning {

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

    @Schema(description = "进度预警阶段: 1储备 2立项 3可研审查 4投资决策")
    private Integer warningStage;

    @Schema(description = "计划（MW）")
    private BigDecimal planMw;

    @Schema(description = "完成（MW）")
    private BigDecimal completedMw;

    @Schema(description = "滞后（MW），可为空")
    private BigDecimal lagMw;


    private LocalDateTime createTime;
    /**
     * 最后更新时间
     */
    private LocalDateTime updateTime;
}
