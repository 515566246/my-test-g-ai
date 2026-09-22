package com.green.cloud.ai.controller;

import com.green.cloud.ai.service.ShanxiReportParamCalcService;
import com.green.cloud.framework.common.pojo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/shanxi/report/")
public class ShanxiReportParamCalcController {

    @Autowired
    private ShanxiReportParamCalcService shanxiReportParamCalcService;

    /** 投资决策文件 - 参数计算 */
    @GetMapping("/invest-decision/calc")
    public CommonResult<Map<String, Object>> calcInvestDecision(@RequestParam Long aiProjectId) {
        return CommonResult.success(shanxiReportParamCalcService.calcInvestDecision(aiProjectId));
    }

    /** 项目承诺书文件 - 参数计算 */
    @GetMapping("/project-commitment/calc")
    public CommonResult<Map<String, Object>> calcProjectCommitment(@RequestParam Long aiProjectId) {
        return CommonResult.success(shanxiReportParamCalcService.calcProjectCommitment(aiProjectId));
    }

    /** 智能审查文件 - 参数计算 */
    @GetMapping("/intelligent-review/calc")
    public CommonResult<Map<String, Object>> calcIntelligentReview(@RequestParam Long aiProjectId) {
        return CommonResult.success(shanxiReportParamCalcService.calcIntelligentReview(aiProjectId));
    }

    /** 竞配文件 - 参数计算 */
    @GetMapping("/competitive-allocation/calc")
    public CommonResult<Map<String, Object>> calcCompetitiveAllocation(@RequestParam Long aiProjectId) {
        return CommonResult.success(shanxiReportParamCalcService.calcCompetitiveAllocation(aiProjectId));
    }

    /** 企业信息 - 参数计算 */
    @GetMapping("/enterprise-info/calc")
    public CommonResult<Map<String, Object>> calcEnterpriseInfo(@RequestParam Long enterpriseId) {
        return CommonResult.success(shanxiReportParamCalcService.calcEnterpriseInfo(enterpriseId));
    }
}