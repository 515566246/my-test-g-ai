package com.green.cloud.ai.controller;

import com.green.cloud.ai.ApiConstants;
import com.green.cloud.ai.api.ProjectRelationRpcApi;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 项目关联关系 RPC 实现（路径已在 SecurityConfiguration 中随 ApiConstants.PREFIX 放行）
 */
@Slf4j
@RestController
public class ProjectRelationRpcController implements ProjectRelationRpcApi {

    @Resource
    private ProjectRelationService projectRelationService;


    public CommonResult<ProjectRelationRespDTO> getByReportProjectId(@RequestParam("reportProjectId") Long reportProjectId) {
        return CommonResult.success(projectRelationService.getByReportProjectId(reportProjectId));
    }

    public CommonResult<Boolean> createProjectRelation(@RequestParam("aiProjectId") Long aiProjectId,
                                                       @RequestParam("wuhuanProjectId") Long wuhuanProjectId) {
        // 幂等：该外部项目已存在关联且指向同一AI项目时直接返回成功
        ProjectRelationRespDTO exist = projectRelationService.getByReportProjectId(wuhuanProjectId);
        if (exist != null) {
            if (aiProjectId.equals(exist.getAiProjectId())) {
                return CommonResult.success(true);
            }
            // 同一外部项目已关联到其他AI项目，属于异常数据，不允许重复绑定
            log.error("项目关联关系冲突: 外部项目[{}]已关联AI项目[{}]，拒绝再次关联AI项目[{}]",
                    wuhuanProjectId, exist.getAiProjectId(), aiProjectId);
            throw new ServiceException(500, "该外部项目已关联其他AI项目，禁止重复绑定");
        }
        ProjectRelation relation = new ProjectRelation()
                .setAiProjectId(aiProjectId)
                .setReportProjectId(wuhuanProjectId);
        projectRelationService.createProjectRelation(relation);
        return CommonResult.success(true);
    }
}
