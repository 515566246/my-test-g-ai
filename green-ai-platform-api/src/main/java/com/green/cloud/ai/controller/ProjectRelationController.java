package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ProjectRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.api.dto.resp.SxProjectResultDTO;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;

/**
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定 控制器
 */
@RestController
@RequestMapping("/api/projectRelation")
@Api(tags = "项目关联关系表：用于AI项目与外部可研项目的关联绑定")
@Slf4j
@RequiredArgsConstructor
public class ProjectRelationController {

        private final ProjectRelationService service;

        @ApiOperation("创建项目关联关系表：用于AI项目与外部可研项目的关联绑定")
        @PostMapping("/create")
        @PermitAll
        public CommonResult<Long> create(@RequestBody ProjectRelation createReqDTO) {
            Long id = service.createProjectRelation(createReqDTO);
            return CommonResult.success(id);
        }

        @ApiOperation("更新项目关联关系表：用于AI项目与外部可研项目的关联绑定")
        @PutMapping("/update")
        @PermitAll
        public CommonResult<Boolean> update(@RequestBody ProjectRelation updateReqDTO) {
            service.updateProjectRelation(updateReqDTO);
            return CommonResult.success(true);
        }

        @ApiOperation("删除项目关联关系表：用于AI项目与外部可研项目的关联绑定")
        @DeleteMapping("/delete")
        public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
            service.deleteProjectRelation(id);
            return CommonResult.success(true);
        }

        @ApiOperation("获取项目关联关系表：用于AI项目与外部可研项目的关联绑定详情")
        @GetMapping("/get")
        @PermitAll
        public CommonResult<ProjectRelation> get(@RequestParam("id") Long id) {
                ProjectRelation respDTO = service.getProjectRelation(id);
            return CommonResult.success(respDTO);
        }

        @ApiOperation("分页查询项目关联关系表：用于AI项目与外部可研项目的关联绑定")
        @GetMapping("/page")
        @PermitAll
        public CommonResult<PageResult<ProjectRelationRespDTO>> page(ProjectRelationPageReqVO pageReqDTO) {
            PageResult<ProjectRelationRespDTO> pageResult = service.getProjectRelationPage(pageReqDTO);
            return CommonResult.success(pageResult);
        }

    @ApiOperation("手动同步可研主要数据")
    @GetMapping("/synAiProjectRelation")
    @PermitAll
    public CommonResult<SxProjectResultDTO> synAiProjectRelationId(Long projectRelationId) {
        ProjectRelation byId = service.getById(projectRelationId);
        SxProjectResultDTO sxProjectResultDTO = service.fetchReportResult(byId);
        return CommonResult.success(sxProjectResultDTO);
    }
}