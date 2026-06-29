package com.green.cloud.det.api;

import com.green.cloud.det.api.ProjectRpcApi;
import com.green.cloud.det.api.dto.req.ProjectCreateReqDTO;
import com.green.cloud.det.api.dto.req.ProjectPageReqDTO;
import com.green.cloud.det.api.dto.req.ProjectQueryOptionsReqDTO;
import com.green.cloud.det.api.dto.req.ProjectUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectQueryOptionsRespDTO;
import com.green.cloud.det.api.dto.resp.ProjectRespDTO;
import com.green.cloud.det.service.ProjectService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * RPC服务 - 项目管理
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class ProjectRpcController implements ProjectRpcApi {

    private final ProjectService projectService;

    @Override
    public CommonResult<Long> createProject(ProjectCreateReqDTO createReqDTO) {
        Long id = projectService.createProject(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> updateProject(ProjectUpdateReqDTO updateReqDTO) {
        projectService.updateProject(updateReqDTO);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<Boolean> deleteProject(Long id) {
        projectService.deleteProject(id);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<ProjectRespDTO> getProject(Long id) {
        ProjectRespDTO respDTO = projectService.getProject(id);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<PageResult<ProjectRespDTO>> getProjectPage(ProjectPageReqDTO pageReqDTO) {
        PageResult<ProjectRespDTO> pageResult = projectService.getProjectPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }

    @Override
    public CommonResult<ProjectQueryOptionsRespDTO> getProjectQueryOptions(ProjectQueryOptionsReqDTO reqDTO) {
        ProjectQueryOptionsRespDTO respDTO = projectService.getProjectQueryOptions(reqDTO);
        return CommonResult.success(respDTO);
    }

}
