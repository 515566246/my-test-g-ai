package com.green.cloud.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批状态
 */
@Getter
@AllArgsConstructor
public enum UserShowEnum {
    VISIBLE((byte) 1, "可见"),
    INVISIBLE((byte) 0, "不可见"); // 对应回调创建

    private final Byte code;
    private final String desc;

    public static UserShowEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (UserShowEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
