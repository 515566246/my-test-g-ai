package com.green.cloud.ai.controller;

import com.green.cloud.ai.service.CommitmentParamCalService;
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
@RequestMapping("/api/commitment/report/")
public class CommitmentController {

    @Autowired
    private CommitmentParamCalService commitmentParamCalService;


    /** 项目承诺书文件 - 参数计算 */
    @GetMapping("/calc")
    public CommonResult<Map<String, Object>> calcProjectCommitment(@RequestParam Map<String, Object> params) {
        return CommonResult.success(commitmentParamCalService.calcProjectCommitment(params));
    }
}
