package com.green.cloud.ai.service.postReport.support;

import java.math.BigDecimal;
import java.util.*;

/**
 * 机型功率曲线模型，风速升序排列，内置线性插值。
 * <p>不可变对象，构建后 speeds/powers 只读。
 */
public class PowerCurve {

    private final List<BigDecimal> speeds;
    private final List<BigDecimal> powers;

    private PowerCurve(List<BigDecimal> speeds, List<BigDecimal> powers) {
        this.speeds = speeds;
        this.powers = powers;
    }

    /**
     * 从原始点构建曲线：按风速升序排序，重复风速保留最后一个功率值。
     */
    public static PowerCurve of(List<BigDecimal> speeds, List<BigDecimal> powers) {
        if (speeds == null || powers == null || speeds.size() != powers.size() || speeds.isEmpty()) {
            return new PowerCurve(new ArrayList<>(), new ArrayList<>());
        }
        Map<BigDecimal, BigDecimal> merged = new LinkedHashMap<>();
        for (int i = 0; i < speeds.size(); i++) {
            BigDecimal s = speeds.get(i);
            BigDecimal p = powers.get(i);
            if (s == null || p == null) {
                continue;
            }
            merged.put(s, p);
        }
        List<BigDecimal> sortedSpeeds = new ArrayList<>(merged.keySet());
        sortedSpeeds.sort(Comparator.naturalOrder());
        List<BigDecimal> sortedPowers = new ArrayList<>();
        for (BigDecimal s : sortedSpeeds) {
            sortedPowers.add(merged.get(s));
        }
        return new PowerCurve(sortedSpeeds, sortedPowers);
    }

    public BigDecimal interpolate(BigDecimal speed) {
        return LinearInterpolator.interpolate(speeds, powers, speed);
    }

    public List<BigDecimal> getSpeeds() {
        return speeds;
    }

    public List<BigDecimal> getPowers() {
        return powers;
    }

    public int size() {
        return speeds.size();
    }

    public boolean isEmpty() {
        return speeds.isEmpty();
    }
}