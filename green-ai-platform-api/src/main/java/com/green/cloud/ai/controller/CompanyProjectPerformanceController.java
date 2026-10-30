package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ProjectPerformanceAddReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectPerformanceUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectPerformancePageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectPerformanceVO;
import com.green.cloud.ai.service.CompanyProjectPerformanceService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;
import java.util.List;

/**
 * 企业项目业绩表 控制器
 */
@RestController
@RequestMapping("/api/projectPerformance")
@Api(tags = "企业项目业绩管理")
@Slf4j
@RequiredArgsConstructor
public class CompanyProjectPerformanceController {

    @Autowired
    private CompanyProjectPerformanceService projectPerformanceService;

    @ApiOperation("创建项目业绩")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody @Valid ProjectPerformanceAddReqDTO addReqDTO) {
        return CommonResult.success(projectPerformanceService.saveProjectPerformance(addReqDTO));
    }

    @ApiOperation("更新项目业绩")
    @PostMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody @Valid ProjectPerformanceUpdateReqDTO updateReqDTO) {
        return CommonResult.success(projectPerformanceService.updateProjectPerformanceById(updateReqDTO));
    }

    @ApiOperation("删除项目业绩")
    @PostMapping("/delete/{id}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(projectPerformanceService.deleteById(id));
    }

    @ApiOperation("根据企业ID删除所有项目业绩")
    @PostMapping("/deleteByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<Boolean> deleteByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(projectPerformanceService.deleteByCompanyId(companyId));
    }

    @ApiOperation("根据ID获取项目业绩详情")
    @GetMapping("/get/{id}")
    @PermitAll
    public CommonResult<ProjectPerformanceVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(projectPerformanceService.getProjectPerformanceById(id));
    }

    @ApiOperation("根据企业ID获取项目业绩列表")
    @GetMapping("/listByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<List<ProjectPerformanceVO>> listByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(projectPerformanceService.getListByCompanyId(companyId));
    }

    @ApiOperation("分页查询项目业绩")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<ProjectPerformanceVO>> page(@RequestBody ProjectPerformancePageReqVO pageReqVO) {
        return CommonResult.success(projectPerformanceService.getProjectPerformancePage(pageReqVO));
    }
}