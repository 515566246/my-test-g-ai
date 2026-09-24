package com.green.cloud.ai.controller;

import com.green.cloud.ai.service.CompetitiveAllocationCalService;
import com.green.cloud.ai.service.InvestDecisionCalService;
import com.green.cloud.framework.common.pojo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
@RestController
@RequestMapping("/api/investDecision/report/")
public class InvestDecisionCalController {

    @Autowired
    private InvestDecisionCalService investDecisionCalService;

    /** 投资决策文件 - 参数计算 */
    @GetMapping("/calc")
    public CommonResult<Map<String, Object>> calcInvestDecision(@RequestParam Map<String, Object> params) {
        return CommonResult.success(investDecisionCalService.calcInvestDecision(params));
    }


}
