//package com.green.cloud.ai.infrastructure.schedule;
//
//import com.baomidou.mybatisplus.core.toolkit.Wrappers;
//import com.green.cloud.ai.entity.AiProjectFile;
//import com.green.cloud.ai.service.AiProjectFileService;
//import com.green.cloud.ai.service.ReportProjectService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Slf4j
//@Component
//public class AiProjectFileScheduledTask {
//
//    @Resource
//    private AiProjectFileService aiProjectFileService;
//    @Resource
//    private ReportProjectService reportProjectService;
//
//    /**
//     * 定时扫描并发送通知
//     * 规则：每小时执行一次
//     */
//    @Scheduled(cron = "0 0 * * * ?")
//    public void scanAndNotify() {
//        log.info("========== [定时任务] 开始扫描项目文件通知任务 ==========");
//
//        // 查询条件：
//        // 1. is_notified = 0 (未通知)
//        // 2. notification_time <= 当前时间 (已到达通知时间)
//        List<AiProjectFile> list = aiProjectFileService.list(Wrappers.lambdaQuery(AiProjectFile.class)
//                .eq(AiProjectFile::getIsNotified, 0)
//                .le(AiProjectFile::getNotificationTime, LocalDateTime.now())
//        );
//
//        if (list.isEmpty()) {
//            log.info("[定时任务] 没有需要通知的任务");
//            return;
//        }
//
//        log.info("[定时任务] 扫描到 {} 条需要通知的任务", list.size());
//
//        for (AiProjectFile file : list) {
//            try {
//                // 调用 Service 处理通知
//                aiProjectFileService.processNotification(file);
//            } catch (Exception e) {
//                // processNotification 内部已经有 try-catch 和状态更新，这里的 catch 防止循环中断
//                log.error("[定时任务] 处理文件循环异常", e);
//            }
//        }
//
//        log.info("========== [定时任务] 扫描任务结束 ==========");
//    }
//
//    //todo 新增项目运行任务定时查询
//    @Scheduled(cron = "0 * * * * ?")
//    public void scanAndNotifyProjectRun() {
//        log.info("========== [定时任务] 开始扫描项目运行任务 ==========");
//        // TODO: 添加具体逻辑  "public"."project_relation"  需要添加计算结果轮询标记。
////        reportProjectService
//        log.info("========== [定时任务] 扫描项目运行任务结束 ==========");
//    }
//}
