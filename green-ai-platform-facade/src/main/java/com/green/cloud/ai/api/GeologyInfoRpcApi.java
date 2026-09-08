package com.green.cloud.ai.api;

import com.green.cloud.ai.ApiConstants;
import com.green.cloud.ai.api.dto.req.GeologyParseResultReqDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * RPC服务 - 地质资料管理（供外部解析服务回调，前端不调用）
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 地质资料管理")
public interface GeologyInfoRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/geology-info";

    @ApiOperation("解析结果写回(外部解析服务回调); 解析成功且外部库已生成数据时传refLibraryId回填")
    @PostMapping(PREFIX + "/handleParseResult")
    CommonResult<Boolean> handleParseResult(@Valid @RequestBody GeologyParseResultReqDTO reqDTO);

}
