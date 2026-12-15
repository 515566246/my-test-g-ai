package com.green.cloud.ai.service.sxreport;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.req.report.SxInitiationReportParamReqVO;
import com.green.cloud.ai.api.dto.req.report.SxMeetingNoticeParamReqVO;
import com.green.cloud.ai.api.dto.req.report.SxRequestDocumentParamReqVO;
import com.green.cloud.ai.api.dto.resp.report.SxReportParamsRespVO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.infrastructure.enums.BidReportDictEnum;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.sxreport.builder.*;
import com.green.cloud.framework.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * SX 报告参数组装服务实现
 * <p>
 * 三种报告的实现：
 * <ul>
 *     <li>请示文件：公共参数算一次，按类型复制 N 份</li>
 *     <li>投审会通知：字段简单，直接组装</li>
 *     <li>立项申请报告：字段最多，调用多个 Builder 组合</li>
 * </ul>
 */
@Slf4j
@Service
public class SxReportParamServiceImpl implements SxReportParamService {

    /** 投资方默认值 */
    private static final String DEFAULT_INVESTOR = "陕西华电新能源发电有限公司";

    /** 流程节点：to新能源公司 */
    private static final String NODE_TO_XIN_ENERGY = "to新能源公司";

    /** 流程节点：to陕西公司 */
    private static final String NODE_TO_SX = "to陕西公司";

    /** 流程节点：to集团 */
    private static final String NODE_TO_GROUP = "to集团";

    /** 报告类型：投审会通知 */
    private static final String REPORT_TYPE_MEETING_NOTICE = "MEETING_NOTICE";

    /** 报告类型：立项申请报告 */
    private static final String REPORT_TYPE_INITIATION = "INITIATION_REPORT";

    @Resource
    private AiProjectService aiProjectService;

    @Resource
    private ReportSxResultApi reportSxResultApi;

    @Resource
    private SxUserContextBuilder userContextBuilder;

    @Resource
    private SxInvestmentFormatter investmentFormatter;

    @Resource
    private SxProjectAddressBuilder projectAddressBuilder;

    @Resource
    private SxProjectBackgroundBuilder projectBackgroundBuilder;

    @Resource
    private SxBoosterStationBuilder boosterStationBuilder;

    @Resource
    private SxRoadBuilder roadBuilder;

    @Resource
    private SxAccessDistanceBuilder accessDistanceBuilder;

    @Resource
    private SxEconomicEvaluationBuilder economicEvaluationBuilder;

    @Resource
    private SxAttachmentCatalogBuilder attachmentCatalogBuilder;

    @Resource
    private AiProjectReportService aiProjectReportService;
    // ==================== 请示文件 ====================

    @Override
    public List<SxReportParamsRespVO> buildRequestDocumentParams(SxRequestDocumentParamReqVO req) {
        AiProject project = loadProject(req.getAiProjectId());
        Map<String, String> fs = loadReportParams(req.getAiProjectReportId());
        Map<String, Object> common = new LinkedHashMap<>();
        common.put(SxReportKey.PROJECT_NAME, fs.get("${project_name}"));
        common.put(SxReportKey.PROJECT_CAPACITY,
                req.getProjectCapacity() != null
                        ? req.getProjectCapacity()
                        : investmentFormatter.divideByTen(fs.get("${projectSelectedDeviceInstallCapacity}")));
        common.put(SxReportKey.TOTAL_INVESTMENT,
                investmentFormatter.formatTotalInvestment(req.getTotalInvestment(),
                        fs.get("${total_investment_in_project}")));
        // 项目地址：平台"省+市+县区+乡镇" + 用户输入追加
        String projectAddress = projectAddressBuilder.buildProvinceCityDistrictTown(project, req.getSiteSelectionContent());
        common.put(SxReportKey.SX_PROJECT_ADDRESS, projectAddress);
        // 项目详细选址：地址段用纯平台"县区+乡镇"，始终由后端模板生成
        String districtTownAddress = projectAddressBuilder.buildDistrictTown(project);
        String detailedAddress = buildDetailedAddress(districtTownAddress, project, fs);
        common.put(SxReportKey.SX_PROJECT_DETAILED_ADDRESS, detailedAddress);
        common.put(SxReportKey.SX_SITE_SELECTION_TYPE, req.getSiteSelectionType());
        common.put(SxReportKey.DISTRICT_SITE_BELONGS, fs.get(SxReportKey.SX_BELONGING_CITY));
        common.put(SxReportKey.SX_BELONGING_CITY, fs.get(SxReportKey.SX_BELONGING_CITY));
        common.put(SxReportKey.SX_DOCKING_DEPARTMENT, req.getDockingDepartment());
        common.put(SxReportKey.SX_GRID_YEAR, req.getGridYear());
        common.put(SxReportKey.SX_INVESTOR,
                isBlank(req.getInvestor()) ? DEFAULT_INVESTOR : req.getInvestor());
        userContextBuilder.fillContact(common);
        if (!isBlank(req.getContactName())) {
            common.put(SxReportKey.SX_CONTACT_NAME, req.getContactName());
        }
        if (!isBlank(req.getContactPhone())) {
            common.put(SxReportKey.SX_CONTACT_PHONE, req.getContactPhone());
        }
        common.put(SxReportKey.SX_SIGN_DATE,
                req.getSignDate() != null
                        ? userContextBuilder.formatCn(req.getSignDate())
                        : userContextBuilder.todayCn());
        List<SxReportParamsRespVO> results = new ArrayList<>();
        if (req.getRequestDocTypes() != null) {
            for (SxRequestDocumentParamReqVO.RequestDocTypeItem item : req.getRequestDocTypes()) {
                Map<String, Object> variant = new LinkedHashMap<>(common);
                variant.put(SxReportKey.SX_REQUEST_DOC_TYPE, item.getType());
                variant.put(SxReportKey.SX_REQUEST_DOC_CONTENT, item.getContent());
                results.add(SxReportParamsRespVO.of(item.getType(), variant, req));
            }
        }
        log.info("[SX报告-请示文件] 组装完成, aiProjectId={}, 变体数量={}",
                req.getAiProjectId(), results.size());
        return results;
    }

