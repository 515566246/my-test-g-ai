package com.green.cloud.ai.service.param.process;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.ai.mapper.AiProjectReportMapper;
import com.green.cloud.ai.service.param.combine.CombineContext;
import com.green.cloud.ai.service.param.combine.ParamCombiner;
import com.green.cloud.ai.service.param.split.ParamSplitter;
import com.green.cloud.ai.service.param.split.ParamSplitterFactory;
import com.green.cloud.framework.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 报告参数处理统一入口实现
 * <p>
 * 职责：
 * 1. 系统生成场景同步完成：拆分（一次）+ 组合（共用）
 * 2. 上传解析场景解析完成：组合（共用）
 * 3. 用户编辑：先合并编辑值，再触发组合
 * <p>
 * 数据落库：
 * - parse_result_json：账本，平铺追加（原始参数 + 拆分 + 组合 + 编辑 + _meta）
 * - parsed_data_json：业务视图，平铺 K-V（不含 _meta），下游唯一读取点
 */
@Slf4j
@Service
public class ReportParamProcessServiceImpl implements ReportParamProcessService {

    private static final String META_KEY = "_meta";
    private static final String META_VERSION = "version";
    private static final String META_LAST_TRIGGER = "lastTrigger";
    private static final String META_LAST_TIME = "lastTime";
    private static final String META_SPLIT_DONE = "splitDone";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private AiProjectReportMapper reportMapper;

    @Resource
    private ParamSplitterFactory paramSplitterFactory;

    @Resource
    private ParamCombiner paramCombiner;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void process(Long reportId, ProcessTrigger trigger) {
        AiProjectReport report = loadReport(reportId);
        Map<String, Object> ledger = parseJsonMap(report.getParseResultJson());

        boolean splitDone = isSplitDone(ledger);
        String sourceType = report.getSourceType();
        String reportType = report.getReportType();

        // 1. 拆分：仅系统生成 + 首次 SYNC_COMPLETE
        if (trigger == ProcessTrigger.SYNC_COMPLETE
                && ReportSourceTypeEnum.SYSTEM_GENERATE.getCode().equals(sourceType)
                && !splitDone) {
            ParamSplitter splitter = paramSplitterFactory.getSplitter(reportType);
            if (splitter != null) {
                Map<String, Object> splitResult = splitter.split(ledger);
                if (splitResult != null && !splitResult.isEmpty()) {
                    ledger.putAll(splitResult);
                    log.info("[参数处理] 拆分完成, reportId={}, reportType={}, 新增 {} 个 key: {}",
                            reportId, reportType, splitResult.size(), splitResult.keySet());
                }
            }
            splitDone = true;
        }

        // 2. 组合：两场景共用
        CombineContext context = CombineContext.builder()
                .reportId(reportId)
                .reportType(reportType)
                .sourceType(sourceType)
                .trigger(trigger)
                .build();
        Map<String, Object> combined = paramCombiner.combine(ledger, context);
        if (!combined.isEmpty()) {
            ledger.putAll(combined);
            log.info("[参数处理] 组合完成, reportId={}, trigger={}, 新增 {} 个 key: {}",
                    reportId, trigger, combined.size(), combined.keySet());
        }

        // 3. 写 _meta（版本 + 触发点 + 时间）
        writeMeta(ledger, trigger, splitDone);

        // 4. parse_result_json 回写（平铺）
        report.setParseResultJson(JSONUtil.toJsonStr(ledger));

        // 5. parsed_data_json = 业务视图（去掉 _meta）
        Map<String, Object> effective = new LinkedHashMap<>(ledger);
        effective.remove(META_KEY);
        report.setParseResultJson(JSONUtil.toJsonStr(effective));

        reportMapper.updateById(report);

        log.info("[参数处理] 完成, reportId={}, trigger={}, 业务参数总数={}",
                reportId, trigger, effective.size());
    }

    @Override
    public Map<String, Object> getEffectiveParams(Long reportId) {
        AiProjectReport report = loadReport(reportId);
        Map<String, Object> parsed = parseJsonMap(report.getParseResultJson());
        if (!parsed.isEmpty()) {
            return parsed;
        }
        // 兜底：parsed_data_json 为空，触发一次 GENERATE_BEFORE
        log.warn("[参数处理] parsed_data_json 为空，兜底触发 GENERATE_BEFORE, reportId={}", reportId);
        process(reportId, ProcessTrigger.GENERATE_BEFORE);
        AiProjectReport refreshed = loadReport(reportId);
        return parseJsonMap(refreshed.getParseResultJson());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editSmallParams(Long reportId, Map<String, Object> editedKv) {
        if (editedKv == null || editedKv.isEmpty()) {
            return;
        }
        AiProjectReport report = loadReport(reportId);
        Map<String, Object> ledger = parseJsonMap(report.getParseResultJson());
        ledger.putAll(editedKv);
        report.setParseResultJson(JSONUtil.toJsonStr(ledger));
        reportMapper.updateById(report);
        log.info("[参数处理] 用户编辑已合并, reportId={}, 编辑 {} 个 key: {}",
                reportId, editedKv.size(), editedKv.keySet());

        // 编辑后触发重新组合
        process(reportId, ProcessTrigger.USER_EDIT);
    }

    private AiProjectReport loadReport(Long reportId) {
        if (reportId == null) {
            throw new ServiceException(400, "报告ID不能为空");
        }
        AiProjectReport report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new ServiceException(404, "报告不存在: " + reportId);
        }
        return report;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseJsonMap(String json) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (StrUtil.isBlank(json)) {
            return result;
        }
        try {
            result.putAll(JSONUtil.parseObj(json));
        } catch (Exception e) {
            log.warn("[参数处理] JSON 解析失败, 内容预览: {}", StrUtil.sub(json, 0, 200), e);
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private boolean isSplitDone(Map<String, Object> ledger) {
        Object metaObj = ledger.get(META_KEY);
        if (!(metaObj instanceof Map)) {
            return false;
        }
        Object flag = ((Map<String, Object>) metaObj).get(META_SPLIT_DONE);
        return Boolean.TRUE.equals(flag);
    }

    @SuppressWarnings("unchecked")
    private void writeMeta(Map<String, Object> ledger, ProcessTrigger trigger, boolean splitDone) {
        Map<String, Object> meta = new LinkedHashMap<>();
        Object existMeta = ledger.get(META_KEY);
        int nextVersion = 1;
        if (existMeta instanceof Map) {
            Map<String, Object> old = (Map<String, Object>) existMeta;
            Object versionObj = old.get(META_VERSION);
            if (versionObj instanceof Number) {
                nextVersion = ((Number) versionObj).intValue() + 1;
            }
        }
        meta.put(META_VERSION, nextVersion);
        meta.put(META_LAST_TRIGGER, trigger.name());
        meta.put(META_LAST_TIME, LocalDateTime.now().format(TIME_FORMATTER));
        meta.put(META_SPLIT_DONE, splitDone);
        ledger.put(META_KEY, meta);
    }
}