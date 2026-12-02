package com.green.cloud.ai.controller;

import com.green.cloud.ai.service.postReport.PostReportProcessService;
import com.green.cloud.ai.service.postReport.vo.PostReportExecuteResultVO;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

import static com.green.cloud.framework.common.pojo.CommonResult.success;

/**
 * 后评价数据处理 Controller。
 */
@Tag(name = "管理后台 - 后评价数据处理")
@RestController
@RequestMapping("/ai/post-report/process")
@Validated
public class PostReportProcessController {

    @Resource
    private PostReportProcessService postReportProcessService;

    @PostMapping("/execute/{postReviewId}")
    @Operation(summary = "全流程异步执行（推荐）",
            description = "立即返回 processNo，前端通过 /status/{postReviewId} 轮询。首次约 2-3 分钟")
    public CommonResult<String> execute(@PathVariable("postReviewId") Long postReviewId) {
        return success(postReportProcessService.executeAllAsync(postReviewId));
    }

    @PostMapping("/execute-sync/{postReviewId}")
    @Operation(summary = "全流程同步执行（仅联调）",
            description = "首次约 2-3 分钟，HTTP 有超时风险，生产请用异步接口")
    public CommonResult<PostReportExecuteResultVO> executeSync(@PathVariable("postReviewId") Long postReviewId) {
        return success(postReportProcessService.executeAll(postReviewId));
    }

    @GetMapping("/status/{postReviewId}")
    @Operation(summary = "查询执行状态")
    public CommonResult<PostReportExecuteResultVO> status(@PathVariable("postReviewId") Long postReviewId) {
        return success(postReportProcessService.queryStatus(postReviewId));
    }
}