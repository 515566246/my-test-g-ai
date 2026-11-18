package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.GeologyInfoRpcApi;
import com.green.cloud.ai.api.dto.req.GeologyParseResultReqDTO;
import com.green.cloud.ai.service.AiProjectGeologyInfoFileService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * RPC 接口 - 地质资料管理（GeologyInfoRpcApi 的服务端实现，供外部解析服务 Feign 回调，前端不调用）
 */
@Api(tags = "RPC 服务 - 地质资料管理")
@RestController
@RequestMapping("/rpc-api/ai/geology-info")
public class GeologyInfoRpcController implements GeologyInfoRpcApi {

    @Resource
    private AiProjectGeologyInfoFileService geologyInfoFileService;

    @PostMapping("/handleParseResult")
    @ApiOperation("解析结果写回; 解析成功且外部库已生成数据时传refLibraryId回填")
    public CommonResult<Boolean> handleParseResult(@Valid @RequestBody GeologyParseResultReqDTO reqDTO) {
        geologyInfoFileService.handleParseResult(reqDTO.getSxProjectId(), reqDTO.getParseStatus().getStatus(), reqDTO.getRefLibraryId());
        return CommonResult.success(true);
    }
}
