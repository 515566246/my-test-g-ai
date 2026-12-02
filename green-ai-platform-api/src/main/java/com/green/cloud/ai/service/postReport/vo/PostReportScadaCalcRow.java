package com.green.cloud.ai.service.postReport.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * SCADA 完整年数据 + 计算列（理论功率 / 修正风速 / 修正功率）。
 * <p>对应需求中"需要计算的列追加到这个原始数据后面"的中间结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReportScadaCalcRow {

    private String deviceCode;
    private String deviceType;
    private LocalDateTime dataTime;
    private BigDecimal avgWindSpeed;
    private BigDecimal avgGridActivePower;
    private BigDecimal theoryPower;
    private BigDecimal correctedWindSpeed;
    private BigDecimal correctedPower;
}