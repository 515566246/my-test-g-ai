package com.green.cloud.ai.infrastructure.enums;

import com.green.cloud.product.wind.enums.project.ProjectTypeEnum;

public enum TechProjectTypeEnum {

    NATIONAL_KEY_RD(1, "国家重点研发计划"),
    PROVINCIAL_MINISTERIAL(2, "省部级项目"),
    ENTERPRISE_SELF_RD(3, "企业自主研发");

    private final Integer code;
    private final String description;

    TechProjectTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    // 根据 code 获取枚举的静态方法
    public static TechProjectTypeEnum fromCode(Integer code) {
        for (TechProjectTypeEnum type : TechProjectTypeEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}