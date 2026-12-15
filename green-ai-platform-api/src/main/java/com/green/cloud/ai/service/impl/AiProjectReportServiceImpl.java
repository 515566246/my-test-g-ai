package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.api.dto.req.report.*;
import com.green.cloud.ai.api.dto.resp.report.*;
import com.green.cloud.ai.entity.*;
import com.green.cloud.ai.enums.ProjectRelationCreateTypeEnum;
import com.green.cloud.ai.enums.geography.AiGenerateStatusEnum;
import com.green.cloud.ai.enums.report.*;
import com.green.cloud.ai.infrastructure.client.ReportParseClient;
import com.green.cloud.ai.infrastructure.configuration.ReportParseConfig;
import com.green.cloud.ai.mapper.AiProjectReportMapper;
import com.green.cloud.ai.mapper.ProjectRelationMapper;
import com.green.cloud.ai.service.AiFileGenerateTaskService;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.ai.service.ReportProjectService;
import com.green.cloud.ai.service.param.CommonReportParamProvider;
import com.green.cloud.ai.service.param.CommonReportParamProviderFactory;
import com.green.cloud.ai.service.parse.ReportParseResultHandler;
import com.green.cloud.ai.service.parse.ReportParseResultHandlerFactory;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.product.wind.enums.project.ProjectStatusEnum;
import com.green.cloud.product.wind.enums.project.ProjectTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI项目报告 Service 实现
 * 参考 AiProjectFileServiceImpl 风格，仅做基础 CRUD 与详情框架
 */
@Slf4j
@Service
public class AiProjectReportServiceImpl implements AiProjectReportService {

    @Resource
    private AiProjectReportMapper reportMapper;

    @Resource
    private AiFileGenerateTaskService aiFileGenerateTaskService;

    @Override
    public Long createReport(AiProjectReport entity) {
        if (entity == null || entity.getAiProjectId() == null) {
            throw new ServiceException(400, "aiProjectId 不能为空");
        }
        if (ReportTypeEnum.getByCode(entity.getReportType()) == null) {
            throw new ServiceException(400, "非法的报告类型: " + entity.getReportType());
        }
        if (ReportSourceTypeEnum.getByCode(entity.getSourceType()) == null) {
            throw new ServiceException(400, "非法的报告来源: " + entity.getSourceType());
        }
        if (StrUtil.isBlank(entity.getStatus())) {
            entity.setStatus(ReportStatusEnum.DRAFT.getCode());
        }
        if (entity.getIsSelected() == null) {
            entity.setIsSelected(false);
        }
        reportMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateReport(AiProjectReport entity) {
        if (entity == null || entity.getId() == null) {
            throw new ServiceException(400, "报告ID不能为空");
        }
        AiProjectReport exist = reportMapper.selectById(entity.getId());
        if (exist == null) {
            throw new ServiceException(400, "报告不存在, id: " + entity.getId());
        }
        reportMapper.updateById(entity);
    }

    @Override
    public void deleteReport(Long id) {
        reportMapper.deleteById(id);
    }

    @Override
    public AiProjectReport getReport(Long id) {
        return reportMapper.selectById(id);
    }

    @Override
    public PageResult<ReportPageItemVO> pageReport(ReportPageReqVO reqVO) {
        if (reqVO.getAiProjectId() == null) {
            throw new ServiceException(400, "aiProjectId 不能为空");
        }
        Page<AiProjectReport> page =
                new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        LambdaQueryWrapper<AiProjectReport> wrapper =
                Wrappers.lambdaQuery(AiProjectReport.class)
                        .eq(AiProjectReport::getAiProjectId, reqVO.getAiProjectId())
                        .eq(StrUtil.isNotBlank(reqVO.getReportType()), AiProjectReport::getReportType, reqVO.getReportType())
                        .eq(StrUtil.isNotBlank(reqVO.getSourceType()), AiProjectReport::getSourceType, reqVO.getSourceType())
                        .eq(StrUtil.isNotBlank(reqVO.getStatus()), AiProjectReport::getStatus, reqVO.getStatus())
                        .like(StrUtil.isNotBlank(reqVO.getFileName()), AiProjectReport::getFileName, reqVO.getFileName())
                        .orderByDesc(AiProjectReport::getCreateTime);
        Page<AiProjectReport> pageResult = reportMapper.selectPage(page, wrapper);

        List<AiProjectReport> records = pageResult.getRecords();
        List<Long> relationIds = records.stream()
                .map(AiProjectReport::getProjectRelationId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, ProjectRelation> relationMap = relationIds.isEmpty()
                ? Collections.emptyMap()
                : projectRelationMapper.selectBatchIds(relationIds).stream()
                .collect(Collectors.toMap(ProjectRelation::getId, r -> r));

        List<ReportPageItemVO> voList = records.stream()
                .map(report -> buildPageItemVO(report, relationMap.get(report.getProjectRelationId())))
                .collect(Collectors.toList());

        PageResult<ReportPageItemVO> result = new PageResult<>();
        result.setList(voList);
        result.setTotal(pageResult.getTotal());
        result.setPageNo(pageResult.getCurrent());
        result.setPageSize(pageResult.getSize());
        return result;
    }

    @Override
    public ReportDetailVO getReportDetail(Long id) {
        AiProjectReport report = reportMapper.selectById(id);
        if (report == null) {
            throw new ServiceException(400, "报告不存在, id: " + id);
        }
        ReportTypeMeta meta = ReportTypeMeta.getByReportTypeCode(report.getReportType());
        boolean isGenerated = ReportSourceTypeEnum.SYSTEM_GENERATE.getCode().equals(report.getSourceType());
        String detailType = isGenerated ? "GENERATED" : "UPLOADED";
        boolean metaSupports = meta != null && meta.getSupportDetailTypes().contains(detailType);

        ReportGenerateDetailVO generateDetail = null;
        ReportUploadDetailVO uploadDetail = null;
        // 前端按 detailType 渲染视图，后端只回填对应 detail，另一个恒为 null
        if (isGenerated && metaSupports) {
            generateDetail = buildGenerateDetail(report);
        } else if (!isGenerated && metaSupports) {
            uploadDetail = buildUploadDetail(report);
        }

        return ReportDetailVO.builder()
                .reportId(report.getId())
                .reportType(report.getReportType())
                .sourceType(report.getSourceType())
                .detailType(detailType)
                .generateDetail(generateDetail)
                .uploadDetail(uploadDetail)
                .canTerminate(canTerminate(report))
                .canEdit(canEdit(report))
                .build();
    }


    @Override
    public void updateGenerateDetail(ReportGenerateDetailUpdateReqVO reqVO) {
        AiProjectReport report = getExistReport(reqVO.getReportId());
        // 归属校验：传入 aiProjectId 时必须一致
        if (reqVO.getAiProjectId() != null && !reqVO.getAiProjectId().equals(report.getAiProjectId())) {
            throw new ServiceException(400, "报告不属于当前项目, reportId: " + report.getId());
        }
        if (!ReportSourceTypeEnum.SYSTEM_GENERATE.getCode().equals(report.getSourceType())) {
            throw new ServiceException(400, "该报告不是系统生成，无法编辑生成详情");
        }
        LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, report.getId());
        boolean hasUpdate = false;
        if (StrUtil.isNotBlank(reqVO.getFileName())) {
            updateWrapper.set(AiProjectReport::getFileName, reqVO.getFileName());
            hasUpdate = true;
        }
        if (StrUtil.isNotBlank(reqVO.getRemark())) {
            updateWrapper.set(AiProjectReport::getRemark, reqVO.getRemark());
            hasUpdate = true;
        }
        // 业务字段白名单（仅放开申报单位；容量/收益率等计算结果不在生成详情开放编辑）
        if (CollUtil.isNotEmpty(reqVO.getBusinessFields())) {
            Object declaringUnit = reqVO.getBusinessFields().get("declaringUnit");
            if (declaringUnit != null) {
                updateWrapper.set(AiProjectReport::getDeclaringUnit, String.valueOf(declaringUnit));
                hasUpdate = true;
            }
        }
        if (CollUtil.isNotEmpty(reqVO.getFormFields())) {
            // 创建表单数据合并写回 parse_request_json（追溯用）
            Map<String, Object> merged = parseToMap(report.getParseRequestJson());
            if (merged == null) {
                merged = new LinkedHashMap<>();
            }
            merged.putAll(reqVO.getFormFields());
            updateWrapper.set(AiProjectReport::getParseRequestJson, JsonUtils.toJsonString(merged));
            hasUpdate = true;
        }
        if (hasUpdate) {
            reportMapper.update(null, updateWrapper);
        }
        log.info("[生成详情编辑] 保存完成, reportId={}, 幂等绝对更新", report.getId());
    }


    @Override
    public void updateUploadDetail(ReportUploadDetailUpdateReqVO reqVO) {
        AiProjectReport report = getExistReport(reqVO.getReportId());
        if (!ReportSourceTypeEnum.UPLOAD_PARSE.getCode().equals(report.getSourceType())) {
            throw new ServiceException(400, "该报告不是上传解析，无法编辑解析详情");
        }
        LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, report.getId());
        if (reqVO.getParseResultJson() != null) {
            updateWrapper.set(AiProjectReport::getParseResultJson, JsonUtils.toJsonString(reqVO.getParseResultJson()));
            BigDecimal totalCapacity = toBigDecimalObject(reqVO.getParseResultJson().get("totalCapacityMw"));
            BigDecimal currentCapacity = toBigDecimalObject(reqVO.getParseResultJson().get("currentCapacityMw"));
            BigDecimal rate = toBigDecimalObject(reqVO.getParseResultJson().get("capitalFinancialRate"));
            Object declaringUnit = reqVO.getParseResultJson().get("declaringUnit");
            if (totalCapacity != null) {
                updateWrapper.set(AiProjectReport::getTotalCapacityMw, totalCapacity);
            }
            if (currentCapacity != null) {
                updateWrapper.set(AiProjectReport::getCurrentCapacityMw, currentCapacity);
            }
            if (rate != null) {
                updateWrapper.set(AiProjectReport::getCapitalFinancialRate, rate);
            }
            if (declaringUnit != null) {
                updateWrapper.set(AiProjectReport::getDeclaringUnit, String.valueOf(declaringUnit));
            }
        }
        if (StrUtil.isNotBlank(reqVO.getFileUrl())) {
            updateWrapper.set(AiProjectReport::getFileUrl, reqVO.getFileUrl());
        }
        if (StrUtil.isNotBlank(reqVO.getFileName())) {
            updateWrapper.set(AiProjectReport::getFileName, reqVO.getFileName());
        }
        if (StrUtil.isNotBlank(reqVO.getRemark())) {
            updateWrapper.set(AiProjectReport::getRemark, reqVO.getRemark());
        }
        boolean confirmedHere = false;
        if (ReportStatusEnum.PENDING_CONFIRM.getCode().equals(report.getStatus())) {
            updateWrapper.set(AiProjectReport::getStatus, ReportStatusEnum.COMPLETED.getCode());
            confirmedHere = true;
        }
        reportMapper.update(null, updateWrapper);
        if (report.getProjectRelationId() != null) {
            ProjectRelation relation = projectRelationMapper.selectById(report.getProjectRelationId());
            if (relation != null) {
                LambdaUpdateWrapper<ProjectRelation> relationUpdate = Wrappers.lambdaUpdate(ProjectRelation.class)
                        .eq(ProjectRelation::getId, relation.getId());
                if (reqVO.getParseResultJson() != null) {
                    BigDecimal totalCapacity = toBigDecimalObject(reqVO.getParseResultJson().get("totalCapacityMw"));
                    BigDecimal currentCapacity = toBigDecimalObject(reqVO.getParseResultJson().get("currentCapacityMw"));
                    BigDecimal rate = toBigDecimalObject(reqVO.getParseResultJson().get("capitalFinancialRate"));
                    if (totalCapacity != null) {
                        relationUpdate.set(ProjectRelation::getTotalProjectCapacity, totalCapacity);
                    }
                    if (currentCapacity != null) {
                        relationUpdate.set(ProjectRelation::getCurrentProjectCapacity, currentCapacity);
                    }
                    if (rate != null) {
                        relationUpdate.set(ProjectRelation::getCapitalFinancialRate, rate);
                    }
                }
                projectRelationMapper.update(null, relationUpdate);
            }
        }
        if (confirmedHere) {
            log.info("[上传详情编辑] 保存详情触发用户确认, reportId={} 状态 PENDING_CONFIRM -> COMPLETED", report.getId());
        }
        log.info("[上传详情编辑] 保存完成, reportId={}, 业务字段同步回填, 幂等绝对更新", report.getId());
    }


