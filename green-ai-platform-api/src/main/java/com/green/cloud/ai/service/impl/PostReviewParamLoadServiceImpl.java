package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.controller.dto.PostReviewParamContext;
import com.green.cloud.ai.controller.dto.PostReviewParamReq;
import com.green.cloud.ai.entity.*;
import com.green.cloud.ai.enums.PostReviewFileEnum;
import com.green.cloud.ai.mapper.AiProjectReportMapper;
import com.green.cloud.ai.service.*;
import com.green.cloud.ai.service.postReport.PostReportDeviceProcessDataService;
import com.green.cloud.ai.service.postReport.support.FullYearTruncator;
import com.green.cloud.ai.service.sxreport.PostReviewParamLoadService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.product.basic.api.device.DeviceApi;
import com.green.cloud.product.basic.api.device.dto.resp.DeviceInfoRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 后评价参数上下文加载服务实现。
 * <p>第一阶段：解析入参 → 加载各业务表 → 计算完整年区间。
 * <p>本实现不做任何参数计算。
 */
@Slf4j
@Service
public class PostReviewParamLoadServiceImpl implements PostReviewParamLoadService {

    @Resource
    private AiProjectService aiProjectService;

    @Resource
    private AiProjectReportService aiProjectReportService;

    @Resource
    private PostReviewService postReviewService;

    @Resource
    private PostReportDeviceProcessDataService postReportDeviceProcessDataService;

    @Resource
    private AiProjectFileService aiProjectFileService;

    @Resource
    private ProjectRelationService projectRelationService;

    @Resource
    private DeviceApi deviceApi;

    @Resource
    private AiProjectReportMapper aiProjectReportMapper;

    @Override
    public PostReviewParamContext loadContext(PostReviewParamReq req) {
        if (req == null) {
            throw new ServiceException(400, "参数入参不能为空");
        }

        PostReviewParamContext ctx = new PostReviewParamContext();

        // 1. 解析 aiProjectId / aiReportId / postReviewId / reportProjectId
        resolveIds(req, ctx);
        log.info("[参数上下文] ID 解析完成: aiProjectId={}, aiReportId={}, postReviewId={}, reportProjectId={}",
                ctx.getAiProjectId(), ctx.getAiReportId(), ctx.getPostReviewId(), ctx.getReportProjectId());

        // 2. 加载陕西项目
        AiProject aiProject = aiProjectService.getAiProject(ctx.getAiProjectId());
        if (aiProject == null) {
            throw new ServiceException(400, "AI项目不存在: " + ctx.getAiProjectId());
        }
        ctx.setAiProject(aiProject);

        // 3. 加载可研报告 + 可研参数
        loadReportData(ctx);

        // 4. 加载后评价数据（主表 + 4 张业务表）
        if (ctx.getPostReviewId() != null) {
            loadPostReviewData(ctx);
        }

        // 5. 加载机型库
        loadDeviceInfo(ctx);

        // 6. 加载支持性文件
        loadSupportFiles(ctx);

        // 7. 完整年区间（由场区月发电量 statMonth 推出，供 step2/step5 与后续参数使用）
        resolveFullYearRange(ctx);

        return ctx;
    }

