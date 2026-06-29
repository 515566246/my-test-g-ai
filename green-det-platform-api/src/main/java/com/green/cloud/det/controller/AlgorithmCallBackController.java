package com.green.cloud.det.controller;

import com.green.cloud.det.api.dto.req.AlgorithmEarthworkDTO;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import com.green.cloud.det.service.comparison.ComparisonCallbackService;
import com.green.cloud.det.service.hoistplatform.HoistPlatformScheduleTaskService;
import com.green.cloud.det.service.roadtask.RoadScheduleTaskService;
import com.green.cloud.det.service.substation.SubstationScheduleTaskService;
import com.green.cloud.det.service.windturbine.WindTurbineScheduleTaskService;
import com.green.cloud.framework.common.util.json.JsonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 算法回调控制器（唯一入口）
 * <p>
 * 处理三方算法的回调请求。支持道路、升压站、吊装平台、风机基础四种类型。
 * 一次 earthwork 回调中可同时携带土石方体积数据 + 工程量对比指标数据，
 * 后端内部解耦处理，算法侧不感知对比存储逻辑。
 * </p>
 */
@RestController
@RequestMapping("/algorithm/call_back")
@Api(tags = "算法回调")
@Slf4j
public class AlgorithmCallBackController {

    private final RoadScheduleTaskService roadScheduleTaskService;
    private final SubstationScheduleTaskService substationScheduleTaskService;
    private final HoistPlatformScheduleTaskService hoistPlatformScheduleTaskService;
    private final WindTurbineScheduleTaskService windTurbineScheduleTaskService;
    private final ComparisonCallbackService comparisonCallbackService;

    @Autowired
    public AlgorithmCallBackController(
            RoadScheduleTaskService roadScheduleTaskService,
            SubstationScheduleTaskService substationScheduleTaskService,
            HoistPlatformScheduleTaskService hoistPlatformScheduleTaskService,
            WindTurbineScheduleTaskService windTurbineScheduleTaskService,
            ComparisonCallbackService comparisonCallbackService) {
        this.roadScheduleTaskService = roadScheduleTaskService;
        this.substationScheduleTaskService = substationScheduleTaskService;
        this.hoistPlatformScheduleTaskService = hoistPlatformScheduleTaskService;
        this.windTurbineScheduleTaskService = windTurbineScheduleTaskService;
        this.comparisonCallbackService = comparisonCallbackService;
    }

    @PostMapping(value = "/constructionVolume")
    @ApiOperation(value = "三方回调接口（含工程量对比数据）")
    @PermitAll
    public Map<String, Object> earthwork(
            @ApiParam(value = "回调数据", required = true) @RequestBody AlgorithmEarthworkDTO callbackData) {
        Map<String, Object> result = new HashMap<>();
        if (Objects.isNull(callbackData)) {
            result.put("success", false);
            result.put("message", "缺少回调数据");
            return result;
        }
        Integer taskType = callbackData.getTaskType();
        ProjectProcessTypeEnum projectProcessTypeEnum = ProjectProcessTypeEnum.getByCode(taskType);
        if (Objects.isNull(projectProcessTypeEnum)) {
            result.put("success", false);
            result.put("message", "无此类型数据");
            return result;
        }

        switch (taskType) {
            case 1:
                return doCallback(callbackData,
                        roadScheduleTaskService::handleCallback);
            case 2:
                return doCallback(callbackData,
                        windTurbineScheduleTaskService::handleCallback);
            case 3:
                return doCallback(callbackData,
                        hoistPlatformScheduleTaskService::handleCallback);
            case 4:
                return doCallback(callbackData,
                        substationScheduleTaskService::handleCallback);
            default:
                result.put("success", false);
                result.put("message", "执行失败");
                return result;
        }
    }

    /**
     * 通用回调处理方法
     * <p>
     * Step 1: 处理土石方体积数据（调用各域 handleCallback）
     * Step 2: 顺带处理工程量对比指标数据（如果携带了 comparisonIndicators）
     * </p>
     *
     * @param callbackData    回调数据
     * @param callbackHandler 回调处理函数
     * @return 处理结果（含土石方状态 + 对比数据状态）
     */
    private Map<String, Object> doCallback(
            AlgorithmEarthworkDTO callbackData,
            CallbackHandler callbackHandler) {

        Map<String, Object> result = new HashMap<>();
        try {
            log.info("[{}] 收到三方回调: {}", callbackData.getTaskType(), JsonUtil.obj2json(callbackData));

            Long taskId = callbackData.getTaskId();
            if (taskId == null) {
                result.put("success", false);
                result.put("message", "缺少任务ID");
                return result;
            }

            // Step 1: 土石方数据处理
            boolean earthworkUpdated = callbackHandler.handle(taskId, callbackData);

            result.put("success", earthworkUpdated);
            result.put("message", earthworkUpdated ? "回调处理成功" : "回调处理失败");
            result.put("taskId", taskId);
            if (earthworkUpdated) {
                log.info("[{}] 土石方回调处理成功: taskId={}", callbackData.getTaskType(), taskId);
            }

            // Step 2: 顺带处理工程量对比数据（可选，算法未推送时跳过）


            return result;

        } catch (Exception e) {
            log.error("[{}] 回调处理失败", callbackData.getTaskType(), e);
            result.put("success", false);
            result.put("message", "回调处理失败: " + e.getMessage());
            return result;
        }
    }

    /**
     * 回调处理函数接口
     */
    @FunctionalInterface
    interface CallbackHandler {
        boolean handle(Long taskId, AlgorithmEarthworkDTO callbackData);
    }
}