    /**
     * 组装"项目详细选址"字符串
     * <p>
     * 模板：{项目地址}。申请用地面积（{用地面积}亩），涉及风机点位{N}个。
     * 依据最新年度（2023年）国土变更调查数据库，土地利用现状情况为农用地（{用地面积}亩）（均为园地）。
     * 经贵局初步核查，该项目选址不涉及生态保护红线，不占用永久基本农田等限制开发的区域。
     *
     * @param projectAddress 项目地址（已含省+市+县区+乡镇）
     * @param project        AI 项目（用于取风机点位数量）
     * @param fs             可研参数
     * @return 组装后的详细选址字符串
     */
    private String buildDetailedAddress(String projectAddress, AiProject project, Map<String, String> fs) {
        String area = sumMu(
                fs.get("${permanent_land_wind_farms}"),
                fs.get("${long_term_leasing_wind_farms}"),
                fs.get("${temporary_lease_wind_farm_land}"));
        int turbineCount = 0;
        if (project.getWindTurbinePoints() == null) {
            log.warn("[SX报告-详细选址] 风电项目风机点位为空, aiProjectId={}", project.getId());
        } else {
            turbineCount = project.getWindTurbinePoints().size();
        }
        return String.format(
                "%s。申请用地面积（%s亩），涉及风机点位%d个。" +
                        "依据最新年度（2023年）国土变更调查数据库，土地利用现状情况为农用地（%s亩）（均为园地）。" +
                        "经贵局初步核查，该项目选址不涉及生态保护红线，不占用永久基本农田等限制开发的区域。",
                projectAddress, area, turbineCount, area);
    }

    // ==================== 投审会通知 ====================

    @Override
    public SxReportParamsRespVO buildMeetingNoticeParams(SxMeetingNoticeParamReqVO req) {
        Map<String, String> fs = loadReportParams(req.getReportProjectId());
        Map<String, Object> p = new LinkedHashMap<>();

        // 1. 项目名称（可研）
        p.put(SxReportKey.PROJECT_NAME, fs.get("${project_name}"));

        // 2. 会议时间（前端）
        p.put(SxReportKey.SX_MEETING_TIME, req.getMeetingTime());

        // 3. 会议地点（前端）
        p.put(SxReportKey.SX_MEETING_LOCATION, req.getMeetingLocation());

        // 4. 项目所属三级公司简称（待定，返回 null）
        p.put(SxReportKey.SX_THIRD_LEVEL_COMPANY, null);

        // 5. 参会人员（前端）
        p.put(SxReportKey.SX_ATTENDEES, req.getAttendees());

        // 6. 联系人名字/电话（当前用户）
        userContextBuilder.fillContact(p);

        // 7. 生成日期（前端，默认当前日期）
        p.put(SxReportKey.SX_GENERATE_DATE,
                req.getGenerateDate() != null
                        ? userContextBuilder.formatCn(req.getGenerateDate())
                        : userContextBuilder.todayCn());

        log.info("[SX报告-投审会通知] 组装完成, aiProjectId={}", req.getAiProjectId());
        return SxReportParamsRespVO.of(REPORT_TYPE_MEETING_NOTICE, p,req);
    }

    // ==================== 立项申请报告 ====================

