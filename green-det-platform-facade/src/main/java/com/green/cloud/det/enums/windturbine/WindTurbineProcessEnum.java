package com.green.cloud.det.enums.windturbine;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 风机基础施工工序枚举
 * <p>
 * 工序编码规则：
 * 00 原始地貌
 * 01 土石方
 * 02 垫层
 * 03 绑扎钢筋
 * 04 浇筑模板
 * 05 混凝土基础
 * 06 基础回填
 * 07 平台恢复
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Getter
@AllArgsConstructor
public enum WindTurbineProcessEnum implements IEnum<Integer> {

    ORIGINAL_TERRAIN("00", "原始地貌", 0),
    EARTHWORK("01", "土石方", 1),
    CUSHION_LAYER("02", "垫层", 2),
    REBAR_BINDING("03", "绑扎钢筋", 3),
    POURING_TEMPLATE("04", "浇筑模板", 4),
    CONCRETE_BASE("05", "混凝土基础", 5),
    BASE_BACKFILL("06", "基础回填", 6),
    PLATFORM_RESTORATION("07", "平台恢复", 7);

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
    public static WindTurbineProcessEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (WindTurbineProcessEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    public static WindTurbineProcessEnum getByCodeByOrder(Integer order) {
        if (order == null) {
            return null;
        }
        for (WindTurbineProcessEnum value : values()) {
            if (value.getOrder().equals(order)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据code整数值获取枚举
     */
    public static WindTurbineProcessEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return getByCode(String.format("%02d", code));
    }

    /**
     * 获取前一道工序
     */
    public WindTurbineProcessEnum getPreviousProcess() {
        int prevOrder = this.order - 1;
        if (prevOrder < 0) {
            return null;
        }
        for (WindTurbineProcessEnum value : values()) {
            if (value.getOrder() == prevOrder) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取后一道工序
     */
    public WindTurbineProcessEnum getNextProcess() {
        int nextOrder = this.order + 1;
        if (nextOrder >= values().length) {
            return null;
        }
        for (WindTurbineProcessEnum value : values()) {
            if (value.getOrder() == nextOrder) {
                return value;
            }
        }
        return null;
    }
}
