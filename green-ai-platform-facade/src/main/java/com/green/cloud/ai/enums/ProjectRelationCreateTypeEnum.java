package com.green.cloud.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批状态
 */
@Getter
@AllArgsConstructor
public enum ProjectRelationCreateTypeEnum {
    USER_UPLOAD((byte) 2, "手动上传关联"),
    USER((byte) 1, "用户创建"),
    AI_CALCULATION((byte) 0, "智能选址"); // 对应回调创建

    private final Byte code;
    private final String desc;

    public static ProjectRelationCreateTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ProjectRelationCreateTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
