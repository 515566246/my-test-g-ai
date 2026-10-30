
package com.green.cloud.ai.service.generate;

import com.green.cloud.ai.entity.AiFileGenerateTask;

/**
 * 项目文件生成处理器（策略接口）
 * 系统内十几种生成类型，每种类型一个实现类，注册为 Spring Bean 后由工厂自动路由
 */
public interface AiFileGenerateHandler {

    String supportGenerateType();

    AiFileGenerateResult doGenerate(AiFileGenerateTask task);

    default void fillTaskParams(AiFileGenerateTask task) {
    }
}
