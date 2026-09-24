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


    /** 企业信息 - 参数计算 */
    @GetMapping("/enterprise-info/calc")
    public CommonResult<Map<String, Object>> calcEnterpriseInfo(@RequestParam Long enterpriseId) {
        return CommonResult.success(shanxiReportParamCalcService.calcEnterpriseInfo(enterpriseId));
    }
}