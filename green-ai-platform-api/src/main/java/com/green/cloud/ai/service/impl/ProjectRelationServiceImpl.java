package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ProjectRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectMainInfoRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.api.dto.resp.SxProjectResultDTO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.mapper.ProjectRelationMapper;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定 服务实现类
 */
@Slf4j
@Service
public class ProjectRelationServiceImpl extends ServiceImpl<ProjectRelationMapper, ProjectRelation> implements ProjectRelationService {


        @Resource
        private ReportSxResultApi reportSxResultApi;
        @Override
        @Transactional(rollbackFor = Exception.class)
        public Long createProjectRelation(ProjectRelation entity) {
            // TODO 可在此处补充业务校验（例如唯一性检查）
            baseMapper.insert(entity);
            return entity.getId();
        }

        @Override
        public void updateProjectRelation(ProjectRelation entity) {
            baseMapper.updateById(entity);
        }

        @Override
        public void deleteProjectRelation(Long id) {
            baseMapper.deleteById(id);
        }

        @Override
        public ProjectRelation getProjectRelation(Long id) {
            return baseMapper.selectById(id);
        }

        @Override
        public PageResult<ProjectRelationRespDTO> getProjectRelationPage(ProjectRelationPageReqVO pageQuery) {
            LambdaQueryWrapperX<ProjectRelation> queryWrapper = new LambdaQueryWrapperX<>();

            queryWrapper.eqIfPresent(ProjectRelation::getId, pageQuery.getId());
            queryWrapper.eqIfPresent(ProjectRelation::getAiProjectId, pageQuery.getAiProjectId());
            queryWrapper.eqIfPresent(ProjectRelation::getReportProjectId, pageQuery.getReportProjectId());
            queryWrapper.eqIfPresent(ProjectRelation::getReportProjectCode, pageQuery.getReportProjectCode());
            queryWrapper.eqIfPresent(ProjectRelation::getReportProjectName, pageQuery.getReportProjectName());
            queryWrapper.eqIfPresent(ProjectRelation::getReportItemType, pageQuery.getReportItemType());
            queryWrapper.eqIfPresent(ProjectRelation::getCreateType, pageQuery.getCreateType());


            PageResult<ProjectRelation> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);


