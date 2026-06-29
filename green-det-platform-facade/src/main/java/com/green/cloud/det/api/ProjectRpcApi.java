package com.green.cloud.det.api;

import com.green.cloud.det.ApiConstants;
import com.green.cloud.det.api.dto.req.ProjectCreateReqDTO;
import com.green.cloud.det.api.dto.req.ProjectPageReqDTO;
import com.green.cloud.det.api.dto.req.ProjectQueryOptionsReqDTO;
import com.green.cloud.det.api.dto.req.ProjectUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectQueryOptionsRespDTO;
import com.green.cloud.det.api.dto.resp.ProjectRespDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;


/**
 * RPC服务 - 项目管理
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 项目管理")
public interface ProjectRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/project";

    @ApiOperation("创建项目")
    @PostMapping(PREFIX + "/create")
    CommonResult<Long> createProject( @RequestBody ProjectCreateReqDTO createReqDTO);

    @ApiOperation("更新项目")
    @PutMapping(PREFIX + "/update")
    CommonResult<Boolean> updateProject( @RequestBody ProjectUpdateReqDTO updateReqDTO);

    @ApiOperation("删除项目")
    @DeleteMapping(PREFIX + "/delete")
    CommonResult<Boolean> deleteProject(@RequestParam("id") Long id);

    @ApiOperation("获取项目")
    @GetMapping(PREFIX + "/get")
    CommonResult<ProjectRespDTO> getProject(@RequestParam("id") Long id);

    @ApiOperation("分页查询项目")
    @PostMapping(PREFIX + "/page")
    CommonResult<PageResult<ProjectRespDTO>> getProjectPage( @RequestBody ProjectPageReqDTO pageReqDTO);

    @ApiOperation("获取项目查询选项（状态列表、负责人列表）")
    @PostMapping(PREFIX + "/query-options")
    CommonResult<ProjectQueryOptionsRespDTO> getProjectQueryOptions(@RequestBody ProjectQueryOptionsReqDTO reqDTO);

}
