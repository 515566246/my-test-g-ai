package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.DeclarationSituationAddReqDTO;
import com.green.cloud.ai.api.dto.req.DeclarationSituationUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.DeclarationSituationPageReqVO;
import com.green.cloud.ai.api.dto.resp.DeclarationSituationVO;
import com.green.cloud.ai.api.dto.resp.DeclarationYearSummaryRespDTO;
import com.green.cloud.ai.service.CompanyDeclarationSituationService;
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
 * 申报情况表 控制器
 */
@RestController
@RequestMapping("/api/declarationSituation")
@Api(tags = "申报情况管理")
@Slf4j
@RequiredArgsConstructor
public class CompanyDeclarationSituationController {

    @Autowired
    private CompanyDeclarationSituationService declarationSituationService;

    @ApiOperation("创建申报情况")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody @Valid DeclarationSituationAddReqDTO addReqDTO) {
        return CommonResult.success(declarationSituationService.saveDeclarationSituation(addReqDTO));
    }

    @ApiOperation("批量创建申报情况")
    @PostMapping("/batchCreate")
    @PermitAll
    public CommonResult<List<Long>> batchCreate(@RequestBody @Valid List<DeclarationSituationAddReqDTO> addReqDTOList) {
        return CommonResult.success(declarationSituationService.batchSaveDeclarationSituation(addReqDTOList));
    }

    @ApiOperation("更新申报情况")
    @PostMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody @Valid DeclarationSituationUpdateReqDTO updateReqDTO) {
        return CommonResult.success(declarationSituationService.updateDeclarationSituationById(updateReqDTO));
    }

    @ApiOperation("删除申报情况")
    @PostMapping("/delete/{id}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(declarationSituationService.deleteById(id));
    }

    @ApiOperation("根据企业ID删除所有申报情况")
    @PostMapping("/deleteByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<Boolean> deleteByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(declarationSituationService.deleteByCompanyId(companyId));
    }

    @ApiOperation("根据ID获取申报情况详情")
    @GetMapping("/get/{id}")
    @PermitAll
    public CommonResult<DeclarationSituationVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(declarationSituationService.getDeclarationSituationById(id));
    }

    @ApiOperation("根据企业ID获取申报情况列表")
    @GetMapping("/listByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<List<DeclarationSituationVO>> listByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(declarationSituationService.getListByCompanyId(companyId));
    }

    @ApiOperation("根据企业ID和申报级别获取申报情况列表")
    @GetMapping("/listByCompanyIdAndLevel")
    @PermitAll
    public CommonResult<List<DeclarationSituationVO>> listByCompanyIdAndLevel(
            @RequestParam("companyId") Long companyId,
            @RequestParam("level") String level) {
        return CommonResult.success(declarationSituationService.getListByCompanyIdAndLevel(companyId, level));
    }

    @ApiOperation("分页查询申报情况")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<DeclarationSituationVO>> page(@RequestBody DeclarationSituationPageReqVO pageReqVO) {
        return CommonResult.success(declarationSituationService.getDeclarationSituationPage(pageReqVO));
    }

    @ApiOperation("按年份汇总申报情况")
    @GetMapping("/summaryByYear")
    @PermitAll
    public CommonResult<List<DeclarationYearSummaryRespDTO>> summaryByYear(
            @RequestParam("companyId") Long companyId,
            @RequestParam("level") String level) {
        return CommonResult.success(declarationSituationService.summaryByYear(companyId, level));
    }

    @ApiOperation("获取企业某级别下所有申报年份")
    @GetMapping("/years")
    @PermitAll
    public CommonResult<List<Integer>> getYears(
            @RequestParam("companyId") Long companyId,
            @RequestParam("level") String level) {
        return CommonResult.success(declarationSituationService.getYearsByCompanyIdAndLevel(companyId, level));
    }
}