            PageResult<ProjectRelationRespDTO> pageResult = new PageResult<>();
            pageResult.setList(BeanUtil.copyToList(selectPageResult.getList(), ProjectRelationRespDTO.class));
            pageResult.setTotal(selectPageResult.getTotal());
            pageResult.setPageNo(selectPageResult.getPageNo());
            pageResult.setPageSize(selectPageResult.getPageSize());
            return pageResult;
        }

    @Override
    public ProjectRelationRespDTO getByReportProjectId(Long reportProjectId) {
        if (reportProjectId == null) {
            return null;
        }
        ProjectRelation relation = baseMapper.selectOne(Wrappers.lambdaQuery(ProjectRelation.class)
                .eq(ProjectRelation::getReportProjectId, reportProjectId)
                .orderByDesc(ProjectRelation::getCreateTime)
                .last("LIMIT 1"));
        if (relation == null) {
            return null;
        }
        return BeanUtil.copyProperties(relation, ProjectRelationRespDTO.class);
    }

    @Override
    public SxProjectResultDTO fetchReportResult(ProjectRelation relation) {
        Long reportProjectId = relation.getReportProjectId();
        log.info("[关联同步] 调用结果接口(Feign), reportProjectId={}", reportProjectId);
        SxProjectResultDTO result = reportSxResultApi.getSxProjectResult(reportProjectId).getCheckedData();
        log.info("[关联同步] 调用结果接口(Feign), result={}", result);
        if (result == null) {
            throw new IllegalStateException("结果接口返回data为空, reportProjectId=" + reportProjectId);
        }

        this.update(Wrappers.lambdaUpdate(ProjectRelation.class)
                .eq(ProjectRelation::getId, relation.getId())
                .set(ProjectRelation::getReportProjectStatus, 9)
                .set(ProjectRelation::getIsSynCompleted, 1)
                .set(ProjectRelation::getReportParamResult, JsonUtils.toJsonString(result)));
        return result;
    }


    @Resource
    private AiProjectService aiProjectService;

    @Override
    public ProjectMainInfoRespDTO getProjectMainInfo(Long aiProjectId) {
        AiProject aiProject = aiProjectService.getAiProject(aiProjectId);
        if (Objects.isNull(aiProject)) {
            throw new ServiceException(400, "AI项目不存在，ID: " + aiProjectId);
        }
        ProjectRelation relation = baseMapper.selectOne(Wrappers.lambdaQuery(ProjectRelation.class)
                .eq(ProjectRelation::getAiProjectId, aiProjectId)
                .isNotNull(ProjectRelation::getReportParamResult)
                .orderByDesc(ProjectRelation::getIsSelected)
                .orderByDesc(ProjectRelation::getCreateTime)
                .last("LIMIT 1"));
        ProjectMainInfoRespDTO respDTO = new ProjectMainInfoRespDTO();
        respDTO.setAiProjectId(aiProjectId);
        if (Objects.nonNull(relation)) {
            respDTO.setRelationId(relation.getId());
            respDTO.setReportProjectId(relation.getReportProjectId());
            respDTO.setReportProjectCode(relation.getReportProjectCode());
            respDTO.setReportProjectName(relation.getReportProjectName());
            respDTO.setReportParamResult(relation.getReportParamResult());
            respDTO.setIsSelected(Objects.equals(relation.getIsSelected(), 1));
        } else {
            respDTO.setIsSelected(false);
            log.warn("[项目主要信息] 未查询到可研参数结果不为空的项目关联, aiProjectId={}", aiProjectId);
        }
        respDTO.setStageTimeList(buildStageTimeList(aiProject));
        log.info("[项目主要信息] 查询完成, aiProjectId={}, relationId={}", aiProjectId,
                Objects.nonNull(relation) ? relation.getId() : null);
        return respDTO;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void finalizeRelation(Long id) {
        ProjectRelation relation = baseMapper.selectById(id);
        if (Objects.isNull(relation)) {
            throw new ServiceException(400, "项目关联记录不存在，ID: " + id);
        }
        // 1. 将同一 AI 项目下的其他已定稿记录清零
        this.update(Wrappers.lambdaUpdate(ProjectRelation.class)
                .eq(ProjectRelation::getAiProjectId, relation.getAiProjectId())
                .eq(ProjectRelation::getIsSelected, 1)
                .set(ProjectRelation::getIsSelected, 0));
        // 2. 当前记录置为定稿
        this.update(Wrappers.lambdaUpdate(ProjectRelation.class)
                .eq(ProjectRelation::getId, id)
                .set(ProjectRelation::getIsSelected, 1));
        log.info("[定稿] 定稿成功, relationId={}, aiProjectId={}, reportProjectId={}",
                id, relation.getAiProjectId(), relation.getReportProjectId());
    }

    private List<ProjectMainInfoRespDTO.StageTimeVO> buildStageTimeList(AiProject aiProject) {
        List<ProjectMainInfoRespDTO.StageTimeVO> stageTimeList = new ArrayList<>();
        stageTimeList.add(buildStageTime("初步遴选", aiProject.getCreateTime()));
        stageTimeList.add(buildStageTime("项目储备", aiProject.getProjectReserveTime()));
        stageTimeList.add(buildStageTime("项目立项", aiProject.getProjectInitiationTime()));
        stageTimeList.add(buildStageTime("可研审查", aiProject.getFeasibilityReviewTime()));
        stageTimeList.add(buildStageTime("投资决策", aiProject.getInvestmentDecisionTime()));
        stageTimeList.add(buildStageTime("项目施工", aiProject.getProjectConstructionTime()));
        stageTimeList.add(buildStageTime("项目投产", aiProject.getProjectOperationTime()));
        return stageTimeList;
    }

    private ProjectMainInfoRespDTO.StageTimeVO buildStageTime(String stageName, LocalDateTime stageTime) {
        ProjectMainInfoRespDTO.StageTimeVO stageTimeVO = new ProjectMainInfoRespDTO.StageTimeVO();
        stageTimeVO.setStageName(stageName);
        stageTimeVO.setStageTime(stageTime);
        return stageTimeVO;
    }
}