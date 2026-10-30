package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ScheduleWarningAddReqDTO;
import com.green.cloud.ai.api.dto.req.ScheduleWarningPageReqVO;
import com.green.cloud.ai.api.dto.req.ScheduleWarningUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.RegionScheduleWarningStatisticsVO;
import com.green.cloud.ai.api.dto.resp.ScheduleWarningVO;
import com.green.cloud.ai.service.ScheduleWarningService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;

/**
 * 进度预警管理 控制器
 */
@RestController
@RequestMapping("/api/scheduleWarning")
@Api(tags = "进度预警管理")
@Slf4j
public class ScheduleWarningController {

    @Autowired
    private ScheduleWarningService scheduleWarningService;

    @ApiOperation("创建进度预警")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody @Valid ScheduleWarningAddReqDTO addReqDTO) {
        return CommonResult.success(scheduleWarningService.saveScheduleWarning(addReqDTO));
    }

    @ApiOperation("更新进度预警")
    @PostMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody @Valid ScheduleWarningUpdateReqDTO updateReqDTO) {
        return CommonResult.success(scheduleWarningService.updateScheduleWarningById(updateReqDTO));
    }

    @ApiOperation("删除进度预警")
    @PostMapping("/delete/{id}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(scheduleWarningService.deleteById(id));
    }

    @ApiOperation("根据ID获取进度预警详情")
    @GetMapping("/get/{id}")
    @PermitAll
    public CommonResult<ScheduleWarningVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(scheduleWarningService.getScheduleWarningById(id));
    }

    @ApiOperation("分页查询进度预警")
    @PostMapping("/page")
    @PermitAll
    public CommonResult<PageResult<ScheduleWarningVO>> page(@RequestBody ScheduleWarningPageReqVO pageReqVO) {
        return CommonResult.success(scheduleWarningService.getScheduleWarningPage(pageReqVO));
    }

    @ApiOperation("根据区划代码统计当前层级及以下所有数据")
    @GetMapping("/statistics/{cityCode}")
    @PermitAll
    public CommonResult<RegionScheduleWarningStatisticsVO> statistics(@PathVariable("cityCode") String cityCode,
                                                                      @RequestParam(value = "targetYear", required = false) Integer targetYear,
                                                                      @RequestParam(value = "warningStage", required = false) Integer warningStage) {
        return CommonResult.success(scheduleWarningService.getStatisticsBelowCityCode(cityCode, targetYear, warningStage));
    }
}
