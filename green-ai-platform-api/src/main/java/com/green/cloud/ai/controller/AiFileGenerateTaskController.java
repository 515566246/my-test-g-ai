package com.green.cloud.ai.controller;

import com.green.cloud.ai.entity.AiFileGenerateTask;
import com.green.cloud.ai.service.AiFileGenerateTaskService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 文件生成任务通用接口（非绑定型）
 * 不依赖 AiProjectFile 的生成需求从这里发起，结果只留任务表，调用方轮询获取
 * 若 CommonResult / 请求前缀与项目实际不一致，按现有 Controller 风格调整
 */
@Api(tags = "AI文件生成任务-通用")
@RestController
@RequestMapping("/api/fileGenerateTask")
public class AiFileGenerateTaskController {

    @Resource
    private AiFileGenerateTaskService taskService;

    @PostMapping("/create")
    @ApiOperation("创建通用生成任务(非绑定型,结果只留任务表);仅取generateType/aiProjectId/params")
    public CommonResult<String> create(@RequestBody AiFileGenerateTask task) {
        // 强制非绑定：绑定型必须走行表 /triggerGenerate（有幂等校验和行状态机）
        task.setId(null);
        task.setTaskNo(null);
        task.setProjectFileId(null);
        task.setStatus(null);
        return CommonResult.success(taskService.createTask(task));
    }

    @GetMapping("/getByTaskNo")
    @ApiOperation("按任务编号查询(含status/resultFileList JSON,非绑定型靠它取结果)")
    public CommonResult<AiFileGenerateTask> getByTaskNo(@RequestParam("taskNo") String taskNo) {
        return CommonResult.success(taskService.getByTaskNo(taskNo));
    }

    @PostMapping("/retry")
    @ApiOperation("重试失败任务(新建任务,历史留痕)")
    public CommonResult<String> retry(@RequestParam("taskNo") String taskNo) {
        return CommonResult.success(taskService.retryTask(taskNo));
    }
}
