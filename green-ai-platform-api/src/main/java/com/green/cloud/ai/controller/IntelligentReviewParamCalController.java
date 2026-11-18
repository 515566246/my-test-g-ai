package com.green.cloud.ai.controller;

import com.green.cloud.ai.service.IntelligentReviewParamCalcService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
@Api(tags = "智能审查文件 - 参数计算")
@RestController
@RequestMapping("/api/IntelligentReview/report/")
public class IntelligentReviewParamCalController {

    @Autowired
    private IntelligentReviewParamCalcService intelligentReviewParamCalcService;


    /** 智能审查文件 - 参数计算 */
    @GetMapping("/calc")
    @ApiOperation("智能审查文件 - 参数计算")
    @PermitAll
    public CommonResult<Map<String, Object>> calcIntelligentReview(@ApiParam(value = "陕西项目id", required = true) @RequestParam("aiProjectId") Long aiProjectId,@ApiParam(value = "审查项目id", required = true)  @RequestParam("reviewProjectId") Long reviewProjectId) {
        return CommonResult.success(intelligentReviewParamCalcService.calcIntelligentReview(aiProjectId,reviewProjectId));
    }
}
