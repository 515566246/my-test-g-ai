package com.green.cloud.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.green.cloud.ai.api.dto.req.CompanyBasicInfoVO;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.api.dto.resp.FinancialAuditVO;
import com.green.cloud.ai.api.dto.resp.ProjectPerformanceVO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.infrastructure.enums.CompanyFileCategoryEnum;
import com.green.cloud.ai.service.*;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.framework.security.core.dto.AdminUserRespDTO;
import com.green.cloud.framework.security.core.dto.LoginUser;
import com.green.cloud.framework.security.core.util.SecurityFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: leigao
 * @Date: 2026/09/18
 * @Description:
 */
@Slf4j
@Service
public class ShanxiReportParamCalcServiceImpl implements ShanxiReportParamCalcService {

    @Autowired
    private AiProjectService aiProjectService;
    @Autowired
    private CompanyBasicInfoService basicInfoService;
    @Autowired
    private CompanyFinancialAuditService financialAuditService;
    @Autowired
    private CompanyProjectPerformanceService performanceService;
    @Autowired
    private AiProjectFileService aiProjectFileService;
    @Autowired
    private CompanyFileService companyFileService;

    // 判断关键字常量（模糊匹配）
    private static final String TAG_SUPPORT_BUILD = "支持建设";
    private static final String DEPT_NAT_RES = "自然资源";
    private static final String DEPT_FORESTRY = "林业";
    private static final String DEPT_ENV = "生态环境";

    private static final Long ENTERPRISE_ID = 2L; //todo 默认 陕西华电新能源发电有限公司 id
    private static final Long GROUP_ID = 1L; //todo 默认 中国华电集团 id

    @Override
    public Map<String, Object> calcInvestDecision(Long aiProjectId) {
        Map<String, Object> resultMap = new HashMap<>();
        //todo 投资决策

        return resultMap;
    }

    @Override
    public Map<String, Object> calcProjectCommitment(Long aiProjectId) {
        Map<String, Object> resultMap = new HashMap<>();
        //todo 项目承诺

        return resultMap;
    }

    @Override
    public Map<String, Object> calcIntelligentReview(Long aiProjectId) {
        Map<String, Object> resultMap = new HashMap<>();
        //todo 智能评审

        return resultMap;
    }

    @Override
    public Map<String, Object> calcCompetitiveAllocation(Long aiProjectId) {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        AdminUserRespDTO adminUser = loginUser.getAdminUser();
        String nickname = adminUser.getNickname();
        String mobile = adminUser.getMobile();

        Map<String, Object> resultMap = new HashMap<>();
        AiProject aiProject = aiProjectService.getAiProject(aiProjectId);

        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年M月d日");
        String signDate = now.format(formatter);
        // ${项目装机容量} | ${projectCapacity}
        resultMap.put("${projectCapacity}", aiProject.getCurrentProjectCapacity());
        // ${项目地址} | ${projAddr}
        resultMap.put("${projAddr}", aiProject.getAddress());
        // ${所属市} | ${city}
        resultMap.put("${city}", aiProject.getCityName());

        // ${申报企业} | ${applyCo}
        resultMap.put("${applyCo}", "陕西华电新能源发电有限公司");
        // ${联系人信息} | ${contact}
        resultMap.put("${contact}", nickname+" "+mobile);
        // ${落款日期} | ${signDate}
        resultMap.put("${signDate}", signDate);

        // 支持性文件处理
        Map<String, Object> supportFilesMap = calcSupportFiles(aiProjectId);

        // TODO:  竞争配置自评分 与 报告相关
        // ${竞争配置自评分表} | ${selfScore}
        resultMap.put("${selfScore}", "");


        // TODO:与报告有关
        // ${项目技术方案} | ${techPlan}
        resultMap.put("${techPlan}", "");
        // ${技术设备先进性} | ${techAdv}
        resultMap.put("${techAdv}", "");
        // ${测风塔数据或光伏土地租赁} | ${windOrLand}
        resultMap.put("${windOrLand}", "");
        // ${测风塔情况} | ${windTower}
        resultMap.put("${windTower}", "");


        // TODO: 2026/9/21
        // ${项目推进情况} | ${projStatus}
        resultMap.put("${projStatus}", "");


        //陕西华电新能源发电有限公司 默认这个企业
        Map<String, Object> enterpriseMap = calcEnterpriseInfo(ENTERPRISE_ID);
        resultMap.putAll(enterpriseMap);
        resultMap.putAll(supportFilesMap);
        return resultMap;
    }


