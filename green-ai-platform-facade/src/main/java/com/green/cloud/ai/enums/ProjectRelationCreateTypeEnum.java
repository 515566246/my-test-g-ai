package com.green.cloud.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批状态
 */
@Getter
@AllArgsConstructor
public enum ProjectRelationCreateTypeEnum {
    AI_REVIEW(3, "智能评审"),
    USER_UPLOAD( 2, "手动上传关联"),
    USER( 1, "用户创建"),
    AI_CALCULATION( 0, "智能选址"); // 对应回调创建



    private final Integer code;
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


    public static String descOf(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProjectRelationCreateTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getDesc();
            }
        }
        return null;
    }
}
