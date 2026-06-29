package com.green.cloud.det.enums;

import com.green.cloud.framework.common.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 项目状态枚举
 */
@Getter
@AllArgsConstructor
public enum ProjectStatusEnum {

    /**
     * 待启动
     */
    PENDING("PENDING", "待启动"),

    /**
     * 施工中
     */
    IN_PROGRESS("IN_PROGRESS", "施工中"),

    /**
     * 暂停中
     */
    SUSPENDED("SUSPENDED", "暂停中"),

    /**
     * 已完工
     */
    COMPLETED("COMPLETED", "已完工");

    private final String code;
    private final String desc;

    public static ProjectStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ProjectStatusEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
