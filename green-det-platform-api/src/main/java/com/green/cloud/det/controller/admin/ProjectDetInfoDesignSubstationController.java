package com.green.cloud.det.controller.admin;

import com.green.cloud.det.api.dto.req.DesignSubstationCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationRespDTO;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.service.DesignSubstationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(RouteConstant.DET +"/info/design-substation")
@Api(tags = "项目相关信息")
@Slf4j
public class ProjectDetInfoDesignSubstationController {

    @Autowired
    private DesignSubstationService designSubstationService;

    // ========== 升压站设计（主表+子表一起操作） ==========

    @ApiOperation(value = "创建升压站设计")
    @PostMapping("/create")
    public CommonResult<Long> createDesignSubstation(@RequestBody DesignSubstationCreateReqDTO createReqDTO) {
        Long id = designSubstationService.createDesignSubstation(createReqDTO);
        return CommonResult.success(id);
    }

    @ApiOperation(value = "更新升压站设计")
    @PutMapping("/update")
    public CommonResult<Boolean> updateDesignSubstation(@RequestBody DesignSubstationUpdateReqDTO updateReqDTO) {
        designSubstationService.updateDesignSubstation(updateReqDTO);
        return CommonResult.success(true);
    }

    @ApiOperation(value = "根据项目ID获取升压站设计")
    @GetMapping("/get-by-project")
    public CommonResult<DesignSubstationRespDTO> getDesignSubstationByProjectId(@RequestParam("projectId") Long projectId) {
        DesignSubstationRespDTO respDTO = designSubstationService.getDesignSubstationByProjectId(projectId);
        return CommonResult.success(respDTO);
    }

    // ========== 升压站主表（删除） ==========

    @ApiOperation(value = "删除升压站主表")
    @DeleteMapping("/main/delete")
    public CommonResult<Boolean> deleteDesignSubstationMain(@RequestParam("id") Long id) {
        designSubstationService.deleteDesignSubstationMain(id);
        return CommonResult.success(true);
    }

    // ========== 升压站类型（单独删除） ==========

    @ApiOperation(value = "删除升压站类型")
    @DeleteMapping("/type/delete")
    public CommonResult<Boolean> deleteDesignSubstationType(@RequestParam("id") Long id) {
        designSubstationService.deleteDesignSubstationType(id);
        return CommonResult.success(true);
    }

}
