package com.green.cloud.det.controller.admin;

import com.green.cloud.det.controller.admin.respdto.DataOverviewRespDTO;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.service.DataOverviewService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 数据总览接口
 * <p>
 * 按项目维度聚合道路/风机基础/吊装平台/升压站四大域的施工数据
 */
@RestController
@RequestMapping(RouteConstant.DET +"/overview")
@Api(tags = "数据总览")
@Slf4j
public class DataOverviewController {

    @Autowired
    private DataOverviewService dataOverviewService;

    @ApiOperation(value = "获取项目数据总览", notes = "按项目ID聚合四大域的挖填方统计、施工情况、施工进度、对比分析数据")
    @GetMapping("/summary")
    public CommonResult<DataOverviewRespDTO> getSummary(
            @ApiParam(value = "项目ID", required = true)
            @RequestParam Long projectId) {
        log.info("查询数据总览, projectId={}", projectId);
        DataOverviewRespDTO overview = dataOverviewService.getOverview(projectId);
        return CommonResult.success(overview);
    }
}
