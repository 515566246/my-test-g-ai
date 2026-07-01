package com.green.cloud.ai.controller.admin;

import com.green.cloud.ai.api.dto.req.ProjectCreateReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectPageReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectQueryOptionsReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.ProjectQueryOptionsRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectRespDTO;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.ProjectService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;

@RestController
@RequestMapping(RouteConstant.AI +"/info")
@Api(tags = "项目相关信息")
@Slf4j
public class ProjectDetInfoController {

    @Autowired
    private  ProjectService projectService;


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

/*    @ApiOperation(value = "分页查询道路调度任务")
    @GetMapping("/road-schedule-task/page")
    @PermitAll
    public CommonResult<PageResult<ScheduleTaskRespDTO>> getRoadScheduleTaskPage(ScheduleTaskPageReqDTO pageReqDTO) {
        PageResult<ScheduleTaskRespDTO> pageResult = roadScheduleTaskService.getPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }*/

}
