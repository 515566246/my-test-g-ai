package com.green.cloud.det.controller.admin;

import com.green.cloud.det.api.dto.req.DesignTurbineFoundationCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationRespDTO;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.service.DesignTurbineFoundationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(RouteConstant.DET +"/info")
@Api(tags = "项目相关-风机基础")
@Slf4j
public class ProjectDetInfoDesignTurbineFoundationController {

    @Autowired
    private DesignTurbineFoundationService designTurbineFoundationService;
    // ========== 风机基础设计（主表+子表一起操作） ==========

    @ApiOperation(value = "创建风机基础设计")
    @PostMapping("/design-turbine-foundation/create")
    public CommonResult<Long> createDesignTurbineFoundation(DesignTurbineFoundationCreateReqDTO createReqDTO) {
        Long projectId = designTurbineFoundationService.createDesignTurbineFoundation(createReqDTO);
        return CommonResult.success(projectId);
    }

    @ApiOperation(value = "更新风机基础设计")
    @PutMapping("/design-turbine-foundation/update")
    public CommonResult<Boolean> updateDesignTurbineFoundation(DesignTurbineFoundationUpdateReqDTO updateReqDTO) {
        designTurbineFoundationService.updateDesignTurbineFoundation(updateReqDTO);
        return CommonResult.success(true);
    }

    @ApiOperation(value = "根据项目ID获取风机基础设计")
    @GetMapping("/design-turbine-foundation/get-by-project")
    public CommonResult<DesignTurbineFoundationRespDTO> getDesignTurbineFoundationByProjectId(Long projectId) {
        DesignTurbineFoundationRespDTO respDTO = designTurbineFoundationService.getDesignTurbineFoundationByProjectId(projectId);
        return CommonResult.success(respDTO);
    }

    @ApiOperation(value = "删除风机基础类型")
    @DeleteMapping("/design-turbine-foundation/type/delete")
    public CommonResult<Boolean> deleteDesignTurbineFoundationType(Long id) {
        designTurbineFoundationService.deleteDesignTurbineFoundationType(id);
        return CommonResult.success(true);
    }
}
