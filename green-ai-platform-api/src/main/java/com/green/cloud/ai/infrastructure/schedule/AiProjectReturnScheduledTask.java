package com.green.cloud.ai.infrastructure.schedule;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.api.dto.resp.SxProjectResultDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.ai.infrastructure.configuration.ReportRpcConfig;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.ai.service.ReportProjectService;
import com.green.cloud.ai.service.impl.ShanxiProjectIntegrationServiceImpl;
import com.green.cloud.framework.common.util.json.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class AiProjectReturnScheduledTask {

    /** 可研项目终态状态值（report_project.project_status=9 计算完成） */
    private static final String REPORT_STATUS_COMPLETED = "9";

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

    @Resource
    private ReportRpcConfig reportRpcConfig;

    @Resource
    private RestTemplate restTemplate;

    // ==================== 任务1：重跑项目创建 ====================

    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    public void scanAndCreateReturnProject() {
        log.info("========== [重跑项目] 开始扫描 is_return_project=1 ==========");
        AiProject project = aiProjectService.getOne(Wrappers.lambdaQuery(AiProject.class)
                .eq(AiProject::getIsReturnProject, (byte) 1)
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

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void syncProjectRelationStatus() {
        log.info("========== [关联同步] 开始扫描 project_relation 状态 ==========");
        List<ProjectRelation> pendingList = projectRelationService.list(
                Wrappers.lambdaQuery(ProjectRelation.class)
                        // SQL 三值逻辑:NULL 行需显式 isNull 分支,否则 ne 会漏掉从未同步过的记录
                        .and(w -> w.isNull(ProjectRelation::getReportProjectStatus)
                                .or()
                                .ne(ProjectRelation::getReportProjectStatus, REPORT_STATUS_COMPLETED))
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
        if (reportProject == null) {
            log.warn("[关联同步] 可研项目不存在, relationId={}, reportProjectId={}", relation.getId(), reportProjectId);
            return;
        }
        // 兼容 projectStatus 为 Integer 或 String
        Object statusObj = reportProject.getProjectStatus();
        String projectStatus = statusObj == null ? null : String.valueOf(statusObj);
        if (REPORT_STATUS_COMPLETED.equals(projectStatus)) {
            // 先拉结果,成功才写终态;拉取失败抛异常走外层catch,保持非终态下轮重试
            SxProjectResultDTO result = fetchReportResult(reportProjectId);
            projectRelationService.update(Wrappers.lambdaUpdate(ProjectRelation.class)
                    .eq(ProjectRelation::getId, relation.getId())
                    .set(ProjectRelation::getReportProjectStatus, REPORT_STATUS_COMPLETED)
                    .set(ProjectRelation::getIsSynCompleted, 1)
                    .set(ProjectRelation::getReportParamResult, JsonUtils.toJsonString(result)));
            log.info("[关联同步] 状态=9参数同步成功, relationId={}, reportProjectId={}", relation.getId(), reportProjectId);
        } else {
            // 非终态:仅刷新状态快照(有变化才更新)
            if (!projectStatus.equals(relation.getReportProjectStatus())) {
                projectRelationService.update(Wrappers.lambdaUpdate(ProjectRelation.class)
                        .eq(ProjectRelation::getId, relation.getId())
                        .set(ProjectRelation::getReportProjectStatus, projectStatus));
                log.info("[关联同步] 状态刷新, relationId={}, reportProjectId={}, {} -> {}",
                        relation.getId(), reportProjectId, relation.getReportProjectStatus(), projectStatus);
            }
        }
    }

    private SxProjectResultDTO fetchReportResult(Long reportProjectId) {
        String url = reportRpcConfig.getBaseUrl() + "/rpc-api/report/sx/project/" + reportProjectId + "/result";
        log.info("[关联同步] 调用结果接口, url={}", url);
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        String body = response.getBody();
        if (response.getStatusCode() != HttpStatus.OK || body == null) {
            throw new IllegalStateException("结果接口响应异常, httpStatus=" + response.getStatusCode());
        }
        JSONObject json = JSONUtil.parseObj(body);
        Integer code = json.getInt("code");
        if (code == null || code != 200) {
            throw new IllegalStateException("结果接口返回失败, code=" + code + ", msg=" + json.getStr("msg"));
        }
        JSONObject data = json.getJSONObject("data");
        if (data == null) {
            throw new IllegalStateException("结果接口返回data为空");
        }
        return data.toBean(SxProjectResultDTO.class);
    }
}
