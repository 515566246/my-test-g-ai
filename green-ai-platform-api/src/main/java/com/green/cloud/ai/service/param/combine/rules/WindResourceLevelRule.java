package com.green.cloud.ai.service.param.combine.rules;

import com.green.cloud.ai.service.param.combine.CombineContext;
import com.green.cloud.ai.service.param.combine.ParamCombineRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 示例组合规则：风速 + 空气密度 + 轮毂高度 → 风资源等级 + 风资源评分
 * <p>
 * 可研、风资源评估、项目建议书三个报告类型共用。
 */
@Slf4j
@Component
public class WindResourceLevelRule implements ParamCombineRule {

    private static final String KEY_WIND_SPEED = "averageWindSpeed";
    private static final String KEY_AIR_DENSITY = "airDensity";
    private static final String KEY_HUB_HEIGHT = "hubHeight";
    private static final String KEY_LEVEL = "windResourceLevel";
    private static final String KEY_SCORE = "windResourceScore";

    @Override
    public String ruleKey() {
        return "WIND_RESOURCE_LEVEL";
    }

    @Override
    public List<String> supportReportTypes() {
        return Arrays.asList("FEASIBILITY_STUDY", "WIND_RESOURCE_ASSESSMENT", "PROJECT_PROPOSAL");
    }

    @Override
    public List<String> requiredKeys() {
        return Collections.singletonList(KEY_WIND_SPEED);
    }

    @Override
    public List<String> produceKeys() {
        return Arrays.asList(KEY_LEVEL, KEY_SCORE);
    }

    @Override
    public Map<String, Object> apply(Map<String, Object> smallParams, CombineContext context) {
        BigDecimal windSpeed = toBigDecimal(smallParams.get(KEY_WIND_SPEED));
        if (windSpeed == null) {
            return Collections.emptyMap();
        }
        BigDecimal airDensity = toBigDecimal(smallParams.get(KEY_AIR_DENSITY));
        BigDecimal hubHeight = toBigDecimal(smallParams.get(KEY_HUB_HEIGHT));

        double speed = windSpeed.doubleValue();
        double densityFactor = airDensity != null ? airDensity.doubleValue() / 1.225 : 1.0;
        double heightFactor = hubHeight != null ? 1.0 + (hubHeight.doubleValue() - 100) * 0.001 : 1.0;
        double score = speed * densityFactor * heightFactor;

        String level;
        if (score >= 7.5) {
            level = "VERY_GOOD";
        } else if (score >= 6.5) {
            level = "GOOD";
        } else if (score >= 5.5) {
            level = "FAIR";
        } else {
            level = "POOR";
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put(KEY_LEVEL, level);
        result.put(KEY_SCORE, BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
        return result;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}