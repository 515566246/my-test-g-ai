package com.green.cloud.det.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 道路类型枚举
 */
@Getter
@AllArgsConstructor
public enum RoadTypeEnum {

    /**
     * 新建厂内道路
     */
    FACTORY_ROAD(1, "新建厂内道路"),

    /**
     * 新建进站道路
     */
    ENTRY_ROAD(2, "新建进站道路"),

    /**
     * 改扩建道路
     */
    EXPANSION_ROAD(3, "改扩建道路"),

    /**
     * 检修道路
     */
    MAINTENANCE_ROAD(4, "检修道路");

    private final Integer code;
    private final String desc;

    public static RoadTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (RoadTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
