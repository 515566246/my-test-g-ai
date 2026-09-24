package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ProjectRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectMainInfoRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.domain.rpc.ProductProjectReportApi;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.ai.enums.ProjectRelationCreateTypeEnum;
import com.green.cloud.ai.enums.ProjectStageEnum;
import com.green.cloud.ai.mapper.ProjectRelationMapper;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.ai.service.ReportProjectService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.green.cloud.product.wind.api.project.dto.resp.ProjectReportRespDTO;
import com.green.cloud.product.wind.enums.project.ProjectStatusEnum;
import com.green.cloud.sx.dto.SxProjectResultDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

/**
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定 服务实现类
 */
@Slf4j
@Service
public class ProjectRelationServiceImpl extends ServiceImpl<ProjectRelationMapper, ProjectRelation> implements ProjectRelationService {


    @Resource
    private ReportSxResultApi reportSxResultApi;
    @Resource
    private ProductProjectReportApi productProjectReportApi;


    @Resource
    private ReportProjectService reportProjectService;

    @Resource
    private AiProjectService aiProjectService;

    /**
     * 阶段 -> 时间字段映射，按 ProjectStageEnum 定义顺序展示
     */
    private static final Map<ProjectStageEnum, Function<AiProject, LocalDateTime>> STAGE_TIME_MAPPING;

    static {
        Map<ProjectStageEnum, Function<AiProject, LocalDateTime>> mapping = new EnumMap<>(ProjectStageEnum.class);
        mapping.put(ProjectStageEnum.PRELIMINARY_SELECTION, AiProject::getCreateTime);
        mapping.put(ProjectStageEnum.PROJECT_RESERVE, AiProject::getProjectReserveTime);
        mapping.put(ProjectStageEnum.PROJECT_INITIATION, AiProject::getProjectInitiationTime);
        mapping.put(ProjectStageEnum.FEASIBILITY_REVIEW, AiProject::getFeasibilityReviewTime);
        mapping.put(ProjectStageEnum.INVESTMENT_DECISION, AiProject::getInvestmentDecisionTime);
        mapping.put(ProjectStageEnum.PROJECT_CONSTRUCTION, AiProject::getProjectConstructionTime);
        mapping.put(ProjectStageEnum.PROJECT_OPERATION, AiProject::getProjectOperationTime);
        STAGE_TIME_MAPPING = Collections.unmodifiableMap(mapping);
    }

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
    public void deleteProjectRelation(Long reviewProjectId, Integer createType) {
        //编写删除逻辑，逻辑删除
        baseMapper.delete(Wrappers.lambdaQuery(ProjectRelation.class)
                .eq(ProjectRelation::getReportProjectId, reviewProjectId)
                .eq(ProjectRelation::getCreateType, createType));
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
        queryWrapper.likeIfPresent(ProjectRelation::getReportProjectCode, pageQuery.getReportProjectCode());
        queryWrapper.likeIfPresent(ProjectRelation::getReportProjectName, pageQuery.getReportProjectName());
        queryWrapper.eqIfPresent(ProjectRelation::getCreateType, pageQuery.getCreateType());
        // 条件1：create_type != 0，排除系统默认创建记录
        queryWrapper.ne(ProjectRelation::getCreateType, ProjectRelationCreateTypeEnum.AI_CALCULATION.getCode());
        // 条件2：reportItemType=1 时查询 1,4,5；其他值按传入值查询
        if (Objects.equals(pageQuery.getReportItemType(), 1)) {
            queryWrapper.in(ProjectRelation::getReportItemType, 1, 4, 5);
        } else {
            queryWrapper.eqIfPresent(ProjectRelation::getReportItemType, pageQuery.getReportItemType());
        }
        PageResult<ProjectRelation> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);
        PageResult<ProjectRelationRespDTO> pageResult = new PageResult<>();
        // BeanUtil.copyToList 会自动复制新增的 reportUrl（报告地址）字段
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
    public ProjectRelation getReviewProjectByParams(Long aiProjectId, Long reviewProjectId, Integer createType) {
        //参数不能为空
        if (aiProjectId == null || reviewProjectId == null || createType == null) {
            throw new ServiceException(500, "查询参数不能为空");
        }
        ProjectRelation relation = baseMapper.selectOne(Wrappers.lambdaQuery(ProjectRelation.class)
                .eq(ProjectRelation::getAiProjectId, aiProjectId)
                .eq(ProjectRelation::getReportProjectId, reviewProjectId)
                .eq(ProjectRelation::getCreateType, createType)
                .last("LIMIT 1"));

        return relation;
    }

