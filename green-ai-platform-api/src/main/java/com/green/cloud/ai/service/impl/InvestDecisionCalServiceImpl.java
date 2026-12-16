package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.api.dto.req.InvestDecisionCalReqDto;
import com.green.cloud.ai.api.dto.req.ai.FileContent;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.enums.ProjectStageFileEnum;
import com.green.cloud.ai.mapper.AiProjectReportMapper;
import com.green.cloud.ai.service.*;
import com.green.cloud.ai.service.sxreport.SxUserContextBuilder;
import com.green.cloud.framework.security.core.dto.AdminUserRespDTO;
import com.green.cloud.framework.security.core.dto.LoginUser;
import com.green.cloud.framework.security.core.util.SecurityFrameworkUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
@Slf4j
@Service
public class InvestDecisionCalServiceImpl implements InvestDecisionCalService {
    @Autowired
    private AiProjectService aiProjectService;
    @Autowired
    private AiProjectFileService aiProjectFileService;
    @Resource
    private ReportSxResultApi reportSxResultApi;
    @Resource
    private SxUserContextBuilder userContextBuilder;

    @Resource
    private AiProjectReportMapper aiProjectReportMapper;


    @Override
    public Map<String, Object> calcInvestDecision(InvestDecisionCalReqDto params) {
        String nickname = params.getNickname();
        String mobile = params.getMobile();

        Map<String, Object> resultMap = new HashMap<>();
        Long aiProjectId = params.getAiProjectId();
        Long fsProjectId = params.getFsProjectId();

        String toNode = params.getToNode();
        String companyName = params.getCompanyName();//默认用户的公司名称
        AiProject aiProject = aiProjectService.getAiProject(aiProjectId);

        // 获取项目关联的所有支持性文件（判空处理）
        List<AiProjectFileRespDTO> listProjectFileResp =
                Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(
                                aiProjectId, ProjectStageFileEnum.INVESTMENT_DECISION_MATERIALS.getCode()))
                        .orElse(Collections.emptyList());

