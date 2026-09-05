package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.TechResearchAddReqDTO;
import com.green.cloud.ai.api.dto.req.TechResearchUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.TechResearchPageReqVO;
import com.green.cloud.ai.api.dto.resp.TechResearchVO;
import com.green.cloud.ai.service.CompanyTechResearchService;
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
 * 技术能力表 控制器
 */
@RestController
@RequestMapping("/api/tech/research")
@Api(tags = "技术能力管理")
@Slf4j
@RequiredArgsConstructor
public class CompanyTechResearchController {

    @Autowired
    private CompanyTechResearchService researchService;

    @ApiOperation("创建技术能力")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody @Valid TechResearchAddReqDTO addReqDTO) {
        return CommonResult.success(researchService.saveTechResearch(addReqDTO));
    }

    @ApiOperation("批量创建技术能力")
    @PostMapping("/batchCreate")
    @PermitAll
    public CommonResult<List<Long>> batchCreate(@RequestBody @Valid List<TechResearchAddReqDTO> addReqDTOList) {
        return CommonResult.success(researchService.batchSaveTechResearch(addReqDTOList));
    }

    @ApiOperation("更新技术能力")
    @PostMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody @Valid TechResearchUpdateReqDTO updateReqDTO) {
        return CommonResult.success(researchService.updateTechResearchById(updateReqDTO));
    }

    @ApiOperation("删除技术能力")
    @PostMapping("/delete/{id}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(researchService.deleteById(id));
    }

    @ApiOperation("根据企业ID删除所有技术能力")
    @PostMapping("/deleteByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<Boolean> deleteByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(researchService.deleteByCompanyId(companyId));
    }

    @ApiOperation("根据ID获取技术能力详情")
    @GetMapping("/get/{id}")
    @PermitAll
    public CommonResult<TechResearchVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(researchService.getTechResearchById(id));
    }

    @ApiOperation("根据企业ID获取技术能力列表")
    @GetMapping("/listByCompanyId/{companyId}")
    @PermitAll
    public CommonResult<List<TechResearchVO>> listByCompanyId(@PathVariable("companyId") Long companyId) {
        return CommonResult.success(researchService.getListByCompanyId(companyId));
    }

    @ApiOperation("分页查询技术能力")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<TechResearchVO>> page(@RequestBody TechResearchPageReqVO pageReqVO) {
        return CommonResult.success(researchService.getTechResearchPage(pageReqVO));
    }
}