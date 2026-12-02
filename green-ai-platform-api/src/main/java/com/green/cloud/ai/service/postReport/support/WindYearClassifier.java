package com.green.cloud.ai.service.postReport.support;

import org.apache.commons.lang3.tuple.Pair;

import java.math.BigDecimal;

/**
 * 风年分类：按偏差比例判断平风年 / 大风年 / 小风年。
 * <p>偏差 = (SCADA 年均风速 - 中尺度近20年均风速) / 中尺度近20年均风速
 * <p>(-2%, 2%) 平风年；≤ -2% 大风年；≥ 2% 小风年。
 */
public final class WindYearClassifier {

    public static final String FLAT = "平风年";
    public static final String HIGH = "大风年";
    public static final String LOW = "小风年";

    private static final BigDecimal UPPER = new BigDecimal("0.02");
    private static final BigDecimal LOWER = new BigDecimal("-0.02");

    private WindYearClassifier() {
    }

    public static Pair<String, String> classify(BigDecimal deviation) {
        if (deviation == null) {
            return Pair.of(FLAT, "偏差数据缺失，按平风年处理，无需订正。");
        }
        if (deviation.compareTo(LOWER) > 0 && deviation.compareTo(UPPER) < 0) {
            return Pair.of(FLAT, "因测风年平均风速与近20年平均风速偏差较小，处于" + FLAT + "，无需进行订正。");
        }
        // deviation >= 2%：SCADA 实测比历史平均大 → 大风年
        if (deviation.compareTo(UPPER) >= 0) {
            return Pair.of(HIGH, "因测风年平均风速与近20年平均风速偏差较大，处于" + HIGH + "，需进行订正。");
        }
        // deviation <= -2%：SCADA 实测比历史平均小 → 小风年
        return Pair.of(LOW, "因测风年平均风速与近20年平均风速偏差较大，处于" + LOW + "，需进行订正。");
    }
}