package com.green.cloud.ai.controller;

import com.green.cloud.ai.ApiConstants;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 项目关联关系 RPC 实现（路径已在 SecurityConfiguration 中随 ApiConstants.PREFIX 放行）
 */
@Api(tags = "RPC-项目关联关系")
@RestController
@RequestMapping(ApiConstants.PREFIX + "/ai/project-relation")
public class ProjectRelationRpcController {

    @Resource
    private ProjectRelationService projectRelationService;

    @GetMapping("/get-by-report-project-id")
    @ApiOperation("根据可研项目ID查询关联关系(取最新一条,无关联返回null)")
    public CommonResult<ProjectRelationRespDTO> getByReportProjectId(@RequestParam("reportProjectId") Long reportProjectId) {
        return CommonResult.success(projectRelationService.getByReportProjectId(reportProjectId));
    }
}