    /**
     * 解析各 ID。
     * <p>优先级：
     * <ol>
     *     <li>aiReportId 直接给 → 用</li>
     *     <li>postReviewId → ai_project_report.post_review_id 反查</li>
     *     <li>reportProjectId（无 aiProjectId）→ ProjectRelation → aiProjectId</li>
     *     <li>aiProjectId + reportProjectId → ProjectRelation → aiReportId</li>
     *     <li>aiProjectId 单独 → 找定稿可研</li>
     *     <li>反向由 aiReport 反查 postReviewId</li>
     * </ol>
     */
    private void resolveIds(PostReviewParamReq req, PostReviewParamContext ctx) {
        Long aiProjectId = req.getAiProjectId();
        Long aiReportId = req.getAiReportId();
        Long postReviewId = req.getPostReviewId();
        Long reportProjectId = req.getReportProjectId();

        AiProjectReport aiReport = null;

        // 1. aiReportId 直接给 → 用
        if (aiReportId != null) {
            aiReport = aiProjectReportService.getReport(aiReportId);
            if (aiReport == null) {
                throw new ServiceException(400, "可研报告不存在: " + aiReportId);
            }
            if (aiProjectId == null) {
                aiProjectId = aiReport.getAiProjectId();
            }
        }

        // 2. postReviewId → ai_project_report.post_review_id 反查
        if (aiReport == null && postReviewId != null) {
            aiReport = aiProjectReportMapper.selectOne(
                    Wrappers.lambdaQuery(AiProjectReport.class)
                            .eq(AiProjectReport::getPostReviewId, postReviewId)
                            .last("LIMIT 1"));
            if (aiReport != null) {
                aiReportId = aiReport.getId();
                if (aiProjectId == null) {
                    aiProjectId = aiReport.getAiProjectId();
                }
            }
        }

        // 3. reportProjectId 给了但 aiProjectId 未给 → ProjectRelation 反查
        if (aiProjectId == null && reportProjectId != null) {
            ProjectRelationRespDTO relation = projectRelationService.getByReportProjectId(reportProjectId);
            if (relation != null && relation.getAiProjectId() != null) {
                aiProjectId = relation.getAiProjectId();
            }
        }

        // 4. aiProjectId + reportProjectId → ProjectRelation → ai_project_report
        if (aiReport == null && aiProjectId != null && reportProjectId != null) {
            ProjectRelation relation = projectRelationService.getReviewProjectByParams(
                    aiProjectId, reportProjectId, null);
            if (relation != null) {
                aiReport = aiProjectReportMapper.selectOne(
                        Wrappers.lambdaQuery(AiProjectReport.class)
                                .eq(AiProjectReport::getProjectRelationId, relation.getId())
                                .last("LIMIT 1"));
                if (aiReport != null) {
                    aiReportId = aiReport.getId();
                }
            }
        }

        // 5. aiProjectId 单独 → 找定稿可研
        if (aiReport == null && aiProjectId != null) {
            aiReport = aiProjectReportService.getFinalizedFeasibilityReport(aiProjectId);
            if (aiReport != null) {
                aiReportId = aiReport.getId();
            }
        }

        // 6. 由 aiReport 反查 postReviewId
        if (postReviewId == null && aiReport != null && aiReport.getPostReviewId() != null) {
            postReviewId = aiReport.getPostReviewId();
        }

        if (aiProjectId == null) {
            throw new ServiceException(400,
                    "无法解析 aiProjectId，请传入 aiReportId / aiProjectId / postReviewId / reportProjectId 中至少一个有效参数");
        }

        ctx.setAiProjectId(aiProjectId)
                .setAiReportId(aiReportId)
                .setAiReport(aiReport)
                .setPostReviewId(postReviewId)
                .setReportProjectId(reportProjectId);
    }

    /**
     * 加载可研报告 + 解析参数。
     */
    private void loadReportData(PostReviewParamContext ctx) {
        if (ctx.getAiReport() != null) {
            // 已经解析时加载过，走这里可能重复走 getAdjustedParams，兼容处理
            Map<String, Object> adjusted = aiProjectReportService.getAdjustedParams(ctx.getAiReport().getId());
            ctx.setReportParams(toStringMap(adjusted));
            return;
        }
        // aiReport 未解析时，如果 aiProjectId 存在则尝试找定稿可研
        if (ctx.getAiReportId() != null) {
            AiProjectReport report = aiProjectReportService.getReport(ctx.getAiReportId());
            ctx.setAiReport(report);
            if (report != null) {
                Map<String, Object> adjusted = aiProjectReportService.getAdjustedParams(report.getId());
                ctx.setReportParams(toStringMap(adjusted));
            }
        }
    }

