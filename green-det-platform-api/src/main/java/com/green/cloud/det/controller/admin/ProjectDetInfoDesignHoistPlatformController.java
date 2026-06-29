package com.green.cloud.det.controller.admin;

import com.green.cloud.det.api.dto.req.DesignHoistPlatformCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignHoistPlatformRespDTO;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.service.DesignHoistPlatformService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(RouteConstant.DET +"/info/design-hoist-platform")
@Api(tags = "项目相关-吊装平台")
@Slf4j
public class ProjectDetInfoDesignHoistPlatformController {

    @Autowired
    private DesignHoistPlatformService designHoistPlatformService;

    // ========== 吊装平台设计 ==========

    @ApiOperation(value = "创建吊装平台")
    @PostMapping("/create")
    public CommonResult<Long> createDesignHoistPlatform(@RequestBody DesignHoistPlatformCreateReqDTO createReqDTO) {
        Long id = designHoistPlatformService.createDesignHoistPlatform(createReqDTO);
        return CommonResult.success(id);
    }

    @ApiOperation(value = "更新吊装平台")
    @PutMapping("/update")
    public CommonResult<Boolean> updateDesignHoistPlatform(@RequestBody DesignHoistPlatformUpdateReqDTO updateReqDTO) {
        designHoistPlatformService.updateDesignHoistPlatform(updateReqDTO);
        return CommonResult.success(true);
    }

    @ApiOperation(value = "删除吊装平台")
    @DeleteMapping("/delete")
    public CommonResult<Boolean> deleteDesignHoistPlatform(@RequestParam("id") Long id) {
        designHoistPlatformService.deleteDesignHoistPlatform(id);
        return CommonResult.success(true);
    }

    @ApiOperation(value = "获取吊装平台")
    @GetMapping("/get")
    public CommonResult<DesignHoistPlatformRespDTO> getDesignHoistPlatform(@RequestParam("id") Long id) {
        DesignHoistPlatformRespDTO respDTO = designHoistPlatformService.getDesignHoistPlatform(id);
        return CommonResult.success(respDTO);
    }

    @ApiOperation(value = "获取项目吊装平台列表")
    @GetMapping("/list-by-project")
    public CommonResult<List<DesignHoistPlatformRespDTO>> getDesignHoistPlatformListByProjectId(@RequestParam("projectId") Long projectId) {
        List<DesignHoistPlatformRespDTO> list = designHoistPlatformService.getDesignHoistPlatformListByProjectId(projectId);
        return CommonResult.success(list);
    }

}
