package com.green.cloud.det.infrastructure.schedule;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.det.entity.DetHoistPlatformScheduleTaskPO;
import com.green.cloud.det.entity.DetRoadScheduleTaskPO;
import com.green.cloud.det.entity.DetSubstationScheduleTaskPO;
import com.green.cloud.det.entity.DetWindTurbineScheduleTaskPO;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import com.green.cloud.det.enums.windturbine.WindTurbineProcessEnum;
import com.green.cloud.det.service.PendingTaskDispatchService;
import com.green.cloud.det.service.hoistplatform.HoistPlatformScheduleTaskService;
import com.green.cloud.det.service.roadtask.RoadScheduleTaskService;
import com.green.cloud.det.service.substation.SubstationScheduleTaskService;
import com.green.cloud.det.service.constructiondata.ConstructionDesignDataService;
import com.green.cloud.det.service.windturbine.WindTurbineScheduleTaskService;
import com.green.cloud.framework.common.util.json.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统一待处理任务分发定时任务
 * <p>
 * 每五分钟查询一次 PENDING 状态的任务，并调用三方接口进行分发处理
 * 支持：道路、升压站、吊装平台、风机基础四种类型
 * </p>
 * <p>
 * 注意：需要在启动类上添加 @EnableScheduling 注解
 * </p>
 */
@Configuration
@EnableScheduling
@Slf4j
public class PendingTaskDispatchSchedule {

       @Autowired
    private PendingTaskDispatchService pendingTaskDispatchService;

    /**
     * 每五分钟执行一次
     * cron 表达式：秒 分 时 日 月 周 年（可选）
     * 0 *5 * * * ? 表示每 5 分钟的 0 秒执行
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void dispatchPendingTasks() {
        log.info("[{}] 开始执行统一待处理任务分发定时任务", LocalDateTime.now());

        try {
            for (ProjectProcessTypeEnum value : ProjectProcessTypeEnum.PROCESS_ALL) {
                pendingTaskDispatchService.dispatchTasksByType(value);
            }
        } catch (Exception e) {
            log.error("统一待处理任务分发定时任务执行异常", e);
        }
    }


    @PostConstruct
    public void init() {
        log.info("PendingTaskDispatchSchedule 定时任务已初始化，执行时间：每5分钟执行一次");
        log.info("支持的类型: 道路(PROCESS_ROAD)、升压站(PROCESS_SUBSTATION)、吊装平台(PROCESS_HOIST_PLATFORM)、风机基础(PROCESS_TURBINE_FOUNDATION)");
    }
}
