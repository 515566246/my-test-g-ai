package com.green.cloud.ai.service.postReport.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 第五步中尺度分析结果（每台风机一条）。
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReportMesoscaleAnalysis {

    private String deviceCode;
    /** 该风机 SCADA 完整年区间起点 */
    private LocalDateTime yearStart;
    /** 该风机 SCADA 完整年区间终点 */
    private LocalDateTime yearEnd;
    /** 中尺度文件原始起止时间 */
    private LocalDateTime originStartTime;
    private LocalDateTime originEndTime;
    /** 近20年截取区间 */
    private LocalDateTime sliceStart;
    private LocalDateTime sliceEnd;
    /** 近20年平均风速 */
    private BigDecimal avgWindSpeed20y;
    /** SCADA 完整年平均风速 */
    private BigDecimal scadaAvgWindSpeed;
    /** 中尺度文件同时间段平均风速 */
    private BigDecimal mesoscaleSamePeriodAvgWindSpeed;
    /** 偏差比例 (scadaAvg - avg20y) / avg20y */
    private BigDecimal deviationRatio;
    /** 风年分类：平风年 / 大风年 / 小风年 */
    private String windYearType;
    /** 风年描述 */
    private String windYearDesc;
    /** 修正系数；平风年为 1，其余为 avg20y / scadaAvg */
    private BigDecimal correctRatio;
    /** 数据点总数 */
    private Integer dataPointCount;
}