
package com.green.cloud.ai.service.generate;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 生成处理器工厂：启动时自动收集所有 AiFileGenerateHandler 实现，
 * 按 supportGenerateType 注册路由表，调度器按任务 generateType 取处理器
 */
@Component
public class AiFileGenerateHandlerFactory {

    private final Map<String, AiFileGenerateHandler> handlerMap;

    public AiFileGenerateHandlerFactory(List<AiFileGenerateHandler> handlers) {
        this.handlerMap = handlers.stream()
                .collect(Collectors.toMap(AiFileGenerateHandler::supportGenerateType,
                        Function.identity(), (a, b) -> a));
    }

    /**
     * 按生成类型获取处理器；未注册返回 null，由调度器统一置任务失败（"未注册的生成类型"），不静默
     */
    public AiFileGenerateHandler getHandler(String generateType) {
        if (generateType == null) {
            return null;
        }
        return handlerMap.get(generateType);
    }
}
