package com.green.cloud.det.api;

import com.green.cloud.det.ApiConstants;
import com.green.cloud.det.api.dto.req.DesignSubstationCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationTypeRespDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RPC服务 - 升压站设计
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 升压站设计")
public interface DesignSubstationRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/design/substation";

    // ========== 升压站设计（主表+子表一起操作） ==========

    @ApiOperation("创建升压站设计（主表+子表一起提交）")
    @PostMapping(PREFIX + "/create")
    CommonResult<Long> createDesignSubstation(@RequestBody DesignSubstationCreateReqDTO createReqDTO);

    @ApiOperation("更新升压站设计（主表+子表一起提交）")
    @PutMapping(PREFIX + "/update")
    CommonResult<Boolean> updateDesignSubstation(@RequestBody DesignSubstationUpdateReqDTO updateReqDTO);

    @ApiOperation("通过项目ID获取升压站设计（主表+子表）")
    @GetMapping(PREFIX + "/get-by-project")
    CommonResult<DesignSubstationRespDTO> getDesignSubstationByProjectId(@RequestParam("projectId") Long projectId);

    // ========== 升压站主表 ==========

    @ApiOperation("创建升压站主表")
    @PostMapping(PREFIX + "/main/create")
    CommonResult<Long> createDesignSubstationMain( @RequestBody DesignSubstationMainCreateReqDTO createReqDTO);

    @ApiOperation("更新升压站主表")
    @PutMapping(PREFIX + "/main/update")
    CommonResult<Boolean> updateDesignSubstationMain( @RequestBody DesignSubstationMainUpdateReqDTO updateReqDTO);

    @ApiOperation("删除升压站主表")
    @DeleteMapping(PREFIX + "/main/delete")
    CommonResult<Boolean> deleteDesignSubstationMain(@RequestParam("id") Long id);

    @ApiOperation("获取升压站主表")
    @GetMapping(PREFIX + "/main/get")
    CommonResult<DesignSubstationMainRespDTO> getDesignSubstationMain(@RequestParam("id") Long id);

    @ApiOperation("获取项目升压站主表")
    @GetMapping(PREFIX + "/main/get-by-project")
    CommonResult<DesignSubstationMainRespDTO> getDesignSubstationMainByProjectId(@RequestParam("projectId") Long projectId);

    // ========== 升压站类型 ==========

    @ApiOperation("创建升压站类型")
    @PostMapping(PREFIX + "/type/create")
    CommonResult<Long> createDesignSubstationType(@RequestBody DesignSubstationTypeCreateReqDTO createReqDTO);

    @ApiOperation("更新升压站类型")
    @PutMapping(PREFIX + "/type/update")
    CommonResult<Boolean> updateDesignSubstationType( @RequestBody DesignSubstationTypeUpdateReqDTO updateReqDTO);

    @ApiOperation("删除升压站类型")
    @DeleteMapping(PREFIX + "/type/delete")
    CommonResult<Boolean> deleteDesignSubstationType(@RequestParam("id") Long id);

    @ApiOperation("获取升压站类型")
    @GetMapping(PREFIX + "/type/get")
    CommonResult<DesignSubstationTypeRespDTO> getDesignSubstationType(@RequestParam("id") Long id);

    @ApiOperation("获取升压站主表下的升压站类型列表")
    @GetMapping(PREFIX + "/type/list-by-main")
    CommonResult<List<DesignSubstationTypeRespDTO>> getDesignSubstationTypeListByMainId(@RequestParam("designSubstationMainId") Long designSubstationMainId);

}
