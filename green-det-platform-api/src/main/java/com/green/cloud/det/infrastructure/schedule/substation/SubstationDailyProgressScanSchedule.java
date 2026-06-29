package com.green.cloud.det.infrastructure.schedule.substation;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.green.cloud.det.api.dto.HuadianProject;
import com.green.cloud.det.entity.DetNewFileProcessPO;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.service.ProjectService;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.substation.SubstationScheduleTaskService;
import com.green.cloud.det.service.substation.dto.SubstationScheduleTaskDTO;
import com.green.cloud.det.service.substation.impl.SubstationScheduleTaskGenerationService;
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
 * 每日升压站进度扫描定时任务 - 通过扫描后的文件尝试创建任务
 * <p>
 * 每天凌晨 2:00 执行
 * </p>
 * <p>
 * 升压站文件名格式：S01-04-0-251114
 * - S01：升压站单个建筑物/构筑物类型
 * - 04：施工工序代码
 * - 0：当前工序的施工完工状态（0未完工，1完工）
 * - 251114：日期（25年11月14日）
 * </p>
 */
@Configuration
@EnableScheduling
@Slf4j
public class SubstationDailyProgressScanSchedule {

    @Autowired
    private DetNewFileProcessService detNewFileProcessService;
    @Autowired
    private SubstationScheduleTaskGenerationService substationScheduleTaskGenerationService;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private SubstationScheduleTaskService substationScheduleTaskService;

    /**
     * 每天凌晨 2:00 执行
     * cron 表达式：秒 分 时 日 月 周 年（可选）
     * 0 0 2 * * ? 表示每天 02:00:00 执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailySubstationProgressScan() {
        log.info("=== 开始执行每日升压站进度扫描定时任务 ===");

        try {
            List<HuadianProject> huadianProjects = projectService.selectProcessStatusProjects();

            if (CollectionUtils.isEmpty(huadianProjects)) {
                log.info("未查询到正在进行中项目数据");
                return;
            }

            List<DetNewFileProcessPO> huadianNewFileProcessPOS = new ArrayList<>();
            huadianProjects.forEach(huadianProject -> {
                List<DetNewFileProcessPO> detNewFileProcessPOS = detNewFileProcessService.queryList(
                        huadianProject.getProjectId(),
                        ProjectProcessTypeEnum.PROCESS_SUBSTATION.getCode()
                );
                huadianNewFileProcessPOS.addAll(detNewFileProcessPOS.stream()
                        .filter(detNewFileProcessPO ->
                                !Objects.equals(detNewFileProcessPO.getProcessStatus(), FileProcessStatusEnum.PROCESSED.getCode()))
                        .toList());
            });

            if (huadianNewFileProcessPOS.isEmpty()) {
                log.info("未查询到待处理的升压站进度文件数据");
                return;
            }

            try {
                // 解析文件名并分组生成调度任务
                List<SubstationScheduleTaskDTO> tasks = substationScheduleTaskGenerationService.generateScheduleTasks(huadianNewFileProcessPOS);

                if (CollectionUtils.isEmpty(tasks)) {
                    log.info("升压站未生成任何调度任务");
                    return;
                }

                log.info("升压站解析出 {} 个潜在调度任务", tasks.size());

                int createdCount = 0;
                int skippedCount = 0;

                for (SubstationScheduleTaskDTO task : tasks) {
                    // 尝试创建调度任务（会自动检查是否已存在完成或处理中的任务）
                    boolean created = substationScheduleTaskService.generateScheduleTask(task, task.getProjectId());
                    if (created) {
                        createdCount++;
                        log.info("创建升压站新任务: 建筑物={}, 工序={}, 文件数={}, 日期范围={}~{}",
                                task.getBuildingCode(), task.getProcessName(),
                                task.getFileList() != null ? task.getFileList().size() : 0,
                                task.getStartDate(), task.getEndDate());
                    } else {
                        skippedCount++;
                        log.info("跳过升压站任务（已存在完成或处理中的任务）: 建筑物={}, 工序={}, 日期范围={}~{}",
                                task.getBuildingCode(), task.getProcessName(),
                                task.getStartDate(), task.getEndDate());
                    }
                }

                log.info("升压站扫描完成! 创建新任务: {}, 跳过任务: {}", createdCount, skippedCount);

            } catch (Exception e) {
                log.error("升压站扫描失败", e);
            }

            log.info("=== 每日升压站进度扫描定时任务执行完成 ===");
        } catch (Exception e) {
            log.error("每日升压站扫描定时任务执行异常", e);
        }
    }

    /**
     * 应用启动时输出定时任务配置信息
     */
    @PostConstruct
    public void init() {
        log.info("SubstationDailyProgressScanSchedule 升压站定时任务已初始化，执行时间：每天 02:00:00");
    }
}
