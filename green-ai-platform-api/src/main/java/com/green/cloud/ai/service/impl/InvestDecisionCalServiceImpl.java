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

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        log.info("loginUser: {}", loginUser);
        AdminUserRespDTO adminUser = loginUser.getAdminUser();
        String nickname = adminUser.getNickname();
        String mobile = adminUser.getMobile();
        if(StringUtils.isNotBlank(params.getNickname())) {
            nickname = params.getNickname();
        }
        if(StringUtils.isNotBlank(params.getMobile())) {
            mobile = params.getMobile();
        }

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

        // ${经济评价} | ${equityIrrOpinion}
        String equityIrrOpinion = buildEquityIrrOpinion(reportParams);
        resultMap.put("${equityIrrOpinion}", equityIrrOpinion);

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
        // ${防范措施}	${prevent}
        resultMap.put("${prevent}", prevent);


        //todo 需完善有多个限电比例的 ${限电描述} | ${explanat_power_limit_des}
        String powerLimitDesc = buildPowerLimitDesc(reportParams);
        resultMap.put("${explanat_power_limit_des}", powerLimitDesc);

        // ${新建升压站描述} | ${newSubDesc}
        String newSubDesc = buildDeliveryAndCollectorLineDesc(reportParams);
        resultMap.put("${newSubDesc}", newSubDesc);


        // ${消纳分析} ${absorpAnly}
        String absorpAnly = buildAbsorpAnlyDesc(reportParams);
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

        //todo ${主要财务指标汇总表} ${SX_financial_table}  待给出具体封装逻辑
        resultMap.put("${SX_financial_table}", "");

        //todo ${主要价格} ${mainPrice}  依赖 主要财务指标汇总表
        resultMap.put("${mainPrice}", "");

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

        // 2. 相关支持性文件  supDocs
        if (supDocs != null) {
            for (AiProjectFileRespDTO doc : supDocs) {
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
                prefix = "新能源公司" + timePart + "总经理办公会纪要";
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
        List<String> pendingFileTypes = listProjectFileResp.stream()
                .filter(f -> f != null)
                .filter(f -> f.getRecognitionContent() == null)     // 未上传/未取得
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .filter(s -> !s.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());

        // ==================== 2. 拼接 ====================
        String supDocPlan;
        String prevent = "";

        if (pendingFileTypes.isEmpty()) {
            // 全部已上传
            supDocPlan = "在本项目开工前检查落实各项支持性文件，确保项目合法合规开工建设。";
            prevent = "本项目已取得所有支持性文件，无待上传文件。";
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
            // 无文件
            approvalText.append("本项目暂未取得【环保批复】、【水保批复】文件");
        } else {
            for (int i = 0; i < approvalFiles.size(); i++) {
                AiProjectFileRespDTO aiProjectFile = approvalFiles.get(i);
                FileContent content = aiProjectFile.getRecognitionContent();

                String obtainDate = formatDate(content.getObtainDate());       // 2024年10月13日
                String govName = Optional.ofNullable(content.getApprovalUnit()).orElse("");
                String dispatchNo = Optional.ofNullable(content.getDispatchNo()).orElse("");

                // 文件名称：从 fileUrlList 里取 fileName（取第一个附件）
                String docName = Optional.ofNullable(aiProjectFile.getFileUrlList())
                        .filter(list -> !list.isEmpty())
                        .map(list -> list.get(0).getFileName())
                        .orElse("");

                if (i == 0) {
                    // 第一个
                    approvalText.append("本项目于")
                            .append(obtainDate)
                            .append("取得")
                            .append(govName)
                            .append("《").append(docName).append("》")
                            .append("（").append(dispatchNo).append("）")
                            .append("，相关费用按照批复费用列支");
                } else {
                    // 后续
                    approvalText.append("，")
                            .append(obtainDate)
                            .append("取得")
                            .append(govName)
                            .append("《").append(docName).append("》")
                            .append("（").append(dispatchNo).append("）");
                }
            }
            approvalText.append("。");
        }

        return approvalText.toString();
    }

    /**
     * 经济评价
     *
     * 规则：
     *   1. 从 reportParams 取 ${equity_after_tax_internal_rate}
     *   2. >= 6.5 -> "满足"；< 6.5 -> "不满足"
     *   3. 拼接：项目资本金内部收益率为X%，【满足/不满足】集团公司投资收益要求。
     *
     * 取不到值时返回空。
     */
    private String buildEquityIrrOpinion(Map<String, String> reportParams) {

        // ==================== 1. 取资本金内部收益率 ====================
        BigDecimal equityIrr = getBigDecimal(reportParams, "${equity_after_tax_internal_rate}");
        if (equityIrr == null) {
            return "";
        }

        // ==================== 2. 判断是否满足 ====================
        String satisfy = equityIrr.compareTo(new BigDecimal("6.5")) >= 0
                ? "满足" : "不满足";

        // ==================== 3. 拼接 ====================
        return String.format(
                "项目资本金内部收益率为%s%%，%s集团公司投资收益要求。",
                formatDecimal(equityIrr), satisfy);
    }

    /** 格式化 BigDecimal：去掉多余的 0，如 6.60 -> 6.6，6.00 -> 6 */
    private String formatDecimal(BigDecimal v) {
        if (v == null) return "0";
        return v.stripTrailingZeros().toPlainString();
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

        // 未取得（必上传 且 未上传/未识别）
        List<String> pendingTypes = listProjectFileResp.stream()
                .filter(f -> f != null && f.getIsRequiredUpload() == 1)   // 必上传
                .filter(f -> f.getRecognitionContent() == null)           // 未识别=未取得
                .filter(f -> !excludeTypes.contains(f.getFileTypeTag()))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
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
     * 没有贷款意向书时返回空。
     */
    private String buildFundSourceDesc(Map<String, String> reportParams,
                                       List<AiProjectFileRespDTO> listProjectFileResp) {

        // ==================== 1. 找"贷款意向书"文件 ====================
        if (listProjectFileResp == null || listProjectFileResp.isEmpty()) {
            return "";
        }

        AiProjectFileRespDTO loanIntentFile = listProjectFileResp.stream()
                .filter(f -> f != null)
                .filter(f -> "贷款意向书".equals(f.getFileTypeTag()))
                .filter(f -> f.getRecognitionContent() != null)
                .findFirst()
                .orElse(null);

        if (loanIntentFile == null) {
            return "";
        }

        FileContent content = loanIntentFile.getRecognitionContent();

        // ==================== 2. 银行名称 ====================
        String bankName = content.getApprovalUnit();
        if (bankName == null) bankName = "";

        // ==================== 3. 贷款利率：意向书优先，可研报告兜底 ====================
        String loanRate = content.getLoanRate();
        if (StringUtils.isBlank(loanRate)) {
            loanRate = getStr(reportParams, "${long_term_loan_rate}");
        }
        if (loanRate == null) loanRate = "";

        // ==================== 4. 资本金比例、贷款比例 ====================
        BigDecimal capitalRatio = getBigDecimal(reportParams, "${project_funding_ratio}");
        if (capitalRatio == null) {
            capitalRatio = BigDecimal.ZERO;
        }
        // 兼容：字段是 30 或 0.30 两种写法
        if (capitalRatio.compareTo(BigDecimal.ONE) > 0) {
            capitalRatio = capitalRatio.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        }
        BigDecimal loanRatio = BigDecimal.ONE.subtract(capitalRatio);

        // ==================== 5. 拼接 ====================
        String bankPart = bankName.isEmpty() ? "" : bankName + "出具贷款意向书，";

        return String.format(
                "本项目融资方案已落实，项目动态投资的%s为资本金，剩余%s由贷款解决，%s长期贷款利率暂定为%s%%，资金满足项目投资需要。",
                toPercent(capitalRatio),
                toPercent(loanRatio),
                bankPart,
                loanRate
        );
    }

    /** 安全取 BigDecimal */
    private  BigDecimal getBigDecimal(Map<String, String> params, String key) {
        if (params == null) return null;
        Object o = params.get(key);
        if (o == null) return null;
        if (o instanceof BigDecimal) return (BigDecimal) o;
        try {
            return new BigDecimal(o.toString().trim());
        } catch (Exception e) {
            return null;
        }
    }

    private List<List<String>> buildSupDocList(List<AiProjectFileRespDTO> supDocs) {
        // 构建表格数据：List<List<String>>，每行 = [文件名称, 文号, 取得时间, 批准单位]
        List<List<String>> supDocList = new ArrayList<>();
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
        // 取已取得的支持性文件（已上传且已识别），按取得时间由早到晚排序，取类型名拼接
        String supDocTypeList = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)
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

        // ==================== 1. 限电率（单个值） ====================
        String curtailmentRate = getStr(reportParams, "${curtailment_rate_single}");
        String curtailmentDesc = "";
        if (!curtailmentRate.isEmpty()) {
            curtailmentDesc = "根据接入系统批复，本项目弃电率为" + curtailmentRate + "%。";
        }

        // ==================== 2. 上网电价 ====================
        String gridFeedInTariff = getStr(reportParams, "${grid_feed_in_tariff}");
        String tariffDesc = buildTariffDesc(gridFeedInTariff);

        // ==================== 3. 长期贷款利率、资本金占比 ====================
        String longTermLoanRate = getStr(reportParams, "${long_term_loan_rate}");
        String projectFundingRatio = getStr(reportParams, "${project_funding_ratio}");

        // ==================== 4. 年等效满负荷小时 ====================
        // 有限电取限电后满发小时数，无则取满发小时数
        String curtailmentHours = getStr(reportParams, "${curtailment_equivalent_full_load_hours}");
        String normalHours = getStr(reportParams, "${equivalent_full_hours}");
        String fullLoadHours = !curtailmentHours.isEmpty() ? curtailmentHours : normalHours;

        // ==================== 5. 投资描述 ====================
        String investmentDesc = buildInvestmentDesc(reportParams);

        // ==================== 6. 资本金内部收益率 ====================
        String equityIrr = getStr(reportParams, "${equity_internal_return_rate}");
        if (equityIrr.isEmpty()) {
            equityIrr = getStr(reportParams, "${equity_after_tax_internal_rate}");
        }
        if (equityIrr.isEmpty()) {
            equityIrr = "6.6";
        }

        // ==================== 7. 是否满足 ====================
        String isSatisfied;
        double irrValue = parseDoubleSafe(equityIrr);
        isSatisfied = irrValue >= 6.5 ? "满足" : "不满足";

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
        if (t.contains("年") && t.contains("按")) {
            return t;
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
        String meetingTime = getMeetingMinutesDate(nodeFiles);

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
        String voltage = getStr(reportParams, "${proposed_connected_rated_voltage_substation}"); // 升压站电压
        String gridStationName = getStr(reportParams, "${grid_station_name}");                    // 接入站名称
        String gridDistance = getStr(reportParams, "${grid_connection_distance}");                // 送出距离
        String conductorSection = getStr(reportParams, "${outlet_conductor_section}");            // 导线截面

        // ==================== 2. 找"接入批复"文件 ====================
        FileContent accessContent = null;
        if (supDocs != null) {
            for (AiProjectFileRespDTO file : supDocs) {
                if (file == null) continue;
                if (!"接入批复".equals(file.getFileTypeTag())) continue;
                if (file.getFileUrlList() == null || file.getFileUrlList().isEmpty()) continue;
                if (file.getRecognitionContent() == null) continue;
                accessContent = file.getRecognitionContent();
                break;
            }
        }

        // ==================== 3. 拼接 ====================
        StringBuilder sb = new StringBuilder();

        if (accessContent != null) {
            // ---------- 有接入批复 ----------
            LocalDateTime obtainDate = accessContent.getObtainDate();
            String obtainDateStr = obtainDate == null ? ""
                    : obtainDate.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));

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

        // ==================== 1. 找"用地预审"文件 ====================
        FileContent landContent = null;
        if (supDocs != null) {
            for (AiProjectFileRespDTO file : supDocs) {
                if (file == null) continue;
                if (!"用地预审".equals(file.getFileTypeTag())) continue;
                if (file.getFileUrlList() == null || file.getFileUrlList().isEmpty()) continue;
                if (file.getRecognitionContent() == null) continue;
                landContent = file.getRecognitionContent();
                break;
            }
        }

        // ==================== 2. 批准单位、文件名称、文号 ====================
        String approvalUnit = "";
        String fileTitle = "";
        String dispatchNo = "";

        if (landContent != null) {
            approvalUnit = str(landContent.getApprovalUnit());
            fileTitle = str(landContent.getFixedFileTitle());
            dispatchNo = str(landContent.getDispatchNo());
        }

        // ==================== 3. 永久用地面积 ====================
        // 优先从 FileContent 取
        String landAreaStr = "";
        if (landContent != null) {
             landAreaStr = str(landContent.getLandControl());
        }

        // 可研报告兜底：${permanent_land_wind_farms}，单位 ㎡
        if (landAreaStr.isEmpty()) {
            landAreaStr = getStr(reportParams, "${permanent_land_wind_farms}");
        }

        // 换算成 公顷 / 亩
        String landAreaDesc = "";
        if (!landAreaStr.isEmpty()) {
            double sqm = parseDoubleSafe(landAreaStr);
            if (sqm > 0) {
                BigDecimal hectare = BigDecimal.valueOf(sqm)
                        .divide(BigDecimal.valueOf(10000), 2, RoundingMode.HALF_UP);
                BigDecimal mu = hectare.multiply(BigDecimal.valueOf(15))
                        .setScale(2, RoundingMode.HALF_UP);
                landAreaDesc = strip(hectare) + "公顷（" + strip(mu) + "亩）";
            }
        }

        // ==================== 4. 用地涉及 ====================
        String boosterType = getStr(reportParams, "${booster_station_construction_type}");
        String landInvolve = boosterType.contains("新建") ? "升压站及风机基础" : "风机基础";

        // ==================== 5. 拼接模板 ====================
        StringBuilder sb = new StringBuilder();
        sb.append("根据");
        if (!approvalUnit.isEmpty()) sb.append(approvalUnit);
        if (!fileTitle.isEmpty()) sb.append("《").append(fileTitle).append("》");
        if (!dispatchNo.isEmpty()) sb.append("（").append(dispatchNo).append("）");
        sb.append("，项目永久用地面积").append(landAreaDesc)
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
     * 送出线路长度描述
     *   架空线路 -> 架空线路xxkm，电缆线路xxkm
     *   电缆直埋 -> 电缆线路xxkm
     */
    private String buildLineLengthDesc(String transmissionLineType,
                                       String overheadLength,
                                       String cableLength) {
        boolean hasOverhead = !overheadLength.isEmpty() && parseDoubleSafe(overheadLength) > 0;
        boolean hasCable = !cableLength.isEmpty() && parseDoubleSafe(cableLength) > 0;

        StringBuilder sb = new StringBuilder();
        if (transmissionLineType.contains("电缆")) {
            if (hasCable) {
                sb.append("电缆线路约").append(cableLength).append("km");
            }
        } else {
            // 架空线路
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
    private String buildAbsorpAnlyDesc(Map<String, String> reportParams) {

        // ==================== 1. 取参数 ====================
        String voltage = getStr(reportParams, "${proposed_connected_rated_voltage_substation}"); // 升压站额定电压
        String gridStationName = getStr(reportParams, "${grid_station_name}");                    // 接入站名称
        String transmissionLineType = getStr(reportParams, "${transmission_line_type}");          // 送出线路敷设方式
        String methodLaying = getStr(reportParams, "${method_laying_collector_lines}");            // 集电线路敷设方式
        String overheadLength = getStr(reportParams, "${new_overhead_line_length}");               // 架空长度
        String cableLength = getStr(reportParams, "${buried_cable_length}");                       // 电缆长度
        String curtailmentRate = getStr(reportParams, "${curtailment_rate_single}");               // 弃电率(限电比例)

        // ==================== 2. 送出线路敷设方式 ====================
        if (transmissionLineType.isEmpty()) {
            transmissionLineType = "架空线路";
        }

        // ==================== 3. 送出线路长度描述 ====================
        String lineLengthDesc = buildLineLengthDesc(transmissionLineType, overheadLength, cableLength);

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
        String curtailmentPart = "";
        if (!curtailmentRate.isEmpty() && parseDoubleSafe(curtailmentRate) != 0) {
            curtailmentPart = "，本项目弃电率按照" + curtailmentRate + "%考虑";
        }

        // ==================== 7. 拼接模板 ====================
        StringBuilder sb = new StringBuilder();
        sb.append("本项目新建1座").append(voltage).append("kV升压站，")
                .append("以一回").append(voltage).append("kV线路接入").append(gridStationName).append("，")
                .append("新建").append(lineLengthDesc)
                .append("送出方式为").append(transmissionLineType).append("。")
                .append("集电线路采用").append(collectorMethodDesc).append("的敷设方案，")
                .append(collectorLengthDesc)
                .append(curtailmentPart).append("。");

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
     * 送出工程 + 集电线路描述
     *
     * 模板：
     *   本项目{升压站类型}新建1座{升压站额定电压}升压站以一回{升压站额定电压}{送出线路方式}
     *   接入{接入站名称}。{送出工程描述}本项目集电线路采用{集电线路铺设方式}方式。{集电线路长度}。
     */
    private String buildDeliveryAndCollectorLineDesc(Map<String, String> reportParams) {

        // ==================== 1. 取参数 ====================
        // 升压站
        String boosterStationType = getStr(reportParams, "${booster_station_construction_type}");          // 新建/扩建
        String boosterStationVoltage = getStr(reportParams, "${proposed_connected_rated_voltage_substation}"); // 升压站额定电压

        // 送出线路
        String transmissionLineType = getStr(reportParams, "${transmission_line_type}");                  // 架空/电缆
        String gridStationName = getStr(reportParams, "${grid_station_name}");                             // 接入站名称
        String gridConnectionDistance = getStr(reportParams, "${grid_connection_distance}");              // 送出线路长度
        String deliveryProject = getStr(reportParams, "${delivery_project}");                              // 送出工程费用

        // 集电线路
        String methodLaying = getStr(reportParams, "${method_laying_collector_lines}");                    // 敷设方式
        String newOverheadLength = getStr(reportParams, "${new_overhead_line_length}");                    // 架空总长
        String doubleCircuitLength = getStr(reportParams, "${double_circuit_overhead_line_length}");       // 双回
        String singleCircuitLength = getStr(reportParams, "${single_circuit_overhead_line_length}");       // 单回
        String buriedCableLength = getStr(reportParams, "${buried_cable_length}");                         // 电缆直埋

        // ==================== 2. 送出线路方式（默认架空线路） ====================
        if (transmissionLineType.isEmpty()) {
            transmissionLineType = "架空线路";
        }

        // ==================== 3. 送出工程描述 ====================
        StringBuilder deliveryDesc = new StringBuilder();
        boolean hasDistance = !gridConnectionDistance.isEmpty();
        boolean hasDeliveryProject = !deliveryProject.isEmpty();

        if (hasDistance || hasDeliveryProject) {
            deliveryDesc.append("送出线路长度");
            deliveryDesc.append(hasDistance ? gridConnectionDistance : "0").append("km");
            deliveryDesc.append("，送出工程费用为");
            deliveryDesc.append(hasDeliveryProject ? deliveryProject : "0").append("万元。");
        }

        // ==================== 4. 集电线路长度 ====================
        String collectorLineLength = buildCollectorLineLengthDesc(
                newOverheadLength, doubleCircuitLength, singleCircuitLength, buriedCableLength);

        // ==================== 5. 拼接模板 ====================
        StringBuilder sb = new StringBuilder();
        sb.append("本项目").append(boosterStationType)
                .append("新建1座").append(boosterStationVoltage).append("升压站以一回")
                .append(boosterStationVoltage).append(transmissionLineType)
                .append("接入").append(gridStationName).append("。")
                .append(deliveryDesc)
                .append("本项目集电线路采用").append(methodLaying).append("方式。")
                .append(collectorLineLength).append("。");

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
     *   限电年上网电量 = 年上网电量 * 限电比例%
     *   限电等效满负荷小时数 = 等效满负荷小时数 * 限电比例%
     */
    private String buildPowerLimitDesc(Map<String, String> reportParams) {
        // ---------- 1. 取参数 ----------
        String curtailmentRateStr = getStr(reportParams, "${curtailment_rate_single}");       // 限电比例(%)
        String yearPowerStr = getStr(reportParams, "${projectSelectedDeviceYearPower}");     // 年上网电量(万kWh)
        String fullLoadHoursStr = getStr(reportParams, "${projectSelectedDeviceFullLoadHours}"); // 等效满负荷小时数(h)

        // ---------- 2. 限电比例为空或 0 -> 返回空 ----------
        if (curtailmentRateStr.isEmpty()) {
            return "";
        }

        double curtailmentRate = parseDoubleSafe(curtailmentRateStr);
        if (curtailmentRate == 0) {
            return "";
        }

        // ---------- 3. 计算限电后电量、小时数 ----------
        double yearPower = parseDoubleSafe(yearPowerStr);
        double fullLoadHours = parseDoubleSafe(fullLoadHoursStr);

        // 限电年上网电量 = 年上网电量 * 限电比例%
        double limitedYearPower = yearPower * curtailmentRate / 100.0;
        // 限电等效满负荷小时数 = 等效满负荷小时数 * 限电比例%
        double limitedFullLoadHours = fullLoadHours * curtailmentRate / 100.0;

        // ---------- 4. 拼接模板 ----------
        return "本项目可研阶段限电率按照" + format(curtailmentRate) + "%考虑，"
                + "弃电后限电年上网电量" + format(limitedYearPower) + "万kWh，"
                + "等效满负荷小时数" + format(limitedFullLoadHours) + "h。";
    }

    /** 取值：null 或空返回空串 */
    private  String getStr(Map<String, String> params, String key) {
        if (params == null) return "";
        Object o = params.get(key);
        return o == null ? "" : o.toString().trim();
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

    /** 格式化：去掉多余小数，如 10.00 -> 10，10.50 -> 10.5 */
    private  String format(double v) {
        java.text.DecimalFormat df = new java.text.DecimalFormat("#.##");
        return df.format(v);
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
     * 比例转百分比字符串，如 0.20 -> "20%"
     */
    private String toPercent(BigDecimal ratio) {
        if (ratio == null) return "";
        return ratio.multiply(BigDecimal.valueOf(100))
                .stripTrailingZeros()
                .toPlainString() + "%";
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
        if (date == null) return "";
        return date.format(DateTimeFormatter.ofPattern("yyyy年M月d日"));
    }
}
