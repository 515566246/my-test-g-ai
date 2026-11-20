package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.report.*;
import com.green.cloud.ai.api.dto.resp.report.*;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.enums.report.ReportTypeMeta;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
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
@RequestMapping(RouteConstant.API_PREFIX + "/ai-project/report")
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

    @PostMapping("/upload")
    @Operation(summary = "上传报告并提交三方解析")
    @PermitAll
    public CommonResult<Long> upload(@Valid @RequestBody UploadReportReqDTO reqVO) {
        return CommonResult.success(reportService.uploadReport(reqVO));
    }

    @PostMapping("/parse/callback")
    @Operation(summary = "三方解析结果回调（幂等）")
    @PermitAll
    public CommonResult<Boolean> parseCallback(@RequestBody ParseCallbackReqDTO reqVO) {
        log.info("[解析回调] 收到三方回调, reportId={}, parseStatus={}", reqVO.getReportId(), reqVO.getParseStatus());
        log.info("[解析回调] 收到三方回调完整参数: {}", reqVO);
        reportService.handleParseCallback(reqVO);
        return CommonResult.success(true);
    }

    @PostMapping("/common-params")
    @Operation(summary = "获取可研报告公共参数（按来源路由，二选一）")
    public CommonResult<CommonReportParamVO> commonParams(@Valid @RequestBody CommonParamReqVO reqVO) {
        return CommonResult.success(reportService.getCommonParams(reqVO));
    }

    @GetMapping("/param-source-candidates")
    @Operation(summary = "参数源候选列表（已完成的可研报告）")
    public CommonResult<List<ParamSourceCandidateVO>> paramSourceCandidates(@RequestParam("aiProjectId") Long aiProjectId) {
        return CommonResult.success(reportService.listParamSourceCandidates(aiProjectId));
    }

    @GetMapping("/generate-form-schema")
    @Operation(summary = "报告生成前表单 Schema")
    public CommonResult<GenerateFormSchemaVO> generateFormSchema(@RequestParam("reportType") String reportType) {
        return CommonResult.success(reportService.getGenerateFormSchema(reportType));
    }

    @PostMapping("/generate")
    @Operation(summary = "触发生成（返回 taskNo）")
    public CommonResult<String> generate(@Valid @RequestBody GenerateReportReqVO reqVO) {
        return CommonResult.success(reportService.generateReport(reqVO));
    }

    @PostMapping("/{id}/reprocess-params")
    @Operation(summary = "重新处理报告参数")
    public CommonResult<Boolean> reprocessParams(@PathVariable("id") Long id) {
        reportService.reprocessParams(id);
        return CommonResult.success(true);
    }

    @GetMapping("/{id}/params")
    @Operation(summary = "获取报告的调整后完整参数（parsed_data_json 业务视图）")
    public CommonResult<AiProjectReport> getAdjustedParams(@PathVariable("id") Long id) {
        AiProjectReport report = reportService.getReport(id);
        return CommonResult.success(report);
    }

    @PutMapping("/{id}/edit-params")
    @Operation(summary = "编辑报告小参数（仅上传解析场景），编辑后自动触发重新组合")
    public CommonResult<Boolean> editSmallParams(@PathVariable("id") Long id,
                                                  @RequestBody java.util.Map<String, Object> editedKv) {
        reportService.editSmallParams(id, editedKv);
        return CommonResult.success(true);
    }

    @GetMapping("/{id}/confirm-parse")
    @Operation(summary = "用户确认解析结果，PENDING_CONFIRM -> COMPLETED")
    public CommonResult<Boolean> confirmParse(@PathVariable("id") Long id) {
        reportService.confirmParse(id);
        return CommonResult.success(true);
    }

    @GetMapping("/list-by-report-project")
    @Operation(summary = "按可研项目ID查询AI报告列表")
    public CommonResult<ReportPageItemVO> listByReportProjectId(
            @RequestParam("reportProjectId") Long reportProjectId,
            @RequestParam(value = "aiProjectId", required = false) Long aiProjectId) {
        return CommonResult.success(reportService.listByReportProjectId(reportProjectId, aiProjectId));
    }
}
