package com.green.cloud.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批状态
 */
@Getter
@AllArgsConstructor
public enum CreateFromEnum {
    USER((byte) 1, "用户创建"),
    AI_CALCULATION((byte) 0, "智能选址"); // 对应回调创建

    private final Byte code;
    private final String desc;

    public static CreateFromEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (CreateFromEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