    // 提取一个 DTO 下所有 FileInfoDTO 的 filePath
    private static List<String> extractPaths(AiProjectFileRespDTO dto) {
        if (dto == null || dto.getFileUrlList() == null) {
            return Collections.emptyList();
        }
        return dto.getFileUrlList().stream()
                .filter(Objects::nonNull)
                .map(FileInfoDTO::getFilePath)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // 提取 DTO 的批准单位（部门），识别内容为空时返回空字符串
    private static String getApprovalUnit(AiProjectFileRespDTO dto) {
        if (dto.getRecognitionContent() == null
                || dto.getRecognitionContent().getApprovalUnit() == null) {
            return "";
        }
        return dto.getRecognitionContent().getApprovalUnit();
    }


    public Map<String, Object> calcSupportFiles(Long aiProjectId) {
        Map<String, Object> resultMap = new HashMap<>();

        // 获取项目关联的所有支持性文件（判空处理）
        List<AiProjectFileRespDTO> listProjectFileResp =
                Optional.ofNullable(aiProjectFileService.getListByProjectIdAndStage(aiProjectId, null))
                        .orElse(Collections.emptyList());

        // 1. 支持建设：按 fileTypeTag 模糊匹配（文件类型标签）
        List<String> localGovPaths = listProjectFileResp.stream()
                .filter(f -> f.getFileTypeTag() != null
                        && f.getFileTypeTag().contains(TAG_SUPPORT_BUILD))
                .flatMap(f -> extractPaths(f).stream())
                .collect(Collectors.toList());

        // 2. 自然资源部门：按 approvalUnit 模糊匹配（部门）
        List<String> natResDeptPaths = listProjectFileResp.stream()
                .filter(f -> getApprovalUnit(f).contains(DEPT_NAT_RES))
                .flatMap(f -> extractPaths(f).stream())
                .collect(Collectors.toList());

        // 3. 林业部门：按 approvalUnit 模糊匹配
        List<String> forestryDeptPaths = listProjectFileResp.stream()
                .filter(f -> getApprovalUnit(f).contains(DEPT_FORESTRY))
                .flatMap(f -> extractPaths(f).stream())
                .collect(Collectors.toList());

        // 4. 生态环境部门：按 approvalUnit 模糊匹配
        List<String> envDeptPaths = listProjectFileResp.stream()
                .filter(f -> getApprovalUnit(f).contains(DEPT_ENV))
                .flatMap(f -> extractPaths(f).stream())
                .collect(Collectors.toList());

        // 5. 其他部门：排除以上三个部门（无 approvalUnit 的也归为其他）
        List<String> otherDeptPaths = listProjectFileResp.stream()
                .filter(f -> {
                    String unit = getApprovalUnit(f);
                    return !unit.contains(DEPT_NAT_RES)
                            && !unit.contains(DEPT_FORESTRY)
                            && !unit.contains(DEPT_ENV);
                })
                .flatMap(f -> extractPaths(f).stream())
                .collect(Collectors.toList());

        // ${地方政府} | ${localGov}
        resultMap.put("${localGov}", localGovPaths);
        // ${自然资源部门} | ${natResDept}
        resultMap.put("${natResDept}", natResDeptPaths);
        // ${林业部门} | ${forestryDept}
        resultMap.put("${forestryDept}", forestryDeptPaths);
        // ${环保部门} | ${envDept}
        resultMap.put("${envDept}", envDeptPaths);
        // ${其他部门} | ${otherDept}
        resultMap.put("${otherDept}", otherDeptPaths);

        return resultMap;
    }



    @Override
    public Map<String, Object> calcEnterpriseInfo(Long enterpriseId) {
        Map<String, Object> resultMap = new HashMap<>();
        CompanyBasicInfoVO companyBasicInfo = basicInfoService.getByCompanyId(enterpriseId);
        List<FileRespDTO> fileRespDTOS = companyFileService.getFilesByBusinessIdsAndCategory(List.of(companyBasicInfo.getId()), CompanyFileCategoryEnum.BASIC_INFO.getCode());
        FileRespDTO fileRespDTO = fileRespDTOS.get(0);

        // ${企业简介} | ${coIntro} | 企业简介
        resultMap.put("${coIntro}", companyBasicInfo.getCompanyProfile());
        // ${统一社会信用代码} | ${uscc} | 统一社会信用代码
        resultMap.put("${uscc}", companyBasicInfo.getUnifiedSocialCreditCode());
        // ${法定代表人} | ${legalRep} | 法定代表人姓名
        resultMap.put("${legalRep}", companyBasicInfo.getLegalRepresentative());
        // ${注册地址} | ${regAddr} | 注册地址
        resultMap.put("${regAddr}", companyBasicInfo.getRegisteredAddress());
        // ${成立日期} | ${estDate} | 成立和/或注册日期
        resultMap.put("${estDate}", companyBasicInfo.getRegistrationDate());
        // ${实收注册资本} | ${paidCap} | 实收注册资本
        resultMap.put("${paidCap}", companyBasicInfo.getPaidUpCapital());
        // ${最高母公司名称} | ${parentCo} | 所属最高级母公司名称
        resultMap.put("${parentCo}", companyBasicInfo.getUltimateParentCompanyName());
        // ${最高母公司占申报企业股权比例} | ${parentPct} | 最高级母公司占申报企业股权比例
        resultMap.put("${parentPct}", companyBasicInfo.getUltimateParentEquityRatio());
        // ${申报企业股东} | ${shareholders} | 申报企业股东构成
        resultMap.put("${shareholders}", companyBasicInfo.getShareholderStructure());
        // ${资产统计日期} | ${assetDate} | 资产负债截止日期
        resultMap.put("${assetDate}", companyBasicInfo.getFinancialDate());
        // ${营业职照} | ${bizLicense} | 营业执照文件
        resultMap.put("${bizLicense}", fileRespDTO.getFilePath());
        // ${固定资产} | ${fixedAsset} | 固定资产
        resultMap.put("${fixedAsset}", companyBasicInfo.getFixedAssets());
        // ${总资产} | ${totalAsset} | 总资产
        resultMap.put("${totalAsset}", companyBasicInfo.getTotalAssets());
        // ${净资产} | ${netAsset} | 净资产
        resultMap.put("${netAsset}", companyBasicInfo.getNetAssets());

        //查询编辑企业的项目业绩
        List<ProjectPerformanceVO> listCompanyPerformance = performanceService.getListByCompanyId(ENTERPRISE_ID);
        List<ProjectPerformanceVO> listGroupPerformance = performanceService.getListByCompanyId(GROUP_ID);
        // 合并两个列表
        List<ProjectPerformanceVO> allPerformance = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(listCompanyPerformance)) {
            allPerformance.addAll(listCompanyPerformance);
        }
        if (CollectionUtils.isNotEmpty(listGroupPerformance)) {
            allPerformance.addAll(listGroupPerformance);
        }
        String perfDate = allPerformance.stream()
                .filter(p -> p.getOperationDate() != null)
                .map(p -> p.getOperationDate().getYear())
                .max(Integer::compareTo)
                .map(String::valueOf)
                .orElse("");
        // ${业绩统计日期} | ${perfDate} 新增 | 业绩统计日期
        resultMap.put("${perfDate}", perfDate);

        List<List<String>> listsGroup = buildPerfTable(listGroupPerformance, "国内装机情况(部分)");
        List<List<String>> listsCompany = buildPerfTable(listCompanyPerformance, "省内装机情况(部分)");
        // ${国内业绩表} | ${domPerfTbl} 新增 | 国内业绩表
        resultMap.put("${domPerfTbl}", JsonUtil.obj2json(listsGroup));//取中国华电集团项目业绩
        // ${省内业绩表} | ${provPerfTbl} 新增 | 省内业绩表
        resultMap.put("${provPerfTbl}", JsonUtil.obj2json(listsCompany));//取华电陕西能源有限公司项目业绩


        Map<String, BigDecimal> capacityCompanyByType = listCompanyPerformance.stream()
                .filter(e -> "风电".equals(e.getProjectType()) || "光伏".equals(e.getProjectType()))
                .filter(e -> e.getInstalledCapacity() != null)
                .collect(Collectors.groupingBy(
                        ProjectPerformanceVO::getProjectType,
                        Collectors.reducing(BigDecimal.ZERO,
                                ProjectPerformanceVO::getInstalledCapacity,
                                BigDecimal::add)
                ));

        BigDecimal windCompanyCapacity = capacityCompanyByType.getOrDefault("风电", BigDecimal.ZERO);
        BigDecimal pvCompanyCapacity = capacityCompanyByType.getOrDefault("光伏", BigDecimal.ZERO);
        BigDecimal totalCompanyCapacity = windCompanyCapacity.add(pvCompanyCapacity);

        String provPerf = String.format(
                "截至【%d】年底，申报企业【%s】在陕西省内已并网(持股或控股)的风电、光伏发电项目装机容量：%s万千瓦，其中：风电%s万千瓦、光伏%s万千瓦。",
                perfDate, "陕西华电新能源发电有限公司",
                windCompanyCapacity.toPlainString(),
                pvCompanyCapacity.toPlainString(),
                totalCompanyCapacity.toPlainString()

        );
        // ${省内业绩} | ${provPerf}
        resultMap.put("${provPerf}", provPerf);


        Map<String, BigDecimal> capacityGroupByType = listGroupPerformance.stream()
                .filter(e -> "风电".equals(e.getProjectType()) || "光伏".equals(e.getProjectType()))
                .filter(e -> e.getInstalledCapacity() != null)
                .collect(Collectors.groupingBy(
                        ProjectPerformanceVO::getProjectType,
                        Collectors.reducing(BigDecimal.ZERO,
                                ProjectPerformanceVO::getInstalledCapacity,
                                BigDecimal::add)
                ));

        BigDecimal windGroupCapacity = capacityGroupByType.getOrDefault("风电", BigDecimal.ZERO);
        BigDecimal pvGroupCapacity = capacityGroupByType.getOrDefault("光伏", BigDecimal.ZERO);
        BigDecimal totalGroupCapacity = windGroupCapacity.add(pvGroupCapacity);

        String domPerf = String.format(
                "截至【%d】年底，申报企业所属集团公司【%s】在国内已并网(持股或控股)的风电、光伏发电项目装机容量：%s万千瓦，其中：风电%s万千瓦、光伏%s万千瓦。",
                perfDate, "陕西华电新能源发电有限公司",
                windGroupCapacity.toPlainString(),
                pvGroupCapacity.toPlainString(),
                totalGroupCapacity.toPlainString()

        );
        // ${国内业绩} | ${domPerf}
        resultMap.put("${domPerf}", domPerf);

        // 序号+项目名称+总计装机容量（万千瓦）+所有业绩图片 （无附件的不进行列出）
        List<String> lines = new ArrayList<>();
        int index = 1;

        for (ProjectPerformanceVO vo : listCompanyPerformance) {
            // 1. 过滤无附件项目
            List<FileRespDTO> fileList = vo.getFileList();
            if (fileList == null || fileList.isEmpty()) {
                continue;
            }

            // 2. 取有效 filePath
            List<String> paths = fileList.stream()
                    .filter(Objects::nonNull)
                    .map(FileRespDTO::getFilePath)
                    .filter(StringUtils::isNotBlank).toList();

            if (paths.isEmpty()) {
                continue;
            }

            // 3. 装机容量
            BigDecimal capacity = vo.getInstalledCapacity() == null
                    ? BigDecimal.ZERO : vo.getInstalledCapacity();
            String capacityStr = capacity.stripTrailingZeros().toPlainString();

            // 4. 拼接：序号.项目名称,装机容量,图片1,图片2,...
            List<String> cells = new ArrayList<>();
            cells.add(StringUtils.defaultString(vo.getProjectName()));
            cells.add(capacityStr);
            cells.addAll(paths);

            lines.add(index + "." + String.join(",", cells));
            index++;
        }

        // 5. 每条一行；若需全逗号连接改用 Collectors.joining(",")
        String provProof = String.join("\n", lines);
        // ${省内业绩证明} | ${provProof}
        resultMap.put("${provProof}", provProof);


        //取最新年份的
        List<FinancialAuditVO> listFinancialAudit = financialAuditService.getListByCompanyId(enterpriseId);
        // 取最新年份的审计记录
        FinancialAuditVO latestAudit = listFinancialAudit.stream()
                .filter(a -> a.getFinancialYear() != null)
                .max(Comparator.comparing(FinancialAuditVO::getFinancialYear))
                .orElse(null);

        // 提取 filePath 组成 List<String>
        List<String> auditRptFilePaths = new ArrayList<>();
        if (latestAudit != null && CollectionUtils.isNotEmpty(latestAudit.getFileList())) {
            auditRptFilePaths = latestAudit.getFileList().stream()
                    .map(FileRespDTO::getFilePath)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toList());
        }
        // ${审计报告} | ${auditRpt} | 审计报告
        resultMap.put("${auditRpt}", auditRptFilePaths);

