package com.green.cloud.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.green.cloud.ai.api.dto.req.CompanyBasicInfoVO;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.api.dto.resp.FinancialAuditVO;
import com.green.cloud.ai.api.dto.resp.ProjectPerformanceVO;
import com.green.cloud.ai.infrastructure.enums.CompanyFileCategoryEnum;
import com.green.cloud.ai.service.*;
import com.green.cloud.framework.common.util.json.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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
    private CompanyBasicInfoService basicInfoService;
    @Autowired
    private CompanyFinancialAuditService financialAuditService;
    @Autowired
    private CompanyProjectPerformanceService performanceService;
    @Autowired
    private CompanyFileService companyFileService;

    private static final Long ENTERPRISE_ID = 2L; //todo 默认 陕西华电新能源发电有限公司 id
    private static final Long GROUP_ID = 1L; //todo 默认 中国华电集团 id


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
