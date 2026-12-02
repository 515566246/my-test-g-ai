package com.green.cloud.ai.controller;

import cn.hutool.core.collection.CollUtil;
import com.green.cloud.ai.api.dto.req.ProjectRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectMainInfoRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.product.wind.api.project.ProjectApi;
import com.green.cloud.product.wind.api.project.dto.req.ProjectDoneReqDTO;
import com.green.cloud.product.wind.api.project.dto.resp.ProjectDoneRespDTO;
import com.green.cloud.product.wind.enums.project.ProjectStatusEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定 控制器
 */
@RestController
@RequestMapping(RouteConstant.API_PREFIX + "/api/projectRelation")
@Api(tags = "项目关联关系表：用于AI项目与外部可研项目的关联绑定")
@Slf4j
@RequiredArgsConstructor
public class ProjectRelationController {

    private final ProjectRelationService service;

    @Autowired
    private ProjectApi projectApi;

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

    @ApiOperation(value = "陕西项目查询计算完成的可研项目列表")
    @PostMapping(value = "/shanxiDoneProject/pageList")
    @PermitAll
    public CommonResult<PageResult<ProjectDoneRespDTO>> listShanxiDoneProjectPageList(@RequestBody ProjectDoneReqDTO projectDoneReqDTO){
        // 1. 入参兜底
        if (projectDoneReqDTO == null) {
            return CommonResult.success(PageResult.empty());
        }
        // 分页参数兜底
        if (projectDoneReqDTO.getPageNo() == null || projectDoneReqDTO.getPageNo() < 1) {
            projectDoneReqDTO.setPageNo(1L);
        }
        if (projectDoneReqDTO.getPageSize() == null || projectDoneReqDTO.getPageSize() < 1) {
            projectDoneReqDTO.setPageSize(10L);
        }

        ProjectRelationPageReqVO pageReqDTO = new ProjectRelationPageReqVO();
        pageReqDTO.setCreateType((short) 1);
        pageReqDTO.setReportProjectStatus(9);
        pageReqDTO.setPageNo(projectDoneReqDTO.getPageNo());
        pageReqDTO.setPageSize(projectDoneReqDTO.getPageSize());

        PageResult<ProjectRelationRespDTO> pageResult = service.getProjectRelationPage(pageReqDTO);

        // 2. pageResult / list 为空直接返回空页，避免下游 IN () 异常
        if (pageResult == null || CollUtil.isEmpty(pageResult.getList())) {
            return CommonResult.success(PageResult.empty());
        }

        // 3. 过滤 null 的 reportProjectId
        List<Long> projectIdList = pageResult.getList().stream()
                .map(ProjectRelationRespDTO::getReportProjectId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(projectIdList)) {
            return CommonResult.success(PageResult.empty());
        }

        projectDoneReqDTO.setProjectIdList(projectIdList);

        // 4. 下游返回兜底
        CommonResult<PageResult<ProjectDoneRespDTO>> result =
                projectApi.listShanxiDoneProjectPage(projectDoneReqDTO);
        if (result == null || result.getData() == null) {
            return CommonResult.success(PageResult.empty());
        }
        return result;
    }



    @ApiOperation("手动同步可研主要数据")
    @GetMapping("/synAiProjectRelation")
    @PermitAll
    public CommonResult<Map<String,String>> synAiProjectRelationId(Long projectRelationId) {
        ProjectRelation byId = service.getById(projectRelationId);
        Map<String,String> resultDTOList = service.fetchReportResult(byId);
        return CommonResult.success(resultDTOList);
    }


    @Operation(summary = "查询项目主要信息", description = "根据AI项目ID查询项目主要信息，包含各阶段时间及最新定稿的可研参数结果")
    @Parameter(name = "aiProjectId", description = "aiProjectId", required = true, example = "1024")
    @PermitAll
    @GetMapping("/main-info")
    public CommonResult<ProjectMainInfoRespDTO> getMainInfo(@RequestParam("aiProjectId") Long aiProjectId) {
        return CommonResult.success(service.getProjectMainInfo(aiProjectId));
    }

    @Operation(summary = "可研报告定稿", description = "手动设置定稿，将项目关联记录的is_selected置为1表示定稿")
    @Parameter(name = "id", description = "项目关联ID", required = true, example = "1024")
    @PermitAll
    @GetMapping("/finalize")
    public CommonResult<Boolean> finalizeRelation(@RequestParam("id") Long id) {
        service.finalizeRelation(id);
        return CommonResult.success(true);
    }

    @Operation(summary = "查询可研报告已生成的关联列表", description = "报告状态=9（审核完成），aiProjectId 传入时查询该项目下已生成可研报告的集合")
    @GetMapping("/generated-list")
    public CommonResult<List<ProjectRelationRespDTO>> listGenerated(ProjectRelationPageReqVO pageReqVO) {
        return CommonResult.success(service.listGeneratedRelations(pageReqVO));
    }

    @Operation(summary = "终止计算", description = "根据ProjectRelation 将 ReportProjectPO 的 projectStatus 设置为 6（计算终止 CALCULATION_TERMINATED）")
    @PutMapping("/terminate-calculation")
    public CommonResult<Boolean> terminateCalculation(
            @Parameter(description = "projectRelationId", required = true) @RequestParam("projectRelationId") Long projectRelationId) {
        ProjectRelation projectRelation = service.getById(projectRelationId);
        if (projectRelation == null) {
            return CommonResult.error(400,"projectRelation 不存在");
        }
        service.updateProjectStatusByProjectRelation(projectRelation, ProjectStatusEnum.CALCULATION_TERMINATED.getStatusCode());
        return CommonResult.success(true);
    }
}
