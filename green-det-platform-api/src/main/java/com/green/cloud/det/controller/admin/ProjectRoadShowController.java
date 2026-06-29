package com.green.cloud.det.controller.admin;

import com.green.cloud.det.controller.admin.reqdto.ProjectRoadShowReq;
import com.green.cloud.det.controller.admin.respdto.ProjectRoadShowRespDTO;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.service.ProjectRoadShowService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;

@RestController
@RequestMapping(RouteConstant.DET +"/road/show")
@Api(tags = "道路可视化接口")
@Slf4j
public class ProjectRoadShowController {

    @Autowired
    private ProjectRoadShowService projectRoadShowService;

    @ApiOperation(value = "项目维度数据预览")
    @GetMapping("/getShowConstructionData")
    @PermitAll
    public CommonResult<ProjectRoadShowRespDTO> getShowConstructionData(@RequestParam("projectId") Long projectId) {
        //ProjectRoadShowRespDTO result = projectRoadShowService.getRoadShowDataByProjectId(req);
        return CommonResult.success(null);
    }



    @ApiOperation(value = "根据项目ID获取道路可视化数据-具体每个道路的数据")
    @PostMapping("/getRoadShowDataByProjectId")
    @PermitAll
    public CommonResult<ProjectRoadShowRespDTO> getRoadShowDataByProjectId(@RequestBody ProjectRoadShowReq req) {
        ProjectRoadShowRespDTO result = projectRoadShowService.getRoadShowDataByProjectId(req);
        return CommonResult.success(result);
    }
}
