package com.green.cloud.ai.service.param;

import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 公共参数提供者工厂
 * 按 sourceType 路由到唯一 provider，不合并来源
 */
@Component
public class CommonReportParamProviderFactory {

    private final Map<ReportSourceTypeEnum, CommonReportParamProvider> providerMap;

    public CommonReportParamProviderFactory(List<CommonReportParamProvider> providers) {
        this.providerMap = providers.stream()
                .flatMap(p -> java.util.Arrays.stream(ReportSourceTypeEnum.values())
                        .filter(p::support)
                        .map(t -> Map.entry(t, p)))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a));
    }

    /**
     * 按报告来源类型获取 provider
     *
     * @param sourceType 报告来源类型
     * @return provider，未匹配返回 null
     */
    public CommonReportParamProvider getProvider(ReportSourceTypeEnum sourceType) {
        return sourceType == null ? null : providerMap.get(sourceType);
    }
}
