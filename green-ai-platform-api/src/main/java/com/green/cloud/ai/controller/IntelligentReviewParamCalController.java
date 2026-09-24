package com.green.cloud.ai.controller;

import com.green.cloud.ai.service.IntelligentReviewParamCalcService;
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
@RequestMapping("/api/IntelligentReview/report/")
public class IntelligentReviewParamCalController {

    @Autowired
    private IntelligentReviewParamCalcService intelligentReviewParamCalcService;


    /** 智能审查文件 - 参数计算 */
    @GetMapping("/calc")
    public CommonResult<Map<String, Object>> calcIntelligentReview(@RequestParam Long aiProjectId, @RequestParam String reviewProjectId) {
        return CommonResult.success(intelligentReviewParamCalcService.calcIntelligentReview(aiProjectId,reviewProjectId));
    }
}
