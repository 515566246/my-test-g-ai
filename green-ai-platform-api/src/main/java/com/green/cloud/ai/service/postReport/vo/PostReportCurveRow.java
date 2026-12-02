package com.green.cloud.ai.service.postReport.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 功率曲线表格行：区间编号 / 轮毂风速 / 理论功率 / 实测功率 / 数据个数。
 * <p>最后一档（风速 > 最大曲线风速）只有 dataCount，其余字段为 null。
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReportCurveRow {

    private String deviceCode;
    private Integer seq;
    private BigDecimal hubWindSpeed;
    private BigDecimal theoryPower;
    private BigDecimal measuredPower;
    private Integer dataCount;
}