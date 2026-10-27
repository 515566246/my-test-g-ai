package com.green.cloud.ai.infrastructure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public enum WindSpeedDeviceEnum {

    /** (0.1, 4.8] */
    FE00TEXZ("Fe00texz", new BigDecimal("0.1"), new BigDecimal("4.8"), new BigDecimal("5")),

    /** (4.8, 6] */
    FYGSKH41("Fygskh41", new BigDecimal("4.8"), new BigDecimal("6"), new BigDecimal("6.25")),

    /** (6, 7] */
    FF0CQPVU("Ff0cqpvu", new BigDecimal("6"), new BigDecimal("7"), new BigDecimal("7.5")),

    /** (7, 8] */
    FQ5K9TCW("Fq5k9tcw", new BigDecimal("7"), new BigDecimal("8"), new BigDecimal("8.35")),

    /** (8, +∞) */
    F6O2XBXO("F6o2xbxo", new BigDecimal("8"), null, new BigDecimal("10"));

    /** 机型编号 */
    private final String deviceCode;

    /** 最小风速 */
    private final BigDecimal minWindSpeed;

    /** 最大风速，null 表示无上限 */
    private final BigDecimal maxWindSpeed;

    /** 单机容量，固定值 */
    private final BigDecimal ratedPowerMw;

    /**
     * 根据平均风速匹配机型
     */
    public static WindSpeedDeviceEnum matchByAvgWindSpeed(BigDecimal avgWindSpeed) {
        if (avgWindSpeed.compareTo(new BigDecimal("4.8")) <= 0) {
            return FE00TEXZ;
        } else if (avgWindSpeed.compareTo(new BigDecimal("6")) <= 0) {
            return FYGSKH41;
        } else if (avgWindSpeed.compareTo(new BigDecimal("7")) <= 0) {
            return FF0CQPVU;
        } else if (avgWindSpeed.compareTo(new BigDecimal("8")) <= 0) {
            return FQ5K9TCW;
        } else {
            return F6O2XBXO;
        }
    }
}
