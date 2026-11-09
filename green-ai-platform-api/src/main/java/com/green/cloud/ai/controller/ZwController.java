package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ZwApprovalCallbackReqVO;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;

/**
 * 中卫（其他公司）回调接口
 * <p>
 * 场景：其他公司完成对项目的审批后，回调本平台更新项目审批状态。
 * 该接口已加入安全白名单，无需登录认证。
 */
@Slf4j
@Api(tags = "工作任务单回调接口")
@RestController
@RequestMapping("/api/zw")
@RequiredArgsConstructor
public class ZwController {

    private final AiProjectService aiProjectService;

    @PostMapping("/callback/approval")
    @ApiOperation(value = "审批结果回调（其他公司回调本平台）")//后期如何需要审批人的话再加下
    @PermitAll
    public CommonResult<Boolean> approvalCallback(@Valid @RequestBody ZwApprovalCallbackReqVO reqVO) {
        log.info("[作为回调] 收到审批回调, aiProjectId={}, approvalStatus={}",
                reqVO.getId(), reqVO.getApprovalStatus());
        aiProjectService.handleZwApprovalCallback(reqVO);
        return CommonResult.success(true);
    }
}