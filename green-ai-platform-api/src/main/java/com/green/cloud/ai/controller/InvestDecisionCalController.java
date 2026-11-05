package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.InvestDecisionCalReqDto;
import com.green.cloud.ai.service.CompetitiveAllocationCalService;
import com.green.cloud.ai.service.InvestDecisionCalService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
@Api(tags = "投资决策相关接口")
@RestController
@RequestMapping("/api/investDecision/report/")
public class InvestDecisionCalController {

    @Autowired
    private InvestDecisionCalService investDecisionCalService;

    @ApiOperation("投资决策文件 - 参数计算")
    @PostMapping("/calc")
    public CommonResult<Map<String, Object>> calcInvestDecision(@RequestBody @Valid InvestDecisionCalReqDto params) {
        return CommonResult.success(investDecisionCalService.calcInvestDecision(params));
    }


}
