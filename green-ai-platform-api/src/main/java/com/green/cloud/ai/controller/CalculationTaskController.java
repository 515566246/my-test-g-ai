package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ai.AiProjectCreateReqVO;
import com.green.cloud.ai.api.dto.resp.ai.CalculationTaskPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.CalculationTaskRespDTO;
import com.green.cloud.ai.entity.CalculationTask;
import com.green.cloud.ai.service.CalculationTaskService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.util.List;

/**
 *  控制器
 */
@RestController
@RequestMapping("/api/calculationTask")
@Api(tags = "智能选址计算")
@Slf4j
@RequiredArgsConstructor
public class CalculationTaskController {

    private final CalculationTaskService service;

    @ApiOperation("创建")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<String> create(String calculationAreaCode) {
        CalculationTask calculationTask = new CalculationTask();
        calculationTask.setCalculationAreaCode(calculationAreaCode);
        String taskId = service.createCalculationTask(calculationTask);
        return CommonResult.success(taskId);
    }

    @PostMapping("/retry/{taskId}")
    @Operation(summary = "根据任务ID重新调用接口（重试）")
    @PermitAll
    public CommonResult<String> retry(@PathVariable String taskId) {
        service.retryCalculationTask(taskId);
        return CommonResult.success( "重试任务提交成功，任务ID: " + taskId);
    }

    @ApiOperation("取消计算任务")
    @PostMapping("/cancel/{taskId}")
    @PermitAll
    public CommonResult<Boolean> cancel(@PathVariable String taskId) {
        service.cancelCalculationTask(taskId);
        return CommonResult.success(true);
    }

    @ApiOperation("接收第三方回调")
    @PostMapping("/callback/{taskId}")
    @PermitAll // 注意：生产环境中建议校验回调签名或Token以保证安全
    public CommonResult<Boolean> callback(@PathVariable String taskId, @RequestBody List<AiProjectCreateReqVO> callbackData) {
        log.info("接收到第三方回调，任务ID: {}, 回调数据: {}", taskId, JsonUtils.toJsonString(callbackData));
        service.handleCallback(taskId, callbackData);
        return CommonResult.success(true);
    }


    @ApiOperation("更新")
    @PutMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody CalculationTask updateReqDTO) {
        service.updateCalculationTask(updateReqDTO);
        return CommonResult.success(true);
    }

    @ApiOperation("删除")
    @DeleteMapping("/delete")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.deleteCalculationTask(id);
        return CommonResult.success(true);
    }

    @ApiOperation("获取详情")
    @GetMapping("/get")
    @PermitAll
    public CommonResult<CalculationTask> get(@RequestParam("id") Long id) {
        CalculationTask respDTO = service.getCalculationTask(id);
        return CommonResult.success(respDTO);
    }

    @ApiOperation("获取下个任务编号")
    @GetMapping("/generateNewTaskId")
    @PermitAll
    public CommonResult<String> generateNewTaskId() {
        String result = service.generateNewTaskId();
        return CommonResult.success(result);
    }

    @ApiOperation("分页查询")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<CalculationTaskRespDTO>> page(CalculationTaskPageReqVO pageReqDTO) {
        PageResult<CalculationTaskRespDTO> pageResult = service.getCalculationTaskPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }
}