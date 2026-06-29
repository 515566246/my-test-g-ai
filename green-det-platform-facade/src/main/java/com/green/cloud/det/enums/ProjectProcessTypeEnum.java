package com.green.cloud.det.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 道路类型枚举
 */
@Getter
@AllArgsConstructor
public enum ProjectProcessTypeEnum {

    /**
     * daolu
     */
    PROCESS_ROAD(1, "road", "/data/user/huadian/%s/process/road/las"),

    /**
     * fengji
     */
    PROCESS_TURBINE_FOUNDATION(2, "device", "/data/user/huadian/%s/process/device/las"),

    /**
     * platform
     */
    PROCESS_HOIST_PLATFORM(3, "platform", "/data/user/huadian/%s/process/platform/las"),

    /**
     * booster
     */
    PROCESS_SUBSTATION(4, "booster", "/data/user/huadian/%s/process/booster/las"),

    /**
     * ORIGIN_las
     */
    ORIGIN_LAS(5, "origin_las", "/data/user/huadian/%s/origin/las"),
    /**
     * ORIGIN_osgb
     */
    ORIGIN_OSGB(6, "origin_osgb", "/data/user/huadian/%s/origin/osgb"),

    /**
     * FINISH
     */
    FINISH_ROAD_LAS(7, "FINISH_ROAD_LAS", "/data/user/huadian/%s/finish/road/las"),

    /**
     * fengji
     */
    FINISH_TURBINE_FOUNDATION_LAS(8, "FINISH_DEVICE_LAS", "/data/user/huadian/%s/finish/device/las"),

    /**
     * platform
     */
    FINISH_HOIST_PLATFORM_LAS(9, "FINISH_HOIST_PLATFORM_LAS", "/data/user/huadian/%s/finish/platform/las"),

    /**
     * booster
     */
    FINISH_SUBSTATION_LAS(10, "FINISH_SUBSTATION_LAS", "/data/user/huadian/%s/finish/booster/las"),

    /**
     * FINISH
     */
    FINISH_ROAD_OSGB(11, "FINISH_ROAD_OSGB", "/data/user/huadian/%s/finish/road/osgb"),

    /**
     * fengji
     */
    FINISH_TURBINE_FOUNDATION_OSGB(12, "FINISH_TURBINE_FOUNDATION_OSGB", "/data/user/huadian/%s/finish/device/osgb"),

    /**
     * platform
     */
    FINISH_HOIST_PLATFORM_OSGB(13, "FINISH_HOIST_PLATFORM_OSGB", "/data/user/huadian/%s/finish/platform/osgb"),

    /**
     * booster
     */
    FINISH_SUBSTATION_OSGB(14, "FINISH_SUBSTATION_OSGB", "/data/user/huadian/%s/finish/booster/osgb"),


    ;

    private final Integer code;
    private final String desc;
    private final String dir;

    public static final List<ProjectProcessTypeEnum> PROCESS_ALL = List.of(PROCESS_ROAD, PROCESS_TURBINE_FOUNDATION, PROCESS_HOIST_PLATFORM, PROCESS_SUBSTATION);

    public static ProjectProcessTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProjectProcessTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
