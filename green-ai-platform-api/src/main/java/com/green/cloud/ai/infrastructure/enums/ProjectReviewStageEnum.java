package com.green.cloud.ai.infrastructure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 项目审查阶段枚举
 */
@Getter
@AllArgsConstructor
public enum ProjectReviewStageEnum {

    INITIATION("initiation", "立项审查"),
    FEASIBILITY("feasibility", "可研审查"),
    INVESTMENT("investment", "投资决策审查");

    private final String code;
    private final String desc;

    public static ProjectReviewStageEnum getByCode(String code) {
        for (ProjectReviewStageEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
