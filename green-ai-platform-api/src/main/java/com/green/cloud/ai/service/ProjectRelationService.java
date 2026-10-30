package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ProjectRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectMainInfoRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定 服务接口
 */
public interface ProjectRelationService extends IService<ProjectRelation>{

        Long createProjectRelation(ProjectRelation entity);

        void updateProjectRelation(ProjectRelation entity);

        void deleteProjectRelation(Long reviewProjectId,Integer createType);

        void deleteProjectRelation(Long id);

        ProjectRelation getProjectRelation(Long id);

        PageResult<ProjectRelationRespDTO> getProjectRelationPage(ProjectRelationPageReqVO pageQuery);

    ProjectRelationRespDTO getByReportProjectId(Long reportProjectId);

    ProjectRelation getReviewProjectByParams(Long aiProjectId,Long reviewProjectId,Integer createType);

    ProjectRelation getByAiProjectIdCreateType(Long aiProjectId, Integer createType);

    /**
 * Fetches the result report for a specific project relation.
 * This method retrieves the project result data based on the provided project relation.
 *
 * @param relation The project relation object containing necessary information to fetch the report
 * @return SxProjectResultDTO containing the fetched project result data
 */
// Method declaration for fetching report results
// This method takes a ProjectRelation object as parameter
// Returns a list of SxProjectResultDTO objects containing project result data
Map<String,String> fetchReportResult(ProjectRelation relation);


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

    List<ProjectRelationRespDTO> listGeneratedRelations(ProjectRelationPageReqVO pageQuery);

    void updateProjectStatusByProjectRelation(ProjectRelation projectRelation, Integer statusCode);
}