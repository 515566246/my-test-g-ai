package com.green.cloud.ai.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ShanxiDynamicParamCalculator {

    /**
     * 根据装机容量计算拟接入电压等级
     */
    public Integer calculateSubstationVoltage(BigDecimal capacityMW) {
        double cap = capacityMW.doubleValue();
        if (cap < 12.5) return 10;
        else if (cap < 30) return 35;
        else if (cap < 140) return 110;
        else if (cap < 500) return 220;
        else return 330;
    }

    /**
     * 根据电压等级计算送出工程接入方式
     */
    public Integer calculateSendOutType(Integer voltage) {
        // 110kV及以上采用架空线路，其他电缆
        return (voltage == 110 || voltage == 220 || voltage == 330) ? 1 : 2;
    }

    /**
     * 根据电压等级计算送出工程单价（万元/km）
     */
    public Integer calculateSendOutUnitPrice(Integer voltage) {
        switch (voltage) {
            case 10: return 35;
            case 35: return 45;
            case 110: return 110;
            case 220: return 220;
            case 330: return 330;
            default: return 110;
        }
    }

    /**
     * 根据装机容量计算定员人数
     */
    public Integer calculateFixNumPerson(BigDecimal capacityMW) {
        double cap = capacityMW.doubleValue();
        if (cap < 15) return 1;
        else if (cap < 40) return 2;
        else if (cap < 60) return 8;
        else {
            // 60MW以上，每增加10MW加1人（向下取整）
            int extra = (int) Math.floor((cap - 60) / 10);
            return 8 + extra;
        }
    }
}