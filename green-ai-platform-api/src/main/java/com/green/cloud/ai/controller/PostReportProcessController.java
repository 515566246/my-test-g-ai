package com.green.cloud.ai.controller;

import com.green.cloud.ai.service.postReport.PostReportCurveImageService;
import com.green.cloud.ai.service.postReport.PostReportProcessService;
import com.green.cloud.ai.service.postReport.vo.*;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import java.util.List;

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

    @Resource
    private PostReportCurveImageService postReportCurveImageService;

    @PostMapping("/execute/{postReviewId}")
    @Operation(summary = "全流程异步执行（推荐）",
            description = "立即返回 processNo，前端通过 /status/{postReviewId} 轮询。首次约 2-3 分钟")
    @PermitAll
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
    @PermitAll
    public CommonResult<PostReportExecuteResultVO> status(@PathVariable("postReviewId") Long postReviewId) {
        return success(postReportProcessService.queryStatus(postReviewId));
    }

    @PostMapping("/curve-chart/{postReviewId}")
    @Operation(summary = "基于库中数据生成功率曲线图",
            description = "读取 post_report_device_process_data.curve_table_json，为每台风机生成理论功率图与理论+实测对比图")
    @PermitAll
    public CommonResult<List<PostReportCurveChartVO>> curveChart(@PathVariable("postReviewId") Long postReviewId) {
        return success(postReportProcessService.step9BuildCurveChart(postReviewId));
    }

    @PostMapping("/curve-chart/preview")
    @Operation(summary = "基于传入JSON直接生成功率曲线图（不查库、不落库）",
            description = "请求体为 curve_table_json 数组，按 deviceCode 分组生成；postReviewId 可选，仅用于拼接 objectKey 路径")
    @PermitAll
    public CommonResult<List<PostReportCurveChartVO>> curveChartPreview(
            @RequestBody List<PostReportCurveRow> rows,
            @RequestParam(value = "postReviewId", required = false) Long postReviewId) {
        return success(postReportCurveImageService.generateForRows(postReviewId, rows));
    }

    @PostMapping("/generation-bar/{postReviewId}")
    @Operation(summary = "生成发电量柱状图（每台风机一张）",
            description = "横轴该风机年平均风速；蓝柱：实测推算年发电量；橙柱：保证推算年发电量。结果回写 generation_bar_image_key")
    public CommonResult<List<PostReportDeviceImageVO>> generationBar(
            @PathVariable("postReviewId") Long postReviewId) {
        return success(postReportCurveImageService.buildGenerationBarCharts(postReviewId));
    }

    @PostMapping("/generation-bar/preview")
    @Operation(summary = "发电量柱状图预览（模拟数据）",
            description = "直接传入单台风机的风速与发电量，不查库")
    public CommonResult<String> generationBarPreview(
            @RequestBody GenerationBarPreviewReq req,
            @RequestParam(value = "postReviewId", required = false) Long postReviewId) {
        return success(postReportCurveImageService.buildGenerationBarFromData(postReviewId, req));
    }

    @PostMapping("/power-thrust/{postReviewId}")
    @Operation(summary = "生成功率-推力对比图（每台风机一张）",
            description = "左轴：该风机 curve_table_json 的理论功率；右轴：机型库推力系数。结果回写 power_thrust_image_key")
    public CommonResult<List<PostReportDeviceImageVO>> powerThrust(
            @PathVariable("postReviewId") Long postReviewId) {
        return success(postReportCurveImageService.buildPowerThrustCharts(postReviewId));
    }

    @PostMapping("/power-thrust/preview")
    @Operation(summary = "功率-推力对比图（传 JSON 或传 ID 二选一）",
            description = "传 body(JSON) 时按 JSON 数据画单图；不传 body 时按 postReviewId 从库中取数，为每台风机画一张。"
                    + "两者至少传一个")
    public CommonResult<PowerThrustChartResultVO> powerThrustPreview(
            @RequestBody(required = false) PowerThrustChartPreviewReq req,
            @RequestParam(value = "postReviewId", required = false) Long postReviewId) {

        // 1) 优先用传入的 JSON 数据画图
        boolean hasJson = req != null
                && req.getPowerCurve() != null && !req.getPowerCurve().isEmpty()
                && req.getThrustCurve() != null && !req.getThrustCurve().isEmpty();

        if (hasJson) {
            String imageKey = postReportCurveImageService.buildPowerThrustChartFromData(postReviewId, req);
            return success(new PowerThrustChartResultVO()
                    .setPostReviewId(postReviewId)
                    .setDeviceCode(req.getDeviceCode())
                    .setImageKey(imageKey));
        }

        // 2) 没传 JSON，则用 postReviewId 取库画图
        if (postReviewId == null) {
            throw new IllegalArgumentException("powerCurve/thrustCurve 与 postReviewId 至少传一个");
        }
        List<PostReportDeviceImageVO> images = postReportCurveImageService.buildPowerThrustCharts(postReviewId);
        return success(new PowerThrustChartResultVO()
                .setPostReviewId(postReviewId)
                .setDeviceImages(images));
    }
}