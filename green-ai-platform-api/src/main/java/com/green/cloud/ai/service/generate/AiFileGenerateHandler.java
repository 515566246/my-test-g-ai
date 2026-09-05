
package com.green.cloud.ai.service.generate;

import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.entity.AiFileGenerateTask;

import java.util.List;

/**
 * 项目文件生成处理器（策略接口）
 * 系统内十几种生成类型，每种类型一个实现类，注册为 Spring Bean 后由工厂自动路由
 */
public interface AiFileGenerateHandler {

    /**
     * 路由键：与行表 fileTypeTag（固定页面写死文案）及任务表 generateType 保持一致
     */
    String supportGenerateType();

    /**
     * 执行生成逻辑
     * 约定：本方法内只做"生成文件 + 传存储"，禁止操作行表与任务表，
     * 结果统一由调度器回写（保证事务边界清晰，处理器实现方无需关心落库）
     *
     * @param task 生成任务（params 为触发时的参数快照 JSON）
     * @return 生成产物文件列表，元素结构 {fileId, fileName, fileUrl, fileSuffix}
     *         fileId 约定直接使用 task.getTaskNo()，保证删除/替换定位统一
     */
    List<FileInfoDTO> doGenerate(AiFileGenerateTask task);

    /**
     * 触发生成时补充任务参数快照（需要额外入参的实现类覆写此方法，默认不做处理）
     */
    default void fillTaskParams(AiFileGenerateTask task) {
    }
}
