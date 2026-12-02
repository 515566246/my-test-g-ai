package com.green.cloud.ai.service.postReport.support;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 线性插值：c = a + (b - a) * (C - A) / (B - A)。
 * <p>命中返回精确值；区间内内插；超出首尾用最近两点外推。
 */
public final class LinearInterpolator {

    private static final int SCALE = 6;

    private LinearInterpolator() {
    }

    /**
     * @param xs 自变量，必须升序且与 ys 等长
     * @param ys 函数值
     * @param x  待求自变量
     * @return 插值结果；xs 为空返回 null
     */
    public static BigDecimal interpolate(List<BigDecimal> xs, List<BigDecimal> ys, BigDecimal x) {
        if (xs == null || xs.isEmpty() || ys == null || ys.size() != xs.size()) {
            return null;
        }
        if (x == null) {
            return null;
        }
        int n = xs.size();
        if (n == 1) {
            return ys.get(0);
        }
        for (int i = 0; i < n; i++) {
            if (xs.get(i).compareTo(x) == 0) {
                return ys.get(i);
            }
        }
        int lo = -1;
        for (int i = 0; i < n - 1; i++) {
            if (xs.get(i).compareTo(x) < 0 && xs.get(i + 1).compareTo(x) > 0) {
                lo = i;
                break;
            }
        }
        if (lo < 0) {
            lo = x.compareTo(xs.get(0)) < 0 ? 0 : n - 2;
        }
        BigDecimal xa = xs.get(lo);
        BigDecimal xb = xs.get(lo + 1);
        BigDecimal ya = ys.get(lo);
        BigDecimal yb = ys.get(lo + 1);
        if (xa.compareTo(xb) == 0) {
            return ya;
        }
        return ya.add(
                yb.subtract(ya)
                        .multiply(x.subtract(xa))
                        .divide(xb.subtract(xa), SCALE, RoundingMode.HALF_UP)
        );
    }
}