package com.green.cloud.det.controller.admin;

import com.green.cloud.det.api.dto.req.ProjectCreateReqDTO;
import com.green.cloud.det.api.dto.req.ProjectPageReqDTO;
import com.green.cloud.det.api.dto.req.ProjectQueryOptionsReqDTO;
import com.green.cloud.det.api.dto.req.ProjectUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectQueryOptionsRespDTO;
import com.green.cloud.det.api.dto.resp.ProjectRespDTO;
import com.green.cloud.det.controller.admin.reqdto.ScheduleTaskPageReqDTO;
import com.green.cloud.det.controller.admin.reqdto.TaskRestartReqDTO;
import com.green.cloud.det.controller.admin.respdto.ScheduleTaskRespDTO;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.service.ProjectService;
import com.green.cloud.det.service.hoistplatform.HoistPlatformScheduleTaskService;
import com.green.cloud.det.service.roadtask.RoadScheduleTaskService;
import com.green.cloud.det.service.substation.SubstationScheduleTaskService;
import com.green.cloud.det.service.windturbine.WindTurbineScheduleTaskService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;

@RestController
@RequestMapping(RouteConstant.DET +"/info")
@Api(tags = "项目相关信息")
@Slf4j
public class ProjectDetInfoController {

    @Autowired
    private  ProjectService projectService;

    @Autowired
    private RoadScheduleTaskService roadScheduleTaskService;

    @Autowired
    private HoistPlatformScheduleTaskService hoistPlatformScheduleTaskService;

    @Autowired
    private SubstationScheduleTaskService substationScheduleTaskService;

    @Autowired
    private WindTurbineScheduleTaskService windTurbineScheduleTaskService;

    @ApiOperation(value = "创建项目")
    @PostMapping("/project/create")
    @PermitAll
    public CommonResult<Long> createProject(@RequestBody ProjectCreateReqDTO createReqDTO) {
        Long id = projectService.createProject(createReqDTO);
        return CommonResult.success(id);
    }

    @ApiOperation(value = "更新项目")
    @PutMapping("/project/update")
    @PermitAll
    public CommonResult<Boolean> updateProject(@RequestBody ProjectUpdateReqDTO updateReqDTO) {
        projectService.updateProject(updateReqDTO);
        return CommonResult.success(true);
    }

    @ApiOperation(value = "删除项目")
    @DeleteMapping("/project/delete")
    public CommonResult<Boolean> deleteProject(@RequestParam("id") Long id) {
        projectService.deleteProject(id);
        return CommonResult.success(true);
    }

    @ApiOperation(value = "获取项目详情")
    @GetMapping("/project/get")
    @PermitAll
    public CommonResult<ProjectRespDTO> getProject(@RequestParam("id") Long id) {
        ProjectRespDTO respDTO = projectService.getProject(id);
        return CommonResult.success(respDTO);
    }

    @ApiOperation(value = "分页查询项目")
    @GetMapping("/project/page")
    @PermitAll
    public CommonResult<PageResult<ProjectRespDTO>> getProjectPage(ProjectPageReqDTO pageReqDTO) {
        PageResult<ProjectRespDTO> pageResult = projectService.getProjectPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }

    @ApiOperation(value = "获取项目查询选项")
    @GetMapping("/project/query-options")
    @PermitAll
    public CommonResult<ProjectQueryOptionsRespDTO> getProjectQueryOptions(ProjectQueryOptionsReqDTO reqDTO) {
        ProjectQueryOptionsRespDTO respDTO = projectService.getProjectQueryOptions(reqDTO);
        return CommonResult.success(respDTO);
    }

    @ApiOperation(value = "分页查询道路调度任务")
    @GetMapping("/road-schedule-task/page")
    @PermitAll
    public CommonResult<PageResult<ScheduleTaskRespDTO>> getRoadScheduleTaskPage(ScheduleTaskPageReqDTO pageReqDTO) {
        PageResult<ScheduleTaskRespDTO> pageResult = roadScheduleTaskService.getPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }

    @ApiOperation(value = "分页查询吊装平台调度任务")
    @GetMapping("/hoist-platform-schedule-task/page")
    @PermitAll
    public CommonResult<PageResult<ScheduleTaskRespDTO>> getHoistPlatformScheduleTaskPage(ScheduleTaskPageReqDTO pageReqDTO) {
        PageResult<ScheduleTaskRespDTO> pageResult = hoistPlatformScheduleTaskService.getPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }

    @ApiOperation(value = "分页查询升压站调度任务")
    @GetMapping("/substation-schedule-task/page")
    @PermitAll
    public CommonResult<PageResult<ScheduleTaskRespDTO>> getSubstationScheduleTaskPage(ScheduleTaskPageReqDTO pageReqDTO) {
        PageResult<ScheduleTaskRespDTO> pageResult = substationScheduleTaskService.getPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }

    @ApiOperation(value = "分页查询风机基础调度任务")
    @GetMapping("/wind-turbine-schedule-task/page")
    @PermitAll
    public CommonResult<PageResult<ScheduleTaskRespDTO>> getWindTurbineScheduleTaskPage(ScheduleTaskPageReqDTO pageReqDTO) {
        PageResult<ScheduleTaskRespDTO> pageResult = windTurbineScheduleTaskService.getPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }

    @ApiOperation(value = "重新计算")
    @GetMapping("/task/restart")
    @PermitAll
    public CommonResult<Boolean> restart(TaskRestartReqDTO restartReqDTO) {
        Long id = restartReqDTO.getId();
        String type = restartReqDTO.getType();
        if ("road".equals(type)) {
            return CommonResult.success(roadScheduleTaskService.updateToPending(id));
        }
        if ("platform".equals(type)) {
            return CommonResult.success(hoistPlatformScheduleTaskService.updateToPending(id));
        }
        if ("substation".equals(type)) {
            return CommonResult.success(substationScheduleTaskService.updateToPending(id));
        }
        if ("windTurbine".equals(type)) {
            return CommonResult.success(windTurbineScheduleTaskService.updateToPending(id));
        }
        return CommonResult.error(500, "任务类型错误");
    }

}
