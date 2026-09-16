package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.api.dto.req.report.*;
import com.green.cloud.ai.api.dto.resp.report.*;
import com.green.cloud.ai.entity.AiFileGenerateTask;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.enums.report.*;
import com.green.cloud.ai.infrastructure.client.ReportParseClient;
import com.green.cloud.ai.infrastructure.configuration.ReportParseConfig;
import com.green.cloud.ai.mapper.AiProjectReportMapper;
import com.green.cloud.ai.service.AiFileGenerateTaskService;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.ai.service.param.CommonReportParamProvider;
import com.green.cloud.ai.service.param.CommonReportParamProviderFactory;
import com.green.cloud.ai.service.parse.ReportParseResultHandler;
import com.green.cloud.ai.service.parse.ReportParseResultHandlerFactory;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
            throw new IllegalArgumentException("aiProjectId 不能为空");
        }
        if (ReportTypeEnum.getByCode(entity.getReportType()) == null) {
            throw new IllegalArgumentException("非法的报告类型: " + entity.getReportType());
        }
        if (ReportSourceTypeEnum.getByCode(entity.getSourceType()) == null) {
            throw new IllegalArgumentException("非法的报告来源: " + entity.getSourceType());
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
            throw new IllegalArgumentException("报告ID不能为空");
        }
        AiProjectReport exist = reportMapper.selectById(entity.getId());
        if (exist == null) {
            throw new IllegalArgumentException("报告不存在, id: " + entity.getId());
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
            throw new IllegalArgumentException("aiProjectId 不能为空");
        }
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<AiProjectReport> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiProjectReport> wrapper =
                Wrappers.lambdaQuery(AiProjectReport.class)
                        .eq(AiProjectReport::getAiProjectId, reqVO.getAiProjectId())
                        .eq(StrUtil.isNotBlank(reqVO.getReportType()), AiProjectReport::getReportType, reqVO.getReportType())
                        .eq(StrUtil.isNotBlank(reqVO.getSourceType()), AiProjectReport::getSourceType, reqVO.getSourceType())
                        .eq(StrUtil.isNotBlank(reqVO.getStatus()), AiProjectReport::getStatus, reqVO.getStatus())
                        .like(StrUtil.isNotBlank(reqVO.getFileName()), AiProjectReport::getFileName, reqVO.getFileName())
                        .orderByDesc(AiProjectReport::getCreateTime);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<AiProjectReport> pageResult = reportMapper.selectPage(page, wrapper);
        List<ReportPageItemVO> voList = pageResult.getRecords().stream()
                .map(this::buildPageItemVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public ReportDetailVO getReportDetail(Long id) {
        AiProjectReport report = reportMapper.selectById(id);
        if (report == null) {
            throw new IllegalArgumentException("报告不存在, id: " + id);
        }
        ReportTypeMeta meta = ReportTypeMeta.getByReportTypeCode(report.getReportType());
        boolean isGenerated = ReportSourceTypeEnum.SYSTEM_GENERATE.getCode().equals(report.getSourceType());
        String detailType = isGenerated ? "GENERATED" : "UPLOADED";
        boolean metaSupports = meta != null && meta.getSupportDetailTypes().contains(detailType);

        ReportGenerateDetailVO generateDetail = null;
        ReportUploadDetailVO uploadDetail = null;
        if (isGenerated && metaSupports) {
            generateDetail = buildGenerateDetail(report, meta);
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
                .canTerminate(canTerminate(report, meta))
                .canEdit(canEdit(report))
                .build();
    }

    @Override
    public void updateGenerateDetail(ReportGenerateDetailUpdateReqVO reqVO) {
        AiProjectReport report = getExistReport(reqVO.getReportId());
        if (!ReportSourceTypeEnum.SYSTEM_GENERATE.getCode().equals(report.getSourceType())) {
            throw new IllegalArgumentException("该报告不是系统生成，无法编辑生成详情");
        }
        LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, report.getId());
        if (StrUtil.isNotBlank(reqVO.getFileName())) {
            updateWrapper.set(AiProjectReport::getFileName, reqVO.getFileName());
        }
        if (StrUtil.isNotBlank(reqVO.getRemark())) {
            updateWrapper.set(AiProjectReport::getRemark, reqVO.getRemark());
        }
        if (CollUtil.isNotEmpty(reqVO.getFormFields())) {
            Map<String, Object> merged = parseToMap(report.getParseRequestJson());
            if (merged == null) {
                merged = new LinkedHashMap<>();
            }
            merged.putAll(reqVO.getFormFields());
            updateWrapper.set(AiProjectReport::getParseRequestJson, JsonUtils.toJsonString(merged));
        }
        reportMapper.update(null, updateWrapper);
    }

    @Override
    public void updateUploadDetail(ReportUploadDetailUpdateReqVO reqVO) {
        AiProjectReport report = getExistReport(reqVO.getReportId());
        if (!ReportSourceTypeEnum.UPLOAD_PARSE.getCode().equals(report.getSourceType())) {
            throw new IllegalArgumentException("该报告不是上传解析，无法编辑解析详情");
        }
        LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, report.getId());
        if (reqVO.getParsedDataJson() != null) {
            updateWrapper.set(AiProjectReport::getParsedDataJson, JsonUtils.toJsonString(reqVO.getParsedDataJson()));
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
        reportMapper.update(null, updateWrapper);
    }

    @Override
    public void finalizeReport(Long id) {
        AiProjectReport report = getExistReport(id);
        if (!ReportTypeEnum.FEASIBILITY_STUDY.getCode().equals(report.getReportType())) {
            throw new IllegalArgumentException("仅可研报告支持定稿");
        }
        reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectId, report.getAiProjectId())
                .eq(AiProjectReport::getReportType, report.getReportType())
                .set(AiProjectReport::getIsSelected, false));
        reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, id)
                .set(AiProjectReport::getIsSelected, true));
        log.info("[报告定稿] 定稿成功, reportId={}, aiProjectId={}, reportType={}",
                id, report.getAiProjectId(), report.getReportType());
    }

    @Override
    public void terminateCalculation(Long id) {
        AiProjectReport report = getExistReport(id);
        ReportTypeMeta meta = ReportTypeMeta.getByReportTypeCode(report.getReportType());
        if (meta == null || !meta.isCanTerminate()) {
            throw new IllegalArgumentException("该报告类型不支持终止计算: " + report.getReportType());
        }
        if (!ReportStatusEnum.GENERATING.getCode().equals(report.getStatus())) {
            throw new IllegalArgumentException("仅生成中的报告可终止计算, 当前状态: " + report.getStatus());
        }
        reportMapper.update(null, Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, id)
                .set(AiProjectReport::getStatus, ReportStatusEnum.TERMINATED.getCode()));
        log.info("[报告终止] 终止计算成功, reportId={}, reportType={}", id, report.getReportType());
    }

    // ==================== 私有辅助方法 ====================

    private AiProjectReport getExistReport(Long id) {
        AiProjectReport report = reportMapper.selectById(id);
        if (report == null) {
            throw new IllegalArgumentException("报告不存在, id: " + id);
        }
        return report;
    }

    private ReportPageItemVO buildPageItemVO(AiProjectReport report) {
        ReportPageItemVO vo = BeanUtil.copyProperties(report, ReportPageItemVO.class);
        ReportTypeEnum typeEnum = ReportTypeEnum.getByCode(report.getReportType());
        ReportSourceTypeEnum sourceEnum = ReportSourceTypeEnum.getByCode(report.getSourceType());
        ReportStatusEnum statusEnum = ReportStatusEnum.getByCode(report.getStatus());
        vo.setReportTypeDesc(typeEnum != null ? typeEnum.getDesc() : report.getReportType());
        vo.setSourceTypeDesc(sourceEnum != null ? sourceEnum.getDesc() : report.getSourceType());
        vo.setStatusDesc(statusEnum != null ? statusEnum.getDesc() : report.getStatus());
        ReportTypeMeta meta = ReportTypeMeta.getByReportTypeCode(report.getReportType());
        vo.setExtraFields(buildExtraFields(report, meta));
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
        Map<String, Object> parsedData = parseToMap(report.getParsedDataJson());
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

    private ReportGenerateDetailVO buildGenerateDetail(AiProjectReport report, ReportTypeMeta meta) {
        AiFileGenerateTask task = null;
        if (report.getAiProjectFileId() != null) {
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
        return ReportGenerateDetailVO.builder()
                .taskNo(task != null ? task.getTaskNo() : null)
                .formFields(formFields)
                .resultFileList(resultFileList)
                .generateStatus(task != null ? task.getStatus() : null)
                .generatedTime(task != null ? task.getUpdateTime() : null)
                .generateErrorMsg(task != null ? task.getErrorMsg() : null)
                .paramSourceReportId(paramSourceReportId)
                .canTerminate(canTerminate(report, meta))
                .build();
    }

    private ReportUploadDetailVO buildUploadDetail(AiProjectReport report) {
        return ReportUploadDetailVO.builder()
                .parseResultJson(report.getParseResultJson())
                .parsedDataJson(report.getParsedDataJson())
                .parseStatus(report.getParseStatus())
                .parseTime(report.getUpdateTime())
                .parseErrorMsg(report.getParseErrorMsg())
                .fileUrl(report.getFileUrl())
                .fileName(report.getFileName())
                .remark(report.getRemark())
                .build();
    }

    private boolean canTerminate(AiProjectReport report, ReportTypeMeta meta) {
        return meta != null && meta.isCanTerminate()
                && ReportStatusEnum.GENERATING.getCode().equals(report.getStatus());
    }

    private boolean canEdit(AiProjectReport report) {
        return ReportStatusEnum.COMPLETED.getCode().equals(report.getStatus())
                || ReportStatusEnum.DRAFT.getCode().equals(report.getStatus());
    }

    private Map<String, Object> parseToMap(Object json) {
        if (json == null) {
            return null;
        }
        if (json instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) json;
            return result;
        }
        String text = String.valueOf(json);
        if (StrUtil.isBlank(text)) {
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

    @Override
    public Long uploadReport(UploadReportReqDTO reqVO) {
        if (ReportTypeEnum.getByCode(reqVO.getReportType()) == null) {
            throw new IllegalArgumentException("非法的报告类型: " + reqVO.getReportType());
        }
        // 1. 创建报告记录：source_type=UPLOAD_PARSE，parse_status=PENDING，status=PENDING_PARSE
        AiProjectReport entity = new AiProjectReport();
        entity.setAiProjectId(reqVO.getAiProjectId());
        entity.setReportType(reqVO.getReportType());
        entity.setSourceType(ReportSourceTypeEnum.UPLOAD_PARSE.getCode());
        entity.setFileName(reqVO.getFileName());
        entity.setFileUrl(reqVO.getFileUrl());
        entity.setFileSuffix(reqVO.getFileSuffix());
        entity.setFileSize(reqVO.getFileSize());
        entity.setRemark(reqVO.getRemark());
        entity.setStatus(ReportStatusEnum.PENDING_PARSE.getCode());
        entity.setParseStatus(ReportParseStatusEnum.PENDING.getCode());
        entity.setIsSelected(false);
        reportMapper.insert(entity);
        Long reportId = entity.getId();
        log.info("[报告上传] 创建报告成功, reportId={}, aiProjectId={}, reportType={}",
                reportId, reqVO.getAiProjectId(), reqVO.getReportType());

        // 2. 调三方解析接口（不写 project_relation）
        ParseSubmitReqDTO submit = ParseSubmitReqDTO.builder()
                .reportId(reportId)
                .reportType(reqVO.getReportType())
                .fileUrl(reqVO.getFileUrl())
                .fileName(reqVO.getFileName())
                .callbackUrl(reportParseConfig.getCallbackUrl())
                .build();
        String taskId = reportParseClient.submitParse(submit);

        // 3. 条件更新解析状态（PENDING -> PARSING / FAILED），幂等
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
            updateWrapper.set(AiProjectReport::getParseStatus, ReportParseStatusEnum.PARSING.getCode())
                    .set(AiProjectReport::getParseTaskId, taskId)
                    .set(AiProjectReport::getParseRequestJson, JsonUtils.toJsonString(requestJson));
            reportMapper.update(null, updateWrapper);
            log.info("[报告上传] 解析任务已提交, reportId={}, taskId={}", reportId, taskId);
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
        // 幂等：仅 PARSING 状态处理，重复回调直接跳过
        if (!ReportParseStatusEnum.PARSING.getCode().equals(report.getParseStatus())) {
            log.warn("[解析回调] 报告不在解析中, 跳过重复回调, reportId={}, parseStatus={}",
                    report.getId(), report.getParseStatus());
            return;
        }

        // 1. 提取结构化结果（提取失败不影响原始 JSON 落库）
        boolean parseSuccess = StrUtil.isBlank(reqVO.getErrorMsg())
                && ReportParseStatusEnum.SUCCESS.getCode().equalsIgnoreCase(reqVO.getParseStatus());
        ParsedDataDTO parsed = null;
        String extractError = null;
        if (parseSuccess && StrUtil.isNotBlank(reqVO.getRawData())) {
            try {
                ReportParseResultHandler handler = reportParseResultHandlerFactory.getHandler(report.getReportType());
                parsed = handler.extract(reqVO.getRawData());
            } catch (Exception e) {
                log.error("[解析回调] 结果提取失败, reportId={}", report.getId(), e);
                extractError = "解析结果提取失败: " + e.getMessage();
            }
        }
        boolean finalSuccess = parseSuccess && parsed != null;

        // 2. 条件更新（幂等）：只有 PARSING 才允许流转，原始 JSON 完整保存
        LambdaUpdateWrapper<AiProjectReport> updateWrapper = Wrappers.lambdaUpdate(AiProjectReport.class)
                .eq(AiProjectReport::getId, report.getId())
                .eq(AiProjectReport::getParseStatus, ReportParseStatusEnum.PARSING.getCode())
                .set(AiProjectReport::getParseResultJson, reqVO.getRawData())
                .set(AiProjectReport::getParseStatus, finalSuccess
                        ? ReportParseStatusEnum.SUCCESS.getCode()
                        : ReportParseStatusEnum.FAILED.getCode())
                .set(AiProjectReport::getStatus, finalSuccess
                        ? ReportStatusEnum.COMPLETED.getCode()
                        : ReportStatusEnum.FAILED.getCode());
        if (finalSuccess) {
            updateWrapper.set(AiProjectReport::getParsedDataJson, JsonUtils.toJsonString(parsed.getParsedData()))
                    .set(AiProjectReport::getTotalCapacityMw, parsed.getTotalCapacityMw())
                    .set(AiProjectReport::getCurrentCapacityMw, parsed.getCurrentCapacityMw())
                    .set(AiProjectReport::getCapitalFinancialRate, parsed.getCapitalFinancialRate())
                    .set(AiProjectReport::getDeclaringUnit, parsed.getDeclaringUnit())
                    .set(AiProjectReport::getParseErrorMsg, null);
        } else {
            String errorMsg = StrUtil.blankToDefault(reqVO.getErrorMsg(),
                    StrUtil.blankToDefault(extractError, "解析失败"));
            updateWrapper.set(AiProjectReport::getParseErrorMsg, StrUtil.sub(errorMsg, 0, 1000));
        }
        int rows = reportMapper.update(null, updateWrapper);
        if (rows == 0) {
            log.warn("[解析回调] 状态流转失败（已被处理或非 PARSING）, reportId={}", report.getId());
            return;
        }
        log.info("[解析回调] 处理完成, reportId={}, 结果={}, 提取关键字段: totalCapacityMw={}, currentCapacityMw={}, capitalFinancialRate={}, declaringUnit={}",
                report.getId(), finalSuccess ? "SUCCESS" : "FAILED",
                finalSuccess ? parsed.getTotalCapacityMw() : null,
                finalSuccess ? parsed.getCurrentCapacityMw() : null,
                finalSuccess ? parsed.getCapitalFinancialRate() : null,
                finalSuccess ? parsed.getDeclaringUnit() : null);
    }

    @Resource
    private CommonReportParamProviderFactory commonReportParamProviderFactory;

    @Override
    public CommonReportParamVO getCommonParams(CommonParamReqVO reqVO) {
        if (reqVO.getAiProjectId() == null || reqVO.getParamSourceReportId() == null) {
            throw new IllegalArgumentException("aiProjectId 与 paramSourceReportId 均不能为空");
        }
        // 1. 查询参数源报告
        AiProjectReport report = reportMapper.selectById(reqVO.getParamSourceReportId());
        if (report == null) {
            throw new IllegalArgumentException("参数源报告不存在, id: " + reqVO.getParamSourceReportId());
        }
        // 2. 校验归属项目与报告类型
        if (!reqVO.getAiProjectId().equals(report.getAiProjectId())) {
            throw new IllegalArgumentException("参数源报告不属于当前项目");
        }
        if (!ReportTypeEnum.FEASIBILITY_STUDY.getCode().equals(report.getReportType())) {
            throw new IllegalArgumentException("参数源必须是可研报告, 当前类型: " + report.getReportType());
        }
        // 3. 按 source_type 路由到唯一 provider（二选一，不合并来源，不做默认参数源）
        ReportSourceTypeEnum sourceType = ReportSourceTypeEnum.getByCode(report.getSourceType());
        CommonReportParamProvider provider = commonReportParamProviderFactory.getProvider(sourceType);
        if (provider == null) {
            throw new IllegalArgumentException("不支持的报告来源: " + report.getSourceType());
        }
        try {
            CommonReportParamVO result = provider.fetch(report);
            log.info("[公共参数] 获取成功, sourceReportId={}, sourceType={}",
                    report.getId(), report.getSourceType());
            return result;
        } catch (Exception e) {
            log.error("[公共参数] 获取失败, sourceReportId={}, sourceType={}",
                    report.getId(), report.getSourceType(), e);
            throw new IllegalArgumentException("获取公共参数失败: " + e.getMessage());
        }
    }

    @Override
    public List<ParamSourceCandidateVO> listParamSourceCandidates(Long aiProjectId) {
        if (aiProjectId == null) {
            throw new IllegalArgumentException("aiProjectId 不能为空");
        }
        List<AiProjectReport> list = reportMapper.selectList(Wrappers.lambdaQuery(AiProjectReport.class)
                .eq(AiProjectReport::getAiProjectId, aiProjectId)
                .eq(AiProjectReport::getReportType, ReportTypeEnum.FEASIBILITY_STUDY.getCode())
                .eq(AiProjectReport::getStatus, ReportStatusEnum.COMPLETED.getCode())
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
            return vo;
        }).collect(Collectors.toList());
    }
}
