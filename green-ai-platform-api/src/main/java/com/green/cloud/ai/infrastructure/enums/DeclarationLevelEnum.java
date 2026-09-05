package com.green.cloud.ai.infrastructure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 申报级别枚举
 */
@Getter
@AllArgsConstructor
public enum DeclarationLevelEnum {

    PROVINCE("province", "省"),
    CITY("city", "市");

    private final String code;
    private final String name;

    public static DeclarationLevelEnum getByCode(String code) {
        for (DeclarationLevelEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}