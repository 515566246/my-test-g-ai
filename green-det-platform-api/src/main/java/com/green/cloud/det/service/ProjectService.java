package com.green.cloud.det.service;

import com.green.cloud.det.api.dto.HuadianProject;
import com.green.cloud.det.api.dto.req.ProjectCreateReqDTO;
import com.green.cloud.det.api.dto.req.ProjectPageReqDTO;
import com.green.cloud.det.api.dto.req.ProjectQueryOptionsReqDTO;
import com.green.cloud.det.api.dto.req.ProjectUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectQueryOptionsRespDTO;
import com.green.cloud.det.api.dto.resp.ProjectRespDTO;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 项目服务接口
 */
public interface ProjectService {

    /**
     * 创建项目
     *
     * @param createReqDTO 创建请求
     * @return 项目ID
     */
    Long createProject(ProjectCreateReqDTO createReqDTO);

    /**
     * 更新项目
     *
     * @param updateReqDTO 更新请求
     */
    void updateProject(ProjectUpdateReqDTO updateReqDTO);

    /**
     * 删除项目
     *
     * @param id 项目ID
     */
    void deleteProject(Long id);

    /**
     * 获取项目
     *
     * @param id 项目ID
     * @return 项目信息
     */
    ProjectRespDTO getProject(Long id);

    /**
     * 分页查询项目
     *
     * @param pageReqDTO 分页请求
     * @return 分页结果
     */
    PageResult<ProjectRespDTO> getProjectPage(ProjectPageReqDTO pageReqDTO);

    /**
     * 获取项目查询选项（状态列表、负责人列表）
     *
     * @param reqDTO 查询选项请求
     * @return 查询选项响应
     */
    ProjectQueryOptionsRespDTO getProjectQueryOptions(ProjectQueryOptionsReqDTO reqDTO);

    List<HuadianProject> selectProcessStatusProjects();

    /**
     * 更改项目状态 并生成对应数据 第一次扫描到项目的文件后，处理对应项目的 init 施工进度数据 并更改项目状态到施工中
     * @param projectId
     */
    void updateProjectStatusToInProcess(Long projectId);
}