    @Override
    public SxReportParamsRespVO buildInitiationReportParams(SxInitiationReportParamReqVO req) {
        AiProject project = loadProject(req.getAiProjectId());
        Map<String, String> fs = loadReportParams(req.getReportProjectId());
        Map<String, Object> p = new LinkedHashMap<>();

        // ========== 可研原样取 ==========
        p.put(SxReportKey.PROJECT_NAME, fs.get("${project_name}"));
        p.put(SxReportKey.FIELD_ELEVATION_RANGE, fs.get("${project_field_elevation_range}"));
        p.put(SxReportKey.TOTAL_TURBINE_COUNT, fs.get("${total_turbine_count}"));
        p.put(SxReportKey.RATED_POWER, fs.get("${rated_power}"));
        p.put(SxReportKey.INSTALL_CAPACITY, fs.get("${projectSelectedDeviceInstallCapacity}"));
        p.put(SxReportKey.DISTRICT_SITE_DISTANCE, fs.get("${district_site_distance}"));
        p.put(SxReportKey.HUB_HEIGHT, fs.get("${hub_height}"));
        p.put(SxReportKey.WIND_TOWER_SEAT_NUMBER, countWindTowerSeat(fs.get("${wind_tower_number}")));
        p.put(SxReportKey.YEAR_POWER, fs.get("${projectSelectedDeviceYearPower}"));
        p.put(SxReportKey.FULL_LOAD_HOURS, fs.get("${projectSelectedDeviceFullLoadHours}"));
        p.put(SxReportKey.AVG_WIND_SPEED, fs.get("${hubHeightRevisedAvgWindSpeedDesc}"));
        p.put(SxReportKey.AVG_WIND_POWER, fs.get("${hubHeightRevisedAvgWindPowerDesc}"));

        // ========== 陕西项目（AiProject）取 ==========
        String projectAddress = projectAddressBuilder.buildProvinceCityDistrictTown(project);

        // 项目详细地址（复用请示文件的纯地址，不含用地面积段落）
        p.put(SxReportKey.SX_PROJECT_DETAILED_ADDRESS, projectAddress);
        // 可研占位符 ${project_construction_site}
        p.put("${project_construction_site}", projectAddress);

        // 项目所属市县区 从可研获取 ${project_city_name} + ${district_site_belongs}
        String cityName = fs.get("${project_city_name}");
        String districtName = fs.get("${district_site_belongs}");
        String SX_belonging_region = (cityName == null ? "" : cityName)
                + (districtName == null ? "" : districtName);
        p.put(SxReportKey.SX_BELONGING_REGION, SX_belonging_region);

        // 地垒类型（直接透传 AiProject.horstType，汉字） 如果没有,从获取 ${project_horst_type}，若项目信息也无则返回：待进一步核查
        String SX_horst_type = project.getHorstType(); // 从项目信息获取
        if (StrUtil.isEmpty(SX_horst_type)) {
            SX_horst_type = fs.get("${project_horst_type}"); // 从可研参数获取
            if (StrUtil.isEmpty(SX_horst_type)) {
                SX_horst_type = "待进一步核查";
            }
        }
        p.put(SxReportKey.SX_HORST_TYPE, SX_horst_type);

        // 地貌特征（AiProject.landformFeature） 若无数据，找项目信息{project_landform_type}，若项目信息也无则返回：黄土高原沟壑
        String SX_landform_feature = project.getLandformFeature(); // 从项目信息获取
        if (StrUtil.isEmpty(SX_landform_feature)) {
            SX_landform_feature = fs.get("${project_landform_type}"); // 从可研参数获取
            if (StrUtil.isEmpty(SX_landform_feature)) {
                SX_landform_feature = "黄土高原沟壑";
            }
        }
        p.put(SxReportKey.SX_LANDFORM_FEATURE, SX_landform_feature);

        // 是否涉敏：取项目关联最新的核查信息中的是否涉敏
        // 优先取核查结论文本（verificationConclusion）；无结论但标记涉敏时给涉敏文案；
        // 都无数据时返回默认文案（暂不涉及）。
        String SX_is_sensitive = project.getVerificationConclusion();
        if (StrUtil.isEmpty(SX_is_sensitive)
                && project.getIsSensitive() != null && project.getIsSensitive() == 1) {
            SX_is_sensitive = "本项目拟选场址范围及附近涉及限制项目开发的敏感性因素，需进一步核查。";
        }
        if (StrUtil.isEmpty(SX_is_sensitive)) {
            SX_is_sensitive = "本项目拟选场址范围及附近暂不涉及新版生态红线、环境保护、基本农田、林地禁占区、压覆矿产、文物古迹、军事等限制项目开发的敏感性因素，待进一步核查。";
        }
        // 句末无句号，自动拼接
        if (!SX_is_sensitive.endsWith("。")) {
            SX_is_sensitive = SX_is_sensitive + "。";
        }
        p.put(SxReportKey.SX_IS_SENSITIVE, SX_is_sensitive);

        // ========== 组合逻辑 ==========
        // 项目建设背景（BidReportDictEnum.YEAR_2026 模板）
        p.put(SxReportKey.SX_PROJECT_BACKGROUND,
                projectBackgroundBuilder.build(projectAddress, fs.get("${project_name}")));

        // 接入距离描述（新建/改扩建分支）
        p.put(SxReportKey.SX_ACCESS_DISTANCE_DESC,
                accessDistanceBuilder.build(project, fs));

        // 升压站描述（新建/改扩建分支）
        p.put(SxReportKey.SX_BOOSTER_STATION_DESC, boosterStationBuilder.build(fs));

        // 道路描述（三段非 0 才拼）
        p.put(SxReportKey.SX_ROAD_DESC, roadBuilder.build(fs));

        // 经济评价（可研 ${equity_after_tax_internal_rate} ≥6.5→满足）
        p.put(SxReportKey.SX_ECONOMIC_EVALUATION, economicEvaluationBuilder.build(fs));

        // 取得竞配指标年份/日期（BidReportDictEnum.YEAR_2026）
        p.put(SxReportKey.SX_COMPETITIVE_YEAR, BidReportDictEnum.YEAR_2026.getYear());
        p.put(SxReportKey.SX_COMPETITIVE_DATE, BidReportDictEnum.YEAR_2026.getPublishTime());

        // 公司意见（根据 toNode）
        p.put(SxReportKey.SX_COMPANY_OPINION, resolveCompanyOpinion(req.getToNode()));

        // 具体意见（后端拼，含会议纪要时间）
        p.put(SxReportKey.SX_SPECIFIC_OPINION,
                buildSpecificOpinion(req.getToNode(), req.getAiProjectId()));

        // 前期工作安排（前端 3 个时间拼装）
        p.put(SxReportKey.SX_EARLY_WORK_PLAN, buildEarlyWorkPlan(req));

        // 前期费用计划（前端 2 个金额拼装）
        p.put(SxReportKey.SX_EARLY_COST_PLAN, buildEarlyCostPlan(req));

        // 附件目录（按 toNode 分支）
        p.put(SxReportKey.SX_ATTACHMENT_CATALOG,
                attachmentCatalogBuilder.build(req.getAiProjectId(), req.getToNode(),
                        fs.get("${project_name}")));

        // ========== 待定字段（占位，返回 null） ==========
        // 主要价格 / 投资情况 / 主要财务指标汇总表：依赖主要财务指标汇总表/总概算表解析数据，
        // 业务逻辑未实现，本次保持 null，需单独排期。
        p.put(SxReportKey.SX_MAIN_PRICE, buildMainPrice(fs));
        p.put(SxReportKey.SX_INVESTMENT_SITUATION, buildInvestmentSituation(fs));
        p.put(SxReportKey.SX_FINANCIAL_TABLE, null);

        // ========== 联系人（当前用户） ==========
        userContextBuilder.fillContact(p);

        log.info("[SX报告-立项申请] 组装完成, aiProjectId={}, toNode={}, 参数总数={}",
                req.getAiProjectId(), req.getToNode(), p.size());
        return SxReportParamsRespVO.of(REPORT_TYPE_INITIATION, p, req);
    }

