package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.api.dto.req.report.GenerateTaskPageReqVO;
import com.green.cloud.ai.api.dto.resp.report.GenerateTaskPageItemVO;
import com.green.cloud.ai.entity.AiFileGenerateTask;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 项目文件生成任务 Service
 * 任务状态机：PENDING -> GENERATING -> SUCCESS / FAILED；重试 = 新建任务，历史全留痕
 */
public interface AiFileGenerateTaskService extends IService<AiFileGenerateTask> {

    /**
     * 创建生成任务（PENDING）
     * 会回调匹配 Handler 的 fillTaskParams 补充参数快照；
     * 未注册的生成类型不在此拦截，执行阶段统一置失败（与工厂约定一致）
     *
     * @param task 生成任务（generateType 必填，taskNo 可空由系统生成）
     * @return 任务编号 taskNo
     */
    String createTask(AiFileGenerateTask task);

    /**
     * 重试：以旧任务为模板新建一条 PENDING 任务，旧任务保持终态
     *
     * @param taskNo 旧任务编号（仅 FAILED 任务可重试）
     * @return 新任务编号
     */
    String retryTask(String taskNo);

    /**
     * 按任务编号查询任务
     */
    AiFileGenerateTask getByTaskNo(String taskNo);

    /**
     * 扫描待执行任务（PENDING，按创建时间升序，最多 limit 条）
     */
    List<AiFileGenerateTask> listPendingTasks(int limit);

    /**
     * CAS 抢占：PENDING -> GENERATING，抢不到（并发/已终态）返回 false
     */
    boolean claimTask(Long id);

    /**
     * 执行任务：按 generateType 路由 Handler 生成，并回写结果
     * 内部全量 try/catch，任何异常均转为 FAILED 回写，不向外抛（异常隔离）
     */
    void executeTask(AiFileGenerateTask task);

    /**
     * 回写：任务表 GENERATING -> 终态；绑定型任务（projectFileId 非空）回调行表 handleGenerateCallback
     * 更新带 GENERATING 前置条件，与超时回收并发安全
     */
    void writeBack(AiFileGenerateTask task, boolean isSuccess, List<FileInfoDTO> fileList, String errorMsg);

    /**
     * 超时恢复：GENERATING 超过阈值的任务强制置 FAILED，避免僵死
     */
    void recoverTimeoutTasks();

    PageResult<GenerateTaskPageItemVO> pageGenerateTasks(GenerateTaskPageReqVO pageQuery);

    /**
     * 按 AI项目文件ID 查询生成任务列表
     *
     * @param projectFileId AI项目文件ID
     * @return 任务列表
     */
    java.util.List<GenerateTaskPageItemVO> listByProjectFileId(Long projectFileId);
}
