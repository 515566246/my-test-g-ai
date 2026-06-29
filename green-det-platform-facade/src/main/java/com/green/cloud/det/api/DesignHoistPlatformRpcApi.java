package com.green.cloud.det.api;

import com.green.cloud.det.ApiConstants;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignHoistPlatformRespDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RPC服务 - 吊装平台设计
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 吊装平台设计")
public interface DesignHoistPlatformRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/design/hoist-platform";

    @ApiOperation("创建吊装平台")
    @PostMapping(PREFIX + "/create")
    CommonResult<Long> createDesignHoistPlatform( @RequestBody DesignHoistPlatformCreateReqDTO createReqDTO);

    @ApiOperation("更新吊装平台")
    @PutMapping(PREFIX + "/update")
    CommonResult<Boolean> updateDesignHoistPlatform( @RequestBody DesignHoistPlatformUpdateReqDTO updateReqDTO);

    @ApiOperation("删除吊装平台")
    @DeleteMapping(PREFIX + "/delete")
    CommonResult<Boolean> deleteDesignHoistPlatform(@RequestParam("id") Long id);

    @ApiOperation("获取吊装平台")
    @GetMapping(PREFIX + "/get")
    CommonResult<DesignHoistPlatformRespDTO> getDesignHoistPlatform(@RequestParam("id") Long id);

    @ApiOperation("获取项目吊装平台列表")
    @GetMapping(PREFIX + "/list-by-project")
    CommonResult<List<DesignHoistPlatformRespDTO>> getDesignHoistPlatformListByProjectId(@RequestParam("projectId") Long projectId);

}
