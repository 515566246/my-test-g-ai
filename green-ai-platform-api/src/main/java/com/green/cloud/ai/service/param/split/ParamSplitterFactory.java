package com.green.cloud.ai.service.param.split;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 拆分器工厂：按 reportType 路由
 */
@Component
public class ParamSplitterFactory {

    private final Map<String, ParamSplitter> splitterMap;

    public ParamSplitterFactory(List<ParamSplitter> splitters) {
        this.splitterMap = splitters.stream()
                .collect(Collectors.toMap(ParamSplitter::supportReportType, Function.identity(), (a, b) -> a));
    }

    public ParamSplitter getSplitter(String reportType) {
        if (reportType == null) {
            return null;
        }
        return splitterMap.get(reportType);
    }
}