package com.green.cloud.det.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 项目文件类型枚举
 */
@Getter
@AllArgsConstructor
public enum ProjectFileTypeEnum {
    
    /**
     * 厂区范围文件
     */
    FACTORY_RANGE(1, "厂区范围文件"),
    
    /**
     * 风机坐标文件
     */
    FAN_COORDINATE(2, "风机坐标文件");
    
    /**
     * 类型编码
     */
    private final Integer code;
    
    /**
     * 类型描述
     */
    private final String desc;
    
    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举
     */
    public static ProjectFileTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProjectFileTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}