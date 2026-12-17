package com.green.cloud.ai.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.api.ProjectRelationRpcApi;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.ai.enums.ProjectRelationCreateTypeEnum;
import com.green.cloud.ai.enums.report.ReportParseStatusEnum;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.ai.enums.report.ReportStatusEnum;
import com.green.cloud.ai.enums.report.ReportTypeEnum;
import com.green.cloud.ai.mapper.AiProjectReportMapper;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.ai.service.ReportProjectService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.product.wind.enums.project.ProjectStatusEnum;
import com.green.cloud.product.wind.enums.project.ProjectTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 项目关联关系 RPC 实现（路径已在 SecurityConfiguration 中随 ApiConstants.PREFIX 放行）
 */
@Slf4j
@RestController
public class ProjectRelationRpcController implements ProjectRelationRpcApi {

    @Resource
    private ProjectRelationService projectRelationService;

    @Resource
    private ReportProjectService reportProjectService;
    @Resource
    private AiProjectReportMapper aiProjectReportMapper;


    public CommonResult<ProjectRelationRespDTO> getByReportProjectId(@RequestParam("reportProjectId") Long reportProjectId) {
        return CommonResult.success(projectRelationService.getByReportProjectId(reportProjectId));
    }

    public CommonResult<Boolean> createProjectRelation(@RequestParam("aiProjectId") Long aiProjectId,
                                                       @RequestParam("wuhuanProjectId") Long wuhuanProjectId) {
        // ========== 1. 查重 ==========
        ProjectRelationRespDTO exist = projectRelationService.getByReportProjectId(wuhuanProjectId);
        if (exist != null) {
            if (!aiProjectId.equals(exist.getAiProjectId())) {
                log.error("项目关联关系冲突: 外部项目[{}]已关联AI项目[{}]，拒绝再次关联AI项目[{}]",
                        wuhuanProjectId, exist.getAiProjectId(), aiProjectId);
                throw new ServiceException(500, "该外部项目已关联其他AI项目，禁止重复绑定");
            }
            // 同一 aiProjectId 重复调用 → 补全 relation 缺失字段 + 补插 report
            ProjectRelation existRelation = projectRelationService.getById(exist.getId());
            if (existRelation != null) {
                if (existRelation.getReportItemType() == null) {
                    ReportProjectPO reportProject = safeGetReportProject(wuhuanProjectId);
                    if (reportProject != null && reportProject.getItemType() != null) {
                        existRelation.setReportItemType(reportProject.getItemType())
                                .setReportProjectCode(reportProject.getProjectCode())
                                .setReportProjectName(reportProject.getProjectName())
                                .setCurrentProjectCapacity(reportProject.getCurrentProjectCapacity())
                                .setTotalProjectCapacity(reportProject.getTotalProjectCapacity())
                                .setReportProjectStatus(ProjectStatusEnum.CALCULATION_IN_PROGRESS.getStatusCode())
                        ;
                        projectRelationService.updateProjectRelation(existRelation);
                        log.info("[项目关联] 补全 relation 的 itemType 等字段, relationId={}, itemType={}",
                                existRelation.getId(), reportProject.getItemType());
                    }
                }
                ensurePlaceholderReport(existRelation);
            }
            return CommonResult.success(true);
        }

        // ========== 2. 查外部库拿 itemType ==========
        ReportProjectPO reportProject = safeGetReportProject(wuhuanProjectId);

        // ========== 3. 组装 relation ==========
        ProjectRelation relation = new ProjectRelation()
                .setAiProjectId(aiProjectId)
                .setReportProjectId(wuhuanProjectId)
                .setCreateType(ProjectRelationCreateTypeEnum.USER.getCode());

        if (reportProject != null && reportProject.getItemType() != null) {
            // 常规路径：能拿到 itemType，relation 一次写全
            relation.setReportItemType(reportProject.getItemType())
                    .setReportProjectCode(reportProject.getProjectCode())
                    .setReportProjectName(reportProject.getProjectName())
                    .setCurrentProjectCapacity(reportProject.getCurrentProjectCapacity())
                    .setTotalProjectCapacity(reportProject.getTotalProjectCapacity())
                    .setReportProjectStatus(ProjectStatusEnum.CALCULATION_IN_PROGRESS.getStatusCode())
            ;
            projectRelationService.createProjectRelation(relation);
            // 同步插入 report 占位
            ensurePlaceholderReport(relation);
            log.info("[项目关联] 创建成功(含report占位), relationId={}, itemType={}, reportType={}",
                    relation.getId(), relation.getReportItemType(),
                    mapItemTypeToReportType(relation.getReportItemType()));
        } else {
            // 外部库不可用或 itemType 为空 → 只插 relation，report 等定时任务补
            projectRelationService.createProjectRelation(relation);
            log.warn("[项目关联] 外部库暂不可用或 itemType 为空，仅插入 relation，report 待定时任务补, " +
                            "relationId={}, reportProjectId={}",
                    relation.getId(), wuhuanProjectId);
        }
        return CommonResult.success(true);
    }

    private ReportProjectPO safeGetReportProject(Long reportProjectId) {
        if (reportProjectId == null) {
            return null;
        }
        try {
            return reportProjectService.getById(reportProjectId);
        } catch (Exception e) {
            log.error("[项目关联] 查询外部可研项目失败, reportProjectId={}", reportProjectId, e);
            return null;
        }
    }

    private void ensurePlaceholderReport(ProjectRelation relation) {
        if (relation == null || relation.getId() == null) {
            return;
        }
        Integer itemType = relation.getReportItemType();
        if (itemType == null) {
            log.warn("[项目关联] itemType 为空，跳过 report 占位插入, relationId={}", relation.getId());
            return;
        }
        String reportType = mapItemTypeToReportType(itemType);
        if (reportType == null) {
            log.warn("[项目关联] itemType 无法映射为 reportType, itemType={}, relationId={}",
                    itemType, relation.getId());
            return;
        }
        Long count = aiProjectReportMapper.selectCount(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getProjectRelationId, relation.getId()));
        if (count != null && count > 0) {
            log.info("[项目关联] report 已存在，跳过占位插入, relationId={}", relation.getId());
            return;
        }
        AiProjectReport report = new AiProjectReport();
        report.setAiProjectId(relation.getAiProjectId());
        report.setProjectRelationId(relation.getId());
        report.setReportType(reportType);
        report.setSourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode());
        report.setParseStatus(ReportParseStatusEnum.NOT_REQUIRED.getCode());
        report.setStatus(ReportStatusEnum.GENERATING.getCode());
        report.setIsSelected(false);
        try {
            aiProjectReportMapper.insert(report);
            log.info("[项目关联] report 占位插入成功, reportId={}, relationId={}, reportType={}",
                    report.getId(), relation.getId(), reportType);
        } catch (Exception e) {
            log.info("[项目关联] 并发补插 report 命中唯一索引，忽略, relationId={}", relation.getId());
        }
    }

    private String mapItemTypeToReportType(Integer itemType) {
        if (itemType == null) {
            return null;
        }
        if (ProjectTypeEnum.PROPOSAL_PROJECT.getCode().equals(itemType)) {
            return ReportTypeEnum.PROJECT_PROPOSAL.getCode();
        }
        return ReportTypeEnum.FEASIBILITY_STUDY.getCode();
    }

}
