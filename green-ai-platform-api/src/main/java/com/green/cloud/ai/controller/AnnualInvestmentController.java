package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.AnnualInvestmentAddReqDTO;
import com.green.cloud.ai.api.dto.req.AnnualInvestmentPageReqVO;
import com.green.cloud.ai.api.dto.req.AnnualInvestmentUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.AnnualInvestmentVO;
import com.green.cloud.ai.api.dto.resp.RegionInvestmentStatisticsVO;
import com.green.cloud.ai.service.AnnualInvestmentService;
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
 * 投资概况管理 控制器
 */
@RestController
@RequestMapping("/api/annualInvestment")
@Api(tags = "投资概况管理")
@Slf4j
public class AnnualInvestmentController {

    @Autowired
    private AnnualInvestmentService annualInvestmentService;

    @ApiOperation("创建投资概况")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody @Valid AnnualInvestmentAddReqDTO addReqDTO) {
        return CommonResult.success(annualInvestmentService.saveAnnualInvestment(addReqDTO));
    }

    @ApiOperation("更新投资概况")
    @PostMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody @Valid AnnualInvestmentUpdateReqDTO updateReqDTO) {
        return CommonResult.success(annualInvestmentService.updateAnnualInvestmentById(updateReqDTO));
    }

    @ApiOperation("删除投资概况")
    @PostMapping("/delete/{id}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(annualInvestmentService.deleteById(id));
    }

    @ApiOperation("根据ID获取投资概况详情")
    @GetMapping("/get/{id}")
    @PermitAll
    public CommonResult<AnnualInvestmentVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(annualInvestmentService.getAnnualInvestmentById(id));
    }

    @ApiOperation("分页查询投资概况")
    @PostMapping("/page")
    @PermitAll
    public CommonResult<PageResult<AnnualInvestmentVO>> page(@RequestBody AnnualInvestmentPageReqVO pageReqVO) {
        return CommonResult.success(annualInvestmentService.getAnnualInvestmentPage(pageReqVO));
    }

    @ApiOperation("根据区划代码统计当前层级及以下所有数据")
    @GetMapping("/statistics/{cityCode}")
    @PermitAll
    public CommonResult<RegionInvestmentStatisticsVO> statistics(@PathVariable("cityCode") String cityCode,
                                                                 @RequestParam(value = "targetYear", required = false) Integer targetYear,
                                                                 @RequestParam(value = "investCategory", required = false) Integer investCategory) {
        return CommonResult.success(annualInvestmentService.getStatisticsBelowCityCode(cityCode, targetYear, investCategory));
    }
}
