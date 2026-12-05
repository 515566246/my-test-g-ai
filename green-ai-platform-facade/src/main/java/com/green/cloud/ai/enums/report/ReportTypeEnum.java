package com.green.cloud.ai.enums.report;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报告大类枚举
 */
@Getter
@AllArgsConstructor
public enum ReportTypeEnum {

    /** 可研报告 */
    FEASIBILITY_STUDY("FEASIBILITY_STUDY", "可研报告"),
    /** 项目建议书 */
    PROJECT_PROPOSAL("PROJECT_PROPOSAL", "项目建议书"),
    /** 风资源评估 */
    WIND_RESOURCE_ASSESSMENT("WIND_RESOURCE_ASSESSMENT", "风资源评估"),
    /** 竞配申请文件 */
    COMPETITIVE_ALLOCATION("COMPETITIVE_ALLOCATION", "竞配申请文件"),
    /** 项目立项文件 */
    PROJECT_INITIATION("PROJECT_INITIATION", "项目立项文件"),
    /** 投资决策文件 */
    INVESTMENT_DECISION("INVESTMENT_DECISION", "投资决策文件"),
    /** 投审会通知文件 */
    INVESTMENT_REVIEW_NOTICE("INVESTMENT_REVIEW_NOTICE", "投审会通知文件"),
    /** 项目承诺书文件 */
    PROJECT_COMMITMENT("PROJECT_COMMITMENT", "项目承诺书文件"),
    /** 请示文件 */
    REQUEST("REQUEST", "请示文件"),
    /** 后评价报告 */
    POST_EVALUATION("POST_EVALUATION", "后评价报告");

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
    public static ReportTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ReportTypeEnum value : values()) {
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
                .map(ReportTypeEnum::getCode)
                .collect(Collectors.toList());
    }
}
