package com.green.cloud.det.enums.road;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 道路施工工序枚举
 * 对应文件名格式中的施工工序代码（第14-15位）
 *
 * @author wuxy
 * @date 2026-03-20
 */
@Getter
@AllArgsConstructor
public enum RoadProcessEnum {
    /**
     * 00 原始地貌
     */
    ORIGINAL_LANDSCAPE(0, "原始地貌", "00"),

    /**
     * 01 土石方
     */
    EARTHWORK(1, "土石方", "01"),

    /**
     * 02 垫层
     */
    CUSHION_LAYER(2, "垫层", "02"),

    /**
     * 03 基层
     */
    BASE_COURSE(3, "基层", "03"),

    /**
     * 04 面层
     */
    SURFACE_COURSE(4, "面层", "04"),

    /**
     * 05 换填
     */
    REPLACEMENT_FILLING(5, "换填", "05"),

    /**
     * 06 挡墙
     */
    RETAINING_WALL(6, "挡墙", "06"),

    /**
     * 07 边沟
     */
    SIDE_DITCH(7, "边沟", "07");

    /**
     * 工序代码（数字）
     */
    private final Integer code;

    /**
     * 工序名称
     */
    private final String name;

    /**
     * 工序编码（字符串）
     */
    private final String codeStr;

    /**
     * 根据代码获取枚举
     *
     * @param code 工序代码
     * @return 对应的枚举，找不到返回null
     */
    public static RoadProcessEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (RoadProcessEnum process : values()) {
            if (process.getCode().equals(code)) {
                return process;
            }
        }
        return null;
    }

    /**
     * 根据字符串编码获取枚举
     *
     * @param codeStr 工序字符串编码
     * @return 对应的枚举，找不到返回null
     */
    public static RoadProcessEnum getByCodeStr(String codeStr) {
        if (codeStr == null) {
            return null;
        }
        for (RoadProcessEnum process : values()) {
            if (process.getCodeStr().equals(codeStr)) {
                return process;
            }
        }
        return null;
    }

    /**
     * 获取所有工序名称列表
     *
     * @return 工序名称数组
     */
    public static String[] getAllProcessNames() {
        RoadProcessEnum[] values = values();
        String[] names = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            names[i] = values[i].getName();
        }
        return names;
    }

    /**
     * 获取所有工序代码列表
     *
     * @return 工序代码数组
     */
    public static Integer[] getAllProcessCodes() {
        RoadProcessEnum[] values = values();
        Integer[] codes = new Integer[values.length];
        for (int i = 0; i < values.length; i++) {
            codes[i] = values[i].getCode();
        }
        return codes;
    }

    /**
     * 根据工序编码获取上一个工序
     * 施工工序顺序：00原始地貌 → 01土石方 → 02垫层 → 03基层 → 04面层 → 05换填 → 06挡墙 → 07边沟
     *
     * @param codeStr 当前工序编码（如"02"）
     * @return 上一个工序的RoadProcessEnum，如果是第一个工序（00原始地貌）则返回null
     */
    public static RoadProcessEnum getPreviousProcess(String codeStr) {
        if (codeStr == null) {
            return null;
        }

        // 定义工序顺序映射（当前工序 -> 上一个工序编码）
        switch (codeStr) {
            case "01": // 土石方的上一个工序是原始地貌
                return getByCodeStr("00");
            case "02": // 垫层的上一个工序是土石方
                return getByCodeStr("01");
            case "03": // 基层的上一个工序是垫层
                return getByCodeStr("02");
            case "04": // 面层的上一个工序是基层
                return getByCodeStr("03");
            case "05": // 换填的上一个工序是面层
                return getByCodeStr("04");
            case "06": // 挡墙的上一个工序是换填
                return getByCodeStr("05");
            case "07": // 边沟的上一个工序是挡墙
                return getByCodeStr("06");
            default: // 00原始地貌没有上一个工序，或其他无效编码
                return null;
        }
    }

    /**
     * 根据工序编码获取上一个工序的编码
     *
     * @param codeStr 当前工序编码（如"02"）
     * @return 上一个工序的编码字符串，如果是第一个工序（00原始地貌）则返回null
     */
    public static String getPreviousProcessCode(String codeStr) {
        RoadProcessEnum previousProcess = getPreviousProcess(codeStr);
        return previousProcess != null ? previousProcess.getCodeStr() : null;
    }

    /**
     * 根据工序编码获取上一个工序的名称
     *
     * @param codeStr 当前工序编码（如"02"）
     * @return 上一个工序的名称，如果是第一个工序（00原始地貌）则返回null
     */
    public static String getPreviousProcessName(String codeStr) {
        RoadProcessEnum previousProcess = getPreviousProcess(codeStr);
        return previousProcess != null ? previousProcess.getName() : null;
    }

    @Override
    public String toString() {
        return code + "(" + codeStr + "):" + name;
    }
}