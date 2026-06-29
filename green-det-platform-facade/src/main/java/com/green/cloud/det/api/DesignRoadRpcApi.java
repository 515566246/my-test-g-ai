package com.green.cloud.det.api;

import com.green.cloud.det.ApiConstants;
import com.green.cloud.det.api.dto.req.DesignRoadCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadTypeRespDTO;
import com.green.cloud.det.api.dto.resp.EarthworkVolumeItemDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * RPC服务 - 道路设计
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 道路设计")
public interface DesignRoadRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/design/road";

    // ========== 道路设计（主表+子表一起操作） ==========

    @ApiOperation("创建道路设计（主表+子表一起提交）")
    @PostMapping(PREFIX + "/create")
    CommonResult<Long> createDesignRoad(@RequestBody DesignRoadCreateReqDTO createReqDTO);

    @ApiOperation("更新道路设计（主表+子表一起提交）")
    @PutMapping(PREFIX + "/update")
    CommonResult<Boolean> updateDesignRoad(@RequestBody DesignRoadUpdateReqDTO updateReqDTO);

    @ApiOperation("通过项目ID获取道路设计（主表+子表）")
    @GetMapping(PREFIX + "/get-by-project")
    CommonResult<DesignRoadRespDTO> getDesignRoadByProjectId(@RequestParam("projectId") Long projectId);

    @ApiOperation("上传土石方量xls文件并解析")
    @PostMapping(PREFIX + "/upload-earthwork-xls")
    CommonResult<List<EarthworkVolumeItemDTO>> uploadEarthworkXls(@RequestParam("file") MultipartFile file);

    // ========== 道路类型（单独删除） ==========

    @ApiOperation("删除道路类型")
    @DeleteMapping(PREFIX + "/type/delete")
    CommonResult<Boolean> deleteDesignRoadType(@RequestParam("id") Long id);

    // ========== 以下为内部复用接口 ==========

    @ApiOperation("创建道路主表")
    @PostMapping(PREFIX + "/main/create")
    CommonResult<Long> createDesignRoadMain(@RequestBody DesignRoadMainCreateReqDTO createReqDTO);

    @ApiOperation("更新道路主表")
    @PutMapping(PREFIX + "/main/update")
    CommonResult<Boolean> updateDesignRoadMain(@RequestBody DesignRoadMainUpdateReqDTO updateReqDTO);

    @ApiOperation("删除道路主表")
    @DeleteMapping(PREFIX + "/main/delete")
    CommonResult<Boolean> deleteDesignRoadMain(@RequestParam("id") Long id);

    @ApiOperation("获取道路主表")
    @GetMapping(PREFIX + "/main/get")
    CommonResult<DesignRoadMainRespDTO> getDesignRoadMain(@RequestParam("id") Long id);

    @ApiOperation("获取项目道路主表")
    @GetMapping(PREFIX + "/main/get-by-project")
    CommonResult<DesignRoadMainRespDTO> getDesignRoadMainByProjectId(@RequestParam("projectId") Long projectId);

    @ApiOperation("创建道路类型")
    @PostMapping(PREFIX + "/type/create")
    CommonResult<Long> createDesignRoadType(@RequestBody DesignRoadTypeCreateReqDTO createReqDTO);

    @ApiOperation("更新道路类型")
    @PutMapping(PREFIX + "/type/update")
    CommonResult<Boolean> updateDesignRoadType(@RequestBody DesignRoadTypeUpdateReqDTO updateReqDTO);

    @ApiOperation("获取道路类型")
    @GetMapping(PREFIX + "/type/get")
    CommonResult<DesignRoadTypeRespDTO> getDesignRoadType(@RequestParam("id") Long id);

    @ApiOperation("获取道路主表下的道路类型列表")
    @GetMapping(PREFIX + "/type/list-by-main")
    CommonResult<List<DesignRoadTypeRespDTO>> getDesignRoadTypeListByMainId(@RequestParam("designRoadMainId") Long designRoadMainId);

}
