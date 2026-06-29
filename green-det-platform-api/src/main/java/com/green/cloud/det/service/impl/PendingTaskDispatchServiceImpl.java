package com.green.cloud.det.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.det.entity.DetHoistPlatformScheduleTaskPO;
import com.green.cloud.det.entity.DetRoadScheduleTaskPO;
import com.green.cloud.det.entity.DetSubstationScheduleTaskPO;
import com.green.cloud.det.entity.DetWindTurbineScheduleTaskPO;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import com.green.cloud.det.enums.hoistplatform.HoistPlatformProcessEnum;
import com.green.cloud.det.enums.road.RoadProcessEnum;
import com.green.cloud.det.enums.substation.SubstationProcessEnum;
import com.green.cloud.det.enums.windturbine.WindTurbineProcessEnum;
import com.green.cloud.det.service.PendingTaskDispatchService;
import com.green.cloud.det.service.constructiondata.ConstructionDesignDataService;
import com.green.cloud.det.service.hoistplatform.HoistPlatformScheduleTaskService;
import com.green.cloud.det.service.roadtask.RoadScheduleTaskService;
import com.green.cloud.det.service.substation.SubstationScheduleTaskService;
import com.green.cloud.det.service.windturbine.WindTurbineScheduleTaskService;
import com.green.cloud.framework.common.util.json.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class PendingTaskDispatchServiceImpl implements PendingTaskDispatchService {

    /**
     * 逆向三方算法 URL，从配置文件读取
     */
    @Value("${reverse.algorithm.api.url}")
    private String reverseAlgorithmAddress;

    /**
     * 土石方的量
     */
    @Value("${reverse.algorithm.earthwork.api.path}")
    private String earthworkApiPath;

    /**
     * 钢筋使用量 -暂定风机基础使用
     */
    @Value("${reverse.algorithm.steel_bar.api.path}")
    private String steelBarApiPath;

    @Autowired
    private RoadScheduleTaskService roadScheduleTaskService;

    @Autowired
    private SubstationScheduleTaskService substationScheduleTaskService;

    @Autowired
    private HoistPlatformScheduleTaskService hoistPlatformScheduleTaskService;

    @Autowired
    private WindTurbineScheduleTaskService windTurbineScheduleTaskService;

    @Autowired
    private ConstructionDesignDataService constructionDesignDataService;

    @Resource
    private RestTemplate restTemplate;

    /**
     * 根据类型分发任务
     */
    @Override
    public void dispatchTasksByType(ProjectProcessTypeEnum type) {
        try {
            switch (type) {
                case PROCESS_ROAD:
                    dispatchRoadTasks();
                    break;
                case PROCESS_SUBSTATION:
                    dispatchSubstationTasks();
                    break;
                case PROCESS_HOIST_PLATFORM:
                    dispatchHoistPlatformTasks();
                    break;
                case PROCESS_TURBINE_FOUNDATION:
                    dispatchWindTurbineTasks();
                    break;
                default:
                    log.warn("未知的任务类型: {}", type);
            }
        } catch (Exception e) {
            log.error("[{}] 类型任务分发异常", type.getDesc(), e);
        }
    }

    /**
     * 分发道路任务
     */
    private void dispatchRoadTasks() {
        List<DetRoadScheduleTaskPO> pendingTasks = roadScheduleTaskService.listPendingTasks();
        if (pendingTasks == null || pendingTasks.isEmpty()) {
            log.debug("道路类型：当前没有待处理的任务");
            return;
        }

        log.info("[道路] 发现 {} 个待处理任务，开始逐个分发到 土石方的量", pendingTasks.size());
        for (DetRoadScheduleTaskPO task : pendingTasks) {
            try {
                dispatchSingleTask(task, ProjectProcessTypeEnum.PROCESS_ROAD, earthworkApiPath,
                        (taskId, failReason) -> roadScheduleTaskService.updateToFailed(taskId, failReason),
                        (taskId, thirdPartyUrl, requestParams) -> roadScheduleTaskService.updateToDispatched(taskId, thirdPartyUrl, requestParams));
            } catch (Exception e) {
                log.error("[道路] 任务 [{}] 分发过程中发生异常", task.getTaskNo(), e);
                roadScheduleTaskService.updateToFailed(task.getId(), "分发过程异常: " + e.getMessage());
            }
        }
    }

    /**
     * 分发升压站任务
     */
    private void dispatchSubstationTasks() {
        List<DetSubstationScheduleTaskPO> pendingTasks = substationScheduleTaskService.listPendingTasks();
        if (pendingTasks == null || pendingTasks.isEmpty()) {
            log.debug("[升压站] 当前没有待处理的任务");
            return;
        }

        log.info("[升压站] 发现 {} 个待处理任务，开始逐个分发到土石方的量", pendingTasks.size());
        for (DetSubstationScheduleTaskPO task : pendingTasks) {
            try {
                dispatchSingleTask(task, ProjectProcessTypeEnum.PROCESS_SUBSTATION, earthworkApiPath,
                        (taskId, failReason) -> substationScheduleTaskService.updateToFailed(taskId, failReason),
                        (taskId, thirdPartyUrl, requestParams) -> substationScheduleTaskService.updateToDispatched(taskId, thirdPartyUrl, requestParams));
            } catch (Exception e) {
                log.error("[升压站] 任务 [{}] 分发过程中发生异常", task.getTaskNo(), e);
                substationScheduleTaskService.updateToFailed(task.getId(), "分发过程异常: " + e.getMessage());
            }
        }
    }

    /**
     * 分发吊装平台任务
     */
    private void dispatchHoistPlatformTasks() {
        List<DetHoistPlatformScheduleTaskPO> pendingTasks = hoistPlatformScheduleTaskService.listPendingTasks();
        if (pendingTasks == null || pendingTasks.isEmpty()) {
            log.debug("[吊装平台] 当前没有待处理的任务");
            return;
        }

        log.info("[吊装平台] 发现 {} 个待处理任务，开始逐个分发到土石方的量", pendingTasks.size());
        for (DetHoistPlatformScheduleTaskPO task : pendingTasks) {
            try {
                dispatchSingleTask(task, ProjectProcessTypeEnum.PROCESS_HOIST_PLATFORM, earthworkApiPath,
                        (taskId, failReason) -> hoistPlatformScheduleTaskService.updateToFailed(taskId, failReason),
                        (taskId, thirdPartyUrl, requestParams) -> hoistPlatformScheduleTaskService.updateToDispatched(taskId, thirdPartyUrl, requestParams));
            } catch (Exception e) {
                log.error("[吊装平台] 任务 [{}] 分发过程中发生异常", task.getTaskNo(), e);
                hoistPlatformScheduleTaskService.updateToFailed(task.getId(), "分发过程异常: " + e.getMessage());
            }
        }
    }

    /**
     * 分发风机基础任务
     */
    private void dispatchWindTurbineTasks() {
        List<DetWindTurbineScheduleTaskPO> pendingTasks = windTurbineScheduleTaskService.listPendingTasks();
        if (pendingTasks == null || pendingTasks.isEmpty()) {
            log.debug("[风机基础] 当前没有待处理的任务");
            return;
        }

        log.info("[风机基础] 发现 {} 个待处理任务，开始逐个分发到 算法接口", pendingTasks.size());
        for (DetWindTurbineScheduleTaskPO task : pendingTasks) {
            String url = earthworkApiPath;
            try {
                Integer processCode = task.getProcessCode();
                WindTurbineProcessEnum byCodeByOrder = WindTurbineProcessEnum.getByCodeByOrder(processCode);
                //如果当前工序 绑扎钢筋 获取钢筋的使用量
                if (WindTurbineProcessEnum.REBAR_BINDING.getOrder().equals(processCode)) {
                    url = steelBarApiPath;
                }
                dispatchSingleTask(task, ProjectProcessTypeEnum.PROCESS_TURBINE_FOUNDATION, url,
                        (taskId, failReason) -> windTurbineScheduleTaskService.updateToFailed(taskId, failReason),
                        (taskId, thirdPartyUrl, requestParams) -> windTurbineScheduleTaskService.updateToDispatched(taskId, thirdPartyUrl, requestParams));
            } catch (Exception e) {
                log.error("[风机基础] 任务 [{}] 分发过程中发生异常", task.getTaskNo(), e);
                windTurbineScheduleTaskService.updateToFailed(task.getId(), "分发过程异常: " + e.getMessage());
            }
        }
    }

    /**
     * 通用的任务分发方法
     */
    private <T> Map<String, Object> dispatchSingleTask(T task, ProjectProcessTypeEnum type,
                                                       String apiPath,
                                                       TaskFailCallback failCallback,
                                                       TaskDispatchedCallback dispatchedCallback) {
        Map<String, Object> result = new HashMap<>();

        // 获取任务基本信息
        Long taskId = getTaskId(task);
        String taskNo = getTaskNo(task);
        Integer processCode = getTaskProcessCode(task);
        String processCodeDesc = getTaskProcessDesc(task);
        Long projectId = getProjectId(task);
        Integer fileCount = getFileCount(task);
        Integer specialProcess = getSpecialProcess(task);
        String fileListJson = getFileListJson(task);
        String targetIdentifier = getTargetIdentifier(task);

        String fullUrl = reverseAlgorithmAddress + apiPath;

        try {
            // 构建请求参数
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("taskId", taskId);
            requestParams.put("projectId", projectId);
            requestParams.put("fileCount", fileCount);
            requestParams.put("fileList", fileListJson);
            requestParams.put("taskType", type.getCode());
            requestParams.put("taskTypeDesc", type.getDesc());
            requestParams.put("specialProcess", specialProcess);
            requestParams.put("processCode", processCode);
            requestParams.put("processCodeDesc", processCodeDesc);
            requestParams.put("callbackUrl", "http://47.94.242.53:10099/algorithm/call_back/constructionVolume");

            // 查询 ConstructionData 中的设计值，随请求发送给算法（算法接口契约未定，全量冗余）
            Map<String, Object> designData = constructionDesignDataService.getDesignData(
                    type.getCode(), projectId, targetIdentifier);
            requestParams.put("designData", designData);
            log.info("[{}] 附加设计数据: taskId={}, targetIdentifier={}, designFields={}",
                    type.getDesc(), taskId, targetIdentifier, designData.keySet());

            log.info("[{}] 发送任务给三方接口: taskId={}, taskNo={}, url={}, requestParams={}",
                    type.getDesc(), taskId, taskNo, fullUrl, JsonUtil.obj2json(requestParams));

            // 发送HTTP请求
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestParams, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    fullUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            // 检查响应
            if (response.getStatusCode().is2xxSuccessful()) {
                String body = response.getBody();
                log.info("[{}] 任务分发成功: taskId={}, taskNo={}, response={}",
                        type.getDesc(), taskId, taskNo, body);
                JSONObject entries = JSONUtil.parseObj(body);
                if (entries.getInt("code") == 200) {
                    // 更新任务状态为已分发
                    boolean updated = dispatchedCallback.updateToDispatched(taskId, fullUrl, JsonUtil.obj2json(requestParams));
                    if (updated) {
                        result.put("success", true);
                        result.put("message", "任务已成功分发");
                        result.put("taskId", taskId);
                        result.put("taskNo", taskNo);
                        result.put("status", "DISPATCHED");
                        result.put("response", response.getBody());
                        log.info("[{}] 任务状态更新成功: taskId={}, taskNo={}", type.getDesc(), taskId, taskNo);
                    } else {
                        result.put("success", false);
                        result.put("message", "任务分发状态更新失败");
                    }
                } else {
                    // 更新任务状态为已分发
                    failCallback.updateToFailed(taskId, "任务分发失败: " + response.getBody());
                    result.put("success", false);
                    result.put("response", response.getBody());
                }
            } else {
                result.put("success", false);
                result.put("message", "三方接口返回错误: " + response.getStatusCode());
                result.put("response", response.getBody());
            }
            return result;

        } catch (Exception e) {
            log.error("[{}] 任务分发失败: taskId={}", type.getDesc(), taskId, e);
            failCallback.updateToFailed(taskId, "任务分发失败: " + e.getMessage());
            result.put("success", false);
            result.put("message", "任务分发失败: " + e.getMessage());
            return result;
        }
    }

    private String getTaskProcessDesc(Object task) {
        if (task instanceof DetRoadScheduleTaskPO) {
            return RoadProcessEnum.getByCode(((DetRoadScheduleTaskPO) task).getProcessCode()).getName();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return HoistPlatformProcessEnum.getByCodeByOrder(((DetRoadScheduleTaskPO) task).getProcessCode()).getName();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return SubstationProcessEnum.getByCodeByOrder(((DetRoadScheduleTaskPO) task).getProcessCode()).getName();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return WindTurbineProcessEnum.getByCodeByOrder(((DetRoadScheduleTaskPO) task).getProcessCode()).getName();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    /**
     * 获取任务ID
     */
    private Long getTaskId(Object task) {
        if (task instanceof DetRoadScheduleTaskPO) {
            return ((DetRoadScheduleTaskPO) task).getId();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return ((DetSubstationScheduleTaskPO) task).getId();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return ((DetHoistPlatformScheduleTaskPO) task).getId();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return ((DetWindTurbineScheduleTaskPO) task).getId();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    /**
     * 获取任务编号
     */
    private String getTaskNo(Object task) {
        if (task instanceof DetRoadScheduleTaskPO) {
            return ((DetRoadScheduleTaskPO) task).getTaskNo();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return ((DetSubstationScheduleTaskPO) task).getTaskNo();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return ((DetHoistPlatformScheduleTaskPO) task).getTaskNo();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return ((DetWindTurbineScheduleTaskPO) task).getTaskNo();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    private Integer getTaskProcessCode(Object task) {
        if (task instanceof DetRoadScheduleTaskPO) {
            return ((DetRoadScheduleTaskPO) task).getProcessCode();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return ((DetSubstationScheduleTaskPO) task).getProcessCode();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return ((DetHoistPlatformScheduleTaskPO) task).getProcessCode();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return ((DetWindTurbineScheduleTaskPO) task).getProcessCode();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    /**
     * 获取项目ID
     */
    private Long getProjectId(Object task) {
        if (task instanceof DetRoadScheduleTaskPO) {
            return ((DetRoadScheduleTaskPO) task).getProjectId();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return ((DetSubstationScheduleTaskPO) task).getProjectId();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return ((DetHoistPlatformScheduleTaskPO) task).getProjectId();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return ((DetWindTurbineScheduleTaskPO) task).getProjectId();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    /**
     * 获取文件数量
     */
    private Integer getFileCount(Object task) {
        if (task instanceof DetRoadScheduleTaskPO) {
            return ((DetRoadScheduleTaskPO) task).getFileCount();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return ((DetSubstationScheduleTaskPO) task).getFileCount();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return ((DetHoistPlatformScheduleTaskPO) task).getFileCount();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return ((DetWindTurbineScheduleTaskPO) task).getFileCount();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    /**
     * 获取文件列表JSON
     */
    private String getFileListJson(Object task) {
        if (task instanceof DetRoadScheduleTaskPO) {
            return ((DetRoadScheduleTaskPO) task).getFileListJson();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return ((DetSubstationScheduleTaskPO) task).getFileListJson();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return ((DetHoistPlatformScheduleTaskPO) task).getFileListJson();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return ((DetWindTurbineScheduleTaskPO) task).getFileListJson();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    private Integer getSpecialProcess(Object task) {

        if (task instanceof DetRoadScheduleTaskPO) {
            return ((DetRoadScheduleTaskPO) task).getSpecialProcess();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return ((DetSubstationScheduleTaskPO) task).getSpecialProcess();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return ((DetHoistPlatformScheduleTaskPO) task).getSpecialProcess();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return ((DetWindTurbineScheduleTaskPO) task).getSpecialProcess();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    /**
     * 获取目标标识（用于匹配 ConstructionData 表）
     * 道路=路段名, 风机=风机编号, 吊装=平台编号, 升压站=建筑物名
     */
    private String getTargetIdentifier(Object task) {
        if (task instanceof DetRoadScheduleTaskPO) {
            return ((DetRoadScheduleTaskPO) task).getRoadName();
        } else if (task instanceof DetWindTurbineScheduleTaskPO) {
            return ((DetWindTurbineScheduleTaskPO) task).getTurbineNo();
        } else if (task instanceof DetHoistPlatformScheduleTaskPO) {
            return ((DetHoistPlatformScheduleTaskPO) task).getPlatformCode();
        } else if (task instanceof DetSubstationScheduleTaskPO) {
            return ((DetSubstationScheduleTaskPO) task).getBuildingName();
        }
        throw new IllegalArgumentException("不支持的任务类型: " + task.getClass().getName());
    }

    /**
     * 任务失败回调接口
     */
    @FunctionalInterface
    interface TaskFailCallback {
        void updateToFailed(Long taskId, String failReason);
    }

    /**
     * 任务已分发回调接口
     */
    @FunctionalInterface
    interface TaskDispatchedCallback {
        boolean updateToDispatched(Long taskId, String thirdPartyUrl, String requestParams);
    }
}
