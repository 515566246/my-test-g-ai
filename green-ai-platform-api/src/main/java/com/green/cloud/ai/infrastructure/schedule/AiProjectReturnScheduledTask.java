package com.green.cloud.ai.infrastructure.schedule;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.ai.enums.CreateFromEnum;
import com.green.cloud.ai.enums.ProjectRelationCreateTypeEnum;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.ai.service.ReportProjectService;
import com.green.cloud.ai.service.impl.ShanxiProjectIntegrationServiceImpl;
import com.green.cloud.product.wind.enums.project.ProjectStatusEnum;
import com.green.cloud.product.wind.enums.project.ProjectTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 *
 * 同步 隐式跑项目的 主要信息参数
 */
@Slf4j
@Component
public class AiProjectReturnScheduledTask {

    /** 可研项目终态状态值（report_project.project_status=9 计算完成） */
    public static final String REPORT_STATUS_COMPLETED = "9";

    /** 单轮同步 relation 最大条数 */
    private static final int SYNC_BATCH_SIZE = 100;

    @Resource
    private AiProjectService aiProjectService;

    @Resource
    private ShanxiProjectIntegrationServiceImpl shanxiProjectIntegrationService;

    @Resource
    private ProjectRelationService projectRelationService;

    @Resource
    private ReportProjectService reportProjectService;



    // ==================== 任务1：重跑项目创建 ====================

    @Scheduled(fixedDelay = 600_000, initialDelay = 10_000)
    public void scanAndCreateReturnProject() {
        log.info("========== [重跑项目] 开始扫描 is_return_project=1 ==========");
        AiProject project = aiProjectService.getOne(Wrappers.lambdaQuery(AiProject.class)
                .eq(AiProject::getIsReturnProject, (byte) 1)
                .eq(AiProject::getCreateFrom, CreateFromEnum.AI_CALCULATION.getCode())
                .orderByAsc(AiProject::getCreateTime)
                .last("LIMIT 1"), false);
        if (project == null) {
            log.info("[重跑项目] 无待处理项目，本轮结束");
            return;
        }
        Long aiProjectId = project.getId();
        log.info("[重跑项目] 取到项目, aiProjectId={}, code={}, name={}",
                aiProjectId, project.getProjectCode(), project.getProjectName());
        // CAS 抢占 1->2：防多实例/下轮重复创建可研项目
        boolean claimed = aiProjectService.update(Wrappers.lambdaUpdate(AiProject.class)
                .eq(AiProject::getId, aiProjectId)
                .eq(AiProject::getIsReturnProject, (byte) 1)
                .set(AiProject::getIsReturnProject, (byte) 2));
        if (!claimed) {
            log.warn("[重跑项目] CAS 抢占失败(已被其它实例处理), aiProjectId={}，本轮结束", aiProjectId);
            return;
        }
        try {
            Long reportProjectId = shanxiProjectIntegrationService.createProjectFromAiProject(aiProjectId);
            aiProjectService.update(Wrappers.lambdaUpdate(AiProject.class)
                    .eq(AiProject::getId, aiProjectId)
                    .set(AiProject::getIsReturnProject, (byte) 0));
            log.info("[重跑项目] 创建成功并置0, aiProjectId={}, reportProjectId={}", aiProjectId, reportProjectId);
        } catch (Exception e) {
            aiProjectService.update(Wrappers.lambdaUpdate(AiProject.class)
                    .eq(AiProject::getId, aiProjectId)
                    .set(AiProject::getIsReturnProject, (byte) 1));
            log.error("[重跑项目] 创建失败,已回置1等待下轮重试, aiProjectId={}", aiProjectId, e);
        }
        log.info("========== [重跑项目] 本轮结束 ==========");
    }

    // ==================== 任务2：关联状态与参数同步 ====================

    @Scheduled(fixedDelay = 600_000, initialDelay = 30_000)
    public void syncProjectRelationStatus() {
        log.info("========== [关联同步] 开始扫描 project_relation 状态 ==========");
        // 前置条件：审核完成(COMPLETED=9) 或 计算终止(CALCULATION_TERMINATED=6) 的记录无需再同步
        List<ProjectRelation> pendingList = projectRelationService.list(
                Wrappers.lambdaQuery(ProjectRelation.class)
                        // SQL 三值逻辑：NULL 行需显式 isNull 分支，否则 ne 会漏掉从未同步过的记录
                        .and(w -> w.isNull(ProjectRelation::getReportProjectStatus)
                                // 嵌套括号：(status != 6 AND status != 9)，注意用带 Consumer 的 or() 重载包裹
                                .or(w2 -> w2.ne(ProjectRelation::getReportProjectStatus, ProjectStatusEnum.CALCULATION_TERMINATED.getStatusCode())
                                        .ne(ProjectRelation::getReportProjectStatus, ProjectStatusEnum.COMPLETED.getStatusCode()))
                                // 用户上传的记录不参与同步
                                .ne(ProjectRelation::getCreateType, ProjectRelationCreateTypeEnum.USER_UPLOAD.getCode()))
                        .last("LIMIT " + SYNC_BATCH_SIZE));
        if (pendingList.isEmpty()) {
            log.info("[关联同步] 无待同步记录，本轮结束");
            return;
        }
        log.info("[关联同步] 扫描到 {} 条待同步记录", pendingList.size());
        for (ProjectRelation relation : pendingList) {
            try {
                syncOneRelation(relation);
            } catch (Exception e) {
                // 单条异常隔离:不更新状态,下轮重试
                log.error("[关联同步] 单条同步失败, relationId={}, reportProjectId={}",
                        relation.getId(), relation.getReportProjectId(), e);
            }
        }
        log.info("========== [关联同步] 本轮结束 ==========");
    }

