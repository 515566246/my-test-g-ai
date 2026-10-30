package com.green.cloud.ai.service.sxreport;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 投资/金额格式化工具
 * <p>
 * 提供：装机容量除10、总投资亿元/万元格式化、用地面积求和。
 * 被三种报告复用。
 */
@Component
public class SxInvestmentFormatter {

    /** 1 亿 = 100000000 */
    private static final BigDecimal YI = new BigDecimal("100000000");

    /**
     * 可研装机容量 ÷ 10（保留 2 位小数）
     * <p>
     * 用途：请示文件 ${projectCapacity}
     *
     * @param raw 可研原始值（字符串）
     * @return 除以 10 后的结果；raw 为 null/非数字时返回 null
     */
    public BigDecimal divideByTen(String raw) {
        BigDecimal v = toDecimal(raw);
        return v == null ? null : v.divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP);
    }

    /**
     * 格式化项目总投资：
     * <ul>
     *     <li>前端传入优先；未填则用可研值</li>
     *     <li>金额 ≥ 1 亿：输出 "X.X亿元"（向上取整保留 1 位小数，如 1.02亿→1.1亿元）</li>
     *     <li>金额 &lt; 1 亿：输出 "XXX万元"（去掉尾部多余的 0）</li>
     * </ul>
     * 用途：请示文件 ${total_investment_in_project}
     *
     * @param frontValue 前端填写的金额（单位：元），可为 null
     * @param fsValue    可研参数中的金额（单位：元），可为 null
     * @return 格式化后的字符串；两者都为空时返回空字符串
     */
    public String formatTotalInvestment(BigDecimal frontValue, String fsValue) {
        BigDecimal v = frontValue != null ? frontValue : toDecimal(fsValue);
        if (v == null) {
            return "";
        }
        if (v.compareTo(YI) >= 0) {
            BigDecimal yi = v.divide(YI, 1, RoundingMode.CEILING);
            return yi.stripTrailingZeros().toPlainString() + "亿元";
        }
        return v.stripTrailingZeros().toPlainString() + "万元";
    }

    /**
     * 用地面积求和（永久征地 + 长期租赁 + 临时租赁），保留 2 位小数
     * <p>
     * 用途：请示文件"项目详细选址"中的 {用地面积}
     *
     * @param values 可研参数值列表（字符串），可为 null
     * @return 求和的字符串（保留 2 位）；全部为空时返回 "0.00"
     */
    public String sumLandArea(String... values) {
        BigDecimal sum = BigDecimal.ZERO;
        boolean any = false;
        if (values != null) {
            for (String v : values) {
                BigDecimal d = toDecimal(v);
                if (d != null) {
                    sum = sum.add(d);
                    any = true;
                }
            }
        }
        if (!any) {
            return "0.00";
        }
        return sum.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 字符串转 BigDecimal（安全转换）
     *
     * @param raw 字符串
     * @return BigDecimal；null/空串/非数字时返回 null
     */
    public BigDecimal toDecimal(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (Exception e) {
            return null;
        }
    }
}