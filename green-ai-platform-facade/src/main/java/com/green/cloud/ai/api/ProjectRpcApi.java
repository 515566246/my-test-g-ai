package com.green.cloud.ai.api;

import com.green.cloud.ai.ApiConstants;
import io.swagger.annotations.Api;
import org.springframework.cloud.openfeign.FeignClient;


/**
 * RPC服务 - 项目管理
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 项目管理")
public interface ProjectRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/project";

//    @ApiOperation("创建项目")
//    @PostMapping(PREFIX + "/create")
//    CommonResult<Long> createProject( @RequestBody ProjectCreateReqDTO createReqDTO);

//    @ApiOperation("删除项目")
//    @DeleteMapping(PREFIX + "/delete")
//    CommonResult<Boolean> deleteProject(@RequestParam("id") Long id);

}