    /**
     * 加载后评价数据。
     */
    private void loadPostReviewData(PostReviewParamContext ctx) {
        Long pid = ctx.getPostReviewId();

        // 主表
        PostReview postReview = postReviewService.getPostReview(pid);
        ctx.setPostReview(postReview);

        // 设备列表（坐标表，fileType=3）
        ctx.setDevices(extractList(
                postReviewService.listFileDataByType(pid, PostReviewFileEnum.SCADA_DEVICE_COORDINATE_MAPPING.getCode()),
                PostReviewDevice.class));

        // SCADA 数据（fileType=4）
        ctx.setScadaDataList(extractList(
                postReviewService.listFileDataByType(pid, PostReviewFileEnum.DEVICE_SCADA_WIND_SPEED_POWER_DATA.getCode()),
                PostReviewDeviceScadaData.class));

        // 场区月发电量（fileType=2）
        ctx.setMonthlyPowerList(extractList(
                postReviewService.listFileDataByType(pid, PostReviewFileEnum.SITE_MONTHLY_POWER_GENERATION.getCode()),
                PostReviewMonthlyPowerGeneration.class));

        // 竣工结算总表（fileType=1）—— 用于建设运营情况的造价控制
        ctx.setCompletionSettlementReportList(extractList(
                postReviewService.listFileDataByType(pid, PostReviewFileEnum.COMPLETION_SETTLEMENT_REPORT.getCode()),
                PostReviewCompletionSettlementReport.class));

        // 项目资金投入对比（fileType=5）—— 用于项目资金投入对比表
        ctx.setInvestmentComparisonList(extractList(
                postReviewService.listFileDataByType(pid, PostReviewFileEnum.PROJECT_INVESTMENT_COMPARISON.getCode()),
                PostReviewInvestmentComparison.class));

        // 贷款合同明细（fileType=10）—— 用于实际贷款合同明细表
        ctx.setLoanInfoList(extractList(
                postReviewService.listFileDataByType(pid, PostReviewFileEnum.LOAN_INFO.getCode()),
                PostReviewLoanInfo.class));

        // 主要经营数据（fileType=6）—— 用于项目主要经济指标对比表
        ctx.setMainOperationDataList(extractList(
                postReviewService.listFileDataByType(pid, PostReviewFileEnum.MAIN_OPERATION_DATA.getCode()),
                PostReviewMainOperationData.class));

        // 过程数据
        ctx.setProcessDataList(postReportDeviceProcessDataService.listByReview(pid));

        log.info("[参数上下文] 后评价数据加载: postReviewId={}, 设备数={}, SCADA条数={}, 月发电量条数={}, 竣工结算条数={}, 投资对比条数={}, 贷款合同条数={}, 主要经营条数={}, 过程数据条数={}",
                pid,
                ctx.getDevices() == null ? 0 : ctx.getDevices().size(),
                ctx.getScadaDataList() == null ? 0 : ctx.getScadaDataList().size(),
                ctx.getMonthlyPowerList() == null ? 0 : ctx.getMonthlyPowerList().size(),
                ctx.getCompletionSettlementReportList() == null ? 0 : ctx.getCompletionSettlementReportList().size(),
                ctx.getInvestmentComparisonList() == null ? 0 : ctx.getInvestmentComparisonList().size(),
                ctx.getLoanInfoList() == null ? 0 : ctx.getLoanInfoList().size(),
                ctx.getMainOperationDataList() == null ? 0 : ctx.getMainOperationDataList().size(),
                ctx.getProcessDataList() == null ? 0 : ctx.getProcessDataList().size());
    }

    /**
     * 加载机型库信息（按 post_review.device_code 查询）。
     */
    private void loadDeviceInfo(PostReviewParamContext ctx) {
        String deviceCode = ctx.getPostReview() == null ? null : ctx.getPostReview().getDeviceCode();
        if (StrUtil.isBlank(deviceCode)) {
            log.warn("[参数上下文] post_review.device_code 为空，跳过机型库查询");
            return;
        }
        try {
            DeviceInfoRespDTO info = deviceApi.getByDeviceCode(deviceCode).getCheckedData();
            ctx.setDeviceInfo(info);
        } catch (Exception e) {
            log.warn("[参数上下文] 查询机型库失败, deviceCode={}", deviceCode, e);
        }
    }

