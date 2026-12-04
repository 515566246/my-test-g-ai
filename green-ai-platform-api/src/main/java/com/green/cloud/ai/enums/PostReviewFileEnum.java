package com.green.cloud.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 后评价资料文件枚举
 */
@Getter
@AllArgsConstructor
public enum PostReviewFileEnum {

    /**
     * 竣工结算报告
     */
    COMPLETION_SETTLEMENT_REPORT(1, "竣工结算报告"),

    /**
     * 场区月发电量
     */
    SITE_MONTHLY_POWER_GENERATION(2, "场区月发电量"),

    /**
     * Scada风机坐标对应表
     */
    SCADA_DEVICE_COORDINATE_MAPPING(3, "Scada风机坐标对应表"),

    /**
     * 各风机Scada风速和发电量数据
     */
    DEVICE_SCADA_WIND_SPEED_POWER_DATA(4, "各风机Scada风速和发电量数据"),

    /**
     * 项目资金投入对比表
     */
    PROJECT_INVESTMENT_COMPARISON(5, "项目资金投入对比表"),

    /**
     * 主要经营数据表
     */
    MAIN_OPERATION_DATA(6, "主要经营数据表"),

    /**
     * 项目总成本费用对比表
     */
    PROJECT_TOTAL_COST_COMPARISON(7, "项目总成本费用对比表"),

    /**
     * 项目电量电价表
     */
    PROJECT_POWER_PRICE_FROM_MARKET(8, "项目电量电价表-来源市场部"),

    /**
     * 财务评价基础数据表
     */
    FINANCIAL_EVALUATION_BASE_DATA(9, "财务评价基础数据表"),

    /**
     * 贷款信息
     */
    LOAN_INFO(10, "贷款信息"),

    PROJECT_POWER_PRICE_FROM_FINANCE_REPORT(11, "项目电量电价表-财务报表"),
    ;

    /**
     * 文件类型编码
     */
    private final Integer code;

    /**
     * 文件类型描述
     */
    private final String desc;

    /**
     * 根据编码查找枚举
     *
     * @param code 文件类型编码
     * @return 匹配到的枚举，未匹配返回 null
     */
    public static PostReviewFileEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