    @Override
    public Map<String,String> fetchReportResult(ProjectRelation relation) {
    Long reportProjectId = relation.getReportProjectId();
    log.info("[关联同步] 调用结果接口(Feign), reportProjectId={}", reportProjectId);

/*    SxProjectResultDTO result = reportSxResultApi.getSxProjectResult(reportProjectId).getCheckedData();
    log.info("[关联同步] 调用结果接口(Feign), result={}", result);
    if (Objects.isNull(result)) {
        throw new IllegalStateException("结果接口返回data为空, reportProjectId=" + reportProjectId);
    }*/

    Map<String,String> resultParamList = reportSxResultApi.listReportParamResult(reportProjectId).getCheckedData();
    log.info("[关联同步] 获取完整参数完成, reportProjectId={}, paramCount={}",
            reportProjectId, resultParamList.size());

    Map<String,String> newSplitParamList = reportSxResultApi.mapSplitParamResult(reportProjectId).getCheckedData();
    log.info("[关联同步] 获取新拆分参数完成, reportProjectId={}, paramCount={}",
            reportProjectId, newSplitParamList.size());
    resultParamList.putAll(newSplitParamList);

    String reportUrl = null;
    ProjectReportRespDTO projectReport = productProjectReportApi.getByProjectId(reportProjectId).getCheckedData();
    if (!Objects.isNull(projectReport)) {
        reportUrl = projectReport.getWordReportPath();
    }

    this.update(Wrappers.lambdaUpdate(ProjectRelation.class)
            .eq(ProjectRelation::getId, relation.getId())
            .set(ProjectRelation::getReportProjectStatus, 9)
            .set(ProjectRelation::getIsSynCompleted, 1)
            .set(ProjectRelation::getReportUrl, reportUrl)
            .set(ProjectRelation::getReportParamResult, JSONUtil.toJsonStr(resultParamList)));

    relation.setReportUrl(reportUrl);
    relation.setReportParamResult(JSONUtil.toJsonStr(resultParamList));

    ReportProjectPO reportProject = reportProjectService.getById(reportProjectId);
    syncCapitalFinancialRate(relation, reportProject);
    aiProjectReportService.upsertFromProjectRelation(relation, reportProject, true);
    return resultParamList;
}





