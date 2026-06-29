package com.green.cloud.det.api;

import com.green.cloud.det.api.ProjectFileRpcApi;
import com.green.cloud.det.api.dto.req.ProjectFileCreateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectFileRespDTO;
import com.green.cloud.det.service.ProjectFileService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageParam;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * RPC服务 - 项目文件管理
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class ProjectFileRpcController implements ProjectFileRpcApi {

    private final ProjectFileService projectFileService;

    @Override
    public CommonResult<Long> createProjectFile(ProjectFileCreateReqDTO createReqDTO) {
        Long id = projectFileService.createProjectFile(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> deleteProjectFile(Long id) {
        projectFileService.deleteProjectFile(id);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<ProjectFileRespDTO> getProjectFile(Long id) {
        ProjectFileRespDTO respDTO = projectFileService.getProjectFile(id);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<List<ProjectFileRespDTO>> getProjectFileList(Long projectId) {
        List<ProjectFileRespDTO> list = projectFileService.getProjectFileList(projectId);
        return CommonResult.success(list);
    }

    @Override
    public CommonResult<PageResult<ProjectFileRespDTO>> getProjectFilePage(PageParam pageParam, Long projectId) {
        PageResult<ProjectFileRespDTO> pageResult = projectFileService.getProjectFilePage(pageParam, projectId);
        return CommonResult.success(pageResult);
    }

}
