package com.green.cloud.ai.enums.report;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报告统一业务状态枚举
 */
@Getter
@AllArgsConstructor
public enum ReportStatusEnum {

    /** 草稿 */
    DRAFT("DRAFT", "草稿"),
    /** 生成中 */
    GENERATING("GENERATING", "生成中"),
    /** 已完成 */
    COMPLETED("COMPLETED", "已完成"),
    /** 失败 */
    FAILED("FAILED", "失败"),
    /** 已终止 */
    TERMINATED("TERMINATED", "已终止"),
    /** 待解析 */
    PENDING_PARSE("PENDING_PARSE", "待解析"),
    /** 解析中 */
        PARSING("PARSING", "解析中"),
    PENDING_CONFIRM("PENDING_CONFIRM", "解析后待确认");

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
    public static ReportStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ReportStatusEnum value : values()) {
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
                .map(ReportStatusEnum::getCode)
                .collect(Collectors.toList());
    }
}
