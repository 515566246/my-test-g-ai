//package com.green.cloud.ai.infrastructure.schedule;
//
//import com.green.cloud.ai.entity.AiFileGenerateTask;
//import com.green.cloud.ai.service.AiFileGenerateTaskService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//import java.util.List;
//
///**
// * 项目文件生成任务调度
// * 30s 轮询 PENDING 任务 -> CAS 抢占 -> 执行 -> 回写；
// * 独立方法做超时扫描，回收僵死任务（进程崩溃/回写中断导致的 GENERATING 残留）
// */
//@Slf4j
//@Component
//public class AiFileGenerateScheduledTask {
//
//    private static final int SCAN_BATCH_SIZE = 50;
//
//    @Resource
//    private AiFileGenerateTaskService taskService;
//
//    /**
//     * fixedDelay：上一轮跑完再计时，天然防本方法重入；
//     * 每条任务独立 try/catch，单条失败不影响本轮其它任务（异常隔离）
//     */
//    @Scheduled(fixedDelay = 30_000, initialDelay = 15_000)
//    public void scanAndExecuteGenerateTask() {
//        List<AiFileGenerateTask> pendingTasks = taskService.listPendingTasks(SCAN_BATCH_SIZE);
//        if (pendingTasks.isEmpty()) {
//            return;
//        }
//        log.info("[生成任务调度] 本轮扫描到 {} 条待执行任务", pendingTasks.size());
//        for (AiFileGenerateTask task : pendingTasks) {
//            try {
//                // CAS 抢占，抢不到说明已被其它实例/线程处理
//                if (!taskService.claimTask(task.getId())) {
//                    continue;
//                }
//                taskService.executeTask(task);
//            } catch (Exception e) {
//                log.error("[生成任务调度] 任务调度执行异常, taskNo: {}", task.getTaskNo(), e);
//            }
//        }
//    }
//
//    /**
//     * 每 60s 扫描一次超时任务：GENERATING 超过阈值强制置 FAILED
//     */
//    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
//    public void recoverTimeoutGenerateTask() {
//        try {
//            taskService.recoverTimeoutTasks();
//        } catch (Exception e) {
//            log.error("[生成任务调度] 超时任务扫描异常", e);
//        }
//    }
//}
