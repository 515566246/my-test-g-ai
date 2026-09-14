package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.entity.AiFileGenerateTask;
import com.green.cloud.ai.enums.geography.AiGenerateStatusEnum;
import com.green.cloud.ai.mapper.AiFileGenerateTaskMapper;
import com.green.cloud.ai.service.AiFileGenerateTaskService;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.ai.service.generate.AiFileGenerateHandler;
import com.green.cloud.ai.service.generate.AiFileGenerateHandlerFactory;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.util.json.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class AiFileGenerateTaskServiceImpl extends ServiceImpl<AiFileGenerateTaskMapper, AiFileGenerateTask>
        implements AiFileGenerateTaskService {

    /** 抢占后超过该时长仍为 GENERATING 视为僵死任务，按分钟计 */
    private static final int GENERATE_TIMEOUT_MINUTES = 30;

    /** 单轮扫描/回收的最大条数 */
    private static final int SCAN_BATCH_SIZE = 50;

    private static final DateTimeFormatter TASK_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    @Resource
    private AiFileGenerateHandlerFactory handlerFactory;

    /**
     * 行表回写走 AiProjectFileService.handleGenerateCallback；
     * 批次3 triggerFileGenerate 会反向依赖本 Service，@Lazy 打断循环依赖
     */
    @Resource
    @Lazy
    private AiProjectFileService aiProjectFileService;

    @Override
    public String createTask(AiFileGenerateTask task) {
        if (StrUtil.isBlank(task.getTaskNo())) {
            task.setTaskNo(generateTaskNo());
        }
        task.setStatus(AiGenerateStatusEnum.PENDING.getStatus());
        if (task.getRetryCount() == null) {
            task.setRetryCount(0);
        }
        // 处理器补充触发参数快照（需要额外入参的实现在 fillTaskParams 里组装 params JSON）
        AiFileGenerateHandler handler = handlerFactory.getHandler(task.getGenerateType());
        if (handler != null) {
            handler.fillTaskParams(task);
        }
        baseMapper.insert(task);
        log.info("[生成任务] 创建任务成功, taskNo: {}, generateType: {}, projectFileId: {}",
                task.getTaskNo(), task.getGenerateType(), task.getProjectFileId());
        return task.getTaskNo();
    }

    @Override
    public String retryTask(String taskNo) {
        AiFileGenerateTask oldTask = getByTaskNo(taskNo);
        if (oldTask == null) {
            throw new ServiceException(404, "生成任务不存在: " + taskNo);
        }
        if (!AiGenerateStatusEnum.FAILED.getStatus().equals(oldTask.getStatus())) {
            throw new ServiceException(400, "仅失败任务可重试, 当前状态: " + oldTask.getStatus());
        }
        AiFileGenerateTask newTask = new AiFileGenerateTask();
        newTask.setTaskNo(generateTaskNo());
        newTask.setGenerateType(oldTask.getGenerateType());
        newTask.setAiProjectId(oldTask.getAiProjectId());
        newTask.setProjectFileId(oldTask.getProjectFileId());
        newTask.setParams(oldTask.getParams());
        newTask.setStatus(AiGenerateStatusEnum.PENDING.getStatus());
        // 重试 = 新建任务，retryCount 携带链路深度
        newTask.setRetryCount(oldTask.getRetryCount() == null ? 1 : oldTask.getRetryCount() + 1);
        baseMapper.insert(newTask);
        log.info("[生成任务] 重试创建新任务, 旧taskNo: {}, 新taskNo: {}, retryCount: {}",
                taskNo, newTask.getTaskNo(), newTask.getRetryCount());
        return newTask.getTaskNo();
    }

    @Override
    public AiFileGenerateTask getByTaskNo(String taskNo) {
        return baseMapper.selectOne(Wrappers.lambdaQuery(AiFileGenerateTask.class)
                .eq(AiFileGenerateTask::getTaskNo, taskNo)
                .last("LIMIT 1"));
    }

    @Override
    public List<AiFileGenerateTask> listPendingTasks(int limit) {
        // 5 秒缓冲：规避"触发流程(createTask→行CAS)未完成即被调度器抢跑"的毫秒级竞态，
        // 避免行表 task_id 尚未写入时回调落空导致行卡 GENERATING
        return baseMapper.selectList(Wrappers.lambdaQuery(AiFileGenerateTask.class)
                .eq(AiFileGenerateTask::getStatus, AiGenerateStatusEnum.PENDING.getStatus())
                .le(AiFileGenerateTask::getCreateTime, LocalDateTime.now().minusSeconds(5))
                .orderByAsc(AiFileGenerateTask::getCreateTime)
                .last("LIMIT " + limit));
    }


    @Override
    public boolean claimTask(Long id) {
        // CAS 抢占：只有仍是 PENDING 的行才会被置为 GENERATING，天然防并发重复执行；
        // 显式刷 update_time，超时扫描从抢占时刻起算
        return baseMapper.update(null, Wrappers.lambdaUpdate(AiFileGenerateTask.class)
                .eq(AiFileGenerateTask::getId, id)
                .eq(AiFileGenerateTask::getStatus, AiGenerateStatusEnum.PENDING.getStatus())
                .set(AiFileGenerateTask::getStatus, AiGenerateStatusEnum.GENERATING.getStatus())
                .set(AiFileGenerateTask::getUpdateTime, LocalDateTime.now())) > 0;
    }

    @Override
    public void executeTask(AiFileGenerateTask task) {
        AiFileGenerateHandler handler = handlerFactory.getHandler(task.getGenerateType());
        if (handler == null) {
            // 工厂约定：未注册类型不静默，直接置任务失败
            writeBack(task, false, null, "未注册的生成类型: " + task.getGenerateType());
            return;
        }
        try {
            List<FileInfoDTO> fileList = handler.doGenerate(task);
            if (CollUtil.isEmpty(fileList)) {
                // 成功但零产物视为失败，避免行表出现 SUCCESS 但无文件的歧义状态
                writeBack(task, false, null, "生成完成但未返回任何文件");
                return;
            }
            writeBack(task, true, fileList, null);
        } catch (Exception e) {
            log.error("[生成任务] 执行异常, taskNo: {}, generateType: {}", task.getTaskNo(), task.getGenerateType(), e);
            writeBack(task, false, null, "生成异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void writeBack(AiFileGenerateTask task, boolean isSuccess, List<FileInfoDTO> fileList, String errorMsg) {
        String targetStatus = isSuccess ? AiGenerateStatusEnum.SUCCESS.getStatus() : AiGenerateStatusEnum.FAILED.getStatus();
        // 带 GENERATING 前置条件：与超时回收互斥，更新不中说明任务已被其它路径终态化
        int rows = baseMapper.update(null, Wrappers.lambdaUpdate(AiFileGenerateTask.class)
                .eq(AiFileGenerateTask::getId, task.getId())
                .eq(AiFileGenerateTask::getStatus, AiGenerateStatusEnum.GENERATING.getStatus())
                .set(AiFileGenerateTask::getStatus, targetStatus)
                .set(AiFileGenerateTask::getResultFileList,
                        isSuccess ? JsonUtils.toJsonString(fileList == null ? Collections.emptyList() : fileList) : null)
                .set(AiFileGenerateTask::getErrorMsg, errorMsg)
                .set(AiFileGenerateTask::getUpdateTime, LocalDateTime.now()));
        if (rows == 0) {
            log.warn("[生成任务] 回写跳过（任务已非GENERATING）, taskNo: {}, 期望终态: {}", task.getTaskNo(), targetStatus);
            return;
        }
        // 绑定型任务回调行表（generate_status/generated_time/文件列表由 handleGenerateCallback 维护）
        if (task.getProjectFileId() != null) {
            try {
                aiProjectFileService.handleGenerateCallback(task.getTaskNo(), isSuccess, fileList, errorMsg);
            } catch (Exception e) {
                // 行表回调失败不回滚任务终态（避免任务卡 GENERATING），留日志人工介入
                log.error("[生成任务] 行表回调失败, taskNo: {}, projectFileId: {}",
                        task.getTaskNo(), task.getProjectFileId(), e);
            }
        }
        log.info("[生成任务] 回写完成, taskNo: {}, 状态: {}", task.getTaskNo(), targetStatus);
    }

    @Override
    public void recoverTimeoutTasks() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(GENERATE_TIMEOUT_MINUTES);
        List<AiFileGenerateTask> timeoutTasks = baseMapper.selectList(Wrappers.lambdaQuery(AiFileGenerateTask.class)
                .eq(AiFileGenerateTask::getStatus, AiGenerateStatusEnum.GENERATING.getStatus())
                .le(AiFileGenerateTask::getUpdateTime, deadline)
                .last("LIMIT " + SCAN_BATCH_SIZE));
        if (CollUtil.isEmpty(timeoutTasks)) {
            return;
        }
        log.warn("[生成任务] 扫描到 {} 条超时任务, 将强制置为FAILED", timeoutTasks.size());
        for (AiFileGenerateTask task : timeoutTasks) {
            try {
                writeBack(task, false, null,
                        "生成超时（超过" + GENERATE_TIMEOUT_MINUTES + "分钟），任务已被系统回收，请重试");
            } catch (Exception e) {
                log.error("[生成任务] 超时回收异常, taskNo: {}", task.getTaskNo(), e);
            }
        }
    }

    private synchronized String generateTaskNo() {
        for (int i = 0; i < 3; i++) {
            String candidate = "FG" + LocalDateTime.now().format(TASK_NO_FORMATTER) + RandomUtil.randomNumbers(4);
            Long count = baseMapper.selectCount(Wrappers.lambdaQuery(AiFileGenerateTask.class)
                    .eq(AiFileGenerateTask::getTaskNo, candidate));
            if (count == null || count == 0) {
                return candidate;
            }
            log.warn("[生成任务] taskNo 碰撞重试: {}, 次数: {}", candidate, i + 1);
        }
        return "FG" + IdUtil.fastSimpleUUID();
    }
}
