package com.green.cloud.ai.service.postReport.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 单台风机发电量统计：年平均风速 / 保证发电量 / 折算发电量 / K%。
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReportDeviceStat {

    private String deviceCode;
    private Integer intervalMinutes;
    private Integer intervalCount;
    private BigDecimal avgWindSpeed;
    private BigDecimal guaranteedGeneration;
    private BigDecimal convertedGeneration;
    private BigDecimal kRatio;
}