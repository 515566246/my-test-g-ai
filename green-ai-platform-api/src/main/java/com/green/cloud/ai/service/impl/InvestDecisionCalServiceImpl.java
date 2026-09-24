package com.green.cloud.ai.service.impl;

import com.green.cloud.ai.api.dto.req.ai.FileContent;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.enums.ProjectStageFileEnum;
import com.green.cloud.ai.service.*;
import com.green.cloud.ai.service.param.process.ReportParamProcessService;
import com.green.cloud.framework.security.core.dto.AdminUserRespDTO;
import com.green.cloud.framework.security.core.dto.LoginUser;
import com.green.cloud.framework.security.core.util.SecurityFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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

    @Override
    public Map<String, Object> calcInvestDecision(Map<String, Object> params) {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        AdminUserRespDTO adminUser = loginUser.getAdminUser();
        String nickname = adminUser.getNickname();
        String mobile = adminUser.getMobile();
        Map<String, Object> resultMap = new HashMap<>();
        Long aiProjectId = (Long) params.get("aiProjectId");

        AiProject aiProject = aiProjectService.getAiProject(aiProjectId);
        // ${项目地址} | ${projAddr}
        resultMap.put("${projAddr}", aiProject.getAddress());
        // ${联系人信息} | ${contact}
        resultMap.put("${contact}", nickname+" "+mobile);


        // 获取项目关联的所有支持性文件（判空处理）
        List<AiProjectFileRespDTO> listProjectFileResp =
                Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(
                                aiProjectId, ProjectStageFileEnum.INVESTMENT_DECISION_MATERIALS.getCode()))
                        .orElse(Collections.emptyList());

        // ============ 1. 竞配指标 ============
        StringBuilder preProg = new StringBuilder();
        AiProjectFileRespDTO jingPeiFile = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)  // 已上传且已识别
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

        // ============ 2. 其他已取得 / 未取得支持性文件 ============
        // 需要排除的类型：竞配指标、可研报告、可研审查
        Set<String> excludeTypes = Set.of("竞配指标", "可研报告", "可研审查");

        // 已取得（已上传且识别内容非空）
        List<String> obtainedTypes = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)
                .filter(f -> !excludeTypes.contains(f.getFileTypeTag()))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .distinct()
                .collect(Collectors.toList());

        // 未取得（必上传 且 未上传/未识别）
        List<String> pendingTypes = listProjectFileResp.stream()
                .filter(f -> f.getIsRequiredUpload() == 1)          // 必上传
                .filter(f -> f.getRecognitionContent() == null)     // 未识别=未取得
                .filter(f -> !excludeTypes.contains(f.getFileTypeTag()))
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .distinct()
                .collect(Collectors.toList());

        preProg.append("\n")
                .append("本项目已取得")
                .append(String.join("、", obtainedTypes))
                .append("等手续。")
                .append(String.join("、", pendingTypes))
                .append("正在对接争取中。");

        // ============ 3. 可研审查 ============
        AiProjectFileRespDTO keYanShenCha = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)
                .filter(f -> "可研审查".equals(f.getFileTypeTag()))
                .findFirst()
                .orElse(null);

        if (keYanShenCha != null) {
            String approvalUnit = keYanShenCha.getRecognitionContent().getApprovalUnit(); // 可研审查单位
            // TODO 从可研报告参数中提取可研编制单位
            String compilationUnit = "";                // 可研编制单位（从可研报告参数取）

            preProg.append("\n")
                    .append("本项目已取得可研审查意见。")
                    .append("本项目可研编制单位：").append(compilationUnit).append("；")
                    .append("可研审查单位：").append(approvalUnit).append("。");
        }

        // ${项目推进情况} | ${preProg}
        resultMap.put("${preProg}", preProg.toString());




        // ============ 融资方案落实情况 ============
        AiProjectFileRespDTO loanIntentFile = listProjectFileResp.stream()
                .filter(f -> "贷款意向书".equals(f.getFileTypeTag()))
                .filter(f -> f.getRecognitionContent() != null)   // 有文件上传且已识别
                .findFirst()
                .orElse(null);

        String fundSrc = "";
        if (loanIntentFile != null) {
            FileContent content = loanIntentFile.getRecognitionContent();

            // 银行名称
            String bankName = content.getApprovalUnit();

            // 贷款利率：优先取贷款意向书，为空则取可研报告长期利率
            String loanRate = content.getLoanRate();
            if (StringUtils.isBlank(loanRate)) {
                //todo  从可研报告参数中提取长期利率
                loanRate = "0.00";  // 从可研报告参数取
            }

            // todo  资本金比例 从可研报告里获取
            BigDecimal capitalRatio = BigDecimal.valueOf(0.00);          // 如 0.20
            BigDecimal loanRatio = BigDecimal.ONE.subtract(capitalRatio);    // 剩余比例

            fundSrc = String.format(
                    "本项目融资方案已落实，项目动态投资的%s为资本金，剩余%s由贷款解决，%s长期贷款利率暂定为%s%%，资金满足项目投资需要。",
                    toPercent(capitalRatio),          // 20%
                    toPercent(loanRatio),             // 80%
                    bankName + "出具贷款意向书，",      // 银行名称+出具贷款意向书，
                    loanRate                          // 4.35
            );
        }
        // {资金来源} | ${fundSrc}
        resultMap.put("${fundSrc}", fundSrc);


        // ============ 环保批复、水保批复 ============
        List<String> targetTypes = Arrays.asList("环保批复", "水保批复");

        // 取目标类型且已识别的文件，按取得时间排序
        List<AiProjectFileRespDTO> approvalFiles = listProjectFileResp.stream()
                .filter(f -> targetTypes.contains(f.getFileTypeTag()))
                .filter(f -> f.getRecognitionContent() != null)
                .sorted(Comparator.comparing(
                        f -> f.getRecognitionContent().getObtainDate(),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());

        StringBuilder approvalText = new StringBuilder();

        if (approvalFiles.isEmpty()) {
            // 无文件
            approvalText.append("本项目暂未取得【环保批复】、【水保批复】文件");
        } else {
            for (int i = 0; i < approvalFiles.size(); i++) {
                AiProjectFileRespDTO aiProjectFile = approvalFiles.get(i);
                FileContent content = approvalFiles.get(i).getRecognitionContent();

                String obtainDate   = formatDate(content.getObtainDate());       // 2024年10月13日
                String govName    = Optional.ofNullable(content.getApprovalUnit()).orElse("");
                String dispatchNo = Optional.ofNullable(content.getDispatchNo()).orElse("");              // 文号
                // 文件名称：从 fileUrlList 里取 fileName（取第一个附件）
                String docName = Optional.ofNullable(aiProjectFile.getFileUrlList())
                        .filter(list -> !list.isEmpty())
                        .map(list -> list.get(0).getFileName())
                        .orElse("");
                if (i == 0) {
                    // 第一个：本项目于{取得时间}取得...
                    approvalText.append("本项目于")
                            .append(obtainDate)
                            .append("取得")
                            .append(govName)
                            .append("《").append(docName).append("》")
                            .append("（").append(dispatchNo).append("）")
                            .append("，相关费用按照批复费用列支");
                } else {
                    approvalText.append("，")
                            .append(obtainDate)
                            .append("取得")
                            .append(govName)
                            .append("《").append(docName).append("》")
                            .append("（").append(dispatchNo).append("）");
                }
            }
        }

        // ${环保水保} | ${envCons}
        resultMap.put("${envCons}", approvalText.toString());





        // 取已取得的支持性文件（已上传且已识别），按取得时间由早到晚排序
        List<AiProjectFileRespDTO> supDocs = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() != null)
                .sorted(Comparator.comparing(
                        f -> f.getRecognitionContent().getObtainDate(),
                        Comparator.nullsLast(Comparator.naturalOrder()))).toList();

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

        //${支持性文件一览表}	${supDocList}
        resultMap.put("${supDocList}", supDocList);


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

        // ${已取得支持性文件类型}	${supDocType}
        resultMap.put("${supDocType}", supDocTypeList);






        // 未上传的支持性文件类型（未识别），去重
        List<String> pendingFileTypes = listProjectFileResp.stream()
                .filter(f -> f.getRecognitionContent() == null)     // 未上传/未取得
                .map(AiProjectFileRespDTO::getFileTypeTag)
                .filter(Objects::nonNull)
                .distinct().toList();

        String supDocPlan;
        if (pendingFileTypes.isEmpty()) {
            // 全部已上传
            supDocPlan = "在本项目开工前检查落实各项支持性文件，确保项目合法合规开工建设。";
        } else {
            String typeStr = String.join("、", pendingFileTypes);
            supDocPlan = String.format(
                    "加快%s等手续办理，在本项目开工前取得目前未取得的支持性文件，未取得批复不得开工建设。",
                    typeStr);
        }
        // ${支持性文件工作安排}	${supDocPlan}
        resultMap.put("${supDocPlan}", supDocPlan);




        // ${防范措施}	${prevent}
        resultMap.put("${prevent}", "");


        //todo 与报告相关 ${限电描述} | ${explanat_power_limit_des}
        resultMap.put("${explanat_power_limit_des}", "");
        // ${新建升压站描述} | ${newSubDesc}
        resultMap.put("${newSubDesc}", "");

        return resultMap;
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
