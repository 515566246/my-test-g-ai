package com.green.cloud.ai.enums.report;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报告来源枚举
 */
@Getter
@AllArgsConstructor
public enum ReportSourceTypeEnum {

    /** 上传解析 */
    UPLOAD_PARSE("UPLOAD_PARSE", "上传解析"),
    /** 系统生成 */
    SYSTEM_GENERATE("SYSTEM_GENERATE", "系统生成");

    /** 编码 */
    private final String code;
    /** 中文名称 */
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值，未匹配返回 null
     */
    public static ReportSourceTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ReportSourceTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取全部编码列表
     *
     * @return 编码列表
     */
    public static List<String> getAllCodes() {
        return Arrays.stream(values())
                .map(ReportSourceTypeEnum::getCode)
                .collect(Collectors.toList());
    }
}