    @Override
    public void finalizeReport(Long id) {
        AiProjectReport report = getExistReport(id);
        if (!ReportTypeEnum.FEASIBILITY_STUDY.getCode().equals(report.getReportType())) {
            throw new ServiceException(400, "仅可研报告支持定稿");
        }
        reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectId, report.getAiProjectId())
                .eq(AiProjectReport::getReportType, report.getReportType())
                .set(AiProjectReport::getIsSelected, false));
        reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, id)
                .set(AiProjectReport::getIsSelected, true));
        // ===== 改动点：同步 project_relation（定稿以报告库为准） =====
        if (report.getProjectRelationId() != null) {
            ProjectRelation targetRelation = projectRelationMapper.selectById(report.getProjectRelationId());
            if (targetRelation != null) {
                projectRelationMapper.update(null, Wrappers.lambdaUpdate(ProjectRelation.class)
                        .eq(ProjectRelation::getAiProjectId, targetRelation.getAiProjectId())
                        .eq(ProjectRelation::getIsSelected, 1)
                        .set(ProjectRelation::getIsSelected, 0));
                projectRelationMapper.update(null, Wrappers.lambdaUpdate(ProjectRelation.class)
                        .eq(ProjectRelation::getId, targetRelation.getId())
                        .set(ProjectRelation::getIsSelected, 1));
            }
        }
        log.info("[报告定稿] 定稿成功, reportId={}, aiProjectId={}, reportType={}",
                id, report.getAiProjectId(), report.getReportType());
    }


    @Override
    public void terminateCalculation(Long id) {
        AiProjectReport report = getExistReport(id);
        // 校验1：仅可研报告、项目建议书开放终止
        if (!isTerminableReportType(report.getReportType())) {
            throw new ServiceException(400, "仅可研报告、项目建议书支持终止计算, 当前类型: " + report.getReportType());
        }
        // 校验2：仅系统生成可终止（上传解析无计算过程）
        if (!ReportSourceTypeEnum.SYSTEM_GENERATE.getCode().equals(report.getSourceType())) {
            throw new ServiceException(400, "仅系统生成的报告支持终止计算, 当前来源: " + report.getSourceType());
        }
        // 校验3：仅生成中可终止
        if (!ReportStatusEnum.GENERATING.getCode().equals(report.getStatus())) {
            throw new ServiceException(400, "仅生成中的报告可终止计算, 当前状态: " + report.getStatus());
        }
        // 外部终止：reportId → project_relation_id → report_project_id
        if (report.getProjectRelationId() != null) {
            ProjectRelation relation = projectRelationMapper.selectById(report.getProjectRelationId());
            if (relation != null && relation.getReportProjectId() != null) {
                reportProjectService.updateProjectStatusById(relation.getReportProjectId(),
                        ProjectStatusEnum.CALCULATION_TERMINATED.getStatusCode());
                projectRelationMapper.update(null, Wrappers.lambdaUpdate(ProjectRelation.class)
                        .eq(ProjectRelation::getId, relation.getId())
                        .set(ProjectRelation::getReportProjectStatus,
                                ProjectStatusEnum.CALCULATION_TERMINATED.getStatusCode()));
                log.info("[报告终止] 外部计算终止完成, reportId={}, reportProjectId={}",
                        id, relation.getReportProjectId());
            }
        } else {
            log.info("[报告终止] 报告无 project_relation_id, 仅更新本地状态, reportId={}", id);
        }
        // 报告状态：TERMINATED（条件更新，防重复终止覆盖终态）
        reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, id)
                .eq(AiProjectReport::getStatus, ReportStatusEnum.GENERATING.getCode())
                .set(AiProjectReport::getStatus, ReportStatusEnum.TERMINATED.getCode()));
        // 文件行状态：GENERATING → FAILED（条件更新，重复调用安全）
        if (report.getAiProjectFileId() != null) {
            aiProjectFileService.update(Wrappers.lambdaUpdate(AiProjectFile.class)
                    .eq(AiProjectFile::getId, report.getAiProjectFileId())
                    .eq(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.GENERATING.getStatus())
                    .set(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.FAILED.getStatus())
                    .set(AiProjectFile::getGenerateErrorMsg, "计算已被终止"));
        }
        log.info("[报告终止] 终止计算成功, reportId={}, reportType={}", id, report.getReportType());
    }


    // ==================== 私有辅助方法 ====================

    private AiProjectReport getExistReport(Long id) {
        AiProjectReport report = reportMapper.selectById(id);
        if (report == null) {
            throw new ServiceException(400, "报告不存在, id: " + id);
        }
        return report;
    }

    private ReportPageItemVO buildPageItemVO(AiProjectReport report, ProjectRelation relation) {
        ReportPageItemVO vo = BeanUtil.copyProperties(report, ReportPageItemVO.class);
        ReportTypeEnum typeEnum = ReportTypeEnum.getByCode(report.getReportType());
        ReportSourceTypeEnum sourceEnum = ReportSourceTypeEnum.getByCode(report.getSourceType());
        ReportStatusEnum statusEnum = ReportStatusEnum.getByCode(report.getStatus());
        vo.setReportTypeDesc(typeEnum != null ? typeEnum.getDesc() : report.getReportType());
        vo.setSourceTypeDesc(sourceEnum != null ? sourceEnum.getDesc() : report.getSourceType());
        vo.setStatusDesc(statusEnum != null ? statusEnum.getDesc() : report.getStatus());
        vo.setPostReviewId(report.getPostReviewId());
        ReportTypeMeta meta = ReportTypeMeta.getByReportTypeCode(report.getReportType());
        Map<String, Object> extraFields = buildExtraFields(report, meta);

        if (relation != null) {
            vo.setProjectRelationId(relation.getId());
            vo.setReportProjectId(relation.getReportProjectId());
            vo.setReportProjectCode(relation.getReportProjectCode());
            vo.setReportProjectName(relation.getReportProjectName());

            vo.setCreateType(relation.getCreateType());
            vo.setCreateTypeDesc(ProjectRelationCreateTypeEnum.descOf(relation.getCreateType()));

            Integer reportProjectStatus = relation.getReportProjectStatus();
            String reportProjectStatusDesc = resolveReportProjectStatusDesc(reportProjectStatus);
            vo.setReportProjectStatus(reportProjectStatus);
            vo.setReportProjectStatusDesc(reportProjectStatusDesc);
            vo.setCalculationStatus(reportProjectStatus);
            vo.setCalculationStatusDesc(reportProjectStatusDesc);

            if (meta != null && meta.getListColumns() != null
                    && meta.getListColumns().contains("reportStatus")) {
                extraFields.put("reportStatus", reportProjectStatus);
            }
        } else {
//            log.warn("[报告分页] 报告未关联 project_relation, reportId={}, aiProjectId={}, sourceType={}",
//                    report.getId(), report.getAiProjectId(), report.getSourceType());
        }
        vo.setExtraFields(extraFields);

        if (ReportSourceTypeEnum.SYSTEM_GENERATE.getCode().equals(report.getSourceType())
                && relation != null && relation.getReportProjectStatus() != null) {
            vo.setStatusType("CALCULATION");
            vo.setDisplayStatus(String.valueOf(relation.getReportProjectStatus()));
            vo.setDisplayStatusDesc(vo.getReportProjectStatusDesc());
        } else {
            vo.setStatusType("REPORT");
            vo.setDisplayStatus(report.getStatus());
            vo.setDisplayStatusDesc(vo.getStatusDesc());
        }
        return vo;
    }

    /**
     * 按 ReportTypeMeta.listColumns 动态组装 extraFields
     * 优先取 parsed_data_json 中的同名字段，取不到时尝试从实体反射获取
     */
    private Map<String, Object> buildExtraFields(AiProjectReport report, ReportTypeMeta meta) {
        Map<String, Object> extra = new LinkedHashMap<>();
        if (meta == null) {
            return extra;
        }
        Map<String, Object> parsedData = parseToMap(report.getParseResultJson());
        for (String key : meta.getListColumns()) {
            Object value = parsedData != null ? parsedData.get(key) : null;
            if (value == null) {
                try {
                    value = BeanUtil.getProperty(report, key);
                } catch (Exception ignore) {
                    // 实体上不存在的字段按 null 处理
                }
            }
            extra.put(key, value);
        }
        return extra;
    }

    private ReportGenerateDetailVO buildGenerateDetail(AiProjectReport report) {
        AiProjectFile projectFile = null;
        if (report.getAiProjectFileId() != null) {
            projectFile = aiProjectFileService.getAiProjectFile(report.getAiProjectFileId());
        }
        AiFileGenerateTask task = null;
        if (projectFile != null && StrUtil.isNotBlank(projectFile.getTaskId())) {
            task = aiFileGenerateTaskService.getByTaskNo(projectFile.getTaskId());
        }
        if (task == null && report.getAiProjectFileId() != null) {
            task = aiFileGenerateTaskService.getOne(Wrappers.lambdaQuery(AiFileGenerateTask.class)
                    .eq(AiFileGenerateTask::getProjectFileId, report.getAiProjectFileId())
                    .orderByDesc(AiFileGenerateTask::getCreateTime)
                    .last("LIMIT 1"), false);
        }
        Map<String, Object> formFields = task != null ? parseToMap(task.getParams()) : null;
        Long paramSourceReportId = formFields != null && formFields.get("paramSourceReportId") != null
                ? Long.valueOf(String.valueOf(formFields.get("paramSourceReportId"))) : null;
        Object resultFileList = task != null && StrUtil.isNotBlank(task.getResultFileList())
                ? JSONUtil.parseArray(task.getResultFileList()) : Collections.emptyList();
        Map<String, Object> parsedDataMap = parseToMap(report.getParseResultJson());
        return ReportGenerateDetailVO.builder()
                .taskNo(task != null ? task.getTaskNo() : null)
                .formFields(formFields)
                .parseResultJson(parsedDataMap)
                .paramList(buildParamList(parsedDataMap))
                .fileList(projectFile != null ? projectFile.getFileUrlList() : null)
                .resultFileList(resultFileList)
                .generateStatus(task != null ? task.getStatus() : null)
                .generateTime(task != null ? task.getUpdateTime() : null)
                .generatedTime(task != null ? task.getUpdateTime() : null)
                .generateErrorMsg(task != null ? task.getErrorMsg() : null)
                .paramSourceReportId(paramSourceReportId)
                .build();
    }


    private ReportUploadDetailVO buildUploadDetail(AiProjectReport report) {
        Map<String, Object> parsedDataMap = parseToMap(report.getParseResultJson());
        return ReportUploadDetailVO.builder()
                .parseResultJson(parsedDataMap)
                .paramList(buildParamList(parsedDataMap))
                .parseStatus(report.getParseStatus())
                .parseTime(report.getUpdateTime())
                .parseErrorMsg(report.getParseErrorMsg())
                .fileUrl(report.getFileUrl())
                .fileName(report.getFileName())
                .remark(report.getRemark())
                .build();
    }

    private boolean canTerminate(AiProjectReport report) {
        return isTerminableReportType(report.getReportType())
                && ReportStatusEnum.GENERATING.getCode().equals(report.getStatus());
    }


    private boolean canEdit(AiProjectReport report) {
        return ReportStatusEnum.COMPLETED.getCode().equals(report.getStatus())
                || ReportStatusEnum.DRAFT.getCode().equals(report.getStatus())
                || ReportStatusEnum.PENDING_CONFIRM.getCode().equals(report.getStatus());
    }

    private Map<String, Object> parseToMap(Object json) {
        if (json == null) {
            return null;
        }
        if (json instanceof Map) {
            return (Map<String, Object>) json;
        }
        String text = String.valueOf(json);
        if (StrUtil.isBlank(text) || "null".equalsIgnoreCase(text.trim())) {
            return null;
        }
        try {
            return JSONUtil.parseObj(text);
        } catch (Exception e) {
            log.warn("[报告详情] JSON 解析失败, content: {}", StrUtil.sub(text, 0, 200), e);
            return null;
        }
    }

    @Resource
    private ReportParseClient reportParseClient;

    @Resource
    private ReportParseConfig reportParseConfig;

    @Resource
    private ReportParseResultHandlerFactory reportParseResultHandlerFactory;

    /**
     * 需要走三方解析的报告类型；新增类型只改这里
     */
    private static final Set<String> PARSE_REPORT_TYPES =
            Collections.singleton(ReportTypeEnum.FEASIBILITY_STUDY.getCode());

    private boolean needParse(String reportType) {
        return PARSE_REPORT_TYPES.contains(reportType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long uploadReport(UploadReportReqDTO reqVO) {
        if (ReportTypeEnum.getByCode(reqVO.getReportType()) == null) {
            throw new ServiceException(400, "非法的报告类型: " + reqVO.getReportType());
        }
        boolean needParse = needParse(reqVO.getReportType());
        // ===== 一次性构造：按 needParse 直接落终态或待解析态 =====
        AiProjectReport entity = new AiProjectReport();
        entity.setAiProjectId(reqVO.getAiProjectId());
        entity.setReportType(reqVO.getReportType());
        entity.setSourceType(ReportSourceTypeEnum.UPLOAD_PARSE.getCode());
        entity.setFileName(reqVO.getFileName());
        entity.setFileUrl(reqVO.getFileUrl());
        entity.setFileSuffix(reqVO.getFileSuffix());
        entity.setFileSize(reqVO.getFileSize());
        entity.setRemark(reqVO.getRemark());
        entity.setIsSelected(false);
        if (needParse) {
            entity.setStatus(ReportStatusEnum.PENDING_PARSE.getCode());
            entity.setParseStatus(ReportParseStatusEnum.PENDING.getCode());
        } else {
            entity.setStatus(ReportStatusEnum.COMPLETED.getCode());
            entity.setParseStatus(ReportParseStatusEnum.NOT_REQUIRED.getCode());
        }
        reportMapper.insert(entity);
        Long reportId = entity.getId();

        // ===== 无需解析：已落终态，直接返回，不提交解析任务 =====
        if (!needParse) {
            log.info("[报告上传] 类型无需解析, 直接完成, reportId={}, reportType={}, status=COMPLETED, parseStatus=NOT_REQUIRED",
                    reportId, reqVO.getReportType());
            return reportId;
        }
        // ===== 需要解析：保持原有 PENDING -> PARSING -> 回调 流程 =====
        log.info("[报告上传] 创建报告成功, reportId={}, aiProjectId={}, reportType={}",
                reportId, reqVO.getAiProjectId(), reqVO.getReportType());
        ParseSubmitReqDTO submit = ParseSubmitReqDTO.builder()
                .reportId(reportId)
                .reportType(reqVO.getReportType())
                .fileUrl(reqVO.getFileUrl())
                .fileName(reqVO.getFileName())
                .callbackUrl(reportParseConfig.getCallbackUrl())
                .build();
        String taskId = reportParseClient.submitParse(submit);
        LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, reportId)
                .eq(AiProjectReport::getParseStatus, ReportParseStatusEnum.PENDING.getCode());
        if (taskId != null) {
            Map<String, Object> requestJson = new LinkedHashMap<>();
            requestJson.put("reportId", reportId);
            requestJson.put("reportType", reqVO.getReportType());
            requestJson.put("fileUrl", reqVO.getFileUrl());
            requestJson.put("fileName", reqVO.getFileName());
            requestJson.put("callbackUrl", reportParseConfig.getCallbackUrl());
            updateWrapper.set(AiProjectReport::getStatus, ReportStatusEnum.PARSING.getCode())
                    .set(AiProjectReport::getParseStatus, ReportParseStatusEnum.PARSING.getCode())
                    .set(AiProjectReport::getParseTaskId, taskId)
                    .set(AiProjectReport::getParseRequestJson, JsonUtils.toJsonString(requestJson));
            reportMapper.update(null, updateWrapper);
            log.info("[报告上传] 解析任务已提交, reportId={}, taskId={}, status=PARSING", reportId, taskId);
        } else {
            updateWrapper.set(AiProjectReport::getParseStatus, ReportParseStatusEnum.FAILED.getCode())
                    .set(AiProjectReport::getStatus, ReportStatusEnum.FAILED.getCode())
                    .set(AiProjectReport::getParseErrorMsg, "三方解析接口调用失败");
            reportMapper.update(null, updateWrapper);
            log.error("[报告上传] 三方解析提交失败, reportId={}", reportId);
        }
        return reportId;
    }

    @Override
    public void handleParseCallback(ParseCallbackReqDTO reqVO) {
        if (reqVO.getReportId() == null) {
            log.warn("[解析回调] reportId 为空, 忽略");
            return;
        }
        AiProjectReport report = reportMapper.selectById(reqVO.getReportId());
        if (report == null) {
            log.warn("[解析回调] 报告不存在, reportId={}", reqVO.getReportId());
            return;
        }
        if (!ReportParseStatusEnum.PARSING.getCode().equals(report.getParseStatus())) {
            log.warn("[解析回调] 报告不在解析中, 跳过重复回调, reportId={}, parseStatus={}", report.getId(), report.getParseStatus());
            return;
        }
        boolean parseSuccess = StrUtil.isBlank(reqVO.getErrorMsg()) && ReportParseStatusEnum.SUCCESS.getCode().equalsIgnoreCase(reqVO.getParseStatus());
        ParsedDataDTO parsed = null;
        String extractError = null;
        if (parseSuccess && StrUtil.isNotBlank(reqVO.getRawData())) {
            try {
                ReportParseResultHandler handler = reportParseResultHandlerFactory.getHandler(report.getReportType());
                if (handler != null) {
                    parsed = handler.extract(reqVO.getRawData());
                }
            } catch (Exception e) {
                log.error("[解析回调] 结果提取失败, reportId={}", report.getId(), e);
                extractError = "解析结果提取失败: " + e.getMessage();
            }
        }
        if (parseSuccess && (parsed == null || CollUtil.isEmpty(parsed.getParsedData()))) {
            Map<String, Object> fallback = parseToMap(reqVO.getRawData());
            parsed = ParsedDataDTO.builder().parsedData(fallback).build();
        }
        boolean finalSuccess = parseSuccess && parsed != null && extractError == null;
        LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, report.getId())
                .eq(AiProjectReport::getParseStatus, ReportParseStatusEnum.PARSING.getCode())
                .set(AiProjectReport::getParseStatus, finalSuccess ? ReportParseStatusEnum.SUCCESS.getCode() : ReportParseStatusEnum.FAILED.getCode())
                .set(AiProjectReport::getStatus, finalSuccess ? ReportStatusEnum.PENDING_CONFIRM.getCode() : ReportStatusEnum.FAILED.getCode());
        if (finalSuccess) {
            Map<String, Object> parsedData = parsed.getParsedData();
            if (CollUtil.isEmpty(parsedData)) {
                parsedData = parseToMap(reqVO.getRawData());
            }
            updateWrapper.set(AiProjectReport::getParseResultJson, reqVO.getRawData())
                    .set(AiProjectReport::getTotalCapacityMw, parsed.getTotalCapacityMw())
                    .set(AiProjectReport::getCurrentCapacityMw, parsed.getCurrentCapacityMw())
                    .set(AiProjectReport::getCapitalFinancialRate, parsed.getCapitalFinancialRate())
                    .set(AiProjectReport::getDeclaringUnit, parsed.getDeclaringUnit())
                    .set(AiProjectReport::getParseErrorMsg, null);
        } else {
            updateWrapper.set(AiProjectReport::getParseResultJson, reqVO.getRawData());
            String errorMsg = StrUtil.blankToDefault(reqVO.getErrorMsg(), StrUtil.blankToDefault(extractError, "解析失败"));
            updateWrapper.set(AiProjectReport::getParseErrorMsg, StrUtil.sub(errorMsg, 0, 1000));
        }
        int rows = reportMapper.update(null, updateWrapper);
        if (rows == 0) {
            log.warn("[解析回调] 状态流转失败（已被处理或非 PARSING）, reportId={}", report.getId());
            return;
        }
        log.info("[解析回调] 处理完成, reportId={}, 结果={}, status={}, parseStatus={}",
                report.getId(), finalSuccess ? "SUCCESS" : "FAILED",
                finalSuccess ? ReportStatusEnum.PENDING_CONFIRM.getCode() : ReportStatusEnum.FAILED.getCode(),
                finalSuccess ? ReportParseStatusEnum.SUCCESS.getCode() : ReportParseStatusEnum.FAILED.getCode());
        if (finalSuccess) {
            try {
                reportParamProcessService.process(report.getId(), com.green.cloud.ai.service.param.process.ProcessTrigger.PARSE_COMPLETE);
            } catch (Exception e) {
                log.error("[解析回调] 参数处理失败, reportId={}", report.getId(), e);
            }
        }
    }

    @Resource
    private CommonReportParamProviderFactory commonReportParamProviderFactory;

    @Override
    public CommonReportParamVO getCommonParams(CommonParamReqVO reqVO) {
        if (reqVO.getAiProjectId() == null || reqVO.getParamSourceReportId() == null) {
            throw new ServiceException(400, "aiProjectId 与 paramSourceReportId 均不能为空");
        }
        // 1. 查询参数源报告
        AiProjectReport report = reportMapper.selectById(reqVO.getParamSourceReportId());
        if (report == null) {
            throw new ServiceException(400, "参数源报告不存在, id: " + reqVO.getParamSourceReportId());
        }
        // 2. 校验归属项目与报告类型
        if (!reqVO.getAiProjectId().equals(report.getAiProjectId())) {
            throw new ServiceException(400, "参数源报告不属于当前项目");
        }
        if (!ReportTypeEnum.FEASIBILITY_STUDY.getCode().equals(report.getReportType())) {
            throw new ServiceException(400, "参数源必须是可研报告, 当前类型: " + report.getReportType());
        }
        // 3. 按 source_type 路由到唯一 provider（二选一，不合并来源，不做默认参数源）
        ReportSourceTypeEnum sourceType = ReportSourceTypeEnum.getByCode(report.getSourceType());
        CommonReportParamProvider provider = commonReportParamProviderFactory.getProvider(sourceType);
        if (provider == null) {
            throw new ServiceException(400, "不支持的报告来源: " + report.getSourceType());
        }
        try {
            CommonReportParamVO result = provider.fetch(report);
            log.info("[公共参数] 获取成功, sourceReportId={}, sourceType={}",
                    report.getId(), report.getSourceType());
            return result;
        } catch (Exception e) {
            log.error("[公共参数] 获取失败, sourceReportId={}, sourceType={}",
                    report.getId(), report.getSourceType(), e);
            throw new ServiceException(400, "获取公共参数失败: " + e.getMessage());
        }
    }

    @Override
    public List<ParamSourceCandidateVO> listParamSourceCandidates(Long aiProjectId) {
        if (aiProjectId == null) {
            throw new ServiceException(400, "aiProjectId 不能为空");
        }
        List<AiProjectReport> list = reportMapper.selectList(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectId, aiProjectId)
                .in(AiProjectReport::getReportType,
                        ReportTypeEnum.FEASIBILITY_STUDY.getCode(),
                        ReportTypeEnum.PROJECT_PROPOSAL.getCode())
                .eq(AiProjectReport::getStatus, ReportStatusEnum.COMPLETED.getCode())
                .isNotNull(AiProjectReport::getFileUrl)
                .ne(AiProjectReport::getFileUrl, "")
                .orderByDesc(AiProjectReport::getIsSelected)
                .orderByDesc(AiProjectReport::getCreateTime));
        return list.stream().map(report -> {
            ParamSourceCandidateVO vo = new ParamSourceCandidateVO();
            vo.setId(report.getId());
            vo.setSourceType(report.getSourceType());
            vo.setFileName(report.getFileName());
            vo.setTotalCapacityMw(report.getTotalCapacityMw());
            vo.setCurrentCapacityMw(report.getCurrentCapacityMw());
            vo.setCapitalFinancialRate(report.getCapitalFinancialRate());
            vo.setIsSelected(report.getIsSelected());
            vo.setHasAdjustedParams(StrUtil.isNotBlank(report.getParseResultJson()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Resource
    private AiProjectFileService aiProjectFileService;

    @Override
    public GenerateFormSchemaVO getGenerateFormSchema(String reportType) {
        ReportTypeEnum typeEnum = ReportTypeEnum.getByCode(reportType);
        if (typeEnum == null) {
            throw new ServiceException(400, "非法的报告类型: " + reportType);
        }
        ReportTypeMeta meta = ReportTypeMeta.getByReportTypeCode(reportType);
        boolean supportGenerate = meta != null && meta.getSupportDetailTypes().contains("GENERATED");
        return GenerateFormSchemaVO.builder()
                .reportType(reportType)
                .reportTypeDesc(typeEnum.getDesc())
                .supportGenerate(supportGenerate)
                .fields(ReportGenerateFormSchemaEnum.getFields(reportType))
                .build();
    }

    @Override
    public String generateReport(GenerateReportReqVO reqVO) {
        // 改动点1：校验 reportType 是否支持系统生成
        ReportTypeEnum typeEnum = ReportTypeEnum.getByCode(reqVO.getReportType());
        if (typeEnum == null) {
            throw new ServiceException(400, "非法的报告类型: " + reqVO.getReportType());
        }
        ReportTypeMeta meta = ReportTypeMeta.getByReportTypeCode(reqVO.getReportType());
        if (meta == null || !meta.getSupportDetailTypes().contains("GENERATED")) {
            throw new ServiceException(400, "该报告类型不支持系统生成: " + reqVO.getReportType());
        }
        // 改动点2：needCommonParams=true 时，调公共参数入口校验 paramSourceReportId 有效
        if (meta.isNeedCommonParams()) {
            if (reqVO.getParamSourceReportId() == null) {
                throw new ServiceException(400, "该报告类型生成依赖公共参数，必须指定 paramSourceReportId");
            }
            CommonParamReqVO check = new CommonParamReqVO();
            check.setAiProjectId(reqVO.getAiProjectId());
            check.setParamSourceReportId(reqVO.getParamSourceReportId());
            getCommonParams(check);
        }
        // 改动点3：定位/创建 ai_project_file
        AiProjectFile projectFile;
        if (reqVO.getAiProjectFileId() != null) {
            projectFile = aiProjectFileService.getAiProjectFile(reqVO.getAiProjectFileId());
            if (projectFile == null || !reqVO.getAiProjectId().equals(projectFile.getAiProjectId())) {
                throw new ServiceException(400, "AI项目文件不存在或不属于当前项目, id: " + reqVO.getAiProjectFileId());
            }
        } else {
            projectFile = new AiProjectFile();
            projectFile.setAiProjectId(reqVO.getAiProjectId());
            projectFile.setFirstBusinessTitle(typeEnum.getDesc());
            projectFile.setFileTypeTag(reqVO.getReportType());
            projectFile.setIsRequiredUpload(false);
            projectFile.setIsVisible(true);
            projectFile.setNotes("报告中心生成载体");
            aiProjectFileService.createAiProjectFile(projectFile);
        }
        // 改动点4：upsert 报告记录，置为 GENERATING（供终止计算与失败回写定位）
        AiProjectReport report = reportMapper.selectOne(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectFileId, projectFile.getId())
                .eq(AiProjectReport::getReportType, reqVO.getReportType())
                .last("LIMIT 1"));
        if (report == null) {
            report = new AiProjectReport();
            report.setAiProjectId(reqVO.getAiProjectId());
            report.setAiProjectFileId(projectFile.getId());
            report.setReportType(reqVO.getReportType());
            report.setSourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode());
            report.setStatus(ReportStatusEnum.GENERATING.getCode());
            report.setParseStatus(ReportParseStatusEnum.NOT_REQUIRED.getCode());
            report.setIsSelected(false);
            report.setParamSourceReportId(reqVO.getParamSourceReportId());
            reportMapper.insert(report);
        } else {
            reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                    .eq(AiProjectReport::getId, report.getId())
                    .set(AiProjectReport::getStatus, ReportStatusEnum.GENERATING.getCode())
                    .set(AiProjectReport::getParamSourceReportId, reqVO.getParamSourceReportId()));
        }
        // 改动点5：创建生成任务，params = formData + paramSourceReportId（便于追溯）
        Map<String, Object> params = new LinkedHashMap<>(
                reqVO.getFormData() == null ? Collections.emptyMap() : reqVO.getFormData());
        if (reqVO.getParamSourceReportId() != null) {
            params.put("paramSourceReportId", reqVO.getParamSourceReportId());
        }
        AiFileGenerateTask task = new AiFileGenerateTask();
        task.setGenerateType(reqVO.getReportType());
        task.setAiProjectId(reqVO.getAiProjectId());
        task.setProjectFileId(projectFile.getId());
        task.setParams(JsonUtils.toJsonString(params));
        String taskNo = aiFileGenerateTaskService.createTask(task);
        // 改动点6：回填 ai_project_file.generate_status / task_id（与 startGenerate 同款条件更新）
        aiProjectFileService.update(Wrappers.lambdaUpdate(AiProjectFile.class)
                .eq(AiProjectFile::getId, projectFile.getId())
                .and(w -> w.isNull(AiProjectFile::getGenerateStatus)
                        .or().ne(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.GENERATING.getStatus()))
                .set(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.GENERATING.getStatus())
                .set(AiProjectFile::getTaskId, taskNo)
                .set(AiProjectFile::getGenerateErrorMsg, null));
        log.info("[报告生成] 触发生成成功, taskNo={}, reportType={}, aiProjectFileId={}, paramSourceReportId={}",
                taskNo, reqVO.getReportType(), projectFile.getId(), reqVO.getParamSourceReportId());
        return taskNo;
    }

    @Override
    public void upsertFromGenerateTask(AiFileGenerateTask task, boolean isSuccess,
                                       List<FileInfoDTO> fileList, Map<String, Object> parsedData, String errorMsg) {
        if (task == null || task.getProjectFileId() == null) {
            return;
        }
        String reportType = normalizeReportType(task.getGenerateType());
        if (StrUtil.isBlank(reportType)) {
            log.warn("[报告联动] generateType[{}] 无法映射为报告类型, 跳过, taskNo={}, projectFileId={}",
                    task.getGenerateType(), task.getTaskNo(), task.getProjectFileId());
            return;
        }
        AiProjectReport exist = reportMapper.selectOne(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectFileId, task.getProjectFileId())
                .eq(AiProjectReport::getReportType, reportType)
                .last("LIMIT 1"));
        Map<String, Object> params = parseToMap(task.getParams());
        Long paramSourceReportId = params != null && params.get("paramSourceReportId") != null
                ? Long.valueOf(String.valueOf(params.get("paramSourceReportId"))) : null;
        Map<String, Object> finalParsedData = CollUtil.isNotEmpty(parsedData) ? parsedData : params;
        String parseResultJson = finalParsedData != null ? JsonUtils.toJsonString(finalParsedData) : null;
        BigDecimal totalCapacityMw = extractBigDecimal(finalParsedData, "totalCapacityMw");
        BigDecimal currentCapacityMw = extractBigDecimal(finalParsedData, "currentCapacityMw");
        BigDecimal capitalFinancialRate = extractBigDecimal(finalParsedData, "capitalFinancialRate");
        String declaringUnit = extractString(finalParsedData, "declaringUnit");
        if (!isSuccess && exist == null) {
            log.warn("[报告联动] 任务失败且报告记录不存在, 跳过, taskNo={}, projectFileId={}",
                    task.getTaskNo(), task.getProjectFileId());
            return;
        }
        Long targetReportId;
        if (exist == null) {
            AiProjectReport insert = new AiProjectReport();
            insert.setAiProjectId(task.getAiProjectId());
            insert.setAiProjectFileId(task.getProjectFileId());
            insert.setReportType(reportType);
            insert.setSourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode());
            insert.setStatus(ReportStatusEnum.COMPLETED.getCode());
            insert.setParseStatus(ReportParseStatusEnum.NOT_REQUIRED.getCode());
            insert.setFileName(extractFileInfoField(fileList, "fileName"));
            insert.setFileUrl(extractFileInfoField(fileList, "fileUrl"));
            insert.setFileSuffix(extractFileInfoField(fileList, "fileSuffix"));
            insert.setIsSelected(false);
            insert.setParamSourceReportId(paramSourceReportId);
            insert.setParseResultJson(parseResultJson);
            insert.setTotalCapacityMw(totalCapacityMw);
            insert.setCurrentCapacityMw(currentCapacityMw);
            insert.setCapitalFinancialRate(capitalFinancialRate);
            insert.setDeclaringUnit(declaringUnit);
            reportMapper.insert(insert);
            targetReportId = insert.getId();
            log.info("[报告联动] 报告库插入完成, taskNo={}, reportType={}", task.getTaskNo(), reportType);
        } else {
            LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                    .eq(AiProjectReport::getId, exist.getId());
            if (isSuccess) {
                updateWrapper.set(AiProjectReport::getStatus, ReportStatusEnum.COMPLETED.getCode())
                        .set(AiProjectReport::getFileName, extractFileInfoField(fileList, "fileName"))
                        .set(AiProjectReport::getFileUrl, extractFileInfoField(fileList, "fileUrl"))
                        .set(AiProjectReport::getFileSuffix, extractFileInfoField(fileList, "fileSuffix"))
                        .set(AiProjectReport::getParamSourceReportId, paramSourceReportId);
                if (parseResultJson != null) {
                    updateWrapper.set(AiProjectReport::getParseResultJson, parseResultJson);
                }
                if (totalCapacityMw != null) {
                    updateWrapper.set(AiProjectReport::getTotalCapacityMw, totalCapacityMw);
                }
                if (currentCapacityMw != null) {
                    updateWrapper.set(AiProjectReport::getCurrentCapacityMw, currentCapacityMw);
                }
                if (capitalFinancialRate != null) {
                    updateWrapper.set(AiProjectReport::getCapitalFinancialRate, capitalFinancialRate);
                }
                if (StrUtil.isNotBlank(declaringUnit)) {
                    updateWrapper.set(AiProjectReport::getDeclaringUnit, declaringUnit);
                }
            } else {
                updateWrapper.set(AiProjectReport::getStatus, ReportStatusEnum.FAILED.getCode())
                        .set(AiProjectReport::getRemark, StrUtil.sub("生成失败: "
                                + StrUtil.blankToDefault(errorMsg, "未知原因"), 0, 1000));
            }
            reportMapper.update(null, updateWrapper);
            targetReportId = exist.getId();
            log.info("[报告联动] 报告库更新完成, taskNo={}, reportType={}, 结果={}",
                    task.getTaskNo(), reportType, isSuccess ? "COMPLETED" : "FAILED");
        }
        if (isSuccess) {
            try {
                reportParamProcessService.process(targetReportId,
                        com.green.cloud.ai.service.param.process.ProcessTrigger.SYNC_COMPLETE);
            } catch (Exception e) {
                log.error("[报告联动] 参数处理失败, reportId={}", targetReportId, e);
            }
        }
    }

    /**
     * 从结果文件列表首项按属性名反射取值，规避对 FileInfoDTO 具体字段名的编译期依赖
     */
    private String extractFileInfoField(List<FileInfoDTO> fileList, String property) {
        if (CollUtil.isEmpty(fileList)) {
            return null;
        }
        try {
            Object value = BeanUtil.getProperty(fileList.get(0), property);
            return value != null ? String.valueOf(value) : null;
        } catch (Exception e) {
            return null;
        }
    }

    @Resource
    private ProjectRelationMapper projectRelationMapper;

    @Resource
    private ReportProjectService reportProjectService;

    /**
     * reportItemType → ReportTypeEnum 映射
     * 项目建议书 → PROJECT_PROPOSAL；其余可研类（WIND_POWER_PROJECT / _2 / _5）→ FEASIBILITY_STUDY
     */
    private String mapItemTypeToReportType(Integer itemType) {
        if (itemType == null) {
            return null;
        }
        if (ProjectTypeEnum.PROPOSAL_PROJECT.getCode().equals(itemType)) {
            return ReportTypeEnum.PROJECT_PROPOSAL.getCode();
        }
        return ReportTypeEnum.FEASIBILITY_STUDY.getCode();
    }

    @Override
    public void upsertFromProjectRelation(ProjectRelation relation, ReportProjectPO reportProject, boolean calculationCompleted) {
        if (relation == null || relation.getAiProjectId() == null || relation.getId() == null) {
            return;
        }
/*        if (ProjectRelationCreateTypeEnum.AI_CALCULATION.getCode()
                .equals(relation.getCreateType())) {
            log.info("[报告联动-关联同步] 智能选址来源跳过报告库写入, relationId={}, reportProjectId={}",
                    relation.getId(), relation.getReportProjectId());
            return;
        }*/
        String reportType = mapItemTypeToReportType(relation.getReportItemType());
        if (StrUtil.isBlank(reportType)) {
            log.warn("[报告联动-关联同步] reportItemType 为空, 跳过, relationId={}", relation.getId());
            return;
        }
        AiProjectReport exist = reportMapper.selectOne(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getProjectRelationId, relation.getId())
                .last("LIMIT 1"));
        String reportParamResultJson = toJsonStringIfNeeded(relation.getReportParamResult());
        Map<String, Object> parsedData = null;
        if (StrUtil.isNotBlank(reportParamResultJson)) {
            try {
                ReportParseResultHandler handler = reportParseResultHandlerFactory.getHandler(reportType);
                if (handler != null) {
                    ParsedDataDTO dto = handler.extract(reportParamResultJson);
                    parsedData = dto != null ? dto.getParsedData() : null;
                }
            } catch (Exception e) {
                log.warn("[报告联动-关联同步] 参数处理失败，兜底存原始 JSON, relationId={}", relation.getId(), e);
                parsedData = parseToMap(reportParamResultJson);
            }
            if (parsedData == null || parsedData.isEmpty()) {
                parsedData = parseToMap(reportParamResultJson);
            }
        }
        String parseResultJson = parsedData != null ? JsonUtils.toJsonString(parsedData) : null;
        String finalParseResultJson = StrUtil.isNotBlank(reportParamResultJson) ? reportParamResultJson : parseResultJson;

        String fileUrl = relation.getReportUrl();
        String fileName = relation.getReportProjectName();
        BigDecimal totalCapacity = relation.getTotalProjectCapacity() != null ? relation.getTotalProjectCapacity() : (reportProject != null ? reportProject.getTotalProjectCapacity() : null);
        BigDecimal currentCapacity = relation.getCurrentProjectCapacity() != null ? relation.getCurrentProjectCapacity() : (reportProject != null ? reportProject.getCurrentProjectCapacity() : null);
        BigDecimal rate = relation.getCapitalFinancialRate();
        if (rate == null && reportProject != null && reportProject.getInternalRateReturnBeforeTax() != null) {
            try {
                rate = new BigDecimal(String.valueOf(reportProject.getInternalRateReturnBeforeTax()).trim());
            } catch (Exception e) {
                log.warn("[报告联动-关联同步] 收益率无法解析: {}", reportProject.getInternalRateReturnBeforeTax());
            }
        }
        Long targetReportId;
        if (exist == null) {
            AiProjectReport insert = new AiProjectReport();
            insert.setAiProjectId(relation.getAiProjectId());
            insert.setProjectRelationId(relation.getId());
            insert.setReportType(reportType);
            insert.setSourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode());
            insert.setParseStatus(ReportParseStatusEnum.NOT_REQUIRED.getCode());
            insert.setStatus(calculationCompleted ? ReportStatusEnum.COMPLETED.getCode() : ReportStatusEnum.GENERATING.getCode());
            insert.setFileName(fileName);
            insert.setFileUrl(fileUrl);
            insert.setTotalCapacityMw(totalCapacity);
            insert.setCurrentCapacityMw(currentCapacity);
            insert.setCapitalFinancialRate(rate);
            insert.setIsSelected(Boolean.TRUE.equals(relation.getIsSelected()));
            insert.setParseResultJson(finalParseResultJson);
            reportMapper.insert(insert);
            targetReportId = insert.getId();
            log.info("[报告联动-关联同步] 报告库插入完成, relationId={}, reportType={}, status={}, paramCount={}",
                    relation.getId(), reportType, insert.getStatus(), parsedData != null ? parsedData.size() : 0);
        } else {
            LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                    .eq(AiProjectReport::getId, exist.getId())
                    .set(AiProjectReport::getFileName, fileName)
                    .set(AiProjectReport::getFileUrl, fileUrl)
                    .set(AiProjectReport::getTotalCapacityMw, totalCapacity)
                    .set(AiProjectReport::getCurrentCapacityMw, currentCapacity)
                    .set(AiProjectReport::getCapitalFinancialRate, rate)
                    .set(AiProjectReport::getIsSelected, Boolean.TRUE.equals(relation.getIsSelected()));
            if (StrUtil.isNotBlank(finalParseResultJson)) {
                updateWrapper.set(AiProjectReport::getParseResultJson, finalParseResultJson);
            }
            if (calculationCompleted) {
                updateWrapper.set(AiProjectReport::getStatus, ReportStatusEnum.COMPLETED.getCode());
            } else if (StrUtil.isBlank(exist.getStatus())) {
                updateWrapper.set(AiProjectReport::getStatus, ReportStatusEnum.GENERATING.getCode());
            }
            reportMapper.update(null, updateWrapper);
            targetReportId = exist.getId();
            log.info("[报告联动-关联同步] 报告库更新完成, relationId={}, reportType={}, paramCount={}",
                    relation.getId(), reportType, parsedData != null ? parsedData.size() : 0);
        }
        if (calculationCompleted) {
            try {
                reportParamProcessService.process(targetReportId, com.green.cloud.ai.service.param.process.ProcessTrigger.SYNC_COMPLETE);
            } catch (Exception e) {
                log.error("[报告联动-关联同步] 参数处理失败, reportId={}", targetReportId, e);
            }
        }
    }


    @Override
    public void syncReportSelectionFromRelation(ProjectRelation relation) {
        if (relation == null || relation.getAiProjectId() == null || relation.getId() == null) {
            return;
        }
        String reportType = mapItemTypeToReportType(relation.getReportItemType());
        if (reportType == null) {
            return;
        }
        reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectId, relation.getAiProjectId())
                .eq(AiProjectReport::getReportType, reportType)
                .set(AiProjectReport::getIsSelected, false));
        reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getProjectRelationId, relation.getId())
                .eq(AiProjectReport::getReportType, reportType)
                .set(AiProjectReport::getIsSelected, true));
        log.info("[报告定稿同步] relationId={}, aiProjectId={}, reportType={}",
                relation.getId(), relation.getAiProjectId(), reportType);
    }

    @Override
    public AiProjectReport getFinalizedFeasibilityReport(Long aiProjectId) {
        if (aiProjectId == null) {
            return null;
        }
        return reportMapper.selectOne(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectId, aiProjectId)
                .eq(AiProjectReport::getReportType, ReportTypeEnum.FEASIBILITY_STUDY.getCode())
                .eq(AiProjectReport::getIsSelected, true)
                .last("LIMIT 1"));
    }

    private boolean isTerminableReportType(String reportType) {
        return ReportTypeEnum.FEASIBILITY_STUDY.getCode().equals(reportType)
                || ReportTypeEnum.PROJECT_PROPOSAL.getCode().equals(reportType);
    }

    /**
     * 归属校验（读/写通用入口，供后续接入用户级权限时扩展）
     * 当前实现：报告存在性 + 可选 aiProjectId 一致性；
     * 接入权限中心后在方法首行补充当前用户与 aiProjectId 的数据权限判断。
     */
    private AiProjectReport checkReportOwnership(Long reportId, Long aiProjectId) {
        AiProjectReport report = getExistReport(reportId);
        if (aiProjectId != null && !aiProjectId.equals(report.getAiProjectId())) {
            throw new ServiceException(400, "报告不属于当前项目, reportId: " + reportId);
        }
        return report;
    }

    /**
     * Object → BigDecimal 安全转换（上传详情编辑回填用）
     */
    private BigDecimal toBigDecimalObject(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            log.warn("[上传详情编辑] 数值字段无法解析: {}", value);
            return null;
        }
    }

    private String normalizeReportType(String generateType) {
        if (StrUtil.isBlank(generateType)) {
            return null;
        }
        if (ReportTypeEnum.getByCode(generateType) != null) {
            return generateType;
        }
        for (ReportTypeEnum type : ReportTypeEnum.values()) {
            if (type.getDesc().equals(generateType)) {
                return type.getCode();
            }
        }
        return null;
    }

    @Override
    public void reprocessParams(Long id) {
        AiProjectReport report = getExistReport(id);
        String reportType = report.getReportType();
        String rawJson = null;
        ReportSourceTypeEnum sourceType = ReportSourceTypeEnum.getByCode(report.getSourceType());
        if (sourceType == ReportSourceTypeEnum.UPLOAD_PARSE) {
            rawJson = toJsonStringIfNeeded(report.getParseResultJson());
            if (StrUtil.isBlank(rawJson)) {
                throw new ServiceException(400, "上传解析报告缺少 parse_result_json，无法重处理");
            }
        } else if (sourceType == ReportSourceTypeEnum.SYSTEM_GENERATE) {
            if (report.getProjectRelationId() != null) {
                ProjectRelation relation = projectRelationMapper.selectById(report.getProjectRelationId());
                if (relation != null) {
                    rawJson = toJsonStringIfNeeded(relation.getReportParamResult());
                }
            }
            if (StrUtil.isBlank(rawJson)) {
                rawJson = StrUtil.isBlank(toJsonStringIfNeeded(report.getParseResultJson())) ? null : toJsonStringIfNeeded(report.getParseResultJson());
            }
            if (StrUtil.isBlank(rawJson)) {
                throw new ServiceException(400, "系统生成报告缺少可重处理的原始参数");
            }
        } else {
            throw new ServiceException(400, "不支持的报告来源: " + report.getSourceType());
        }
        Map<String, Object> parsedData = null;
        BigDecimal totalCapacityMw = null;
        BigDecimal currentCapacityMw = null;
        BigDecimal capitalFinancialRate = null;
        String declaringUnit = null;
        ReportParseResultHandler handler = reportParseResultHandlerFactory.getHandler(reportType);
        if (handler != null) {
            try {
                ParsedDataDTO dto = handler.extract(rawJson);
                if (dto != null) {
                    parsedData = dto.getParsedData();
                    totalCapacityMw = dto.getTotalCapacityMw();
                    currentCapacityMw = dto.getCurrentCapacityMw();
                    capitalFinancialRate = dto.getCapitalFinancialRate();
                    declaringUnit = dto.getDeclaringUnit();
                }
            } catch (Exception e) {
                log.warn("[参数重处理] Handler 处理失败，回退原始 JSON, reportId={}", id, e);
            }
        }
        if (CollUtil.isEmpty(parsedData)) {
            parsedData = parseToMap(rawJson);
        }
        LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, id);
        if (CollUtil.isNotEmpty(parsedData)) {
            updateWrapper.set(AiProjectReport::getParseResultJson, JsonUtils.toJsonString(parsedData));
        } else {
            updateWrapper.set(AiProjectReport::getParseResultJson, rawJson);
        }
        if (totalCapacityMw != null) {
            updateWrapper.set(AiProjectReport::getTotalCapacityMw, totalCapacityMw);
        }
        if (currentCapacityMw != null) {
            updateWrapper.set(AiProjectReport::getCurrentCapacityMw, currentCapacityMw);
        }
        if (capitalFinancialRate != null) {
            updateWrapper.set(AiProjectReport::getCapitalFinancialRate, capitalFinancialRate);
        }
        if (StrUtil.isNotBlank(declaringUnit)) {
            updateWrapper.set(AiProjectReport::getDeclaringUnit, declaringUnit);
        }
        reportMapper.update(null, updateWrapper);
        log.info("[参数重处理] 处理完成, reportId={}, reportType={}, sourceType={}", id, reportType, report.getSourceType());
        try {
            com.green.cloud.ai.service.param.process.ProcessTrigger trigger = sourceType == ReportSourceTypeEnum.SYSTEM_GENERATE
                    ? com.green.cloud.ai.service.param.process.ProcessTrigger.SYNC_COMPLETE
                    : com.green.cloud.ai.service.param.process.ProcessTrigger.PARSE_COMPLETE;
            reportParamProcessService.process(id, trigger);
        } catch (Exception e) {
            log.error("[参数重处理] 参数后处理失败, reportId={}", id, e);
        }
    }

    @Override
    public Map<String, Object> getAdjustedParams(Long reportId) {
        return reportParamProcessService.getEffectiveParams(reportId);
    }

    @Override
    public void editSmallParams(Long reportId, Map<String, Object> editedKv) {
        AiProjectReport report = getExistReport(reportId);
        if (!ReportSourceTypeEnum.UPLOAD_PARSE.getCode().equals(report.getSourceType())) {
            throw new ServiceException(400, "仅上传解析的报告支持编辑小参数, 当前来源: " + report.getSourceType());
        }
        reportParamProcessService.editSmallParams(reportId, editedKv);
    }

    private BigDecimal extractBigDecimal(Map<String, Object> map, String key) {
        if (map == null || map.get(key) == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(map.get(key)).trim());
        } catch (Exception e) {
            return null;
        }
    }

    private String extractString(Map<String, Object> map, String key) {
        if (map == null || map.get(key) == null) {
            return null;
        }
        return String.valueOf(map.get(key));
    }

    private List<CommonReportParamVO.ParamItemVO> buildParamList(Map<String, Object> parsedDataMap) {
        if (CollUtil.isEmpty(parsedDataMap)) {
            return Collections.emptyList();
        }
        List<CommonReportParamVO.ParamItemVO> list = new ArrayList<>(parsedDataMap.size());
        parsedDataMap.forEach((k, v) -> list.add(CommonReportParamVO.ParamItemVO.builder()
                .paramName(k)
                .paramValue(v != null ? String.valueOf(v) : null)
                .build()));
        return list;
    }

    private String toJsonStringIfNeeded(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            return (String) value;
        }
        try {
            return JsonUtils.toJsonString(value);
        } catch (Exception e) {
            log.warn("[报告联动] reportParamResult 序列化失败, type={}",
                    value.getClass().getName(), e);
            return null;
        }
    }

    @Resource
    private com.green.cloud.ai.service.param.process.ReportParamProcessService reportParamProcessService;

    @Override
    public List<AiProjectReport> listFeasibilityAndProposalReports(Long aiProjectId) {
        if (aiProjectId == null) {
            return Collections.emptyList();
        }
        return reportMapper.selectList(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectId, aiProjectId)
                .in(AiProjectReport::getReportType,
                        ReportTypeEnum.FEASIBILITY_STUDY.getCode())
//                        ReportTypeEnum.PROJECT_PROPOSAL.getCode())
                .orderByDesc(AiProjectReport::getIsSelected)
                .orderByDesc(AiProjectReport::getCreateTime));
    }

    private String resolveReportProjectStatusDesc(Integer statusCode) {
        if (statusCode == null) {
            return null;
        }
        switch (statusCode) {
            case 1:
                return "草稿";
            case 2:
                return "初始化";
            case 3:
                return "排队中";
            case 4:
                return "计算中";
            case 5:
                return "异常暂停";
            case 6:
                return "计算终止";
            case 7:
                return "计算完成";
            case 8:
                return "文件待解析";
            case 9:
                return "审核完成";
            default:
                log.warn("[报告分页] 未定义的可研计算状态码: {}，desc 返回 null", statusCode);
                return null;
        }
    }

    @Override
    public void confirmParse(Long id) {
        AiProjectReport report = getExistReport(id);
        if (!ReportSourceTypeEnum.UPLOAD_PARSE.getCode().equals(report.getSourceType())) {
            throw new ServiceException(400, "仅上传解析的报告支持确认解析, reportId: " + id);
        }
        if (!ReportStatusEnum.PENDING_CONFIRM.getCode().equals(report.getStatus())) {
            throw new ServiceException(400, "仅解析后待确认状态可执行确认, 当前状态: " + report.getStatus());
        }
        int rows = reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, id)
                .eq(AiProjectReport::getStatus, ReportStatusEnum.PENDING_CONFIRM.getCode())
                .set(AiProjectReport::getStatus, ReportStatusEnum.COMPLETED.getCode()));
        if (rows == 0) {
            throw new IllegalStateException("确认解析失败，报告状态已变更，请刷新后重试, reportId: " + id);
        }
        log.info("[报告确认] 用户确认解析结果完成, reportId={}, aiProjectId={}", id, report.getAiProjectId());
    }

    @Override
    public ReportPageItemVO listByReportProjectId(Long reportProjectId, Long aiProjectId) {
        if (reportProjectId == null) {
            return null;
        }
        List<ProjectRelation> relations = projectRelationMapper.selectList(
                Wrappers.lambdaQuery(ProjectRelation.class)
                        .eq(ProjectRelation::getReportProjectId, reportProjectId)
                        .eq(aiProjectId != null, ProjectRelation::getAiProjectId, aiProjectId));
        if (CollUtil.isEmpty(relations)) {
            return null;
        }
        Map<Long, ProjectRelation> relationMap = relations.stream()
                .filter(r -> r.getId() != null)
                .collect(Collectors.toMap(ProjectRelation::getId, r -> r, (a, b) -> a));
        if (relationMap.isEmpty()) {
            return null;
        }
        List<AiProjectReport> reports = reportMapper.selectList(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectId, aiProjectId)
                .in(AiProjectReport::getProjectRelationId, relationMap.keySet())
                .orderByDesc(AiProjectReport::getCreateTime));

        if (CollUtil.isEmpty(reports)) {
            return null;
        }

        List<ReportPageItemVO> voList = reports.stream()
                .map(report -> buildPageItemVO(report, relationMap.get(report.getProjectRelationId())))
                .collect(Collectors.toList());

        if (CollUtil.isNotEmpty(voList)) {
            return voList.get(0);
        }
        return null;
    }
}