    // ==================== 私有工具方法 ====================

    /**
     * 加载 AI 项目
     *
     * @param aiProjectId AI 项目 ID
     * @return AiProject
     * @throws ServiceException 项目不存在
     */
    private AiProject loadProject(Long aiProjectId) {
        AiProject project = aiProjectService.getAiProject(aiProjectId);
        if (project == null) {
            throw new ServiceException(400,"AI 项目不存在: " + aiProjectId);
        }
        return project;
    }

    /**
     * 拉取可研参数（Feign 调用 report 服务）
     *
     * @param aiProjectReportId 可研项目 ID
     * @return 参数 Map；接口返回 null 时返回空 Map
     */
    private Map<String, String> loadReportParams(Long aiProjectReportId) {
        Map<String, Object> allParam = aiProjectReportService.getAdjustedParams(aiProjectReportId);

        if (allParam == null || allParam.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, Object> e : allParam.entrySet()) {
            String key = e.getKey();
            String value = e.getValue() == null ? null : String.valueOf(e.getValue());
            result.put(key, value);
            // 兼容 Builder 读不带 ${} 的 key：${xxx} → xxx
            if (key != null && key.startsWith("${") && key.endsWith("}")) {
                String plainKey = key.substring(2, key.length() - 1);
                result.putIfAbsent(plainKey, value);
            }
        }
        return result;
    }

