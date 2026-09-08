package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ProjectRelationPageReqVO;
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
}