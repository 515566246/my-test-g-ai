package com.green.cloud.det.enums.road;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 道路施工调度任务状态枚举
 */
@Getter
@AllArgsConstructor
public enum HuadianScheduleTaskStatusEnum implements IEnum<String> {

    PENDING("PENDING", "待处理"),
    DISPATCHED("DISPATCHED", "已分发"),
    PROCESSING("PROCESSING", "处理中"),
    EXCHANGE("EXCHANGE", "转换中"),
    COMPLETED("COMPLETED", "已完成"),
    FAILED("FAILED", "失败");

    private final String code;
    @JsonValue
    private final String desc;

    /**
     * 根据 code 获取枚举
     */
    public static HuadianScheduleTaskStatusEnum getByCode(String code) {
        for (HuadianScheduleTaskStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    @Override
    public String getValue() {
        return this.code;
    }
}