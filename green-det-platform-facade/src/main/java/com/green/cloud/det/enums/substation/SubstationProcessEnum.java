package com.green.cloud.det.enums.substation;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import com.green.cloud.det.enums.windturbine.WindTurbineProcessEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 升压站施工工序枚举
 * <p>
 * 工序编码规则：
 * 00 原始地貌
 * 01 场地平整
 * 02 基坑开挖
 * 03 垫层
 * 04 底板钢筋
 * 05 底板浇筑
 * 06 基础钢筋绑扎
 * 07 基础浇筑
 * 08 框架钢筋绑扎（墙+顶板）
 * 09 框架浇筑
 * 10 升压站总平
 * 11 设备安装
 */
@Getter
@AllArgsConstructor
public enum SubstationProcessEnum implements IEnum<Integer> {

    ORIGINAL_TERRAIN("00", "原始地貌", 0),
    SITE_LEVELING("01", "场地平整", 1),
    PIT_EXCAVATION("02", "基坑开挖", 2),
    CUSHION_LAYER("03", "垫层", 3),
    BOTTOM_PLATE_REBAR("04", "底板钢筋", 4),
    BOTTOM_PLATE_CONCRETE("05", "底板浇筑", 5),
    FOUNDATION_REBAR("06", "基础钢筋绑扎", 6),
    FOUNDATION_CONCRETE("07", "基础浇筑", 7),
    FRAME_REBAR("08", "框架钢筋绑扎", 8),
    FRAME_CONCRETE("09", "框架浇筑", 9),
    GENERAL_LAYOUT("10", "升压站总平", 10),
    EQUIPMENT_INSTALLATION("11", "设备安装", 11);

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
    public static SubstationProcessEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (SubstationProcessEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据code整数值获取枚举
     */
    public static SubstationProcessEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return getByCode(String.format("%02d", code));
    }

    /**
     * 获取前一道工序
     */
    public SubstationProcessEnum getPreviousProcess() {
        int prevOrder = this.order - 1;
        if (prevOrder < 0) {
            return null;
        }
        for (SubstationProcessEnum value : values()) {
            if (value.getOrder() == prevOrder) {
                return value;
            }
        }
        return null;
    }
    public static SubstationProcessEnum getByCodeByOrder(Integer order) {
        if (order == null) {
            return null;
        }
        for (SubstationProcessEnum value : values()) {
            if (value.getOrder().equals(order)) {
                return value;
            }
        }
        return null;
    }


    /**
     * 获取后一道工序
     */
    public SubstationProcessEnum getNextProcess() {
        int nextOrder = this.order + 1;
        if (nextOrder >= values().length) {
            return null;
        }
        for (SubstationProcessEnum value : values()) {
            if (value.getOrder() == nextOrder) {
                return value;
            }
        }
        return null;
    }
}