        return resultMap;
    }

    private List<List<String>> buildPerfTable(List<ProjectPerformanceVO> list, String title) {
        int colCount = 7; // 总列数

        List<List<String>> table = new ArrayList<>();

        // 第一行：合并标题行（标题占第1列，其余列补空，保证列数对齐）
        List<String> titleRow = new ArrayList<>();
        titleRow.add(StrUtil.blankToDefault(title, ""));
        for (int i = 1; i < colCount; i++) {
            titleRow.add("");
        }
        table.add(titleRow);

        // 第二行：表头
        table.add(Arrays.asList(
                "序号", "项目名称", "类型", "装机容量(万KW)",
                "电力业务许可证编号", "并网协议编号", "购售电合同编号"
        ));

        // 数据行
        if (CollectionUtils.isNotEmpty(list)) {
            int index = 1;
            for (ProjectPerformanceVO vo : list) {
                List<String> row = new ArrayList<>();
                row.add(String.valueOf(index++));
                row.add(StrUtil.blankToDefault(vo.getProjectName(), ""));
                row.add(StrUtil.blankToDefault(vo.getProjectType(), ""));
                row.add(vo.getInstalledCapacity() == null ? "" : vo.getInstalledCapacity().toPlainString());
                row.add(StrUtil.blankToDefault(vo.getElectricityBusinessLicenseNo(), ""));
                row.add(StrUtil.blankToDefault(vo.getGridConnectionAgreementNo(), ""));
                row.add(StrUtil.blankToDefault(vo.getPurchaseSalesContractNo(), ""));
                table.add(row);
            }
        }
        return table;
    }


}
