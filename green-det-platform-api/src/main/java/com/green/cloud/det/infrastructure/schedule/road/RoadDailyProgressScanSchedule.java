package com.green.cloud.det.infrastructure.schedule.road;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.green.cloud.det.api.dto.HuadianProject;
import com.green.cloud.det.entity.DetNewFileProcessPO;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.service.ProjectService;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.roadtask.impl.RoadScheduleTaskGenerationService;
import com.green.cloud.det.service.roadtask.RoadScheduleTaskService;
import com.green.cloud.det.service.roadtask.dto.RoadScheduleTaskDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 每日道路进度扫描定时任务 -通过扫描后的文件尝试创建任务
 * <p>
 * 每天凌晨 2:00 自动执行华电道路每日进度数据扫描逻辑
 * </p>
 * <p>
 * 注意：需要在启动类上添加 @EnableScheduling 注解启用定时任务
 * </p>
 */
@Configuration
@EnableScheduling
@Slf4j
public class RoadDailyProgressScanSchedule {

    @Autowired
    private DetNewFileProcessService detNewFileProcessService;
    @Autowired
    private RoadScheduleTaskGenerationService roadScheduleTaskGenerationService;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private RoadScheduleTaskService roadScheduleTaskService;

    /**
     * 每天凌晨 2:00 执行
     * cron 表达式：秒 分 时 日 月 周 年（可选）
     * 0 0 2 * * ? 表示每天 02:00:00 执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyRoadProgressScan() {
        log.info("=== 开始执行每日道路进度扫描定时任务 ===");

        try {

            List<HuadianProject> huadianProjects = projectService.selectProcessStatusProjects();

            if (CollectionUtils.isEmpty(huadianProjects)) {
                log.info("未查询到正在进行中项目数据");
                return;
            }

            List<DetNewFileProcessPO> huadianNewFileProcessPOS = new ArrayList<>();
            huadianProjects.forEach(huadianProject -> {
                List<DetNewFileProcessPO> detNewFileProcessPOS = detNewFileProcessService.queryList(huadianProject.getProjectId(), ProjectProcessTypeEnum.PROCESS_ROAD.getCode());
                huadianNewFileProcessPOS.addAll(detNewFileProcessPOS);
            });
            if (huadianNewFileProcessPOS.isEmpty()) {
                log.info("未查询到待处理的道路进度文件数据");
                return;
            }

            try {
                // 解析文件名并分组生成调度任务
                List<RoadScheduleTaskDTO> tasks = roadScheduleTaskGenerationService.generateScheduleTasks(huadianNewFileProcessPOS);
                if (CollectionUtils.isEmpty(tasks)) {
                    log.info("未查询到待处理的道路进度文件数据");
                    return;
                }
                log.info("解析出 {} 个潜在调度任务", tasks.size());
                int createdCount = 0;
                int skippedCount = 0;

                for (RoadScheduleTaskDTO task : tasks) {
                    // 尝试创建调度任务（会自动检查是否已存在完成或处理中的任务）
                    boolean created = roadScheduleTaskService.generateScheduleTask(task, task.getProjectId());
                    if (created) {
                        createdCount++;
                        log.info("创建新任务: 路段={}, 工序={}, 文件数={}, 日期范围={}~{}",
                                task.getRoadName(), task.getProcessName(),
                                task.getFileList().size(), task.getStartDate(), task.getEndDate());
                    } else {
                        skippedCount++;
                        log.info("跳过任务（已存在完成或处理中的任务）: 路段={}, 工序={}, 日期范围={}~{}",
                                task.getRoadName(), task.getProcessName(), task.getStartDate(), task.getEndDate());
                    }
                }

                log.info("扫描完成! 创建新任务: {}, 跳过任务: {}", createdCount, skippedCount);

            } catch (Exception e) {
                log.error("扫描失败", e);
            }

            log.info("=== 每日道路进度扫描定时任务执行完成 ===");
        } catch (Exception e) {
            log.error("每日道路进度扫描定时任务执行异常", e);
        }
    }

    /**
     * 应用启动时输出定时任务配置信息
     */
    @PostConstruct
    public void init() {
        log.info("DailyRoadProgressScanSchedule 定时任务已初始化，执行时间：每天 02:00:00");
    }
}