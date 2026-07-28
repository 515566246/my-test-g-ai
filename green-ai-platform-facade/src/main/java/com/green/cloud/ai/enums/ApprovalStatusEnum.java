package com.green.cloud.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批状态
 */
@Getter
@AllArgsConstructor
public enum ApprovalStatusEnum {


    NO_APPROVAL("NO_APPROVAL", "未审批"),
    APPROVED("APPROVED", "审批通过"),
    REJECTED("REJECTED", "审批不通过");

    private final String code;
    private final String desc;

    public static ApprovalStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ApprovalStatusEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
