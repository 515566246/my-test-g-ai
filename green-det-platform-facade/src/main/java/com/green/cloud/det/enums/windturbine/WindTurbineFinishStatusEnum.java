package com.green.cloud.det.enums.windturbine;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 风机基础完工状态枚举
 * 编号格式: F01-04-0-251114
 * 0-未完工, 1-完工
 */
@Getter
@AllArgsConstructor
public enum WindTurbineFinishStatusEnum {

    UNFINISHED(0, "未完工"),
    FINISHED(1, "完工"),
    ABANDONED(2, "废弃");

    private final int status;
    private final String name;

    /**
     * 根据状态值获取枚举
     */
    public static WindTurbineFinishStatusEnum getByStatus(int status) {
        for (WindTurbineFinishStatusEnum statusEnum : values()) {
            if (statusEnum.getStatus() == status) {
                return statusEnum;
            }
        }
        return null;
    }

    /**
     * 判断是否完工
     */
    public static boolean isFinished(int status) {
        return status == FINISHED.getStatus();
    }

    /**
     * 判断是否未完工
     */
    public static boolean isUnfinished(int status) {
        return status == UNFINISHED.getStatus();
    }
}
