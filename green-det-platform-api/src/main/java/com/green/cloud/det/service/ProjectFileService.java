package com.green.cloud.det.service;

import com.green.cloud.det.api.dto.req.ProjectFileCreateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectFileRespDTO;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.pojo.PageParam;
import java.util.List;

/**
 * 项目文件服务接口
 */
public interface ProjectFileService {

    /**
     * 创建项目文件
     *
     * @param createReqDTO 创建请求
     * @return 文件ID
     */
    Long createProjectFile(ProjectFileCreateReqDTO createReqDTO);

    /**
     * 删除项目文件
     *
     * @param id 文件ID
     */
    void deleteProjectFile(Long id);

    /**
     * 获取项目文件
     *
     * @param id 文件ID
     * @return 文件信息
     */
    ProjectFileRespDTO getProjectFile(Long id);

    /**
     * 获取项目文件列表
     *
     * @param projectId 项目ID
     * @return 文件列表
     */
    List<ProjectFileRespDTO> getProjectFileList(Long projectId);

    /**
     * 分页查询项目文件
     *
     * @param pageParam  分页参数
     * @param projectId  项目ID
     * @return 分页结果
     */
    PageResult<ProjectFileRespDTO> getProjectFilePage(PageParam pageParam, Long projectId);

}
