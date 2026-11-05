package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.CommitmentCalReqDto;
import com.green.cloud.ai.service.CommitmentParamCalService;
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
@Api(tags = "承诺书相关接口")
@RestController
@RequestMapping("/api/commitment/report/")
public class CommitmentController {

    @Autowired
    private CommitmentParamCalService commitmentParamCalService;


    /** 项目承诺书文件 - 参数计算 */
    @PostMapping("/calc")
    @ApiOperation("项目承诺书文件 - 参数计算")
    public CommonResult<Map<String, Object>> calcProjectCommitment(@RequestBody @Valid CommitmentCalReqDto params) {
        return CommonResult.success(commitmentParamCalService.calcProjectCommitment(params));
    }
}
