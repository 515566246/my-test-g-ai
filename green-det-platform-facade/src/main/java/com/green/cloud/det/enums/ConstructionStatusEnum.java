package com.green.cloud.det.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 施工状态枚举
 */
@Getter
@AllArgsConstructor
public enum ConstructionStatusEnum {

    /**
     * 待启动
     */
    NOT_STARTED(0, "待启动"),

    /**
     * 施工中
     */
    IN_PROGRESS(1, "施工中"),

    /**
     * 完工
     */
    COMPLETED(2, "完工");

    private final Integer status;
    private final String desc;

    /**
     * 根据状态码获取枚举
     *
     * @param status 状态码
     * @return 枚举
     */
    public static ConstructionStatusEnum getByStatus(Integer status) {
        if (status == null) {
            return null;
        }
        for (ConstructionStatusEnum value : values()) {
            if (value.getStatus().equals(status)) {
                return value;
            }
        }
        return null;
    }

}