    @Override
    public ProjectMainInfoRespDTO getProjectMainInfo(Long aiProjectId) {
        if (aiProjectId == null) {
            log.warn("[项目主要信息] aiProjectId 为空");
            return null;
        }
        ProjectRelation relation = null;
        List<AiProjectReport> reports = aiProjectReportService.listFeasibilityAndProposalReports(aiProjectId);
        for (AiProjectReport report : reports) {
            if (!Boolean.TRUE.equals(report.getIsSelected())) {
                continue;
            }
            ProjectRelation candidate = resolveRelationWithParam(report);
            if (candidate != null) {
                relation = candidate;
                break;
            }
        }
        if (relation == null) {
            for (AiProjectReport report : reports) {
                if (StrUtil.isBlank(report.getFileUrl())) {
                    continue;
                }
                ProjectRelation candidate = resolveRelationWithParam(report);
                if (candidate == null) {
                    continue;
                }
                if (ProjectRelationCreateTypeEnum.AI_CALCULATION.getCode().equals(candidate.getCreateType())) {
                    continue;
                }
                relation = candidate;
                break;
            }
        }
        if (relation == null) {
            relation = baseMapper.selectOne(Wrappers.lambdaQuery(ProjectRelation.class)
                    .eq(ProjectRelation::getAiProjectId, aiProjectId)
                    .eq(ProjectRelation::getCreateType, ProjectRelationCreateTypeEnum.AI_CALCULATION.getCode())
                    .isNotNull(ProjectRelation::getReportParamResult)
                    .orderByDesc(ProjectRelation::getUpdateTime)
                    .last("LIMIT 1"));
        }
        if (Objects.isNull(relation)) {
            log.warn("[项目主要信息] AI项目未关联报告,或主要信息暂未生成，aiProjectId: {}", aiProjectId);
            return null;
        }
        AiProject aiProject = aiProjectService.getAiProject(relation.getAiProjectId());
        if (Objects.isNull(aiProject)) {
            throw new ServiceException(400, "AI项目不存在，ID: " + relation.getAiProjectId());
        }
        ProjectMainInfoRespDTO respDTO = new ProjectMainInfoRespDTO();
        BeanUtil.copyProperties(relation, respDTO, "reportParamResult");
        respDTO.setRelationId(relation.getId());
        SxProjectResultDTO result = reportSxResultApi.getSxProjectResult(relation.getReportProjectId()).getCheckedData();
        respDTO.setReportParamResult(result);
        respDTO.setStageTimeList(buildStageTimeList(aiProject));
        log.info("[项目主要信息] 查询完成, aiProjectId={}, relationId={}, reportProjectId={}, isSelected={}",
                aiProjectId, relation.getId(), relation.getReportProjectId(), relation.getIsSelected());
        return respDTO;
    }

    private ProjectRelation resolveRelationWithParam(AiProjectReport report) {
        if (report == null || report.getProjectRelationId() == null) {
            return null;
        }
        ProjectRelation relation = baseMapper.selectById(report.getProjectRelationId());
        if (relation == null || StrUtil.isBlank(relation.getReportParamResult())) {
            return null;
        }
        return relation;
    }



    @Transactional(rollbackFor = Exception.class)
    @Override
    public void finalizeRelation(Long id) {
        ProjectRelation relation = baseMapper.selectById(id);
        if (relation == null) {
            throw new ServiceException(400, "项目关联记录不存在，ID: " + id);
        }
        this.update(Wrappers.lambdaUpdate(ProjectRelation.class)
                .eq(ProjectRelation::getAiProjectId, relation.getAiProjectId())
                .eq(ProjectRelation::getIsSelected, 1)
                .set(ProjectRelation::getIsSelected, 0));
        this.update(Wrappers.lambdaUpdate(ProjectRelation.class)
                .eq(ProjectRelation::getId, id)
                .set(ProjectRelation::getIsSelected, 1));
        // ===== 改动点：定稿以报告库为准，双向一致（同项目同类型互斥） =====
        try {
            aiProjectReportService.syncReportSelectionFromRelation(relation);
        } catch (Exception e) {
            log.error("[定稿] 报告库定稿同步失败, relationId={}", id, e);
        }
        log.info("[定稿] 定稿成功, relationId={}, aiProjectId={}, reportProjectId={}",
                id, relation.getAiProjectId(), relation.getReportProjectId());
    }




    private List<ProjectMainInfoRespDTO.StageTimeVO> buildStageTimeList(AiProject aiProject) {
        List<ProjectMainInfoRespDTO.StageTimeVO> stageTimeList = new ArrayList<>();
        // EnumMap 按枚举定义顺序迭代，保证阶段展示顺序与 ProjectStageEnum 一致
        STAGE_TIME_MAPPING.forEach((stage, timeGetter) ->
                stageTimeList.add(buildStageTime(stage.getCode(),stage.getDesc(), timeGetter.apply(aiProject))));
        return stageTimeList;
    }

