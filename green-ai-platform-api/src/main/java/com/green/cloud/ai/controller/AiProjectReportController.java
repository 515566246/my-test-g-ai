package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.report.ReportGenerateDetailUpdateReqVO;
import com.green.cloud.ai.api.dto.req.report.ReportPageReqVO;
import com.green.cloud.ai.api.dto.req.report.ReportUploadDetailUpdateReqVO;
import com.green.cloud.ai.api.dto.resp.report.ReportDetailVO;
import com.green.cloud.ai.api.dto.resp.report.ReportPageItemVO;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.enums.report.ReportTypeMeta;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * AI项目报告 Controller
 * 统一分页、统一详情、编辑保存、定稿、终止计算、类型元数据
 */
@Slf4j
@Tag(name = "AI项目报告")
@RestController
@Validated
@RequestMapping("/ai-project/report")
public class AiProjectReportController {

    @Resource
    private AiProjectReportService reportService;

    @PostMapping("/create")
    @Operation(summary = "新增报告")
    public CommonResult<Long> create(@Valid @RequestBody AiProjectReport createReqVO) {
        return CommonResult.success(reportService.createReport(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新报告")
    public CommonResult<Boolean> update(@Valid @RequestBody AiProjectReport updateReqVO) {
        reportService.updateReport(updateReqVO);
        return CommonResult.success(true);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除报告")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        reportService.deleteReport(id);
        return CommonResult.success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "查询报告")
    public CommonResult<AiProjectReport> get(@RequestParam("id") Long id) {
        return CommonResult.success(reportService.getReport(id));
    }

    @PostMapping("/page")
    @Operation(summary = "报告统一分页")
    public CommonResult<PageResult<ReportPageItemVO>> page(@Valid @RequestBody ReportPageReqVO reqVO) {
        return CommonResult.success(reportService.pageReport(reqVO));
    }

    @GetMapping("/detail")
    @Operation(summary = "报告统一详情，按来源返回对应 detail")
    public CommonResult<ReportDetailVO> detail(@RequestParam("id") Long id) {
        return CommonResult.success(reportService.getReportDetail(id));
    }

    @PutMapping("/generate-detail")
    @Operation(summary = "编辑保存生成详情")
    public CommonResult<Boolean> updateGenerateDetail(@Valid @RequestBody ReportGenerateDetailUpdateReqVO reqVO) {
        reportService.updateGenerateDetail(reqVO);
        return CommonResult.success(true);
    }

    @PutMapping("/upload-detail")
    @Operation(summary = "编辑保存上传解析详情")
    public CommonResult<Boolean> updateUploadDetail(@Valid @RequestBody ReportUploadDetailUpdateReqVO reqVO) {
        reportService.updateUploadDetail(reqVO);
        return CommonResult.success(true);
    }

    @PostMapping("/finalize")
    @Operation(summary = "定稿（仅可研报告）")
    public CommonResult<Boolean> finalize(@RequestParam("id") Long id) {
        reportService.finalizeReport(id);
        return CommonResult.success(true);
    }

    @PostMapping("/terminate-calculation")
    @Operation(summary = "终止计算")
    public CommonResult<Boolean> terminateCalculation(@RequestParam("id") Long id) {
        reportService.terminateCalculation(id);
        return CommonResult.success(true);
    }

    @GetMapping("/type-meta")
    @Operation(summary = "报告类型元数据列表，供前端动态渲染")
    public CommonResult<List<ReportTypeMeta>> typeMeta() {
        return CommonResult.success(Arrays.asList(ReportTypeMeta.values()));
    }
}
