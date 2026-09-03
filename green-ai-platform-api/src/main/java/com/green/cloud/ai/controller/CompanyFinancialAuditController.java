package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.FinancialAuditAddReqDTO;
import com.green.cloud.ai.api.dto.req.FinancialAuditUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.FinancialAuditPageReqVO;
import com.green.cloud.ai.api.dto.resp.FinancialAuditVO;
import com.green.cloud.ai.service.CompanyFinancialAuditService;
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
 * 财务审计信息表 控制器
 */
@RestController
@RequestMapping("/api/financialAudit")
@Api(tags = "财务审计信息管理")
@Slf4j
@RequiredArgsConstructor
public class CompanyFinancialAuditController {

    @Autowired
    private CompanyFinancialAuditService financialAuditService;

    @ApiOperation("创建财务审计信息")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody @Valid FinancialAuditAddReqDTO addReqDTO) {
        return CommonResult.success(financialAuditService.saveFinancialAudit(addReqDTO));
    }

    @ApiOperation("批量创建财务审计信息")
    @PostMapping("/batchCreate")
    @PermitAll
    public CommonResult<List<Long>> batchCreate(@RequestBody @Valid List<FinancialAuditAddReqDTO> addReqDTOList) {
        return CommonResult.success(financialAuditService.batchSaveFinancialAudit(addReqDTOList));
    }

    @ApiOperation("更新财务审计信息")
    @PostMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody @Valid FinancialAuditUpdateReqDTO updateReqDTO) {
        return CommonResult.success(financialAuditService.updateFinancialAuditById(updateReqDTO));
    }

    @ApiOperation("删除财务审计信息")
    @PostMapping("/delete/{id}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(financialAuditService.deleteById(id));
    }

    @ApiOperation("根据企业ID删除所有财务审计信息")
    @PostMapping("/deleteByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<Boolean> deleteByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(financialAuditService.deleteByCompanyId(companyId));
    }

    @ApiOperation("根据ID获取财务审计信息详情")
    @GetMapping("/get/{id}")
    @PermitAll
    public CommonResult<FinancialAuditVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(financialAuditService.getFinancialAuditById(id));
    }

    @ApiOperation("根据企业ID获取财务审计信息列表")
    @GetMapping("/listByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<List<FinancialAuditVO>> listByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(financialAuditService.getListByCompanyId(companyId));
    }

    @ApiOperation("根据企业ID和财务年份获取财务审计信息")
    @GetMapping("/getByCompanyIdAndYear")
    @PermitAll
    public CommonResult<FinancialAuditVO> getByCompanyIdAndYear(
            @RequestParam("companyId") Long companyId,
            @RequestParam("financialYear") Integer financialYear) {
        return CommonResult.success(financialAuditService.getByCompanyIdAndYear(companyId, financialYear));
    }

    @ApiOperation("分页查询财务审计信息")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<FinancialAuditVO>> page(@RequestBody FinancialAuditPageReqVO pageReqVO) {
        return CommonResult.success(financialAuditService.getFinancialAuditPage(pageReqVO));
    }
}