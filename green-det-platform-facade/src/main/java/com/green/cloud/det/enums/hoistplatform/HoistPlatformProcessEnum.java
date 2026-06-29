package com.green.cloud.det.enums.hoistplatform;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import com.green.cloud.det.enums.substation.SubstationProcessEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 吊装平台施工工序枚举
 * <p>
 * 工序编码规则：
 * 00 原始地貌
 * 01 土石方
 * 02 挡墙
 */
@Getter
@AllArgsConstructor
public enum HoistPlatformProcessEnum implements IEnum<Integer> {

    ORIGINAL_TERRAIN("00", "原始地貌", 0),
    EARTHWORK("01", "土石方", 1),
    RETAINING_WALL("02", "挡墙", 2);

    private final String code;
    private final String name;
    private final Integer order;

    @JsonValue
    @Override
    public Integer getValue() {
        return Integer.parseInt(code);
    }

    /**
     * 根据code字符串获取枚举
     */
    public static HoistPlatformProcessEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (HoistPlatformProcessEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
    public static HoistPlatformProcessEnum getByCodeByOrder(Integer order) {
        if (order == null) {
            return null;
        }
        for (HoistPlatformProcessEnum value : values()) {
            if (value.getOrder().equals(order)) {
                return value;
            }
        }
        return null;
    }
    /**
     * 根据code整数值获取枚举
     */
    public static HoistPlatformProcessEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return getByCode(String.format("%02d", code));
    }

    /**
     * 获取前一道工序
     */
    public HoistPlatformProcessEnum getPreviousProcess() {
        int prevOrder = this.order - 1;
        if (prevOrder < 0) {
            return null;
        }
        for (HoistPlatformProcessEnum value : values()) {
            if (value.getOrder() == prevOrder) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取后一道工序
     */
    public HoistPlatformProcessEnum getNextProcess() {
        int nextOrder = this.order + 1;
        if (nextOrder >= values().length) {
            return null;
        }
        for (HoistPlatformProcessEnum value : values()) {
            if (value.getOrder() == nextOrder) {
                return value;
            }
        }
        return null;
    }
}
