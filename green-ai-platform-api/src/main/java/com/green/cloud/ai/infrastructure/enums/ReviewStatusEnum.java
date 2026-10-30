package com.green.cloud.ai.infrastructure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 项目审查状态枚举
 */
@Getter
@AllArgsConstructor
public enum ReviewStatusEnum {

    PENDING((byte) 0, "待审核"),
    APPROVED((byte) 1, "审核通过"),
    REJECTED((byte) 2, "审核不通过");

    private final Byte code;
    private final String desc;

    public static ReviewStatusEnum getByCode(Byte code) {
        for (ReviewStatusEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
