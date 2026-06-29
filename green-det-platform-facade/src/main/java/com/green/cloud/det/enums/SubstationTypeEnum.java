package com.green.cloud.det.enums;

import com.green.cloud.framework.common.core.IntArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 升压站类型枚举
 */
@Getter
@AllArgsConstructor
public enum SubstationTypeEnum implements IntArrayValuable {

    /**
     * 综合楼
     */
    ADMIN_BUILDING(1, "综合楼"),

    /**
     * 生产楼
     */
    PRODUCTION_BUILDING(2, "生产楼"),

    /**
     * 附属用房
     */
    AUXILIARY_ROOM(3, "附属用房"),

    /**
     * 升压站站内道路
     */
    SUBSTATION_ROAD(4, "升压站站内道路"),

    /**
     * 废弃房间
     */
    ABANDONED_ROOM(5, "废弃房间");

    private final Integer code;
    private final String desc;

    @Override
    public int[] array() {
        return Arrays.stream(values()).mapToInt(SubstationTypeEnum::getCode).toArray();
    }

    public static SubstationTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SubstationTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
