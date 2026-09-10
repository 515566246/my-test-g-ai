package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ProjectRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectMainInfoRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.api.dto.resp.SxProjectResultDTO;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定 服务接口
 */
public interface ProjectRelationService extends IService<ProjectRelation>{

        Long createProjectRelation(ProjectRelation entity);

        void updateProjectRelation(ProjectRelation entity);

        void deleteProjectRelation(Long id);

        ProjectRelation getProjectRelation(Long id);

        PageResult<ProjectRelationRespDTO> getProjectRelationPage(ProjectRelationPageReqVO pageQuery);

    ProjectRelationRespDTO getByReportProjectId(Long reportProjectId);

    SxProjectResultDTO fetchReportResult(ProjectRelation relation);


    /**
     * 查询项目主要信息（含各阶段时间及定稿的可研参数结果）
     *
     * @param aiProjectId AI项目ID
     * @return 项目主要信息
     */
    ProjectMainInfoRespDTO getProjectMainInfo(Long aiProjectId);

    /**
     * 定稿：将项目关联记录 is_selected 置为 1
     *
     * @param id 项目关联ID
     */
    void finalizeRelation(Long id);
}