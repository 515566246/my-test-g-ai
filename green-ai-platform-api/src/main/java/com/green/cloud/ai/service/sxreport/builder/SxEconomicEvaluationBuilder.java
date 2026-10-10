package com.green.cloud.ai.service.sxreport.builder;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 经济评价 Builder
 * <p>
 * 数据源：可研 ${equity_after_tax_internal_rate}（资本金税后内部收益率）
 * <p>
 * 规则：≥6.5% → "满足"，< 6.5% → "不满足"
 * <p>
 * 模板：项目资本金内部收益率为X%，【满足/不满足】集团公司投资收益要求。
 */
@Slf4j
@Component
public class SxEconomicEvaluationBuilder {

    /** 满足阈值：6.5% */
    private static final BigDecimal THRESHOLD = new BigDecimal("6.5");

    /**
     * 构建经济评价文本
     *
     * @param fs 可研参数 Map
     * @return 经济评价文本；收益率参数缺失或非数字时返回空字符串
     */
    public String build(java.util.Map<String, String> fs) {
        if (fs == null) {
            return "";
        }
        String rateStr = fs.get("equity_after_tax_internal_rate");
        if (rateStr == null || rateStr.trim().isEmpty()) {
            return "";
        }
        BigDecimal rate;
        try {
            rate = new BigDecimal(rateStr.trim());
        } catch (NumberFormatException e) {
            log.warn("[SX-经济评价] 收益率无法解析: {}", rateStr);
            return "";
        }
        String satisfied = rate.compareTo(THRESHOLD) >= 0 ? "满足" : "不满足";
        return String.format("项目资本金内部收益率为%s%%，%s集团公司投资收益要求。",
                rate.stripTrailingZeros().toPlainString(), satisfied);
    }
}