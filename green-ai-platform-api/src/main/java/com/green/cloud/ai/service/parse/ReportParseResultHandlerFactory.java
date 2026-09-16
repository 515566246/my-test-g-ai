package com.green.cloud.ai.service.parse;

import com.green.cloud.ai.enums.report.ReportTypeEnum;
import com.green.cloud.ai.service.parse.handler.DefaultParseHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 报告解析结果提取策略工厂
 */
@Slf4j
@Component
public class ReportParseResultHandlerFactory {

    private final Map<String, ReportParseResultHandler> handlerMap;

    public ReportParseResultHandlerFactory(List<ReportParseResultHandler> handlers) {
        this.handlerMap = handlers.stream()
                .collect(Collectors.toMap(ReportParseResultHandler::supportReportType, Function.identity(), (a, b) -> a));
        log.info("[解析策略工厂] 注册策略: {}", handlerMap.keySet());
    }

    /**
     * 按报告大类获取策略，未注册的走默认策略
     *
     * @param reportType 报告大类编码
     * @return 策略实例，不会为 null（兜底返回默认策略）
     */
    public ReportParseResultHandler getHandler(String reportType) {
        ReportParseResultHandler handler = handlerMap.get(reportType);
        if (handler != null) {
            return handler;
        }
        log.info("[解析策略工厂] 未注册报告类型[{}]的策略, 使用默认策略", reportType);
        return handlerMap.get(ReportTypeEnum.getByCode(reportType) != null ? reportType : null) != null
                ? handlerMap.get(reportType)
                : handlerMap.get(DefaultParseHandler.SUPPORT_KEY);
    }
}