    private void syncOneRelation(ProjectRelation relation) {
        Long reportProjectId = relation.getReportProjectId();
        ReportProjectPO reportProject = reportProjectService.getById(reportProjectId);
        if (Objects.isNull(reportProject)) {
            log.warn("[关联同步] 可研项目不存在,关系表记录将被删除, relationId={}, reportProjectId={}",
                    relation.getId(), reportProjectId);
            projectRelationService.removeById(relation.getId());
            return;
        }
        Integer projectStatus = reportProject.getProjectStatus();
        Integer itemType = reportProject.getItemType();
        if (isCalculationCompleted(itemType, projectStatus)) {
            log.info("[关联同步] 计算完成, itemType={}, projectStatus={}, relationId={}, reportProjectId={}",
                    itemType, projectStatus, relation.getId(), reportProjectId);
            // 计算完成：fetchReportResult 内部已 upsert 报告库
            projectRelationService.fetchReportResult(relation);
            log.info("[关联同步] 计算完成参数同步成功(含资本金财务内部收益率), relationId={}, reportProjectId={}",
                    relation.getId(), reportProjectId);
        } else {
            log.info("[关联同步] 计算未完成, 仅同步装机容量, relationId={}, reportProjectId={}, itemType={}, projectStatus={}",
                    relation.getId(), reportProjectId, itemType, projectStatus);
            syncCapacityFromReportProject(relation.getAiProjectId(), reportProject);
            if (projectStatus != null && !projectStatus.equals(relation.getReportProjectStatus())) {
                projectRelationService.update(Wrappers.lambdaUpdate(ProjectRelation.class)
                        .eq(ProjectRelation::getId, relation.getId())
                        .set(ProjectRelation::getReportProjectStatus, projectStatus)
                        .set(ProjectRelation::getReportProjectCode, reportProject.getProjectCode())
                        .set(ProjectRelation::getReportProjectName, reportProject.getProjectName())
                        .set(ProjectRelation::getReportItemType, reportProject.getItemType())
                        .set(ProjectRelation::getCurrentProjectCapacity, reportProject.getCurrentProjectCapacity())
                        .set(ProjectRelation::getTotalProjectCapacity, reportProject.getTotalProjectCapacity()));
                log.info("[关联同步] 状态刷新, relationId={}, reportProjectId={}, {} -> {}",
                        relation.getId(), reportProjectId, relation.getReportProjectStatus(), projectStatus);
            }
            // ===== 改动点：计算未完成也同步报告库（status=GENERATING，幂等） =====
            try {
                aiProjectReportService.upsertFromProjectRelation(relation, reportProject, false);
            } catch (Exception e) {
                log.error("[关联同步] 报告库 upsert 失败, relationId={}, reportProjectId={}",
                        relation.getId(), reportProjectId, e);
            }
        }
    }




    private boolean isCalculationCompleted(Integer itemType, Integer projectStatus) {
        if (itemType == null || projectStatus == null) {
            return false;
        }
        if (itemType.equals(ProjectTypeEnum.WIND_POWER_PROJECT_5.getCode())) {
            return projectStatus.equals(ProjectStatusEnum.CALCULATION_COMPLETED.getStatusCode());
        }
        if (itemType.equals(ProjectTypeEnum.PROPOSAL_PROJECT.getCode())) {
            return projectStatus.equals(ProjectStatusEnum.COMPLETED.getStatusCode());
        }
        if (itemType.equals(ProjectTypeEnum.WIND_POWER_PROJECT.getCode()) || itemType.equals(ProjectTypeEnum.WIND_POWER_PROJECT_2.getCode()) ) {
            return projectStatus.equals(ProjectStatusEnum.COMPLETED.getStatusCode()) || projectStatus.equals(ProjectStatusEnum.CALCULATION_COMPLETED.getStatusCode());
        }
        return false;
    }


    /**
     * 计算未完成时，从 ReportProjectPO 同步本期项目装机容量、项目总规划装机容量到 ai_project
     */
    private void syncCapacityFromReportProject(Long aiProjectId, ReportProjectPO reportProject) {
        aiProjectService.update(Wrappers.lambdaUpdate(AiProject.class)
                .eq(AiProject::getId, aiProjectId)
                .set(AiProject::getCurrentProjectCapacity, reportProject.getCurrentProjectCapacity()));
        log.info("[关联同步] 装机容量同步完成, aiProjectId={}, currentProjectCapacity={}",
                aiProjectId, reportProject.getCurrentProjectCapacity());
    }



    @Resource
    private AiProjectReportService aiProjectReportService;
}
