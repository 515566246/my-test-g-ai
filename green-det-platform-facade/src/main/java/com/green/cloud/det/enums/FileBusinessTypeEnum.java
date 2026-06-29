package com.green.cloud.det.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件所属业务类型枚举
 */
@Getter
@AllArgsConstructor
public enum FileBusinessTypeEnum {

    /**
     * 道路中心线
     */
    ROAD_CENTERLINE("道路中心线", "道路中心线"),

    /**
     * 土石方量
     */
    EARTHWORK_QUANTITY("土石方量", "土石方量"),

    /**
     * 路面纵断高程海拔
     */
    ROAD_PROFILE_ELEVATION("路面纵断高程海拔", "路面纵断高程海拔"),

    /**
     * 风机基础图纸
     */
    TURBINE_FOUNDATION_DRAWING("风机基础图纸", "风机基础图纸"),

    /**
     * 关键数据
     */
    KEY_DATA("关键数据", "关键数据"),

    /**
     * 吊装平台图纸
     */
    HOIST_PLATFORM_DRAWING("吊装平台图纸", "吊装平台图纸"),

    /**
     * 平台边界数据
     */
    PLATFORM_BOUNDARY("平台边界数据", "平台边界数据"),

    /**
     * 建筑外墙范围
     */
    BUILDING_WALL_RANGE("建筑外墙范围", "建筑外墙范围");

    private final String code;
    private final String desc;

    public static FileBusinessTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (FileBusinessTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
