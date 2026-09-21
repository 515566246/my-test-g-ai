package com.green.cloud.ai.service.param.combine;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 参数组合器（聚合所有 ParamCombineRule）
 * <p>
 * 系统生成场景：输入 = 原始参数 + 拆分出的参数
 * 上传解析场景：输入 = 原始参数 + 用户编辑的参数
 * 组合器不区分来源，统一处理。
 */
@Slf4j
@Component
public class ParamCombiner {

    @Resource
    private List<ParamCombineRule> rules;

    /**
     * 执行组合：按报告类型过滤规则，缺依赖 key 的规则跳过
     *
     * @param smallParams 平铺小参数
     * @param context     上下文
     * @return 组合出的新参数 K-V（只含新增）
     */
    public Map<String, Object> combine(Map<String, Object> smallParams, CombineContext context) {
        Map<String, Object> combined = new LinkedHashMap<>();
        if (smallParams == null || smallParams.isEmpty() || rules == null) {
            return combined;
        }
        for (ParamCombineRule rule : rules) {
            if (!matchesReportType(rule, context.getReportType())) {
                continue;
            }
            if (!hasAllKeys(smallParams, rule.requiredKeys())) {
                continue;
            }
            try {
                Map<String, Object> produced = rule.apply(smallParams, context);
                if (produced != null && !produced.isEmpty()) {
                    combined.putAll(produced);
                    log.debug("[参数组合] 规则 {} 生效, reportId={}, 产出 {} 个 key: {}",
                            rule.ruleKey(), context.getReportId(), produced.size(), produced.keySet());
                }
            } catch (Exception e) {
                log.warn("[参数组合] 规则 {} 执行失败, reportId={}, reportType={}",
                        rule.ruleKey(), context.getReportId(), context.getReportType(), e);
            }
        }
        return combined;
    }

    private boolean matchesReportType(ParamCombineRule rule, String reportType) {
        List<String> supported = rule.supportReportTypes();
        return supported != null && supported.contains(reportType);
    }

    private boolean hasAllKeys(Map<String, Object> params, List<String> requiredKeys) {
        if (requiredKeys == null || requiredKeys.isEmpty()) {
            return true;
        }
        for (String key : requiredKeys) {
            if (params.get(key) == null) {
                return false;
            }
        }
        return true;
    }
}