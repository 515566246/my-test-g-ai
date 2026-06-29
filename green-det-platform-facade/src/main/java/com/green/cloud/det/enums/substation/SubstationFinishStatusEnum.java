package com.green.cloud.det.enums.substation;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 升压站完工状态枚举
 * <p>
 * 状态编码规则：
 * 0 未完工
 * 1 完工
 * 2 废弃
 */
@Getter
@AllArgsConstructor
public enum SubstationFinishStatusEnum implements IEnum<Integer> {

    UNFINISHED(0, "未完工"),
    FINISHED(1, "完工"),
    ABANDONED(2, "废弃");

    private final Integer code;
    @JsonValue
    private final String desc;

    @Override
    public Integer getValue() {
        return this.code;
    }

    public static SubstationFinishStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SubstationFinishStatusEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    public static SubstationFinishStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        return getByCode(Integer.parseInt(code));
    }
}