        // 取已取得的支持性文件（已上传且已识别），按取得时间由早到晚排序
        List<AiProjectFileRespDTO> supDocs = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)
                .sorted(Comparator.comparing(
                        f -> f.getRecognitionContent().getObtainDate(),
                        Comparator.nullsLast(Comparator.naturalOrder()))).toList();

        //获取报告参数
        Map<String, String> reportParams = reportSxResultApi.listReportParamResult(fsProjectId).getCheckedData();

        // 用户填写的请示公司（可编辑）
        String requestCompanyId = params.getRequestCompanyId();
        String requestCompanyName = params.getRequestCompanyName();

        if ("to新能源公司".equals(toNode)) {
            //todo  新能源公司 → 默认取项目公司的上级公司（动态）--跟公司id，获取上级公司
            //requestCompany = getParentCompanyOfProject(requestCompanyId);
        } else if ("to陕西公司".equals(toNode)) {
            // 陕西公司 → 默认华电陕西能源有限公司（固定）
            requestCompanyName = "华电陕西能源有限公司";
        }

        String companyOpinion = getCompanyOpinion(toNode);
        resultMap.put("${companyOpinion}", companyOpinion);//${公司意见}
        resultMap.put("${requestCompanyName}", requestCompanyName);//${请示公司}

        resultMap.put("${companyName}", companyName);//${申请公司名称}
        // ${项目地址} | ${projAddr}
        resultMap.put("${projAddr}", aiProject.getAddress());
        // ${联系人信息} | ${contact}
        resultMap.put("${contact}", nickname+" "+mobile);

        // ${前期工作进展} | ${preProg}
        String preProg = buildPreProgDesc(reportParams, listProjectFileResp);
        resultMap.put("${preProg}", preProg);

        // ${资金来源} | ${fundSrc}
        String fundSrc = buildFundSourceDesc(reportParams, listProjectFileResp);
        resultMap.put("${fundSrc}", fundSrc);

        // 项目概况中复用的可研参数，按模板占位符原值返回
        putOverviewParams(resultMap, reportParams, aiProject);

        // ${经济评价} | ${equityIrrOpinion}：插在“根据项目主要财务指标汇总表，”后面，是一句话
        resultMap.put("${equityIrrOpinion}", buildEquityIrrOpinion(reportParams));

        // ${环保水保} | ${envCons}
        String envCons = buildEnvConsDesc(listProjectFileResp);
        resultMap.put("${envCons}", envCons);

        //${支持性文件一览表}	${supDocList}
        List<List<String>> supDocList=buildSupDocList(supDocs);
        resultMap.put("${supDocList}", supDocList);

        // ${已取得支持性文件类型}	${supDocType}
        String supDocTypeList = buildSupDocTypeList(listProjectFileResp);
        resultMap.put("${supDocType}", supDocTypeList);

        String[] supDocPlanArr = buildSupDocPlanDesc(toNode, listProjectFileResp);
        String supDocPlan = supDocPlanArr[0];
        String prevent = supDocPlanArr[1];

        // ${支持性文件工作安排}	${supDocPlan}
        resultMap.put("${supDocPlan}", supDocPlan);
        // ${防范措施} | ${prevent}。模板用的是中文占位符
        resultMap.put("${prevent}", prevent);
        resultMap.put("${防范措施}", prevent);


        // ${限电描述} | ${explanat_power_limit_des}（单值 / 多年限电比例）
        String powerLimitDesc = buildPowerLimitDesc(reportParams);
        resultMap.put("${限电描述}", powerLimitDesc);
        resultMap.put("${explanat_power_limit_des}", powerLimitDesc);

        // ${新建升压站描述} | ${newSubDesc}
        String newSubDesc = buildDeliveryAndCollectorLineDesc(reportParams, supDocs);
        resultMap.put("${新建升压站描述}", newSubDesc);
        resultMap.put("${newSubDesc}", newSubDesc);


        // ${消纳分析} ${absorpAnly}
        String absorpAnly = buildAbsorpAnlyDesc(reportParams, supDocs);
        resultMap.put("${absorpAnly}", absorpAnly);

        //${建设用地}  ${landUseDesc}
        String landUseDesc = buildLandUseDesc(reportParams, supDocs);
        resultMap.put("${landUseDesc}", landUseDesc);

        //${gridAnly} ${接入分析}
        String gridAnly = buildGridAnlyDesc(reportParams, supDocs);
        resultMap.put("${gridAnly}", gridAnly);

        // ${具体意见} ${opinion}
        String opinion = buildOpinionDesc(toNode, supDocs);
        resultMap.put("${opinion}", opinion);

        // ${投资情况} ${investment}
        String investment = buildPowerInvestmentDesc(reportParams);
        resultMap.put("${investment}", investment);

        // 投策附件目录 ${invDecisionAttachmentDir}
        List<String> invDecisionAttachmentDir = buildInvDecisionAttachmentDir(aiProjectId,toNode,supDocs);
        resultMap.put("${invDecisionAttachmentDir}", invDecisionAttachmentDir);

        // 交通运输。可研 ${external_transportation_conditions} 为空时用场外交通描述
        resultMap.put("${external_transportation_conditions}", firstNonBlank(reportParams,
                "${external_transportation_conditions}", "${engineering_external_transportation_conditions}"));

        // ${主要财务指标汇总表}：画成表，不把 JSON 原文写进正文
        resultMap.put("${SX_financial_table}", buildFinancialIndicatorTable(reportParams));
        resultMap.put("${主要财务指标汇总表}", resultMap.get("${SX_financial_table}"));

        // ${sensitivity_analysis_table}：可研里已是二维表
        resultMap.put("${sensitivity_analysis_table}", parseGridTable(getStr(reportParams, "${sensitivity_analysis_table}")));

        // ${主要价格} ${mainPrice}
        resultMap.put("${mainPrice}", buildMainPrice(reportParams));

        // ${生成日期}
        resultMap.put("${生成日期}", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年M月d日")));

        return resultMap;
    }

    /**
     * 投策附件目录   ${invDecisionAttachmentDir}
     */
    public List<String> buildInvDecisionAttachmentDir(Long aiProjectId, String toNode, List<AiProjectFileRespDTO> supDocs) {

        List<String> result = new ArrayList<>();
        int[] idx = {1};

        // 1. 投资决策文件  INVESTMENT_DECISION
        appendFileNames(result, idx,aiProjectId,"INVESTMENT_DECISION");

        // 2. 相关支持性文件。可研审查放在前面，其余保持取得时间顺序
        if (supDocs != null) {
            List<AiProjectFileRespDTO> orderedDocs = new ArrayList<>(supDocs);
            orderedDocs.sort(Comparator.comparingInt(f -> isFeasibilityReviewFile(f) ? 0 : 1));
            for (AiProjectFileRespDTO doc : orderedDocs) {
                List<FileInfoDTO> fileUrlList = doc.getFileUrlList();
                if (fileUrlList != null) {
                    for (FileInfoDTO fileInfo : fileUrlList) {
                        String fileName = fileInfo.getFileName();
                        if (fileName != null && !fileName.isEmpty()) {
                            result.add(idx[0]++ + "." + fileName);
                        }
                    }
                }
            }
        }

        // 3. 投资项目责任承诺书 PROJECT_COMMITMENT
        appendFileNames(result, idx, aiProjectId, "PROJECT_COMMITMENT");


        // 4. 党委会纪要（按 toNode 分支）
        if (!"to新能源公司".equals(toNode)) {
            String meetingTime = userContextBuilder.queryMeetingMinutesDate(aiProjectId);
            String timePart = (meetingTime == null) ? "" : meetingTime;
            String prefix;
            if ("to陕西公司".equals(toNode)) {
                prefix = "新能源公司" + timePart + "党委会纪要";
            } else if ("to集团".equals(toNode)) {
                prefix = "陕西公司" + timePart + "党委会纪要";
            } else {
                prefix = "";
            }
            if (!prefix.isEmpty()) {
                result.add(idx[0]++ + "." + prefix);
            }
        }
        return result;
    }



    private void appendFileNames(List<String> result, int[] idx, Long aiProjectId, String reportType) {
        List<AiProjectReport> reports = aiProjectReportMapper.selectList(
                Wrappers.lambdaQuery(AiProjectReport.class)
                        .eq(AiProjectReport::getAiProjectId, aiProjectId)
                        .eq(AiProjectReport::getReportType, reportType)
                        .orderByDesc(AiProjectReport::getCreateTime));

        for (AiProjectReport report : reports) {
            String fileName = report.getFileName();
            if (fileName != null && !fileName.isEmpty()) {
                result.add(idx[0]++ + "." + fileName);
            }
        }
    }


    /**
     * 支持性文件工作安排描述
     *
     * 规则：
     *   1. 取未上传/未识别（recognitionContent == null）的支持性文件类型，去重
     *   2. 全部已上传：
     *      supDocPlan = 在本项目开工前检查落实各项支持性文件，确保项目合法合规开工建设。
     *      prevent    = 本项目已取得所有支持性文件，无待上传文件。
     *   3. 有未上传：
     *      supDocPlan = 加快xx、xx等手续办理，在本项目开工前取得目前未取得的支持性文件，未取得批复不得开工建设。
     *      prevent    = 按 toNode 区分：
     *                   to新能源公司            -> 安排专人紧盯xx、xx办理，确保项目开工前取得接入、文物等批复意见,确保项目合法合规划建设。
     *                   to陕西公司 / to集团      -> 要求新能源公司专人紧盯xx、xx办理，确保项目开工前取得接入、文物等批复意见,确保项目合法合规划建设。
     *
     * 返回：[supDocPlan, prevent]
     */
    private String[] buildSupDocPlanDesc(String toNode,
                                         List<AiProjectFileRespDTO> listProjectFileResp) {

        if (listProjectFileResp == null) {
            listProjectFileResp = Collections.emptyList();
        }

        // ==================== 1. 未上传的支持性文件类型（未识别），去重 ====================
        Set<String> recognizedTypes = recognizedTypeTags(listProjectFileResp);
        List<String> pendingFileTypes = listProjectFileResp.stream()
                .filter(f -> f != null)
                .filter(f -> f.getRecognitionContent() == null)     // 未上传/未取得
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .filter(s -> !s.trim().isEmpty())
                .filter(s -> !recognizedTypes.contains(s))
                .distinct()
                .collect(Collectors.toList());

        // ==================== 2. 拼接 ====================
        String supDocPlan;
        String prevent = "";

        if (pendingFileTypes.isEmpty()) {
            // 全部已上传：工作安排、防范措施使用同一句
            supDocPlan = "在本项目开工前检查落实各项支持性文件，确保项目合法合规开工建设。";
            prevent = "在本项目开工前检查落实各项支持性文件，确保项目合法合规开工建设。";
        } else {
            String typeStr = String.join("、", pendingFileTypes);

            supDocPlan = String.format(
                    "加快%s等手续办理，在本项目开工前取得目前未取得的支持性文件，未取得批复不得开工建设。",
                    typeStr);

            if ("to新能源公司".equals(toNode)) {
                prevent = String.format(
                        "安排专人紧盯%s办理，确保项目开工前取得接入、文物等批复意见,确保项目合法合规划建设。",
                        typeStr);
            } else if ("to陕西公司".equals(toNode) || "to集团".equals(toNode)) {
                // to陕西公司、to集团 共用
                prevent = String.format(
                        "要求新能源公司专人紧盯%s办理，确保项目开工前取得接入、文物等批复意见,确保项目合法合规划建设。",
                        typeStr);
            }
        }

        return new String[]{supDocPlan, prevent};
    }


    /**
     * 环保水保
     *
     * 规则：
     *   1. 取 fileTypeTag 为"环保批复"、"水保批复"且已识别的文件
     *   2. 按取得时间排序（null 排最后）
     *   3. 无文件：本项目暂未取得【环保批复】、【水保批复】文件
     *   4. 有文件：
     *      第一个：本项目于{取得时间}取得{批准单位}《{文件名称}》（{文号}），相关费用按照批复费用列支
     *      后续：  ，{取得时间}取得{批准单位}《{文件名称}》（{文号}）
     *
     * 输出示例：
     *   本项目于2024年10月13日取得澄城县环境保护局《关于XX项目环评批复》（澄环函〔2024〕21号），相关费用按照批复费用列支，2024年11月5日取得澄城县水务局《关于XX项目水保批复》（澄水函〔2024〕38号）。
     */
    private String buildEnvConsDesc(List<AiProjectFileRespDTO> listProjectFileResp) {

        // ==================== 1. 目标类型 ====================
        List<String> targetTypes = Arrays.asList("环保批复", "水保批复");

        if (listProjectFileResp == null) {
            listProjectFileResp = Collections.emptyList();
        }

        // ==================== 2. 取目标类型且已识别的文件，按取得时间排序 ====================
        List<AiProjectFileRespDTO> approvalFiles = listProjectFileResp.stream()
                .filter(f -> f != null)
                .filter(f -> targetTypes.contains(f.getFileTypeTag()))
                .filter(f -> f.getRecognitionContent() != null)
                .sorted(Comparator.comparing(
                        f -> f.getRecognitionContent().getObtainDate(),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());

        // ==================== 3. 拼接 ====================
        StringBuilder approvalText = new StringBuilder();

        if (approvalFiles.isEmpty()) {
            approvalText.append("本项目暂未取得环保批复、水保批复文件");
        } else {
            boolean hasEnv = approvalFiles.stream().anyMatch(f -> "环保批复".equals(f.getFileTypeTag()));
            boolean hasWater = approvalFiles.stream().anyMatch(f -> "水保批复".equals(f.getFileTypeTag()));
            for (int i = 0; i < approvalFiles.size(); i++) {
                AiProjectFileRespDTO aiProjectFile = approvalFiles.get(i);
                FileContent content = aiProjectFile.getRecognitionContent();

                String obtainDate = formatDate(content.getObtainDate());
                String govName = Optional.ofNullable(content.getApprovalUnit()).orElse("");
                String dispatchNo = Optional.ofNullable(content.getDispatchNo()).orElse("");
                String docName = resolveDocTitle(aiProjectFile);

                if (i == 0) {
                    approvalText.append("本项目");
                } else {
                    approvalText.append("，");
                }
                if (!obtainDate.isEmpty()) {
                    approvalText.append(i == 0 ? "于" : "").append(obtainDate);
                }
                approvalText.append("取得")
                        .append(govName)
                        .append("《").append(docName).append("》")
                        .append("（").append(dispatchNo).append("）");
            }
            // 费用说明放在全部批复之后；缺哪一类就补哪一类
            approvalText.append("，相关费用按照批复费用列支。");
            if (!hasEnv) {
                approvalText.append("本项目暂未取得环保批复文件。");
            }
            if (!hasWater) {
                approvalText.append("本项目暂未取得水保批复文件。");
            }
        }

        return approvalText.toString();
    }

    /**
     * 项目概况里直接替换的可研参数。海拔去掉自带单位，模板会再拼 “ m”。
     * 建设公司优先用可研参数，没有再取项目上的建设公司。
     */
    private void putOverviewParams(Map<String, Object> resultMap,
                                   Map<String, String> reportParams,
                                   AiProject aiProject) {
        String[] keys = {
                "${project_name}",
                "${total_turbine_count}",
                "${wheel_diameter}",
                "${hub_height}",
                "${rated_power}",
                "${projectSelectedDeviceInstallCapacity}",
                "${projectSelectedWakeReductionCoefficient}",
                "${projectSelectedDeviceYearPower}",
                "${projectSelectedDeviceFullLoadHours}",
                "${hubHeightRevisedAvgWindSpeedDesc}",
                "${hubHeightRevisedAvgWindPowerDesc}"
        };
        for (String key : keys) {
            resultMap.put(key, getStr(reportParams, key));
        }
        String elevation = getStr(reportParams, "${project_field_elevation_range}");
        elevation = elevation.replaceAll("(?i)\\s*(m|米)\\s*$", "").trim();
        resultMap.put("${project_field_elevation_range}", elevation);

        String constructName = getStr(reportParams, "${construct_project_name}");
        if (constructName.isEmpty() && aiProject != null && aiProject.getConstructionUnit() != null) {
            constructName = aiProject.getConstructionUnit().trim();
        }
        resultMap.put("${construct_project_name}", constructName);
    }

    /**
     * 经济评价。模板写在“根据项目主要财务指标汇总表，”后面，也单独作第 6 条。
     * 资本金内部收益率 ≥ 6.5 为满足。
     */
    private String buildEquityIrrOpinion(Map<String, String> reportParams) {
        String irrText = percentPointsText(firstNonBlank(reportParams,
                "${equity_after_tax_internal_rate}", "${project_capital_irr}"));
        if (irrText.isEmpty()) {
            return "";
        }
        BigDecimal equityIrr = new BigDecimal(irrText);
        String satisfy = equityIrr.compareTo(new BigDecimal("6.5")) >= 0 ? "满足" : "不满足";
        return "项目资本金内部收益率为" + equityIrr.stripTrailingZeros().toPlainString()
                + "%，" + satisfy + "集团公司投资收益要求。";
    }

    /**
     * 主要财务指标汇总表。首行为表头，后面每行：序号、项目、单位、数值。
     */
    private List<List<String>> buildFinancialIndicatorTable(Map<String, String> reportParams) {
        List<List<String>> table = new ArrayList<>();
        String json = firstNonBlank(reportParams,
                "${financial_indicators_table}", "${主要财务指标汇总表}", "${SX_financial_table}");
        if (json.isEmpty() || !JSONUtil.isTypeJSONArray(json)) {
            return table;
        }
        try {
            JSONArray array = JSONUtil.parseArray(json);
            for (int i = 0; i < array.size(); i++) {
                Object item = array.get(i);
                if (!(item instanceof JSONObject)) {
                    continue;
                }
                JSONObject obj = (JSONObject) item;
                String name = jsonStr(obj, "projectName", "name", "itemName", "indicatorName");
                String value = formatIndicatorNumber(jsonStr(obj, "numerical", "value", "amount", "price"));
                if (name.isEmpty() && value.isEmpty()) {
                    continue;
                }
                String serial = jsonStr(obj, "serialNumber", "serial", "index");
                String unit = jsonStr(obj, "unit");
                List<String> row = new ArrayList<>();
                row.add(serial.isEmpty() ? String.valueOf(table.size() + 1) : serial);
                row.add(name);
                row.add(unit);
                row.add(value);
                table.add(row);
            }
        } catch (Exception e) {
            log.warn("解析经济评价表失败", e);
        }
        if (!table.isEmpty()) {
            table.add(0, Arrays.asList("序号", "项目", "单位", "数值"));
        }
        return table;
    }

    /** 可研里存成 JSON 二维数组的表，转成画表数据。解析不了就返回空表。 */
    private List<List<String>> parseGridTable(String json) {
        List<List<String>> table = new ArrayList<>();
        if (json == null || json.isEmpty() || !JSONUtil.isTypeJSONArray(json)) {
            return table;
        }
        try {
            JSONArray array = JSONUtil.parseArray(json);
            for (int i = 0; i < array.size(); i++) {
                Object item = array.get(i);
                if (!(item instanceof JSONArray)) {
                    return new ArrayList<>();
                }
                JSONArray rowJson = (JSONArray) item;
                List<String> row = new ArrayList<>();
                for (int c = 0; c < rowJson.size(); c++) {
                    Object cell = rowJson.get(c);
                    row.add(cell == null || "null".equals(String.valueOf(cell)) ? "" : String.valueOf(cell));
                }
                table.add(row);
            }
        } catch (Exception e) {
            log.warn("解析表格参数失败", e);
            return new ArrayList<>();
        }
        return table;
    }

    private Set<String> recognizedTypeTags(List<AiProjectFileRespDTO> files) {
        if (files == null) {
            return Collections.emptySet();
        }
        return files.stream()
                .filter(f -> f != null && f.getRecognitionContent() != null)
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private String formatIndicatorNumber(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        try {
            return new BigDecimal(raw.replace(",", "").trim()).stripTrailingZeros().toPlainString();
        } catch (Exception e) {
            return raw;
        }
    }

    /**
     * 前期工作进展
     *
     * 内容：
     *   1. 竞配指标
     *   2. 已取得 / 未取得支持性文件
     *   3. 可研审查
     */
    private String buildPreProgDesc(Map<String, String> reportParams,
                                    List<AiProjectFileRespDTO> listProjectFileResp) {

        StringBuilder preProg = new StringBuilder();

        if (listProjectFileResp == null) {
            listProjectFileResp = Collections.emptyList();
        }

        // ==================== 1. 竞配指标 ====================
        AiProjectFileRespDTO jingPeiFile = listProjectFileResp.stream()
                .filter(f -> f != null && f.getRecognitionContent() != null)
                .filter(f -> "竞配指标".equals(f.getFileTypeTag()))
                .findFirst()
                .orElse(null);

        if (jingPeiFile != null) {
            FileContent content = jingPeiFile.getRecognitionContent();
            String obtainDate = formatDate(content.getObtainDate());   // 如 2024年10月13日
            String dispatchNo = content.getDispatchNo();                // 如 陕发改能新能源〔2024〕1702号
            String year = extractYear(dispatchNo);                      // 从文号截取年度

            preProg.append(String.format(
                    "%s，根据陕西省发改委《关于公布%s年新能源项目保障性并网规模竞争性配置结果的通知》（%s），本项目取得建设指标。",
                    obtainDate, year, dispatchNo));
        } else {
            preProg.append("本项目暂无取得竞争性配置指标。");
        }

        // ==================== 2. 其他已取得 / 未取得支持性文件 ====================
        // 排除类型：竞配指标、可研报告、可研审查
        Set<String> excludeTypes = new HashSet<>(Arrays.asList("竞配指标", "可研报告", "可研审查"));

        // 已取得（已上传且识别内容非空）
        List<String> obtainedTypes = listProjectFileResp.stream()
                .filter(f -> f != null && f.getRecognitionContent() != null)
                .filter(f -> !excludeTypes.contains(f.getFileTypeTag()))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 未取得：必上传、未识别，且同类型没有已识别文件
        Set<String> recognizedTypes = new HashSet<>(obtainedTypes);
        List<String> pendingTypes = listProjectFileResp.stream()
                .filter(f -> f != null && f.getIsRequiredUpload() == 1)
                .filter(f -> f.getRecognitionContent() == null)
                .filter(f -> !excludeTypes.contains(f.getFileTypeTag()))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .filter(s -> !recognizedTypes.contains(s))
                .distinct()
                .collect(Collectors.toList());

        preProg.append("\n");
        if (!obtainedTypes.isEmpty()) {
            preProg.append("本项目已取得")
                    .append(String.join("、", obtainedTypes))
                    .append("等手续。");
        }
        if (!pendingTypes.isEmpty()) {
            preProg.append(String.join("、", pendingTypes))
                    .append("正在对接争取中。");
        }

        // ==================== 3. 可研审查 ====================
        AiProjectFileRespDTO keYanShenCha = listProjectFileResp.stream()
                .filter(f -> f != null && f.getRecognitionContent() != null)
                .filter(f -> "可研审查".equals(f.getFileTypeTag()))
                .findFirst()
                .orElse(null);

        if (keYanShenCha != null) {
            String approvalUnit = keYanShenCha.getRecognitionContent().getApprovalUnit(); // 可研审查单位
            // 从可研报告参数中提取可研编制单位
            String compilationUnit = getStr(reportParams, "${design_unit_name}");

            preProg.append("\n")
                    .append("本项目已取得可研审查意见。")
                    .append("本项目可研编制单位：").append(nvl(compilationUnit)).append("；")
                    .append("可研审查单位：").append(nvl(approvalUnit)).append("。");
        }

        return preProg.toString();
    }

    /** null 转空串 */
    private  String nvl(String s) {
        return s == null ? "" : s;
    }

    /**
     * 融资方案落实情况描述
     *
     * 规则：
     *   1. 从支持性文件里找 fileTypeTag = "贷款意向书" 且已识别的文件
     *   2. 银行名称 = FileContent.approvalUnit
     *   3. 贷款利率：优先取 FileContent.loanRate，为空则取可研报告 ${long_term_loan_rate}
     *   4. 资本金比例：取可研报告 ${project_funding_ratio}
     *      贷款比例 = 1 - 资本金比例
     *   5. 拼接模板：
     *      本项目融资方案已落实，项目动态投资的【资本金比例】为资本金，
     *      剩余【贷款比例】由贷款解决，【银行名称】出具贷款意向书，长期贷款利率暂定为【贷款利率】%，
     *      资金满足项目投资需要。
     *
     * 没有贷款意向书时，融资落实、银行名称两段为空，其余仍按模板输出。
     * 资本金比例也取不到时返回空。
     */
    private String buildFundSourceDesc(Map<String, String> reportParams,
                                       List<AiProjectFileRespDTO> listProjectFileResp) {

        // ==================== 1. 找"贷款意向书"文件 ====================
        AiProjectFileRespDTO loanIntentFile = findSupDoc(listProjectFileResp, "贷款意向书");
        FileContent content = loanIntentFile == null ? null : loanIntentFile.getRecognitionContent();

        // ==================== 2. 银行名称、融资落实 ====================
        String settledPrefix = content == null ? "" : "本项目融资方案已落实，";
        String bankName = content == null ? "" : str(content.getApprovalUnit());

        // ==================== 3. 贷款利率：意向书优先，可研报告兜底 ====================
        String loanRate = content == null ? "" : str(content.getLoanRate());
        if (StringUtils.isBlank(loanRate)) {
            loanRate = firstNonBlank(reportParams, "${long_term_loan_rate}", "${long_term_interest_rate}");
        }
        loanRate = percentPointsText(loanRate);

        // ==================== 4. 资本金比例、贷款比例 ====================
        String capitalText = percentPointsText(firstNonBlank(reportParams,
                "${project_funding_ratio}", "${capital_ratio}"));
        if (capitalText.isEmpty()) {
            return "";
        }
        BigDecimal capitalPercent = new BigDecimal(capitalText);
        String loanText = BigDecimal.valueOf(100).subtract(capitalPercent)
                .stripTrailingZeros().toPlainString();

        // ==================== 5. 拼接 ====================
        String bankPart = bankName.isEmpty() ? "" : bankName + "出具贷款意向书，";
        String loanPart = loanRate.isEmpty() ? "" : "长期贷款利率暂定为" + loanRate + "%，";

        return String.format(
                "%s项目动态投资的%s%%为资本金，剩余%s%%由贷款解决，%s%s资金满足项目投资需要。",
                settledPrefix,
                capitalText,
                loanText,
                bankPart,
                loanPart
        );
    }

    private List<List<String>> buildSupDocList(List<AiProjectFileRespDTO> supDocs) {
        // 构建表格数据：List<List<String>>，每行 = [文件名称, 文号, 取得时间, 批准单位]
        List<List<String>> supDocList = new ArrayList<>();
        supDocList.add(Arrays.asList("文件名称", "文号", "取得时间", "批准单位"));
        for (AiProjectFileRespDTO file : supDocs) {
            FileContent content = file.getRecognitionContent();

            List<String> row = new ArrayList<>();
            row.add(Objects.toString(file.getFileTypeTag(), ""));            // 文件名称 = 类型
            row.add(Objects.toString(content.getDispatchNo(), ""));          // 文号
            row.add(formatDate(content.getObtainDate()));                    // 取得时间
            row.add(Objects.toString(content.getApprovalUnit(), ""));        // 批准单位

            supDocList.add(row);
        }

        return supDocList;

    }

    private String buildSupDocTypeList(List<AiProjectFileRespDTO> listProjectFileResp) {
        // 已取得的必要支持性文件，按取得时间由早到晚，取类型名拼接
        String supDocTypeList = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)
                .filter(f -> f.getIsRequiredUpload() == 1)
                .sorted(Comparator.comparing(
                        f -> f.getRecognitionContent().getObtainDate(),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining("、"));
        return supDocTypeList;
    }

    /**
     * 从支持性文件里取"会议纪要"类型的取得时间
     * 返回格式：2026年3月30日
     */
    private String getMeetingMinutesDate(List<AiProjectFileRespDTO> supDocs) {
        if (supDocs == null || supDocs.isEmpty()) return "";

        for (AiProjectFileRespDTO file : supDocs) {
            if (file == null) continue;
            if (!"会议纪要".equals(file.getFileTypeTag())) continue;
            if (file.getFileUrlList() == null || file.getFileUrlList().isEmpty()) continue;
            if (file.getRecognitionContent() == null) continue;

            LocalDateTime obtainDate = file.getRecognitionContent().getObtainDate();
            if (obtainDate == null) continue;

            // 格式化：2026年3月30日
            return obtainDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日"));
        }
        return "";
    }


    /**
     * 上会申请书 — 限电描述
     *
     * 模板：
     *   {限电率}根据陕西省现行电价政策和中长期市场交易情况，并参照陕西省{当前年份}增量新能源项目机制电价竞价结果，
     *   本项目上网电价按照{上网电价}，长期贷款利率{长期贷款利率}%，资本金占比{资本金占比}%、
     *   年等效满负荷利用小时数{年等效满负荷小时}h等边界条件测算，{投资描述}
     *   项目资金内部收益率为6.6%，满足集团公司投资收益要求。
     */
    private String buildPowerInvestmentDesc(Map<String, String> reportParams) {

        CurtailmentPlan plan = parseCurtailmentPlan(reportParams);

        // ==================== 1. 限电率：空/0 不写；单值；多年分段 ====================
        String curtailmentDesc = buildInvestmentCurtailmentDesc(plan);

        // ==================== 2. 上网电价 ====================
        String gridFeedInTariff = firstNonBlank(reportParams,
                "${grid_feed_in_tariff}", "${net_electricity_price_including_value_added_tax}",
                "${grid_price}", "${electricity_price}", "${on_grid_electricity_price}",
                "${feed_in_tariff}", "${tariff}", "${on_grid_price}");
        String tariffDesc = buildTariffDesc(gridFeedInTariff);

        // ==================== 3. 长期贷款利率、资本金占比（去掉已有的 %，避免 3%%） ====================
        String longTermLoanRate = percentPointsText(firstNonBlank(reportParams,
                "${long_term_loan_rate}", "${long_term_interest_rate}"));
        String projectFundingRatio = percentPointsText(firstNonBlank(reportParams,
                "${project_funding_ratio}", "${capital_ratio}"));

        // ==================== 4. 年等效满负荷小时：有限电取弃电后小时数 ====================
        String normalHours = firstNonBlank(reportParams,
                "${projectSelectedDeviceFullLoadHours}", "${equivalent_full_hours}",
                "${full_load_hours_after_curtailment}", "${curtailment_equivalent_full_load_hours}");
        String fullLoadHours = normalHours;
        if (!plan.isEmpty()) {
            double hours = parseDoubleSafe(normalHours);
            if (hours > 0) {
                fullLoadHours = formatNum(plan.afterCurtailment(hours));
            }
        }

        // ==================== 5. 投资描述 ====================
        String investmentDesc = buildInvestmentDesc(reportParams);

        // ==================== 6. 资本金内部收益率（考虑送出后的最终值，不设默认 6.6） ====================
        String equityIrr = percentPointsText(firstNonBlank(reportParams,
                "${equity_after_tax_internal_rate}", "${equity_internal_return_rate}",
                "${project_capital_irr}"));

        // ==================== 7. 是否满足 ====================
        String isSatisfied = "";
        if (!equityIrr.isEmpty()) {
            isSatisfied = parseDoubleSafe(equityIrr) >= 6.5 ? "满足" : "不满足";
        }

        // ==================== 8. 当前年份 ====================
        String currentYear = String.valueOf(java.time.Year.now().getValue());

        // ==================== 9. 拼接模板 ====================
        StringBuilder sb = new StringBuilder();
        sb.append(curtailmentDesc)
                .append("根据陕西省现行电价政策和中长期市场交易情况，并参照陕西省")
                .append(currentYear).append("增量新能源项目机制电价竞价结果，")
                .append("本项目上网电价按照").append(tariffDesc).append("，")
                .append("长期贷款利率").append(longTermLoanRate).append("%，")
                .append("资本金占比").append(projectFundingRatio).append("%、")
                .append("年等效满负荷利用小时数").append(fullLoadHours).append("h等边界条件测算，")
                .append(investmentDesc)
                .append("项目资金内部收益率为").append(equityIrr).append("%，")
                .append(isSatisfied).append("集团公司投资收益要求。");

        return sb.toString();
    }

    /**
     * 投资描述
     *
     * 检测逻辑：
     *   1. 从"部分"字段（${static_investment}、${dynamic_investment}、
     *      ${static_investment_per_kw}、${dynamic_investment_per_kw}）判断是否有"不含送出"数据
     *   2. 从"总投资"字段（${project_static_investment}、${project_dynamic_investment}、
     *      ${unit_kw_static_investment}、${unit_kw_dynamic_investment}）判断是否有"含送出"数据
     *   3. 两边都有 -> 完整版；只有不含送出 -> 简版
     */
    private String buildInvestmentDesc(Map<String, String> reportParams) {

        // 不含送出（部分）
        String staticPart = getStr(reportParams, "${static_investment}");
        String dynamicPart = getStr(reportParams, "${dynamic_investment}");
        String staticPerKwPart = getStr(reportParams, "${static_investment_per_kw}");
        String dynamicPerKwPart = getStr(reportParams, "${dynamic_investment_per_kw}");

        // 含送出（总投资）
        String staticTotal = getStr(reportParams, "${project_static_investment}");
        String dynamicTotal = getStr(reportParams, "${project_dynamic_investment}");
        String staticPerKwTotal = getStr(reportParams, "${unit_kw_static_investment}");
        String dynamicPerKwTotal = getStr(reportParams, "${unit_kw_dynamic_investment}");

        boolean hasPart = !staticPart.isEmpty() || !dynamicPart.isEmpty();
        boolean hasTotal = !staticTotal.isEmpty() || !dynamicTotal.isEmpty();

        // 只有含送出、区分不出“部分”时，用简版，数字取总投资
        if (!hasPart && hasTotal) {
            return "本工程可研概算静态投资" + staticTotal + "万元，"
                    + "单位静态投资" + staticPerKwTotal + "元/kW；"
                    + "工程动态投资" + dynamicTotal + "万元，"
                    + "单位动态投资" + dynamicPerKwTotal + "元/kW。";
        }

        // ---------- 完整版：含送出 + 不含送出 ----------
        if (hasPart && hasTotal) {
            return "本工程可研概算静态投资" + staticPart + "万元(不含送出)，"
                    + "单位静态投资" + staticPerKwPart + "元/kW；"
                    + "工程动态投资" + dynamicPart + "万元(不含送出)，"
                    + "单位动态投资" + dynamicPerKwPart + "元/kW。"
                    + "考虑送出工程分摊、智慧生产管理平台、配套产业投资等投资后，"
                    + "本项目静态总投资" + staticTotal + "万元(含送出)，"
                    + "单位千瓦静态投资" + staticPerKwTotal + "元/kW；"
                    + "动态总投资" + dynamicTotal + "万元(含送出)，"
                    + "单位千瓦动态投资" + dynamicPerKwTotal + "元/kW，";
        }

        // ---------- 简版：只有不含送出 ----------
        if (hasPart) {
            return "本工程可研概算静态投资" + staticPart + "万元，"
                    + "单位静态投资" + staticPerKwPart + "元/kW；"
                    + "工程动态投资" + dynamicPart + "万元，"
                    + "单位动态投资" + dynamicPerKwPart + "元/kW。";
        }

        return "";
    }


    /**
     * 上网电价描述
     *   单值：0.345元/kWh
     *   多值：第1～13年按0.345元/kWh，第14～20年按0.326元/kWh
     *   （如果传入的已经是带"第x年"的完整描述，直接返回）
     */
    private String buildTariffDesc(String tariff) {
        if (tariff == null || tariff.trim().isEmpty()) {
            return "";
        }
        String t = tariff.trim();
        // 已经是分段描述
        if (t.contains("年") && (t.contains("按") || t.contains("元"))) {
            return t;
        }
        // JSON 分段：[{"start":1,"end":13,"price":0.345}, ...]
        String segmented = formatTariffSegments(t);
        if (!segmented.isEmpty()) {
            return segmented;
        }
        // 单个值，补单位
        if (!t.contains("元")) {
            return t + "元/kWh";
        }
        return t;
    }

    /**
     * 投资决策意见描述
     *
     * 1、to新能源公司：
     *   本项目符合集团公司发展战略和新能源公司发展策略，投资决策条件已落实，
     *   收益率满足集团公司投资收益要求，为加快推进项目建设，推动项目尽早建成投产达效，
     *   同意本项目投资决策，并上报上级公司决策。
     *
     * 2、to陕西公司：
     *   {党委会纪要会议时间}经新能源公司党委会前置研究、董事专题会决策，
     *   本项目符合集团公司发展战略和陕西公司发展策略，投资决策条件已落实，
     *   收益率满足集团公司投资收益要求，为加快推进项目建设，推动项目尽早建成投产达效，
     *   同意本项目投资决策，并上报上级公司决策。
     *
     * 3、to集团：
     *   {党委会纪要会议时间}，经陕西公司党委会专题会议研究把关同意，
     *   认为本项目符合集团公司发展战略和陕西公司发展策略，投资决策条件基本落实，
     *   收益率满足集团公司投资收益要求，同意本项目投资决策。
     */
    private String buildOpinionDesc(String toNode,
                                    List<AiProjectFileRespDTO> supDocs) {

        List<AiProjectFileRespDTO> nodeFiles = new ArrayList<>();
        if (supDocs != null && toNode != null) {
            for (AiProjectFileRespDTO file : supDocs) {
                if (file == null) continue;
                if (toNode.equals(file.getSecondaryBusinessTitle())) {
                    nodeFiles.add(file);
                }
            }
        }


        // ==================== 1. 取"会议纪要"取得时间 ====================
        // 先按当前节点取，取不到再在全部投决材料里找
        String meetingTime = getMeetingMinutesDate(nodeFiles);
        if (meetingTime.isEmpty()) {
            meetingTime = getMeetingMinutesDate(supDocs);
        }

        // ==================== 2. 按节点拼接 ====================
        if ("to新能源公司".equals(toNode)) {
            // ---------- to新能源公司 ----------
            return "本项目符合集团公司发展战略和新能源公司发展策略，投资决策条件已落实，"
                    + "收益率满足集团公司投资收益要求，为加快推进项目建设，推动项目尽早建成投产达效，"
                    + "同意本项目投资决策，并上报上级公司决策。";
        }

        if ("to陕西公司".equals(toNode)) {
            // ---------- to陕西公司 ----------
            StringBuilder sb = new StringBuilder();
            if (!meetingTime.isEmpty()) {
                sb.append(meetingTime);
            }
            sb.append("经新能源公司党委会前置研究、董事专题会决策，")
                    .append("本项目符合集团公司发展战略和陕西公司发展策略，投资决策条件已落实，")
                    .append("收益率满足集团公司投资收益要求，为加快推进项目建设，推动项目尽早建成投产达效，")
                    .append("同意本项目投资决策，并上报上级公司决策。");
            return sb.toString();
        }

        if ("to集团".equals(toNode)) {
            // ---------- to集团 ----------
            StringBuilder sb = new StringBuilder();
            if (!meetingTime.isEmpty()) {
                sb.append(meetingTime).append("，");
            }
            sb.append("经陕西公司党委会专题会议研究把关同意，")
                    .append("认为本项目符合集团公司发展战略和陕西公司发展策略，投资决策条件基本落实，")
                    .append("收益率满足集团公司投资收益要求，同意本项目投资决策。");
            return sb.toString();
        }

        // 未知节点，返回空
        return "";
    }


    /**
     * 接入系统方案描述
     *
     * 有接入批复（fileTypeTag = "接入批复"）：
     *   本项目已完成接入系统方案编制，并通过省国网公司评审计划【取得时间】取得批复意见。
     *   根据接入系统设计报告，项目拟新建1座${升压站电压}升压站，以1回${升压站电压}线路接入【接入站名称】，
     *   送出线路约【送出距离】km，导线截面${导线截面}。
     *
     * 无接入批复：
     *   本项目已完成接入系统方案编制，暂未取得批复意见。
     *   根据接入系统设计报告，项目拟新建1座${升压站电压}升压站，以1回${升压站电压}线路接入【接入站名称】，
     *   送出线路约【送出距离】km，导线截面${导线截面}。
     */
    private String buildGridAnlyDesc(Map<String, String> reportParams,
                                         List<AiProjectFileRespDTO> supDocs) {

        // ==================== 1. 取参数 ====================
        String voltage = withKv(firstNonBlank(reportParams, "${proposed_connected_rated_voltage_substation}"));
        FileContent accessContent = recognitionOf(findSupDoc(supDocs, "接入批复", "接入系统批复"));
        // 接入站：批复优先，其次 ${access_substation_info}，再 ${grid_station_name}
        String gridStationName = accessContent == null ? "" : str(accessContent.getAccessStationName());
        if (gridStationName.isEmpty()) {
            gridStationName = firstNonBlank(reportParams, "${access_substation_info}", "${grid_station_name}");
        }
        // 送出距离：批复优先，其次报告参数
        String gridDistance = accessContent == null ? "" : stripLengthUnit(str(accessContent.getAccessDistance()));
        if (gridDistance.isEmpty()) {
            gridDistance = stripLengthUnit(firstNonBlank(reportParams, "${grid_connection_distance}"));
        }
        // 导线截面：${conductor_cross_section} 优先，其次报告/批复里的送出截面
        String conductorSection = firstNonBlank(reportParams,
                "${conductor_cross_section}", "${outlet_conductor_section}");
        if (conductorSection.isEmpty() && accessContent != null) {
            conductorSection = str(accessContent.getOutletConductorSection());
        }

        // ==================== 3. 拼接 ====================
        StringBuilder sb = new StringBuilder();

        if (accessContent != null) {
            // ---------- 有接入批复 ----------
            String obtainDateStr = formatDate(accessContent.getObtainDate());

            sb.append("本项目已完成接入系统方案编制，并通过省国网公司评审计划");
            if (!obtainDateStr.isEmpty()) {
                sb.append(obtainDateStr);
            }
            sb.append("取得批复意见。");
        } else {
            // ---------- 无接入批复 ----------
            sb.append("本项目已完成接入系统方案编制，暂未取得批复意见。");
        }

        sb.append("根据接入系统设计报告，项目拟新建1座")
                .append(voltage).append("升压站，以1回")
                .append(voltage).append("线路接入")
                .append(gridStationName).append("，送出线路约")
                .append(gridDistance).append("km，导线截面")
                .append(conductorSection).append("。");

        return sb.toString();
    }

    /**
     * 用地预审描述
     *
     * 输出示例：
     *   根据【批准单位名称】《【文件名称】》（【文号】），项目永久用地面积18.63公顷（279.45亩），为升压站及风机基础用地。
     *
     * 规则：
     *   1. 优先取支持性文件中 fileTypeTag = "用地预审" 的 FileContent
     *   2. 从 FileContent 取：approvalUnit（批准单位）、fixedFileTitle（文件名称）、dispatchNo（文号）
     *   3. 永久用地面积：
     *        优先取 FileContent 中的用地面积（如有对应字段）
     *        取不到则取 reportParams 的 ${permanent_land_wind_farms}（单位 ㎡）
     *   4. 单位换算：1 公顷 = 10000 ㎡，1 公顷 = 15 亩
     *   5. 用地涉及：
     *        ${booster_station_construction_type} = "新建" -> 升压站及风机基础
     *        非新建（扩建） -> 风机基础
     */
    private String buildLandUseDesc(Map<String, String> reportParams,
                                    List<AiProjectFileRespDTO> supDocs) {

        // ==================== 1. 找"用地预审/用地预审批复"文件 ====================
        AiProjectFileRespDTO landFile = findSupDoc(supDocs, "用地预审批复", "用地预审");
        FileContent landContent = recognitionOf(landFile);

        // ==================== 2. 批准单位、文件名称、文号 ====================
        String approvalUnit = "";
        String fileTitle = "";
        String dispatchNo = "";

        if (landContent != null) {
            approvalUnit = str(landContent.getApprovalUnit());
            fileTitle = str(landContent.getFixedFileTitle());
            if (fileTitle.isEmpty() && landFile != null) {
                fileTitle = resolveDocTitle(landFile);
            }
            dispatchNo = str(landContent.getDispatchNo());
        }

        // ==================== 3. 永久用地面积 ====================
        // 优先识别用地预审里的面积（公顷/亩/㎡）；识别不到再取可研永久征地（㎡）
        String landAreaDesc = "";
        if (landContent != null) {
            landAreaDesc = formatLandArea(str(landContent.getLandControl()));
        }
        if (landAreaDesc.isEmpty()) {
            landAreaDesc = formatLandArea(firstNonBlank(reportParams, "${permanent_land_wind_farms}"));
        }

        // ==================== 4. 用地涉及 ====================
        String boosterType = getStr(reportParams, "${booster_station_construction_type}");
        String landInvolve = boosterType.contains("新建") ? "升压站及风机基础" : "风机基础";

        // ==================== 5. 拼接模板 ====================
        StringBuilder sb = new StringBuilder();
        boolean hasApproval = !approvalUnit.isEmpty() || !fileTitle.isEmpty() || !dispatchNo.isEmpty();
        if (hasApproval) {
            sb.append("根据");
            if (!approvalUnit.isEmpty()) sb.append(approvalUnit);
            if (!fileTitle.isEmpty()) sb.append("《").append(fileTitle).append("》");
            if (!dispatchNo.isEmpty()) sb.append("（").append(dispatchNo).append("）");
            sb.append("，");
        }
        sb.append("项目永久用地面积").append(landAreaDesc)
                .append("，为").append(landInvolve).append("用地。");

        return sb.toString();
    }

    private  String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    /** 去掉多余小数：18.60 -> 18.6，18.00 -> 18 */
    private  String strip(BigDecimal v) {
        if (v == null) return "0";
        return v.stripTrailingZeros().toPlainString();
    }


    /**
     * 集电线路长度描述
     *   架空线路与电缆直埋相结合 -> 架空线路约xxkm，电缆线路约xxkm
     *   电缆直埋 -> 电缆线路约xxkm
     */
    private String buildCollectorLengthDesc(String collectorMethodDesc,
                                            String overheadLength,
                                            String cableLength) {
        boolean hasOverhead = !overheadLength.isEmpty() && parseDoubleSafe(overheadLength) > 0;
        boolean hasCable = !cableLength.isEmpty() && parseDoubleSafe(cableLength) > 0;

        StringBuilder sb = new StringBuilder();
        if ("电缆直埋".equals(collectorMethodDesc)) {
            if (hasCable) {
                sb.append("电缆线路约").append(cableLength).append("km");
            }
        } else {
            // 架空线路与电缆直埋相结合
            if (hasOverhead) {
                sb.append("架空线路约").append(overheadLength).append("km");
            }
            if (hasCable) {
                if (sb.length() > 0) sb.append("，");
                sb.append("电缆线路约").append(cableLength).append("km");
            }
        }
        return sb.toString();
    }

    /**
     * 消纳分析描述（送出工程 + 集电线路 + 弃电率）
     *
     * 模板：
     *   本项目新建1座{升压站额定电压}kV升压站，以一回{升压站额定电压}kV线路接入{接入站名称}，
     *   新建{送出线路长度描述}送出方式为{送出线路敷设方式}。
     *   集电线路采用{集电线路敷设方式}的敷设方案，{集电线路长度}，
     *   本项目弃电率按照{限电比例}%考虑。
     *
     * 规则：
     *   1. 送出线路敷设方式：架空线路 / 电缆直埋
     *   2. 集电线路敷设方式：
     *        架空线路 -> 架空线路与电缆直埋相结合
     *        电缆直埋 -> 电缆直埋
     *   3. 集电线路长度：
     *        架空线路 -> 架空线路约xxkm，电缆线路约xxkm
     *        电缆直埋 -> 电缆线路约xxkm
     *   4. 弃电率：${限电比例}，取不到时返回空
     */
    private String buildAbsorpAnlyDesc(Map<String, String> reportParams,
                                       List<AiProjectFileRespDTO> supDocs) {

        // ==================== 1. 取参数 ====================
        // 模板里自行拼接 kV，这里只保留数字，避免 110kVkV
        String voltage = voltageNumber(firstNonBlank(reportParams,
                "${proposed_connected_rated_voltage_substation}"));
        FileContent accessContent = recognitionOf(findSupDoc(supDocs, "接入批复", "接入系统批复"));
        String gridStationName = firstNonBlank(reportParams, "${access_substation_info}", "${grid_station_name}");
        if (gridStationName.isEmpty() && accessContent != null) {
            gridStationName = str(accessContent.getAccessStationName());
        }
        String transmissionLineType = getStr(reportParams, "${transmission_line_type}");
        String methodLaying = getStr(reportParams, "${method_laying_collector_lines}");
        // 集电线路长度，不拿来当送出线路。分项没有时从集电线路描述里拆
        String[] collectorLengths = resolveCollectorLengths(reportParams);
        String overheadLength = collectorLengths[0];
        String cableLength = collectorLengths[3];

        // ==================== 2. 送出线路敷设方式 ====================
        if (transmissionLineType.isEmpty()) {
            transmissionLineType = "架空线路";
        }

        // ==================== 3. 送出线路长度：${line_length_desc}，没有再取送出距离 ====================
        String lineLengthDesc = getStr(reportParams, "${line_length_desc}");
        if (lineLengthDesc.isEmpty()) {
            String distance = accessContent == null ? "" : stripLengthUnit(str(accessContent.getAccessDistance()));
            if (distance.isEmpty()) {
                distance = stripLengthUnit(getStr(reportParams, "${grid_connection_distance}"));
            }
            if (!distance.isEmpty()) {
                lineLengthDesc = "送出线路" + distance + "km，";
            }
        }

        // ==================== 4. 集电线路敷设方式 ====================
        String collectorMethodDesc;
        if (methodLaying.contains("架空") && methodLaying.contains("电缆")) {
            collectorMethodDesc = "架空线路与电缆直埋相结合";
        } else if (methodLaying.contains("电缆")) {
            collectorMethodDesc = "电缆直埋";
        } else if (methodLaying.contains("架空")) {
            collectorMethodDesc = "架空线路与电缆直埋相结合";
        } else {
            collectorMethodDesc = methodLaying;
        }

        // ==================== 5. 集电线路长度 ====================
        String collectorLengthDesc = buildCollectorLengthDesc(
                collectorMethodDesc, overheadLength, cableLength);

        // ==================== 6. 弃电率 ====================
        String curtailmentPart = buildAbsorpCurtailmentDesc(parseCurtailmentPlan(reportParams));

        // ==================== 7. 拼接模板 ====================
        StringBuilder sb = new StringBuilder();
        sb.append("本项目新建1座").append(voltage).append("kV升压站，")
                .append("以一回").append(voltage).append("kV线路接入").append(gridStationName).append("，")
                .append("新建").append(lineLengthDesc)
                .append("送出方式为").append(transmissionLineType).append("。")
                .append("集电线路采用").append(collectorMethodDesc).append("的敷设方案");
        if (!collectorLengthDesc.isEmpty()) {
            sb.append("，").append(collectorLengthDesc);
        }
        sb.append(curtailmentPart).append("。");

        return sb.toString();
    }

    /**
     * 集电线路长度描述
     *
     * 规则：
     *   1. 架空线路：如果双回长度为 0，则不显示双回
     *      架空线路总长度xxkm，其中双回架空线路长度约xxkm，单回架空线路长度约xxkm，电缆直埋长度约xxkm。
     *   2. 电缆直埋：
     *      电缆直埋总长度约xxkm。
     */
    private String buildCollectorLineLengthDesc(String newOverheadLength,
                                                String doubleCircuitLength,
                                                String singleCircuitLength,
                                                String buriedCableLength) {
        boolean hasOverhead = !newOverheadLength.isEmpty()
                && parseDoubleSafe(newOverheadLength) > 0;
        boolean hasCable = !buriedCableLength.isEmpty()
                && parseDoubleSafe(buriedCableLength) > 0;

        double dbl = parseDoubleSafe(doubleCircuitLength);

        StringBuilder sb = new StringBuilder();

        // 架空线路
        if (hasOverhead) {
            sb.append("架空线路总长度").append(newOverheadLength).append("km");
            if (dbl > 0) {
                sb.append("，其中双回架空线路长度约").append(doubleCircuitLength).append("km");
            }
            if (!singleCircuitLength.isEmpty()) {
                sb.append("，单回架空线路长度约").append(singleCircuitLength).append("km");
            }
            if (hasCable) {
                sb.append("，电缆直埋长度约").append(buriedCableLength).append("km");
            }
            sb.append("。");
        }
        // 电缆直埋
        else if (hasCable) {
            sb.append("电缆直埋总长度约").append(buriedCableLength).append("km。");
        }

        return sb.toString();
    }

    /**
     * 集电线路长度：优先分项参数，没有再从 ${collector_line_length_description} 里拆。
     * 返回 [架空总长, 双回, 单回, 电缆]。
     */
    private String[] resolveCollectorLengths(Map<String, String> reportParams) {
        String overhead = stripLengthUnit(getStr(reportParams, "${new_overhead_line_length}"));
        String doubleCircuit = stripLengthUnit(getStr(reportParams, "${double_circuit_overhead_line_length}"));
        String singleCircuit = stripLengthUnit(getStr(reportParams, "${single_circuit_overhead_line_length}"));
        String cable = stripLengthUnit(getStr(reportParams, "${buried_cable_length}"));
        String desc = getStr(reportParams, "${collector_line_length_description}");
        if (!desc.isEmpty()) {
            if (singleCircuit.isEmpty()) {
                singleCircuit = lengthByLabel(desc, "单回架空线路");
            }
            if (doubleCircuit.isEmpty()) {
                doubleCircuit = lengthByLabel(desc, "双回架空线路");
            }
            if (cable.isEmpty()) {
                cable = lengthByLabel(desc, "电缆");
            }
            if (overhead.isEmpty()) {
                BigDecimal sum = BigDecimal.ZERO;
                boolean hasPart = false;
                if (!singleCircuit.isEmpty()) {
                    sum = sum.add(new BigDecimal(singleCircuit));
                    hasPart = true;
                }
                if (!doubleCircuit.isEmpty()) {
                    sum = sum.add(new BigDecimal(doubleCircuit));
                    hasPart = true;
                }
                if (hasPart) {
                    overhead = sum.stripTrailingZeros().toPlainString();
                } else {
                    overhead = lengthByLabel(desc, "总长");
                }
            }
        }
        return new String[]{overhead, doubleCircuit, singleCircuit, cable};
    }

    private String lengthByLabel(String text, String label) {
        if (text == null || text.isEmpty() || label == null) {
            return "";
        }
        Matcher matcher = Pattern.compile(Pattern.quote(label) + "[^\\d]{0,12}(\\d+(?:\\.\\d+)?)\\s*(?:km|m|公里|米)?",
                Pattern.CASE_INSENSITIVE).matcher(text);
        if (!matcher.find()) {
            return "";
        }
        return new BigDecimal(matcher.group(1)).stripTrailingZeros().toPlainString();
    }

    private boolean isZeroNumber(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        try {
            return new BigDecimal(text.trim()).compareTo(BigDecimal.ZERO) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 送出工程 + 集电线路描述
     *
     * 模板：
     *   本项目{升压站类型}新建1座{升压站额定电压}升压站以一回{升压站额定电压}{送出线路方式}
     *   接入{接入站名称}。{送出工程描述}本项目集电线路采用{集电线路铺设方式}方式。{集电线路长度}。
     */
    private String buildDeliveryAndCollectorLineDesc(Map<String, String> reportParams,
                                                     List<AiProjectFileRespDTO> supDocs) {

        // ==================== 1. 取参数 ====================
        String boosterStationType = getStr(reportParams, "${booster_station_construction_type}");
        String boosterStationVoltage = withKv(firstNonBlank(reportParams,
                "${proposed_connected_rated_voltage_substation}"));

        String transmissionLineType = getStr(reportParams, "${transmission_line_type}");
        FileContent accessContent = recognitionOf(findSupDoc(supDocs, "接入批复", "接入系统批复", "接入意见", "接入报告"));
        String gridStationName = firstNonBlank(reportParams, "${access_substation_info}", "${grid_station_name}");
        if (gridStationName.isEmpty() && accessContent != null) {
            gridStationName = str(accessContent.getAccessStationName());
        }
        String gridConnectionDistance = stripLengthUnit(getStr(reportParams, "${grid_connection_distance}"));
        if (gridConnectionDistance.isEmpty() && accessContent != null) {
            gridConnectionDistance = stripLengthUnit(str(accessContent.getAccessDistance()));
        }
        // 送出工程费：接入批复/意见/报告优先，取不到再用 ${delivery_project}
        String deliveryProject = "";
        if (accessContent != null) {
            deliveryProject = numberText(str(accessContent.getAccessApprovalInvestment()));
        }
        if (deliveryProject.isEmpty() || isZeroNumber(deliveryProject)) {
            deliveryProject = numberText(getStr(reportParams, "${delivery_project}"));
        }
        if (isZeroNumber(deliveryProject)) {
            deliveryProject = "";
        }

        String methodLaying = getStr(reportParams, "${method_laying_collector_lines}");
        String[] collectorLengths = resolveCollectorLengths(reportParams);
        String newOverheadLength = collectorLengths[0];
        String doubleCircuitLength = collectorLengths[1];
        String singleCircuitLength = collectorLengths[2];
        String buriedCableLength = collectorLengths[3];

        // ==================== 2. 送出线路方式（默认架空线路） ====================
        if (transmissionLineType.isEmpty()) {
            transmissionLineType = "架空线路";
        }

        // ==================== 3. 送出工程描述 ====================
        StringBuilder deliveryDesc = new StringBuilder();
        boolean hasDistance = !gridConnectionDistance.isEmpty();
        boolean hasDeliveryProject = !deliveryProject.isEmpty();

        if (hasDistance) {
            deliveryDesc.append("送出线路长度").append(gridConnectionDistance).append("km");
            deliveryDesc.append(hasDeliveryProject ? "，" : "。");
        }
        if (hasDeliveryProject) {
            deliveryDesc.append("送出工程费用为").append(deliveryProject).append("万元。");
        }

        // ==================== 4. 集电线路长度 ====================
        String collectorLineLength = buildCollectorLineLengthDesc(
                newOverheadLength, doubleCircuitLength, singleCircuitLength, buriedCableLength);

        // ==================== 5. 拼接模板 ====================
        // 类型本身已是“新建”时不再重复；扩建不套“新建”
        String typePhrase;
        if (boosterStationType.isEmpty() || boosterStationType.contains("新建")) {
            typePhrase = "新建1座";
        } else {
            typePhrase = boosterStationType + "1座";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("本项目").append(typePhrase).append(boosterStationVoltage).append("升压站以一回")
                .append(boosterStationVoltage).append(transmissionLineType)
                .append("接入").append(gridStationName).append("。")
                .append(deliveryDesc)
                .append("本项目集电线路采用").append(methodLaying).append("方式。");
        if (!collectorLineLength.isEmpty()) {
            sb.append(collectorLineLength);
            if (!collectorLineLength.endsWith("。")) {
                sb.append("。");
            }
        }

        return sb.toString();
    }


    /**
     * 限电率描述
     *
     * 规则：
     *   限电比例 = 0 或 空 -> 返回空
     *   限电比例 != 0 -> 按模板拼接：
     *     本项目可研阶段限电率按照【限电比例】%考虑，
     *     弃电后限电年上网电量【限电年上网电量】万kWh，
     *     等效满负荷小时数【限电等效满负荷小时数】h。
     *
     * 弃电后电量/小时 = 原值 × (1 - 限电比例)。
     * 多年限电按各段年数加权后除以 20 年；未覆盖年份按不限电计。
     * 限电比例为 0 或取不到时返回空。
     */
    private String buildPowerLimitDesc(Map<String, String> reportParams) {
        CurtailmentPlan plan = parseCurtailmentPlan(reportParams);
        if (plan.isEmpty()) {
            return "";
        }

        double yearPower = parseDoubleSafe(getStr(reportParams, "${projectSelectedDeviceYearPower}"));
        double fullLoadHours = parseDoubleSafe(firstNonBlank(reportParams,
                "${projectSelectedDeviceFullLoadHours}", "${equivalent_full_hours}"));

        String limitedYearPower = formatNum(plan.afterCurtailment(yearPower));
        String limitedFullLoadHours = formatNum(plan.afterCurtailment(fullLoadHours));

        StringBuilder sb = new StringBuilder("本项目可研阶段限电率按照");
        sb.append(powerLimitRatePhrase(plan));
        sb.append("考虑，弃电后限电年上网电量").append(limitedYearPower)
                .append("万kWh，等效满负荷小时数").append(limitedFullLoadHours).append("h。");
        return sb.toString();
    }

    /** 取值：兼容带 ${} 和不带 ${} 的参数名，null 或空返回空串 */
    private String getStr(Map<String, String> params, String key) {
        if (params == null || key == null) return "";
        Object o = params.get(key);
        if (o == null && key.startsWith("${") && key.endsWith("}") && key.length() > 3) {
            o = params.get(key.substring(2, key.length() - 1));
        } else if (o == null && !key.startsWith("${")) {
            o = params.get("${" + key + "}");
        }
        if (o == null) return "";
        String text = o.toString().trim();
        return "null".equalsIgnoreCase(text) ? "" : text;
    }

    private String firstNonBlank(Map<String, String> params, String... keys) {
        if (keys == null) return "";
        for (String key : keys) {
            String value = getStr(params, key);
            if (!value.isEmpty()) {
                return value;
            }
        }
        return "";
    }

    /** 安全转 double */
    private  double parseDoubleSafe(String s) {
        if (s == null || s.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(s.replaceAll("[^0-9.\\-]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private String getCompanyOpinion(String toNode) {
        if ("to新能源公司".equals(toNode)) {
            return "项目公司意见";
        } else if ("to陕西公司".equals(toNode)) {
            return "新能源公司意见";
        } else if ("to集团".equals(toNode)) {
            return "陕西公司意见";
        }
        return "";
    }


    /**
     * 从文号中截取年度，例如：
     * 陕发改能新能源〔2024〕1702号 -> 2024
     */
    private String extractYear(String dispatchNo) {
        if (dispatchNo == null) return "";
        Matcher m = Pattern.compile("(20\\d{2})").matcher(dispatchNo);
        return m.find() ? m.group(1) : "";
    }

    /**
     * 格式化日期为 "2024年10月13日"
     */
    private String formatDate(LocalDateTime date) {
        if (date == null || date.getYear() < 1990) return "";
        return date.format(DateTimeFormatter.ofPattern("yyyy年M月d日"));
    }

    /** 运营期年数，多年限电按此年数做加权平均 */
    private static final int OPERATING_YEARS = 20;

    private static final Pattern CURTAILMENT_SEGMENT = Pattern.compile(
            "第?\\s*(\\d+)\\s*年?\\s*[~～\\-—到至]+\\s*第?\\s*(\\d+)\\s*年?\\s*(?:为|按|按照)?\\s*(\\d+(?:\\.\\d+)?)\\s*%?");

    /**
     * 限电比例。rate 为百分数，3 表示 3%。
     * 弃电后数值 = 原值 × (1 - rate/100)。多年分段按年数加权，未覆盖年份按不限电，除以 20。
     */
    private static class CurtailmentPlan {
        private final List<CurtailmentSegment> segments;

        private CurtailmentPlan(List<CurtailmentSegment> segments) {
            this.segments = segments == null ? Collections.emptyList() : segments;
        }

        private boolean isEmpty() {
            if (segments.isEmpty()) {
                return true;
            }
            for (CurtailmentSegment segment : segments) {
                if (Math.abs(segment.rate) > 1e-9) {
                    return false;
                }
            }
            return true;
        }

        private boolean isSingle() {
            return segments.size() == 1;
        }

        private boolean hasYearRanges() {
            if (segments.size() <= 1) {
                return false;
            }
            for (CurtailmentSegment segment : segments) {
                if (!segment.ranged) {
                    return false;
                }
            }
            return true;
        }

        private double afterCurtailment(double base) {
            if (base == 0 || segments.isEmpty()) {
                return base;
            }
            if (segments.size() == 1) {
                return base * (1 - segments.get(0).rate / 100.0);
            }
            boolean missingYears = false;
            for (CurtailmentSegment segment : segments) {
                if (!segment.ranged) {
                    missingYears = true;
                    break;
                }
            }
            // 只有比例、没有年份时，按各段简单平均，避免把其余年份当成不限电
            if (missingYears) {
                double factor = 0;
                for (CurtailmentSegment segment : segments) {
                    factor += 1 - segment.rate / 100.0;
                }
                return base * factor / segments.size();
            }
            double sum = 0;
            int covered = 0;
            for (CurtailmentSegment segment : segments) {
                int years = segment.years();
                if (years <= 0) {
                    continue;
                }
                sum += base * years * (1 - segment.rate / 100.0);
                covered += years;
            }
            if (covered <= 0) {
                return base;
            }
            int divisor = OPERATING_YEARS;
            if (covered < OPERATING_YEARS) {
                sum += base * (OPERATING_YEARS - covered);
            } else if (covered > OPERATING_YEARS) {
                divisor = covered;
            }
            return sum / divisor;
        }
    }

    private static class CurtailmentSegment {
        private final int startYear;
        private final int endYear;
        private final double rate;
        /** false 表示原始数据没有年份，只是一个比例 */
        private final boolean ranged;

        private CurtailmentSegment(int startYear, int endYear, double rate) {
            this(startYear, endYear, rate, true);
        }

        private CurtailmentSegment(int startYear, int endYear, double rate, boolean ranged) {
            this.startYear = startYear;
            this.endYear = endYear;
            this.rate = rate;
            this.ranged = ranged;
        }

        private int years() {
            return Math.max(0, endYear - startYear + 1);
        }
    }

    private CurtailmentPlan parseCurtailmentPlan(Map<String, String> params) {
        String segmentedRaw = firstNonBlank(params,
                "${curtailment_rate_segmented}", "${explanation_power_limitation_calculation}");
        List<CurtailmentSegment> segmented = parseCurtailmentText(segmentedRaw);
        if (segmented.size() > 1) {
            return new CurtailmentPlan(segmented);
        }
        String singleRaw = firstNonBlank(params,
                "${curtailment_rate_single}", "${限电比例}", "${power_rationing_ratio}");
        List<CurtailmentSegment> single = parseCurtailmentText(singleRaw);
        if (!single.isEmpty()) {
            return new CurtailmentPlan(single);
        }
        if (!segmented.isEmpty()) {
            return new CurtailmentPlan(segmented);
        }
        return new CurtailmentPlan(Collections.emptyList());
    }

    private List<CurtailmentSegment> parseCurtailmentText(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String text = raw.trim();
        List<CurtailmentSegment> fromJson = parseCurtailmentJson(text);
        if (!fromJson.isEmpty()) {
            return fromJson;
        }
        List<CurtailmentSegment> fromText = new ArrayList<>();
        Matcher matcher = CURTAILMENT_SEGMENT.matcher(text);
        while (matcher.find()) {
            int start = Integer.parseInt(matcher.group(1));
            int end = Integer.parseInt(matcher.group(2));
            if (end < start) {
                int tmp = start;
                start = end;
                end = tmp;
            }
            String rateText = percentPointsText(matcher.group(3));
            if (rateText.isEmpty()) {
                continue;
            }
            fromText.add(new CurtailmentSegment(start, end, Double.parseDouble(rateText)));
        }
        if (!fromText.isEmpty()) {
            return fromText;
        }
        String single = percentPointsText(text);
        if (!single.isEmpty()) {
            return Collections.singletonList(new CurtailmentSegment(1, 1, Double.parseDouble(single)));
        }
        return Collections.emptyList();
    }

    private List<CurtailmentSegment> parseCurtailmentJson(String text) {
        if (!JSONUtil.isTypeJSONArray(text)) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = JSONUtil.parseArray(text);
            if (array.isEmpty()) {
                return Collections.emptyList();
            }
            boolean allNumber = true;
            List<Double> yearly = new ArrayList<>();
            List<CurtailmentSegment> objects = new ArrayList<>();
            for (int i = 0; i < array.size(); i++) {
                Object item = array.get(i);
                if (item instanceof JSONObject) {
                    allNumber = false;
                    JSONObject obj = (JSONObject) item;
                    String rateText = percentPointsText(jsonStr(obj, "rate", "ratio", "value",
                            "curtailmentRate", "powerRationingRatio", "限电比例"));
                    if (rateText.isEmpty()) {
                        continue;
                    }
                    Integer start = jsonInt(obj, "startYear", "start", "from", "yearStart", "begin");
                    Integer end = jsonInt(obj, "endYear", "end", "to", "yearEnd");
                    double rate = Double.parseDouble(rateText);
                    if (start == null || end == null) {
                        objects.add(new CurtailmentSegment(1, 1, rate, false));
                    } else {
                        int s = start;
                        int e = end;
                        if (e < s) {
                            int tmp = s;
                            s = e;
                            e = tmp;
                        }
                        objects.add(new CurtailmentSegment(s, e, rate));
                    }
                } else {
                    String rateText = percentPointsText(String.valueOf(item));
                    if (rateText.isEmpty()) {
                        allNumber = false;
                    } else {
                        yearly.add(Double.parseDouble(rateText));
                    }
                }
            }
            if (!objects.isEmpty()) {
                return objects;
            }
            if (allNumber && !yearly.isEmpty() && (yearly.size() == 1 || yearly.size() >= OPERATING_YEARS)) {
                return mergeYearlyRates(yearly);
            }
        } catch (Exception e) {
            log.warn("解析限电比例失败: {}", text, e);
        }
        return Collections.emptyList();
    }

    private List<CurtailmentSegment> mergeYearlyRates(List<Double> yearly) {
        List<CurtailmentSegment> segments = new ArrayList<>();
        int i = 0;
        while (i < yearly.size()) {
            int j = i;
            while (j + 1 < yearly.size() && Math.abs(yearly.get(j + 1) - yearly.get(i)) < 1e-9) {
                j++;
            }
            segments.add(new CurtailmentSegment(i + 1, j + 1, yearly.get(i)));
            i = j + 1;
        }
        return segments;
    }

    /** 单值：3%；多年：第1年～第13年3%考虑，第14年～第20年3.5%（末段的“考虑”由调用方补） */
    private String powerLimitRatePhrase(CurtailmentPlan plan) {
        if (plan.isSingle() || !plan.hasYearRanges()) {
            return joinRates(plan);
        }
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < plan.segments.size(); i++) {
            CurtailmentSegment segment = plan.segments.get(i);
            String piece = "第" + segment.startYear + "年～第" + segment.endYear + "年"
                    + formatNum(segment.rate) + "%";
            if (i < plan.segments.size() - 1) {
                piece = piece + "考虑";
            }
            parts.add(piece);
        }
        return String.join("，", parts);
    }

    private String buildInvestmentCurtailmentDesc(CurtailmentPlan plan) {
        if (plan.isEmpty()) {
            return "";
        }
        if (plan.isSingle() || !plan.hasYearRanges()) {
            return "根据接入系统批复，本项目弃电率为" + joinRates(plan) + "。";
        }
        List<String> parts = new ArrayList<>();
        for (CurtailmentSegment segment : plan.segments) {
            parts.add("第" + segment.startYear + "～" + segment.endYear + "年为" + formatNum(segment.rate) + "%");
        }
        return "根据接入系统批复，本项目弃电率" + String.join("，", parts) + "。";
    }

    private String buildAbsorpCurtailmentDesc(CurtailmentPlan plan) {
        if (plan.isEmpty()) {
            return "";
        }
        if (plan.isSingle() || !plan.hasYearRanges()) {
            return "，本项目弃电率按照" + joinRates(plan) + "考虑";
        }
        List<String> parts = new ArrayList<>();
        for (CurtailmentSegment segment : plan.segments) {
            parts.add("第" + segment.startYear + "年～第" + segment.endYear + "年" + formatNum(segment.rate) + "%");
        }
        return "，本项目弃电率按照" + String.join("、", parts) + "考虑";
    }

    private String joinRates(CurtailmentPlan plan) {
        List<String> rates = new ArrayList<>();
        for (CurtailmentSegment segment : plan.segments) {
            rates.add(formatNum(segment.rate) + "%");
        }
        return String.join("、", rates);
    }

    /**
     * 6.5 / 6.5% / 0.065 统一成百分数文本 6.5。
     * 不带 % 且绝对值在 (0, 1] 时按小数比例换算。
     */
    private String percentPointsText(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        boolean hasPercent = trimmed.contains("%") || trimmed.contains("％");
        String num = trimmed.replace("%", "").replace("％", "").replace(",", "").replace("，", "").trim();
        if (!num.matches("-?\\d+(\\.\\d+)?")) {
            return "";
        }
        BigDecimal value = new BigDecimal(num);
        if (!hasPercent && value.abs().compareTo(BigDecimal.ZERO) > 0
                && value.abs().compareTo(BigDecimal.ONE) <= 0) {
            value = value.multiply(BigDecimal.valueOf(100));
        }
        return value.stripTrailingZeros().toPlainString();
    }

    private String formatNum(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "0";
        }
        return new BigDecimal(Double.toString(value))
                .setScale(2, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }

    private String withKv(String voltage) {
        if (voltage == null || voltage.trim().isEmpty()) {
            return "";
        }
        String value = voltage.trim();
        if (value.toLowerCase(Locale.ROOT).contains("kv")) {
            return value;
        }
        return value + "kV";
    }

    private String voltageNumber(String voltage) {
        if (voltage == null) {
            return "";
        }
        return voltage.replaceAll("(?i)\\s*kv", "").trim();
    }

    private String stripLengthUnit(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().replaceAll("(?i)\\s*(km|公里|千米)$", "").trim();
    }

    /**
     * 永久用地面积。带公顷/亩/㎡按单位换算；整段是纯数字时按㎡（可研永久征地）。
     */
    private String formatLandArea(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        String text = raw.trim();
        Matcher hectareMatcher = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*公顷").matcher(text);
        if (hectareMatcher.find()) {
            return hectareAndMu(new BigDecimal(hectareMatcher.group(1)));
        }
        Matcher muMatcher = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*亩").matcher(text);
        if (muMatcher.find()) {
            BigDecimal mu = new BigDecimal(muMatcher.group(1));
            BigDecimal hectare = mu.divide(BigDecimal.valueOf(15), 4, RoundingMode.HALF_UP);
            return hectareAndMu(hectare);
        }
        Matcher sqmMatcher = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:m²|㎡|平方米|m2)", Pattern.CASE_INSENSITIVE)
                .matcher(text);
        if (sqmMatcher.find()) {
            return hectareAndMu(new BigDecimal(sqmMatcher.group(1))
                    .divide(BigDecimal.valueOf(10000), 4, RoundingMode.HALF_UP));
        }
        if (text.matches("\\d+(?:\\.\\d+)?")) {
            return hectareAndMu(new BigDecimal(text).divide(BigDecimal.valueOf(10000), 4, RoundingMode.HALF_UP));
        }
        return "";
    }

    private String hectareAndMu(BigDecimal hectare) {
        BigDecimal mu = hectare.multiply(BigDecimal.valueOf(15)).setScale(2, RoundingMode.HALF_UP);
        return strip(hectare) + "公顷（" + strip(mu) + "亩）";
    }

    private AiProjectFileRespDTO findSupDoc(List<AiProjectFileRespDTO> docs, String... tags) {
        if (docs == null || tags == null) {
            return null;
        }
        for (String tag : tags) {
            for (AiProjectFileRespDTO file : docs) {
                if (file == null || file.getRecognitionContent() == null) {
                    continue;
                }
                if (tag.equals(file.getFileTypeTag())) {
                    return file;
                }
            }
        }
        for (String tag : tags) {
            for (AiProjectFileRespDTO file : docs) {
                if (file == null || file.getRecognitionContent() == null || file.getFileTypeTag() == null) {
                    continue;
                }
                if (file.getFileTypeTag().contains(tag)) {
                    return file;
                }
            }
        }
        return null;
    }

    private FileContent recognitionOf(AiProjectFileRespDTO file) {
        return file == null ? null : file.getRecognitionContent();
    }

    private String resolveDocTitle(AiProjectFileRespDTO file) {
        if (file == null) {
            return "";
        }
        if (file.getRecognitionContent() != null) {
            String title = str(file.getRecognitionContent().getFixedFileTitle());
            if (!title.isEmpty()) {
                return title;
            }
        }
        if (file.getFileUrlList() != null && !file.getFileUrlList().isEmpty()
                && file.getFileUrlList().get(0) != null) {
            return str(file.getFileUrlList().get(0).getFileName());
        }
        return str(file.getFileTypeTag());
    }

    private boolean isFeasibilityReviewFile(AiProjectFileRespDTO file) {
        return file != null && file.getFileTypeTag() != null && file.getFileTypeTag().contains("可研审查");
    }

    private String formatTariffSegments(String raw) {
        if (raw == null || !JSONUtil.isTypeJSONArray(raw)) {
            return "";
        }
        try {
            JSONArray array = JSONUtil.parseArray(raw);
            List<String> parts = new ArrayList<>();
            for (int i = 0; i < array.size(); i++) {
                if (!(array.get(i) instanceof JSONObject)) {
                    return "";
                }
                JSONObject obj = array.getJSONObject(i);
                Integer start = jsonInt(obj, "start", "startYear", "from", "yearStart");
                Integer end = jsonInt(obj, "end", "endYear", "to", "yearEnd");
                String price = jsonStr(obj, "price", "tariff", "value", "gridPrice");
                if (start == null || end == null || price.isEmpty()) {
                    return "";
                }
                if (!price.contains("元")) {
                    price = price + "元/kWh";
                }
                parts.add("第" + start + "～" + end + "年按" + price);
            }
            return String.join("，", parts);
        } catch (Exception e) {
            return "";
        }
    }

    private String buildMainPrice(Map<String, String> reportParams) {
        Map<String, String> indicators = parseIndicatorMap(firstNonBlank(reportParams,
                "${financial_indicators_table}", "${主要财务指标汇总表}", "${SX_financial_table}"));

        String fanPrice = "";
        String sendOut = "";
        List<String> others = new ArrayList<>();
        for (Map.Entry<String, String> entry : indicators.entrySet()) {
            String name = entry.getKey();
            String value = numberText(entry.getValue());
            if (value.isEmpty() || isZeroNumber(value)) {
                continue;
            }
            if (fanPrice.isEmpty() && name.contains("风机") && (name.contains("价") || name.contains("单价"))) {
                fanPrice = value;
                continue;
            }
            if (sendOut.isEmpty() && name.contains("送出")) {
                sendOut = value;
                continue;
            }
            String otherFee = matchOtherFee(name, value);
            if (!otherFee.isEmpty()) {
                others.add(otherFee);
            }
        }
        if (fanPrice.isEmpty()) {
            fanPrice = numberText(firstNonBlank(reportParams, "${turbine_tower_unit_price}"));
        }
        if (fanPrice.isEmpty()) {
            fanPrice = sumUnitPrices(
                    firstNonBlank(reportParams, "${wind_turbine_unit_price}"),
                    firstNonBlank(reportParams, "${wind_turbine_tower_unit_price}"));
        }
        if (sendOut.isEmpty()) {
            String delivery = numberText(getStr(reportParams, "${delivery_project}"));
            if (!isZeroNumber(delivery)) {
                sendOut = delivery;
            }
        }
        if (fanPrice.isEmpty() && others.isEmpty() && sendOut.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        if (!fanPrice.isEmpty()) {
            sb.append("本项目风机价格").append(fanPrice).append("元/kW（含塔筒含运费）计列");
            if (!others.isEmpty() || !sendOut.isEmpty()) {
                sb.append("，");
            } else {
                sb.append("。");
            }
        }
        if (!others.isEmpty()) {
            sb.append(String.join("，", others));
            if (!sendOut.isEmpty()) {
                sb.append("，");
            } else {
                sb.append("。");
            }
        }
        if (!sendOut.isEmpty()) {
            sb.append("送出线路分摊投资").append(sendOut).append("万元。");
        }
        return sb.toString();
    }

    /** 只列出概算里单独列支的费用，财务指标汇总表里的收益率、电量等不写进主要价格。 */
    private String matchOtherFee(String name, String value) {
        if (name.contains("配套产业")) {
            return "配套产业投资为" + value + "万元";
        }
        if (name.contains("感知")) {
            return "新能源场站感知设备暂按" + value + "万元";
        }
        if (name.contains("生产管理平台") || name.contains("智慧")) {
            return "新能源智慧生产管理平台暂按" + value + "万元";
        }
        return "";
    }

    private String sumUnitPrices(String turbine, String tower) {
        String turbineNum = numberText(turbine);
        String towerNum = numberText(tower);
        if (turbineNum.isEmpty() && towerNum.isEmpty()) {
            return "";
        }
        if (turbineNum.isEmpty()) {
            return towerNum;
        }
        if (towerNum.isEmpty()) {
            return turbineNum;
        }
        return new BigDecimal(turbineNum).add(new BigDecimal(towerNum)).stripTrailingZeros().toPlainString();
    }

    private String numberText(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        String text = raw.trim().replace(",", "").replace("，", "");
        text = text.replaceAll("(?i)(元/kw|万元|元)", "").trim();
        if (!text.matches("-?\\d+(\\.\\d+)?")) {
            Matcher matcher = Pattern.compile("-?\\d+(?:\\.\\d+)?").matcher(text);
            if (!matcher.find()) {
                return "";
            }
            text = matcher.group();
        }
        return new BigDecimal(text).stripTrailingZeros().toPlainString();
    }

    private Map<String, String> parseIndicatorMap(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null || json.isEmpty() || !JSONUtil.isTypeJSONArray(json)) {
            return map;
        }
        try {
            JSONArray array = JSONUtil.parseArray(json);
            for (int i = 0; i < array.size(); i++) {
                Object item = array.get(i);
                if (item instanceof JSONObject) {
                    JSONObject obj = (JSONObject) item;
                    String name = jsonStr(obj, "projectName", "name", "itemName", "indicatorName");
                    String value = jsonStr(obj, "numerical", "value", "amount", "price");
                    if (!name.isEmpty() && !value.isEmpty()) {
                        map.put(name, value);
                    }
                } else if (item instanceof JSONArray) {
                    JSONArray row = (JSONArray) item;
                    if (row.size() >= 2) {
                        String name = row.getStr(1);
                        String value = row.getStr(row.size() - 1);
                        if (name != null && value != null && !name.trim().isEmpty() && !value.trim().isEmpty()) {
                            map.put(name.trim(), value.trim());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("解析主要财务指标汇总表失败", e);
        }
        return map;
    }

    private String jsonStr(JSONObject obj, String... keys) {
        if (obj == null || keys == null) {
            return "";
        }
        for (String key : keys) {
            String value = obj.getStr(key);
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return "";
    }

    private Integer jsonInt(JSONObject obj, String... keys) {
        if (obj == null || keys == null) {
            return null;
        }
        for (String key : keys) {
            if (!obj.containsKey(key) || obj.get(key) == null) {
                continue;
            }
            try {
                return obj.getInt(key);
            } catch (Exception ignored) {
                String text = obj.getStr(key);
                if (text != null && text.trim().matches("\\d+")) {
                    return Integer.parseInt(text.trim());
                }
            }
        }
        return null;
    }
}
