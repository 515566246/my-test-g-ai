package com.green.cloud.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 项目状态枚举
 */
@Getter
@AllArgsConstructor
public enum CalculationTaskEnum {


    IN_PROGRESS("IN_PROGRESS", "计算中"),
    CANCELED("IN_PROGRESS", "取消计算"),
    FAILED("COMPLETED", "计算失败"),
    COMPLETED("COMPLETED", "计算完成");

    private final String code;
    private final String desc;

    public static CalculationTaskEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (CalculationTaskEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
