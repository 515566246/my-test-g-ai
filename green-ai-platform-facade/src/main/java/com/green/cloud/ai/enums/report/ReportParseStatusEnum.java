package com.green.cloud.ai.enums.report;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报告解析状态枚举
 */
@Getter
@AllArgsConstructor
public enum ReportParseStatusEnum {

    /** 待解析 */
    PENDING("PENDING", "待解析"),
    /** 解析中 */
    PARSING("PARSING", "解析中"),
    /** 解析成功 */
    SUCCESS("SUCCESS", "解析成功"),
    /** 解析失败 */
    FAILED("FAILED", "解析失败"),
    /** 无需解析 */
    NOT_REQUIRED("NOT_REQUIRED", "无需解析");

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
    public static ReportParseStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ReportParseStatusEnum value : values()) {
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
                .map(ReportParseStatusEnum::getCode)
                .collect(Collectors.toList());
    }
}