    /**
     * 统计测风塔座数
     * <p>
     * 规则：默认为 1；若可研识别了 ${wind_tower_number}，按分隔符统计数量。
     * 分隔符：, ， ; ； 空格
     *
     * @param windTowerNumber 可研 ${wind_tower_number} 原始值
     * @return 座数（至少为 1）
     */
    private int countWindTowerSeat(String windTowerNumber) {
        if (windTowerNumber == null || windTowerNumber.trim().isEmpty()) {
            return 1;
        }
        String[] arr = windTowerNumber.split("[,，;；\\s]+");
        int n = 0;
        for (String s : arr) {
            if (!s.trim().isEmpty()) {
                n++;
            }
        }
        return Math.max(n, 1);
    }

    /**
     * 公司意见映射
     * <ul>
     *     <li>to新能源公司 → "项目公司意见"</li>
     *     <li>to陕西公司 → "新能源公司意见"</li>
     *     <li>其他 → 空字符串</li>
     * </ul>
     *
     * @param toNode 流程节点
     * @return 公司意见
     */
    private String resolveCompanyOpinion(String toNode) {
        if (NODE_TO_XIN_ENERGY.equals(toNode)) {
            return "项目公司意见";
        }
        if (NODE_TO_SX.equals(toNode)) {
            return "新能源公司意见";
        }
        return "";
    }

    /**
     * 具体意见拼装
     * <ul>
     *     <li>to新能源公司 → 固定文案</li>
     *     <li>to陕西公司 → 含会议纪要时间的文案</li>
     *     <li>其他 → 空字符串</li>
     * </ul>
     *
     * @param toNode      流程节点
     * @param aiProjectId AI 项目 ID（用于查询会议纪要时间）
     * @return 具体意见文案
     */
    private String buildSpecificOpinion(String toNode, Long aiProjectId) {
        if (NODE_TO_XIN_ENERGY.equals(toNode)) {
            return "本项目符合集团公司发展战略和新能源公司发展策略，收益率满足集团公司投资收益要求，" +
                    "为加快推进项目建设，推动项目尽早建成投产达效，同意本项目立项，现提请上级公司决策。";
        }
        if (NODE_TO_SX.equals(toNode)) {
            String meetingTime = userContextBuilder.queryMeetingMinutesDate(aiProjectId);
            String timePrefix = (meetingTime == null) ? "" : meetingTime;
            return String.format(
                    "经新能源公司%s总经理办公会审议，认为本项目符合集团公司和陕西公司发展战略，" +
                            "满足集团公司投资收益要求，建议同意本项目前期立项，现提请上级公司进行前期立项。",
                    timePrefix);
        }
        return "";
    }

    /**
     * 前期工作安排拼装
     * <p>
     * 模板：{计划取得项目核准时间}取得项目核准；{计划取得可研审查意见时间}取得可研审查意见；{计划完成投资决策时间}完成项目投资决策。
     *
     * @param req 请求参数
     * @return 拼装后的字符串；三个字段都为空时返回空字符串
     */
    private String buildEarlyWorkPlan(SxInitiationReportParamReqVO req) {
        StringBuilder sb = new StringBuilder();
        if (!isBlank(req.getPlanApprovalTime())) {
            sb.append(req.getPlanApprovalTime()).append("取得项目核准；");
        }
        if (!isBlank(req.getPlanFeasibilityTime())) {
            sb.append(req.getPlanFeasibilityTime()).append("取得可研审查意见；");
        }
        if (!isBlank(req.getPlanInvestmentDecisionTime())) {
            sb.append(req.getPlanInvestmentDecisionTime()).append("完成项目投资决策。");
        }
        return sb.toString();
    }

    /**
     * 前期费用计划拼装
     * <p>
     * 模板：本项目拟申请前期费{拟申请前期费}万元，2026年预计发生前期费约{本年预计发生前期费}万元。
     *
     * @param req 请求参数
     * @return 拼装后的字符串；两个字段都为空时返回空字符串
     */
    private String buildEarlyCostPlan(SxInitiationReportParamReqVO req) {
        if (req.getApplyEarlyCost() == null && req.getThisYearEarlyCost() == null) {
            return "";
        }
        String applyCost = (req.getApplyEarlyCost() == null)
                ? "0" : req.getApplyEarlyCost().stripTrailingZeros().toPlainString();
        String thisYearCost = (req.getThisYearEarlyCost() == null)
                ? "0" : req.getThisYearEarlyCost().stripTrailingZeros().toPlainString();
        return String.format("本项目拟申请前期费%s万元，2026年预计发生前期费约%s万元。",
                applyCost, thisYearCost);
    }

