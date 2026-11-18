package com.green.cloud.ai.api;

import com.green.cloud.ai.ApiConstants;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * RPC服务 - 项目管理
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 项目管理")
public interface ProjectRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/sxproject";

//    @ApiOperation("创建项目")
//    @PostMapping(PREFIX + "/create")
//    CommonResult<Long> createProject( @RequestBody ProjectCreateReqDTO createReqDTO);

    @ApiOperation("检查陕西项目是否存在")
    @GetMapping(PREFIX + "/checkSxProjectById")
    CommonResult<Boolean> checkSxProjectById(@RequestParam("id") Long id);

}
