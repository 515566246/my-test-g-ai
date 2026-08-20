package com.green.cloud.ai.controller;

import com.green.cloud.ai.controller.dto.ShanxiProjectRequestDTO;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.ai.service.ReportProjectService;
import com.green.cloud.ai.service.impl.ShanxiProjectIntegrationServiceImpl;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/shanxi/reportProject")
@Slf4j
@Api(tags = "隐式可研")
@RequiredArgsConstructor
public class ShanxiProjectController {


    @Autowired
    private ShanxiProjectIntegrationServiceImpl integrationService;

    @Autowired
    private  ReportProjectService reportProjectService;

    @PermitAll
    @PostMapping("/createProject")
    public CommonResult<Long> createProject(@Valid @RequestBody ShanxiProjectRequestDTO request) {
        log.info("收到陕西项目创建请求: {}", request);
        try {
            Long projectId = integrationService.createProject(request);
            return CommonResult.success(projectId);
        } catch (Exception e) {
            log.error("陕西项目创建失败", e);
            return CommonResult.error(500, "创建失败: " + e.getMessage());
        }
    }

    @PermitAll
    @GetMapping("/createFromAiProject/{aiProjectId}")
    public CommonResult<Long> createFromAiProject(@PathVariable Long aiProjectId) {
        log.info("收到通过 ai_project 创建可研项目请求，aiProjectId: {}", aiProjectId);
        try {
            Long projectId = integrationService.createProjectFromAiProject(aiProjectId);
            return CommonResult.success(projectId);
        } catch (Exception e) {
            log.error("通过 ai_project 创建可研项目失败", e);
            return CommonResult.error(500, "创建失败: " + e.getMessage());
        }
    }

    @ApiOperation("更新powerRunway")
    @GetMapping("/updatePowerRunWayById/{reportProjectId}")
    @PermitAll
    public CommonResult<Boolean> updatePowerRunWayById(@PathVariable Long reportProjectId,Integer powerRunWay) {
        reportProjectService.updatePowerRunWayById(reportProjectId,powerRunWay);
        return CommonResult.success();
    }
    @ApiOperation("获取详情")
    @GetMapping("/getByReportProjectId/{reportProjectId}")
    @PermitAll
    public CommonResult<ReportProjectPO> getByReportProjectId(@PathVariable Long reportProjectId) {
        ReportProjectPO byId = reportProjectService.getById(reportProjectId);
        return CommonResult.success(byId);
    }
}