package com.green.cloud.det.api;

import com.green.cloud.det.ApiConstants;
import com.green.cloud.det.api.dto.req.ProjectFileCreateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectFileRespDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RPC服务 - 项目文件管理
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 项目文件管理")
public interface ProjectFileRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/project-file";

    @ApiOperation("创建项目文件")
    @PostMapping(PREFIX + "/create")
    CommonResult<Long> createProjectFile(@RequestBody ProjectFileCreateReqDTO createReqDTO);

    @ApiOperation("删除项目文件")
    @DeleteMapping(PREFIX + "/delete")
    CommonResult<Boolean> deleteProjectFile(@RequestParam("id") Long id);

    @ApiOperation("获取项目文件")
    @GetMapping(PREFIX + "/get")
    CommonResult<ProjectFileRespDTO> getProjectFile(@RequestParam("id") Long id);

    @ApiOperation("获取项目文件列表")
    @GetMapping(PREFIX + "/list")
    CommonResult<List<ProjectFileRespDTO>> getProjectFileList(@RequestParam("projectId") Long projectId);

    @ApiOperation("分页查询项目文件")
    @PostMapping(PREFIX + "/page")
    CommonResult<PageResult<ProjectFileRespDTO>> getProjectFilePage(@RequestBody PageParam pageParam, @RequestParam("projectId") Long projectId);

}
