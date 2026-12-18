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
import java.time.LocalDate;

/**
 * 后评价场区月发电量
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_monthly_power_generation")
@Schema(name = "PostReviewMonthlyPowerGeneration", description = "后评价场区月发电量实体")
public class PostReviewMonthlyPowerGeneration extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联后评价ID")
    private Long postReviewId;

    @Schema(description = "场站名称")
    private String stationName;

    @Schema(description = "范围，如 全场总数据")
    private String dataScope;

    @Schema(description = "统计月份，存当月1号")
    private LocalDate statMonth;

    @Schema(description = "发电量（万kWh）")
    private BigDecimal generationPower;

    @Schema(description = "上网电量（万kWh）")
    private BigDecimal onlinePower;

    @Schema(description = "用网电量（万kWh）")
    private BigDecimal purchasedPower;

    @Schema(description = "站用电量（万kWh）")
    private BigDecimal stationUsePower;

    @Schema(description = "限负荷（万kWh）")
    private BigDecimal limitLoadPower;

    @Schema(description = "综合厂用电量")
    private BigDecimal comprehensivePlantUsePower;

    @Schema(description = "厂用电率")
    private BigDecimal plantUseRate;

    @Schema(description = "可利用率（%）")
    private BigDecimal availabilityRate;

    @Schema(description = "损失电量（万kWh）")
    private BigDecimal lossPower;

    @Schema(description = "计划停机损失电量（万kWh）")
    private BigDecimal plannedStopLossPower;

    @Schema(description = "故障损失电量（万kWh）")
    private BigDecimal faultLossPower;

    @Schema(description = "送出受阻损失（万kWh）")
    private BigDecimal transmissionBlockLossPower;

    @Schema(description = "调峰限电损失（万kWh）")
    private BigDecimal peakShavingLossPower;

    @Schema(description = "覆冰停机损失电量（万kWh）")
    private BigDecimal icingLossPower;

    @Schema(description = "陪停损失电量（万kWh）")
    private BigDecimal companionStopLossPower;
}