    /**
     * 字符串空判断
     *
     * @param s 字符串
     * @return true 表示 null 或全空白
     */
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
    // @action: replace
// @file: SxReportParamServiceImpl.java
// @package: com.green.cloud.ai.service.sxreport
// @module: green-ai-platform-api
// @anchor: private String extractMu(String raw)
    /**
     * 三个用地面积参数累加，返回总亩数
     * <p>
     * 每个参数先解析"亩"前数字，再 BigDecimal 累加，最后去尾零输出。
     * 例如：
     * <ul>
     *     <li>"28389.12 m²（42.584 亩）" → 42.584</li>
     *     <li>"185328.68 m²（277.993 亩）" → 277.993</li>
     *     <li>"208030.9 m²（312.046 亩）" → 312.046</li>
     *     <li>累加结果 → "632.623"</li>
     * </ul>
     *
     * @param values 原始面积字符串
     * @return 总亩数（字符串，无单位）
     */
    private String sumMu(String... values) {
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (String v : values) {
            java.math.BigDecimal mu = parseMu(v);
            if (mu != null) {
                total = total.add(mu);
            }
        }
        return total.stripTrailingZeros().toPlainString();
    }

    /**
     * 从"208030.9 m²（312.046 亩）"格式中解析亩数
     * <p>
     * 规则：
     * <ul>
     *     <li>优先用正则提取"亩"前面的数字；</li>
     *     <li>没有"亩"字时，尝试当纯数字解析；</li>
     *     <li>无法解析返回 null，由调用方按 0 处理。</li>
     * </ul>
     *
     * @param raw 原始值
     * @return 亩数 BigDecimal；无法解析返回 null
     */
    private java.math.BigDecimal parseMu(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        java.util.regex.Matcher matcher =
                java.util.regex.Pattern.compile("([\\d.]+)\\s*亩").matcher(raw);
        if (matcher.find()) {
            try {
                return new java.math.BigDecimal(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        try {
            return new java.math.BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    // @action: replace
// @file: SxReportParamServiceImpl.java
// @package: com.green.cloud.ai.service.sxreport
// @module: green-ai-platform-api
// @anchor: private String buildMainPrice(Map<String, String> fs)
    /**
     * 组装主要价格描述
     * <p>
     * 数据源：
     * <ul>
     *     <li>风机价格：${wind_turbine_unit_price}（元/kW）</li>
     *     <li>其他费用与送出费用：从 ${financial_indicators_table}（JSON 数组）
     *         按 projectName 中的汉字关键词匹配，取 numerical 作为价格（万元）</li>
     * </ul>
     * 匹配到的项按模板拼接，未匹配到的项不显示。
     * <p>
     * 模板：
     * 按照审查意见，本项目风机价格{风机价格}元/kW（含塔筒含运费）计列，
     * {其他费用}送出线路分摊投资{送出费用}万元。
     *
     * @param fs 可研参数 Map（key 带 ${} 包裹）
     * @return 主要价格描述；风机价格与其他费用都缺失时返回空字符串
     */
    private String buildMainPrice(Map<String, String> fs) {
        if (fs == null || fs.isEmpty()) {
            return "";
        }

        // 1. 风机价格：${wind_turbine_unit_price}
        String windTurbinePrice = fs.get("${wind_turbine_unit_price}");
        if (isBlank(windTurbinePrice)) {
            windTurbinePrice = fs.get("wind_turbine_unit_price");
        }

        // 2. 解析主要财务指标汇总表（JSON 数组）
        Map<String, String> indicatorMap = parseFinancialIndicators(fs.get("${financial_indicators_table}"));

        // 3. 其他费用：按汉字关键词逐个匹配，取 projectName 含关键字的 numerical
        List<String> otherExpenses = new ArrayList<>();
        appendIfMatch(indicatorMap, otherExpenses, "配套产业", "配套产业投资为", "万元");
        appendIfMatch(indicatorMap, otherExpenses, "感知设备", "新能源场站感知设备暂按", "万元");
        appendIfMatch(indicatorMap, otherExpenses, "生产管理平台", "新能源智慧生产管理平台暂按", "万元");

        // 4. 送出费用：按汉字关键词匹配
        String transmissionLine = findIndicator(indicatorMap, "送出");

        // 5. 关键数据都缺失则返回空
        if (isBlank(windTurbinePrice) && otherExpenses.isEmpty() && isBlank(transmissionLine)) {
            return "";
        }

        // 6. 按模板组装
        StringBuilder sb = new StringBuilder();
        if (!isBlank(windTurbinePrice)) {
            sb.append("按照审查意见，本项目风机价格")
                    .append(windTurbinePrice)
                    .append("元/kW（含塔筒含运费）计列，");
        }
        if (!otherExpenses.isEmpty()) {
            sb.append(String.join("，", otherExpenses));
            if (!isBlank(transmissionLine)) {
                sb.append("计列，");
            } else {
                sb.append("计列。");
            }
        }
        if (!isBlank(transmissionLine)) {
            sb.append("送出线路分摊投资").append(transmissionLine).append("万元。");
        }
        String result = sb.toString();
        // 末尾若为逗号（只有风机价格的情况），改为句号
        if (result.endsWith("，")) {
            result = result.substring(0, result.length() - 1) + "。";
        }
        return result;
    }

    /**
     * 解析主要财务指标汇总表 JSON 数组为 projectName → numerical 的 Map
     *
     * @param json JSON 数组字符串
     * @return 按 projectName 索引的数值 Map；解析失败返回空 Map
     */
    private Map<String, String> parseFinancialIndicators(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (isBlank(json)) {
            return map;
        }
        try {
            JSONArray arr = JSONUtil.parseArray(json);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String name = obj.getStr("projectName");
                String value = obj.getStr("numerical");
                if (!isBlank(name) && !isBlank(value)) {
                    map.put(name, value);
                }
            }
        } catch (Exception e) {
            log.warn("[SX-主要价格] 解析 financial_indicators_table 失败", e);
        }
        return map;
    }

    /**
     * 按关键词匹配指标，匹配到则按 prefix + value + suffix 追加到列表
     *
     * @param map     指标 Map（projectName → numerical）
     * @param out     输出列表
     * @param keyword projectName 匹配的关键词
     * @param prefix  前缀文本
     * @param suffix  后缀文本
     */
    private void appendIfMatch(Map<String, String> map, List<String> out,
                               String keyword, String prefix, String suffix) {
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (e.getKey().contains(keyword)) {
                out.add(prefix + e.getValue() + suffix);
                return;
            }
        }
    }

    /**
     * 按关键词匹配指标，返回第一个匹配的 numerical 值
     *
     * @param map     指标 Map（projectName → numerical）
     * @param keyword projectName 匹配的关键词
     * @return 匹配到的数值；未匹配到返回 null
     */
    private String findIndicator(Map<String, String> map, String keyword) {
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (e.getKey().contains(keyword)) {
                return e.getValue();
            }
        }
        return null;
    }

    private String buildInvestmentSituation(Map<String, String> fs) {
        if (fs == null || fs.isEmpty()) {
            return "";
        }

        // 1. 解析工程概算表
        Map<String, String> estimate = parseEngineeringEstimate(fs.get("${engineering_estimate_table}"));
        String staticInvestment = estimate.get("staticInvestment");
        String dynamicInvestment = estimate.get("dynamicInvestment");
        String unitStatic = estimate.get("unitStatic");
        String unitDynamic = estimate.get("unitDynamic");

        // 2. 上网电价（优先可研参数，其次财务指标表）
        String onGridPrice = firstNonBlank(fs,
                "${grid_price}", "${electricity_price}", "${on_grid_electricity_price}",
                "${feed_in_tariff}", "${tariff}", "${on_grid_price}");
        if (isBlank(onGridPrice)) {
            Map<String, String> indicators = parseFinancialIndicators(fs.get("${financial_indicators_table}"));
            onGridPrice = findIndicatorByKeyword(indicators, "上网电价（含增值税）");
            if (isBlank(onGridPrice)) {
                onGridPrice = findIndicatorByKeyword(indicators, "上网电价");
            }
            if (isBlank(onGridPrice)) {
                onGridPrice = findIndicatorByKeyword(indicators, "经营期平均电价");
            }
        }
        if (!isBlank(onGridPrice) && !onGridPrice.contains("元/kWh")) {
            onGridPrice = onGridPrice + "元/kWh";
        }

        // 3. 长期贷款利率、资本金占比（去 % 号，模板中已有 %）
        String loanRate = firstNonBlank(fs, "${long_term_loan_rate}", "${long_term_interest_rate}");
        loanRate = stripPercent(loanRate);
        String fundingRatio = firstNonBlank(fs, "${project_funding_ratio}", "${capital_ratio}");
        fundingRatio = stripPercent(fundingRatio);

        // 4. 年等效满负荷小时（优先限电后小时数）
        String fullLoadHours = firstNonBlank(fs,
                "${full_load_hours_after_curtailment}",
                "${curtailment_full_load_hours}",
                "${projectSelectedDeviceFullLoadHours}");
        if (isBlank(fullLoadHours)) {
            fullLoadHours = "";
        }

        // 5. 资本金内部收益率（优先 ${equity_after_tax_internal_rate}，空则从财务指标表取）
        String irr = firstNonBlank(fs, "${equity_after_tax_internal_rate}", "${project_capital_irr}");
        if (isBlank(irr)) {
            Map<String, String> indicators = parseFinancialIndicators(fs.get("${financial_indicators_table}"));
            irr = findIndicatorByKeyword(indicators, "资本金财务内部收益率");
        }
        String satisfied = "";
        if (!isBlank(irr)) {
            try {
                java.math.BigDecimal rate = new java.math.BigDecimal(irr.trim());
                satisfied = rate.compareTo(new java.math.BigDecimal("6.5")) >= 0 ? "满足" : "不满足";
            } catch (NumberFormatException e) {
                log.warn("[SX-投资情况] 内部收益率无法解析: {}", irr);
            }
        }

        // 6. 限电率（${限电描述}）
        String curtailmentDesc = fs.get("${限电描述}");
        String curtailmentPart = "";
        if (!isBlank(curtailmentDesc)) {
            String text = curtailmentDesc.trim();
            if (text.startsWith("根据接入系统批复")) {
                curtailmentPart = text;
            } else {
                String value = text;
                if (!value.endsWith("%")) {
                    value = value + "%";
                }
                curtailmentPart = "根据接入系统批复，本项目弃电率为" + value + "。";
            }
            if (!curtailmentPart.endsWith("。")) {
                curtailmentPart = curtailmentPart + "。";
            }
        }

        // 7. 投资描述（当前检测不到"不含送出"数据，走检测不出的模板）
        String investmentDesc = "";
        if (!isBlank(staticInvestment) || !isBlank(dynamicInvestment)) {
            investmentDesc = String.format(
                    "本工程可研概算静态投资%s万元，单位静态投资%s元/kW；工程动态投资%s万元，单位动态投资%s元/kW",
                    nullToEmpty(staticInvestment), nullToEmpty(unitStatic),
                    nullToEmpty(dynamicInvestment), nullToEmpty(unitDynamic));
        }

        // 8. 组装完整模板
        StringBuilder sb = new StringBuilder();
        if (!isBlank(curtailmentPart)) {
            sb.append(curtailmentPart);
        }
        sb.append("根据陕西省现行电价政策和中长期市场交易情况，并参照陕西省")
          .append(java.time.LocalDate.now().getYear())
          .append("年增量新能源项目机制电价竞价结果，本项目上网电价按照")
          .append(nullToEmpty(onGridPrice))
          .append("，长期贷款利率")
          .append(nullToEmpty(loanRate))
          .append("%，资本金占比")
          .append(nullToEmpty(fundingRatio))
          .append("%、年等效满负荷利用小时数")
          .append(nullToEmpty(fullLoadHours))
          .append("h等边界条件测算，");
        if (!isBlank(investmentDesc)) {
            sb.append(investmentDesc).append("，");
        }
        sb.append("项目资金内部收益率为")
          .append(nullToEmpty(irr))
          .append("%，")
          .append(nullToEmpty(satisfied))
          .append("集团公司投资收益要求。");

        return sb.toString();
    }

    /**
     * 解析工程概算表，提取静态投资、动态投资、单位千瓦静态投资、单位千瓦动态投资
     *
     * @param json 工程概算表 JSON 二维数组
     * @return 提取结果 Map
     */
    private Map<String, String> parseEngineeringEstimate(String json) {
        Map<String, String> result = new HashMap<>();
        if (isBlank(json)) {
            return result;
        }
        try {
            cn.hutool.json.JSONArray arr = cn.hutool.json.JSONUtil.parseArray(json);
            for (int i = 0; i < arr.size(); i++) {
                cn.hutool.json.JSONArray row = arr.getJSONArray(i);
                if (row == null || row.size() < 6) {
                    continue;
                }
                String name = row.getStr(1);
                String total = row.getStr(5);
                if (isBlank(name) || isBlank(total)) {
                    continue;
                }
                String n = name.trim();
                if (n.contains("工程静态投资")) {
                    result.put("staticInvestment", total.trim());
                } else if (n.contains("工程动态投资") || n.contains("工程总投资合计")) {
                    result.put("dynamicInvestment", total.trim());
                } else if (n.contains("单位千瓦静态投资")) {
                    result.put("unitStatic", total.trim());
                } else if (n.contains("单位千瓦动态投资")) {
                    result.put("unitDynamic", total.trim());
                }
            }
        } catch (Exception e) {
            log.warn("[SX-投资情况] 解析工程概算表失败", e);
        }
        return result;
    }

    /**
     * 按关键词从财务指标 Map 中查找第一个匹配的值
     */
    private String findIndicatorByKeyword(Map<String, String> indicators, String keyword) {
        if (indicators == null) {
            return null;
        }
        for (Map.Entry<String, String> e : indicators.entrySet()) {
            if (e.getKey().contains(keyword)) {
                return e.getValue();
            }
        }
        return null;
    }

    /**
     * 取多个 key 中第一个非空值
     */
    private String firstNonBlank(Map<String, String> fs, String... keys) {
        if (fs == null || keys == null) {
            return null;
        }
        for (String k : keys) {
            String v = fs.get(k);
            if (!isBlank(v)) {
                return v;
            }
        }
        return null;
    }

    /**
     * 去掉字符串末尾的 % 号
     */
    private String stripPercent(String s) {
        if (isBlank(s)) {
            return s;
        }
        return s.trim().replace("%", "");
    }

    /**
     * null 转空字符串
     */
    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}