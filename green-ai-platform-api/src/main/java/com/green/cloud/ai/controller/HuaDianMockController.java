//package com.green.cloud.ai.controller;
//
//import com.alibaba.nacos.common.utils.CollectionUtils;
//import com.green.cloud.ai.api.dto.req.AlgorithmEarthworkDTO;
//import com.green.cloud.ai.entity.DetNewFileProcessPO;
//import com.green.cloud.ai.entity.DetRoadScheduleTaskPO;
//import com.green.cloud.ai.enums.ProjectProcessTypeEnum;
//import com.green.cloud.ai.enums.road.HuadianScheduleTaskStatusEnum;
//import com.green.cloud.ai.service.DetNewFileProcessService;
//import com.green.cloud.ai.service.PendingTaskDispatchService;
//import com.green.cloud.ai.service.roadtask.RoadScheduleTaskService;
//import com.green.cloud.ai.service.roadtask.dto.RoadScheduleTaskDTO;
//import com.green.cloud.ai.service.roadtask.impl.RoadScheduleTaskGenerationService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.security.PermitAll;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/mock/huadian_demo")
//@Api(tags = "华电demo")
//@Slf4j
//public class HuaDianMockController {
//    @Autowired
//    private RoadScheduleTaskService roadScheduleTaskService;
//    @Autowired
//    private DetNewFileProcessService huadianNewFileProcessService;
//    @Autowired
//    private RoadScheduleTaskGenerationService roadScheduleTaskGenerationService;
//    @Autowired
//    private PendingTaskDispatchService pendingTaskDispatchService;
//
//    @GetMapping(value = "/road/createRoadScheduleTask")
//    @ApiOperation(value = "第二步：扫描华电道路每日进度数据是否有更新逻辑")
//    @PermitAll
//    public void createRoadScheduleTask(Long projectId, Integer processType) {
//
//        log.info("开始扫描华电道路每日进度数据");
//        List<DetNewFileProcessPO> huadianNewFileProcessPOS = huadianNewFileProcessService.queryList(projectId, processType);
//
//        try {
//            // 解析文件名并分组生成调度任务
//            List<RoadScheduleTaskDTO> tasks = roadScheduleTaskGenerationService.generateScheduleTasks(huadianNewFileProcessPOS);
//            if (CollectionUtils.isEmpty(tasks)) {
//                log.info("未解析出数据 项目 id：{}", projectId);
//                return;
//            }
//            log.info("解析出 {} 个潜在调度任务", tasks.size());
//            int createdCount = 0;
//            int skippedCount = 0;
//
//            for (RoadScheduleTaskDTO task : tasks) {
//                // 尝试创建调度任务（会自动检查是否已存在完成或处理中的任务）
//                boolean created = roadScheduleTaskService.generateScheduleTask(task, projectId);
//
//                if (created) {
//                    createdCount++;
//                    log.info("创建新任务: 路段={}, 工序={}, 文件数={}, 日期范围={}~{}",
//                            task.getRoadName(), task.getProcessName(),
//                            task.getFileList().size(), task.getStartDate(), task.getEndDate());
//                } else {
//                    skippedCount++;
//                    log.info("跳过任务（已存在完成或处理中的任务）: 路段={}, 工序={}, 日期范围={}~{}",
//                            task.getRoadName(), task.getProcessName(), task.getStartDate(), task.getEndDate());
//                }
//            }
//
//            log.info("扫描完成! 创建新任务: {}, 跳过任务: {}", createdCount, skippedCount);
//
//        } catch (Exception e) {
//            log.error("扫描失败", e);
//        }
//    }
//
//    @GetMapping(value = "/road/startExecuteTask")
//    @ApiOperation(value = "第三步：查询 pending task 任务并发起")
//    @PermitAll
//    public void startExecuteTask(Long projectId) {
//        // 查询所有 PENDING 状态的任务
//        pendingTaskDispatchService.dispatchTasksByType(ProjectProcessTypeEnum.PROCESS_ROAD);
//
//    }
//
//    @GetMapping(value = "/road/listTasksByProjectId")
//    @ApiOperation(value = "第四步：查询所有调度任务-项目维度")
//    @PermitAll
//    public List<DetRoadScheduleTaskPO> listTasksByProjectId(
//            @ApiParam(value = "任务状态", required = false) @RequestParam(value = "projectId", required = false) Long projectId) {
//        try {
//            String status = HuadianScheduleTaskStatusEnum.COMPLETED.getCode();
//            if (projectId != null) {
//                log.info("查询任务，状态: {}, 项目id: {}", status, projectId);
//                List<DetRoadScheduleTaskPO> tasks = roadScheduleTaskService.lambdaQuery()
//                        .eq(DetRoadScheduleTaskPO::getStatus, status)
//                        .eq(DetRoadScheduleTaskPO::getProjectId, projectId)
//                        .orderByDesc(DetRoadScheduleTaskPO::getCreateTime)
//                        .list();
//                log.info("找到 {} 个任务", tasks.size());
//                return tasks;
//            } else {
//                log.info("查询所有任务");
//                List<DetRoadScheduleTaskPO> tasks = roadScheduleTaskService.lambdaQuery()
//                        .orderByDesc(DetRoadScheduleTaskPO::getCreateTime)
//                        .list();
//                log.info("找到 {} 个任务", tasks.size());
//                return tasks;
//            }
//        } catch (Exception e) {
//            log.error("查询任务失败", e);
//            throw new RuntimeException("查询任务失败: " + e.getMessage());
//        }
//    }
//
//    @GetMapping(value = "/getTaskByNo")
//    @ApiOperation(value = "根据任务编号查询任务")
//    @PermitAll
//    public DetRoadScheduleTaskPO getTaskByNo(
//            @ApiParam(value = "任务编号", required = true) @RequestParam("taskNo") String taskNo) {
//        try {
//            log.info("查询任务: taskNo={}", taskNo);
//            DetRoadScheduleTaskPO task = roadScheduleTaskService.getByTaskNo(taskNo);
//            if (task != null) {
//                log.info("任务状态: {}", task.getStatus());
//            } else {
//                log.warn("任务不存在: taskNo={}", taskNo);
//            }
//            return task;
//        } catch (Exception e) {
//            log.error("查询任务失败", e);
//            throw new RuntimeException("查询任务失败: " + e.getMessage());
//        }
//    }
//
//    @PostMapping(value = "/callback_algorithm_road")
//    @ApiOperation(value = "三方回调接口_道路")
//    @PermitAll
//    public Map<String, Object> callback_algorithm_road(
//            @ApiParam(value = "回调数据", required = true) @RequestBody AlgorithmEarthworkDTO callbackData) {
//        Map<String, Object> result = new HashMap<>();
//        try {
//            log.info("收到三方回调: {}", callbackData);
//
//            // 从回调数据中获取三方任务ID
//            Long taskId = callbackData.getTaskId();
//
//            if (taskId == null) {
//                result.put("success", false);
//                result.put("message", "未找到对应的本地任务");
//                return result;
//            }
//
//            // 更新任务状态
//            boolean updated = roadScheduleTaskService.handleCallback(taskId,
//                    callbackData
//            );
//
//            if (updated) {
//                result.put("success", true);
//                result.put("message", "回调处理成功");
//                result.put("taskId", taskId);
//                log.info("回调处理成功: taskId={}", taskId);
//            } else {
//                result.put("success", false);
//                result.put("message", "回调处理失败");
//            }
//
//            return result;
//
//        } catch (Exception e) {
//            log.error("回调处理失败", e);
//            result.put("success", false);
//            result.put("message", "回调处理失败: " + e.getMessage());
//            return result;
//        }
//    }
//
//    @GetMapping(value = "/getPendingTasks")
//    @ApiOperation(value = "获取待分发的任务列表")
//    @PermitAll
//    public List<DetRoadScheduleTaskPO> getPendingTasks() {
//        try {
//            List<DetRoadScheduleTaskPO> tasks = roadScheduleTaskService.lambdaQuery()
//                    .eq(DetRoadScheduleTaskPO::getStatus, HuadianScheduleTaskStatusEnum.PENDING.getCode())
//                    .orderByAsc(DetRoadScheduleTaskPO::getCreateTime)
//                    .list();
//            log.info("找到 {} 个待分发任务", tasks.size());
//            return tasks;
//        } catch (Exception e) {
//            log.error("查询待分发任务失败", e);
//            throw new RuntimeException("查询待分发任务失败: " + e.getMessage());
//        }
//    }
//
//}
