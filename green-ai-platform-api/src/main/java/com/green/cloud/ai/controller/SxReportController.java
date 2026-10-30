package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.report.SxInitiationReportParamReqVO;
import com.green.cloud.ai.api.dto.req.report.SxMeetingNoticeParamReqVO;
import com.green.cloud.ai.api.dto.req.report.SxRequestDocumentParamReqVO;
import com.green.cloud.ai.api.dto.resp.report.SxReportParamsRespVO;
import com.green.cloud.ai.service.sxreport.SxReportParamService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SX 报告参数中心
 * <p>
 * 职责：仅接收前端请求、转交 Service 组装参数、返回 Map<占位符, 值>。
 * 不负责 Word 渲染、不落 AiProjectReport 记录（由前端渲染后调用现有报告接口保存）。
 */
@Slf4j
@Tag(name = "SX 报告参数中心", description = "提供请示文件/投审会通知/立项申请报告的参数组装接口")
@RestController
@RequestMapping("/ai/sx-report")
public class SxReportController {

    @Resource
    private SxReportParamService sxReportParamService;

    @PostMapping("/request-document/params")
    @Operation(summary = "请示文件-参数组装（支持多类型，返回数组）")
    @PermitAll
    public CommonResult<List<SxReportParamsRespVO>> requestDocument(
            @Valid @RequestBody SxRequestDocumentParamReqVO req) {
        log.info("[SX报告-请示文件] aiProjectId={}, aiProjectReportId={}, docTypeCount={}",
                req.getAiProjectId(), req.getAiProjectReportId(),
                req.getRequestDocTypes() == null ? 0 : req.getRequestDocTypes().size());
        return CommonResult.success(sxReportParamService.buildRequestDocumentParams(req));
    }

    @PostMapping("/meeting-notice/params")
    @Operation(summary = "投审会通知-参数组装")
    @PermitAll
    public CommonResult<SxReportParamsRespVO> meetingNotice(
            @Valid @RequestBody SxMeetingNoticeParamReqVO req) {
        log.info("[SX报告-投审会通知] aiProjectId={}, reportProjectId={}",
                req.getAiProjectId(), req.getReportProjectId());
        return CommonResult.success(sxReportParamService.buildMeetingNoticeParams(req));
    }

    @PostMapping("/initiation/params")
    @Operation(summary = "立项申请报告-参数组装")
    @PermitAll
    public CommonResult<SxReportParamsRespVO> initiation(
            @Valid @RequestBody SxInitiationReportParamReqVO req) {
        log.info("[SX报告-立项申请] aiProjectId={}, reportProjectId={}, toNode={}",
                req.getAiProjectId(), req.getReportProjectId(), req.getToNode());
        SxReportParamsRespVO resp = sxReportParamService.buildInitiationReportParams(req);
        Map<String, Object> params = resp.getParams();
        if (params == null) {
            params = new LinkedHashMap<>();
            resp.setParams(params);
        }
        // 新增字段：申请公司、请示公司、联系人信息
        params.put("${SX_apply_company_id}", req.getApplyCompanyId());
        params.put("${SX_apply_company_name}", req.getApplyCompanyName());
        params.put("${SX_request_company_id}", req.getRequestCompanyId());
        params.put("${SX_request_company_name}", req.getRequestCompanyName());
        params.put("${SX_contact_name}", req.getContactName());
        params.put("${SX_contact_phone}", req.getContactPhone());
        return CommonResult.success(resp);
    }
}