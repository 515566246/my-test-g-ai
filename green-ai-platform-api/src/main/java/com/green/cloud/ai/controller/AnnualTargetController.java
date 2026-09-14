package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.AnnualTargetAddReqDTO;
import com.green.cloud.ai.api.dto.req.AnnualTargetPageReqVO;
import com.green.cloud.ai.api.dto.req.AnnualTargetUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.AnnualTargetVO;
import com.green.cloud.ai.api.dto.resp.RegionTargetStatisticsVO;
import com.green.cloud.ai.service.AnnualTargetService;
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
 * 年度目标管理 控制器
 */
@RestController
@RequestMapping("/api/annualTarget")
@Api(tags = "年度目标管理")
@Slf4j
public class AnnualTargetController {

    @Autowired
    private AnnualTargetService annualTargetService;

    @ApiOperation("创建年度目标")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody @Valid AnnualTargetAddReqDTO addReqDTO) {
        return CommonResult.success(annualTargetService.saveAnnualTarget(addReqDTO));
    }

    @ApiOperation("更新年度目标")
    @PostMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody @Valid AnnualTargetUpdateReqDTO updateReqDTO) {
        return CommonResult.success(annualTargetService.updateAnnualTargetById(updateReqDTO));
    }

    @ApiOperation("删除年度目标")
    @PostMapping("/delete/{id}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(annualTargetService.deleteById(id));
    }

    @ApiOperation("根据ID获取年度目标详情")
    @GetMapping("/get/{id}")
    @PermitAll
    public CommonResult<AnnualTargetVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(annualTargetService.getAnnualTargetById(id));
    }

    @ApiOperation("分页查询年度目标")
    @PostMapping("/page")
    @PermitAll
    public CommonResult<PageResult<AnnualTargetVO>> page(@RequestBody AnnualTargetPageReqVO pageReqVO) {
        return CommonResult.success(annualTargetService.getAnnualTargetPage(pageReqVO));
    }

    @ApiOperation("根据区划代码统计当前层级及以下所有数据")
    @GetMapping("/statistics/{cityCode}")
    @PermitAll
    public CommonResult<RegionTargetStatisticsVO> statistics(@PathVariable("cityCode") String cityCode,
                                                             @RequestParam(value = "targetYear", required = false) Integer targetYear,
                                                             @RequestParam(value = "targetType", required = false) Integer targetType) {
        return CommonResult.success(annualTargetService.getStatisticsBelowCityCode(cityCode, targetYear, targetType));
    }
}
