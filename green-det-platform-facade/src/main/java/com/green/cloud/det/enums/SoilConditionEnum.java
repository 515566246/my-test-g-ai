package com.green.cloud.det.enums;

import com.green.cloud.framework.common.core.IntArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 土石方情况枚举
 */
@Getter
@AllArgsConstructor
public enum SoilConditionEnum implements IntArrayValuable {

    /**
     * 岩质
     */
    ROCK(1, "岩质"),

    /**
     * 土质
     */
    SOIL(2, "土质");

    private final Integer code;
    private final String desc;

    @Override
    public int[] array() {
        return Arrays.stream(values()).mapToInt(SoilConditionEnum::getCode).toArray();
    }

    public static SoilConditionEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SoilConditionEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
