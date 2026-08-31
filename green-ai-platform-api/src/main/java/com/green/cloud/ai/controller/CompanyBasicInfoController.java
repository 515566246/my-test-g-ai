package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.BasicInfoAddReqDTO;
import com.green.cloud.ai.api.dto.req.BasicInfoUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.CompanyBasicInfoPageReqVO;
import com.green.cloud.ai.api.dto.req.CompanyBasicInfoVO;
import com.green.cloud.ai.service.CompanyBasicInfoService;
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

/**
 * 企业基本信息表 控制器
 */
@RestController
@RequestMapping("/api/companyBasicInfo")
@Api(tags = "企业基本信息管理")
@Slf4j
@RequiredArgsConstructor
public class CompanyBasicInfoController {

    @Autowired
    private  CompanyBasicInfoService basicInfoservice;

    @ApiOperation("创建企业基本信息")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody @Valid BasicInfoAddReqDTO createReqDTO) {
        return CommonResult.success(basicInfoservice.saveBasicInfo(createReqDTO));
    }

    @ApiOperation("更新企业基本信息")
    @PostMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody @Valid BasicInfoUpdateReqDTO updateReqDTO) {
        return CommonResult.success(basicInfoservice.updateBasicInfoById(updateReqDTO));
    }

    @ApiOperation("删除基本信息")
    @PostMapping("/delete/{id}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(basicInfoservice.deleteById(id));
    }

    @ApiOperation("根据企业id删除基本信息")
    @PostMapping("/delete/{companyId}")
    @PermitAll
    public CommonResult<Boolean> deleteByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(basicInfoservice.deleteByCompanyId(companyId));
    }

    @ApiOperation("根据基本信息ID获取企业基本信息详情")
    @GetMapping("/get/{id}")
    @PermitAll
    public CommonResult<CompanyBasicInfoVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(basicInfoservice.getCompanyBasicInfoById(id));
    }

    @ApiOperation("根据企业ID获取企业基本信息详情")
    @GetMapping("/getByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<CompanyBasicInfoVO> getByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(basicInfoservice.getByCompanyId(companyId));
    }

    @ApiOperation("分页查询企业基本信息")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<CompanyBasicInfoVO>> page(@RequestBody CompanyBasicInfoPageReqVO pageReqDTO) {
        return CommonResult.success(basicInfoservice.getCompanyBasicInfoPage(pageReqDTO));
    }

}