package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.CompetitiveAllocationCalReqDto;
import com.green.cloud.ai.api.dto.resp.AnnualTargetVO;
import com.green.cloud.ai.service.CompetitiveAllocationCalService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;
import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
@Api(tags = "竞配相关接口")
@RestController
@RequestMapping("/api/competAllocat/report/")
public class CompetitiveAllocationCalController {

    @Autowired
    private CompetitiveAllocationCalService competitiveAllocationCalService;


    @ApiOperation("竞配文件 - 参数计算")
    @PostMapping("/calc")
    public CommonResult<Map<String, Object>> calcCompetitiveAllocation(@RequestBody @Valid CompetitiveAllocationCalReqDto params) {
        return CommonResult.success(competitiveAllocationCalService.calcCompetitiveAllocation(params));
    }

    @ApiOperation("竞配文件 - 支持文件")
    @GetMapping("/get/{aiProjectId}")
    @PermitAll
    public CommonResult<Map<String, Object>> get(@PathVariable("aiProjectId") Long aiProjectId) {
        return CommonResult.success(competitiveAllocationCalService.calcSupportFiles(aiProjectId));
    }

}