    private ProjectMainInfoRespDTO.StageTimeVO buildStageTime(String code,String stageName, LocalDateTime stageTime) {
        ProjectMainInfoRespDTO.StageTimeVO stageTimeVO = new ProjectMainInfoRespDTO.StageTimeVO();
        stageTimeVO.setStageCode(code);
        stageTimeVO.setStageName(stageName);
        stageTimeVO.setStageTime(stageTime);
        return stageTimeVO;
    }

    /**
     * 计算完成时，将资本金财务内部收益率同步到 ai_project
     */
    private void syncCapitalFinancialRate(ProjectRelation relation, ReportProjectPO reportProjectPO) {
        BigDecimal internalRateReturnBeforeTax = new BigDecimal(reportProjectPO.getInternalRateReturnBeforeTax());
        aiProjectService.update(Wrappers.lambdaUpdate(AiProject.class)
                .eq(AiProject::getId, relation.getAiProjectId())
                .set(AiProject::getCapitalFinancialRate, internalRateReturnBeforeTax));

        update(Wrappers.lambdaUpdate(ProjectRelation.class)
                .eq(ProjectRelation::getId, relation.getId())
                .set(ProjectRelation::getCurrentProjectCapacity, reportProjectPO.getCurrentProjectCapacity())
                .set(ProjectRelation::getTotalProjectCapacity, reportProjectPO.getTotalProjectCapacity())
                .set(ProjectRelation::getCapitalFinancialRate, internalRateReturnBeforeTax)
                .set(ProjectRelation::getReportProjectCode, reportProjectPO.getProjectCode())
                .set(ProjectRelation::getReportProjectName, reportProjectPO.getProjectName()));

        log.info("[关联同步] 资本金财务内部收益率，容量 同步完成, relationId={}, reportProjectId={}, capitalFinancialRate={}",
                relation.getId(), relation.getReportProjectId(), internalRateReturnBeforeTax);
    }

    @Override
    public List<ProjectRelationRespDTO> listGeneratedRelations(ProjectRelationPageReqVO pageQuery) {
        LambdaQueryWrapperX<ProjectRelation> queryWrapper = new LambdaQueryWrapperX<>();
        // 可研报告已生成：状态 = 9（审核完成）
        queryWrapper.eq(ProjectRelation::getReportProjectStatus, ProjectStatusEnum.COMPLETED.getStatusCode());
        // aiProjectId 条件（传入即代表查询该项目下已生成报告的集合）
        queryWrapper.eqIfPresent(ProjectRelation::getAiProjectId, pageQuery.getAiProjectId());
        // 其余条件按字段类型写入
        queryWrapper.eqIfPresent(ProjectRelation::getId, pageQuery.getId());
        queryWrapper.eqIfPresent(ProjectRelation::getReportProjectId, pageQuery.getReportProjectId());
        queryWrapper.likeIfPresent(ProjectRelation::getReportProjectCode, pageQuery.getReportProjectCode());
        queryWrapper.likeIfPresent(ProjectRelation::getReportProjectName, pageQuery.getReportProjectName());
        queryWrapper.eqIfPresent(ProjectRelation::getReportItemType, pageQuery.getReportItemType());
        queryWrapper.ne(ProjectRelation::getCreateType, ProjectRelationCreateTypeEnum.AI_CALCULATION.getCode()); // 必须过滤智能选址自动创建的，在列表中是不可见的。
        queryWrapper.orderByDesc(ProjectRelation::getCreateTime);
        List<ProjectRelation> list = baseMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(list, ProjectRelationRespDTO.class);
    }

    @Override
    public void updateProjectStatusByProjectRelation(ProjectRelation projectRelation, Integer statusCode) {
        if (projectRelation == null) {
            throw new ServiceException(400,"projectRelation 不存在");
        }
        baseMapper.update(null,
                Wrappers.lambdaUpdate(ProjectRelation.class)
                        .eq(ProjectRelation::getId, projectRelation.getId())
                        .set(ProjectRelation::getReportProjectStatus, statusCode));

        reportProjectService.updateProjectStatusById(projectRelation.getReportProjectId(), statusCode);
    }

    @Resource
    private AiProjectReportService aiProjectReportService;
}