    /**
     * 加载支持性文件（按 fileTypeTag 索引，重复 key 后到覆盖）。
     */
    private void loadSupportFiles(PostReviewParamContext ctx) {
        try {
            List<AiProjectFileRespDTO> list = aiProjectFileService
                    .getListByProjectIdAndStage(ctx.getAiProjectId(), null);
            if (CollUtil.isEmpty(list)) {
                ctx.setSupportFileMap(Collections.emptyMap());
                return;
            }
            Map<String, AiProjectFileRespDTO> map = new LinkedHashMap<>();
            for (AiProjectFileRespDTO f : list) {
                if (f != null && StrUtil.isNotBlank(f.getFileTypeTag())) {
                    map.put(f.getFileTypeTag(), f);
                }
            }
            ctx.setSupportFileMap(map);
            log.info("[参数上下文] 支持性文件加载: aiProjectId={}, 文件类型数={}",
                    ctx.getAiProjectId(), map.size());
        } catch (Exception e) {
            log.warn("[参数上下文] 查询支持性文件失败, aiProjectId={}", ctx.getAiProjectId(), e);
            ctx.setSupportFileMap(Collections.emptyMap());
        }
    }

    /**
     * 完整年区间：由 post_review_monthly_power_generation.stat_month 的 min/max
     * 沿用 FullYearTruncator 算法推出。
     */
    private void resolveFullYearRange(PostReviewParamContext ctx) {
        List<PostReviewMonthlyPowerGeneration> monthlyList = ctx.getMonthlyPowerList();
        if (CollUtil.isEmpty(monthlyList)) {
            log.warn("[参数上下文] 场区月发电量为空，跳过完整年区间计算, postReviewId={}", ctx.getPostReviewId());
            return;
        }
        LocalDateTime minTime = monthlyList.stream()
                .map(PostReviewMonthlyPowerGeneration::getStatMonth)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .map(LocalDate::atStartOfDay)
                .orElse(null);
        LocalDateTime maxTime = monthlyList.stream()
                .map(PostReviewMonthlyPowerGeneration::getStatMonth)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .map(LocalDate::atStartOfDay)
                .orElse(null);
        if (minTime == null || maxTime == null) {
            log.warn("[参数上下文] 月发电量 statMonth 全部为空，跳过完整年区间计算, postReviewId={}",
                    ctx.getPostReviewId());
            return;
        }
        FullYearTruncator.Range range = FullYearTruncator.truncate(minTime, maxTime);
        ctx.setFullYearStart(range.getStart());
        ctx.setFullYearEnd(range.getEnd());
        log.info("[参数上下文] 完整年区间计算完成: statMonth范围=[{}, {}], 完整年=[{}, {}]",
                minTime, maxTime, range.getStart(), range.getEnd());
    }

    /**
     * List&lt;Object&gt; → List&lt;T&gt;，过滤类型不匹配的元素。
     */
    private <T> List<T> extractList(List<Object> src, Class<T> clazz) {
        if (src == null || src.isEmpty()) {
            return Collections.emptyList();
        }
        return src.stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .collect(Collectors.toList());
    }

    /**
     * Map&lt;String, Object&gt; → Map&lt;String, String&gt;，
     * 双 key 索引：原 key 与去 ${} 后的 plain key 都存入。
     */
    private Map<String, String> toStringMap(Map<String, Object> src) {
        if (src == null || src.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : src.entrySet()) {
            String key = e.getKey();
            String value = e.getValue() == null ? null : String.valueOf(e.getValue());
            result.put(key, value);
            if (key != null && key.startsWith("${") && key.endsWith("}")) {
                String plain = key.substring(2, key.length() - 1);
                result.putIfAbsent(plain, value);
            }
        }
        return result;
    }
}