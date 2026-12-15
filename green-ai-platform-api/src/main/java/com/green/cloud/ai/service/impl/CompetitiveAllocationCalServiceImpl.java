package com.green.cloud.ai.service.impl;

import com.green.cloud.ai.api.dto.req.CompetitiveAllocationCalReqDto;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.api.dto.resp.DeclarationYearSummaryRespDTO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.service.*;
import com.green.cloud.framework.security.core.dto.AdminUserRespDTO;
import com.green.cloud.framework.security.core.dto.LoginUser;
import com.green.cloud.framework.security.core.util.SecurityFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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
public class CompetitiveAllocationCalServiceImpl implements CompetitiveAllocationCalService {

    @Autowired
    private ShanxiReportParamCalcService shanxiReportParamCalcService;

    @Autowired
    private AiProjectService aiProjectService;

    @Autowired
    private AiProjectFileService aiProjectFileService;

    @Autowired
    private CompanyDeclarationSituationService companyDeclaSituatService;

    @Resource
    private ReportSxResultApi reportSxResultApi;

    // 判断关键字常量（模糊匹配）
    private static final String TAG_SUPPORT_BUILD = "支持建设";
    private static final String DEPT_NAT_RES = "自然资源";
    private static final String DEPT_FORESTRY = "林业";
    private static final String DEPT_ENV = "生态环境";

    private static final Long ENTERPRISE_ID = 2L; //todo 默认 陕西华电新能源发电有限公司 id
    private static final Long GROUP_ID = 1L; //todo 默认 中国华电集团 id



    @Override
    public Map<String, Object> calcCompetitiveAllocation(CompetitiveAllocationCalReqDto params) {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        //todo 待查询用户信息
        String nickname = "陕西管理员";
        String mobile = "15601691303";

        Long enterpriseId = params.getEnterpriseId();//企业id
        Long fsProjectId = params.getFsProjectId();//可研项目id

        String declarationCommitmentUrl = params.getDeclarationCommitmentUrl();

        //获取引用的报告的参数
        Map<String, String> reportParams = reportSxResultApi.listReportParamResult(fsProjectId).getCheckedData();

        String resourceReportId = params.getResourceReportId();
        String resourceReportName = params.getResourceReportName();


        Long aiProjectId = params.getAiProjectId();
        Map<String, Object> resultMap = new HashMap<>();
        AiProject aiProject = aiProjectService.getAiProject(aiProjectId);

        resultMap.put("${resourceReportId}", resourceReportId);
        resultMap.put("${resourceReportName}", resourceReportName);
        resultMap.put("${declarationCommitmentUrl}", declarationCommitmentUrl);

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

        // 与报告有关
        // 从参数中取出设计单位名称和设计资质等级
        Object designUnitNameObj = reportParams.get("${design_unit_name}");
        Object designQualificationLevelObj = reportParams.get("${design_qualification_level}");
        String designUnitName = designUnitNameObj == null ? "" : designUnitNameObj.toString();
        String designQualificationLevel = designQualificationLevelObj == null ? "" : designQualificationLevelObj.toString();
        // 填充模板：项目申报方案由综合【设计资质等级】资质单位（【设计单位名称】）编制。项目初步技术方案清晰、明确、合理
        String techPlan = "项目申报方案由综合" + designQualificationLevel
                + "资质单位（" + designUnitName + "）编制。项目初步技术方案清晰、明确、合理";
        // ${项目技术方案} | ${techPlan}
        resultMap.put("${techPlan}", techPlan);


        // 取额定功率（单机容量）
        Object ratedPowerObj = reportParams.get("${rated_power}");
        String ratedPower = ratedPowerObj == null ? "" : ratedPowerObj.toString();
        // 填充模板
        String techAdv = "机组单机容量大于等于" + ratedPower
                + "MW兆瓦。风电机组已通过型式认证。风能利用系数、保证动态功率曲线处于国内先进水平。";
        // ${技术设备先进性} | ${techAdv}
        resultMap.put("${techAdv}", techAdv);


        //测风塔周期可能有多个
        Object windPeriodObj = reportParams.get("${wind_measurement_period}");
        String windPeriodStr = windPeriodObj == null ? "" : windPeriodObj.toString();
        String windMeasurementPeriod = judgeWindPeriod(windPeriodStr);
        String windOrLand = "项目测风数据" + windMeasurementPeriod
                + "且已委托综合" + designQualificationLevel + "资质单位" + designUnitName
                + "编制项目风资源评估报告；\n"
                + "测风数据" + windMeasurementPeriod
                + "且提供综合" + designQualificationLevel + "资质单位（" + designUnitName
                + "）编制的风资源评估报告。";
        // ${测风塔数据或光伏土地租赁} | ${windOrLand}
        resultMap.put("${windOrLand}", windOrLand);

        // ${是否有合同发票} | ${has_contract_invoice}
        String contractObj = params.getContractObj();
        resultMap.put("${has_contract_invoice}", contractObj);
        boolean hasContractInvoice =  "1".equals(contractObj);
        String windTowerCoord = buildWindTowerCoord(reportParams);
        StringBuilder sb = new StringBuilder();

        // 第一段：测风数据 + 资质单位
        sb.append("项目测风数据").append(windMeasurementPeriod)
                .append("且已委托综合").append(designQualificationLevel)
                .append("资质单位").append(designUnitName)
                .append("编制项目风资源评估报告。项目风资源评估报告以文本形式另附。\n");

        // 第二段：测风塔位置
        sb.append("测风塔位置：").append(windTowerCoord).append("；\n");

        // 第三段：合同及发票
        if (hasContractInvoice) {
            sb.append("本项目具有测风塔服务采购合同(包括测风塔坐标描述)及发票复印件，")
                    .append("收集到已有测风塔连续").append(windMeasurementPeriod)
                    .append("测风数据。合同及发票以文本形式另附。");
        } else {
            sb.append("本次通过其他方式收集到已有测风塔连续").append(windMeasurementPeriod)
                    .append("测风数据，暂未获取测风塔服务采购合同(包括测风塔坐标描述)及发票复印件。");
        }
        // ${测风塔情况} | ${windTower}
        resultMap.put("${windTower}", sb.toString());


        //province-省, city-市
        String declarationLevel = params.getDeclarationLevel();
        String enterpriseName = params.getEnterpriseName();
        List<DeclarationYearSummaryRespDTO> declarationYearSummaryResp = companyDeclaSituatService.summaryByYear(enterpriseId, declarationLevel);
        String projStatus = buildDeclarationSummary(enterpriseName, declarationYearSummaryResp);
        // ${项目推进情况} | ${projStatus}
        resultMap.put("${projStatus}", projStatus);

        //陕西华电新能源发电有限公司 默认这个企业
        Map<String, Object> enterpriseMap = shanxiReportParamCalcService.calcEnterpriseInfo(enterpriseId);
        resultMap.putAll(enterpriseMap);

        //业绩内容 ${performanceDesc}
        String performanceDesc = getStr(resultMap, "${domPerfTbl}") + "；\n" + getStr(resultMap, "${domPerf}");
        resultMap.put("${performanceDesc}", performanceDesc);

        // 入参中传值的得分/描述，覆盖系统自动计算的结果
        // 得分
        overrideIfPresent(params.getTotalAssetsScore(), resultMap, "${totalAssetsScore}");
        overrideIfPresent(params.getNetAssetsScore(), resultMap, "${netAssetsScore}");
        overrideIfPresent(params.getPerformanceScore(), resultMap, "${performanceScore}");
        overrideIfPresent(params.getLocalGovernmentScore(), resultMap, "${localGovernmentScore}");
        overrideIfPresent(params.getNaturalResourcesDeptScore(), resultMap, "${naturalResourcesDeptScore}");
        overrideIfPresent(params.getForestryDeptScore(), resultMap, "${forestryDeptScore}");
        overrideIfPresent(params.getEnvironmentalDeptScore(), resultMap, "${environmentalDeptScore}");
        overrideIfPresent(params.getOtherDeptScore(), resultMap, "${otherDeptScore}");
        overrideIfPresent(params.getGridAccessRationalityScore(), resultMap, "${gridAccessRationalityScore}");
        overrideIfPresent(params.getProjectTechnicalSchemeScore(), resultMap, "${projectTechnicalSchemeScore}");
        overrideIfPresent(params.getTechnicalEquipmentAdvancementScore(), resultMap, "${technicalEquipmentAdvancementScore}");
        overrideIfPresent(params.getWindTowerDataScore(), resultMap, "${windTowerDataScore}");
        overrideIfPresent(params.getProjectProgressScore(), resultMap, "${projectProgressScore}");
        // 描述
        overrideIfPresent(params.getTotalAssetsDesc(), resultMap, "${totalAssetsDesc}");
        overrideIfPresent(params.getNetAssetsDesc(), resultMap, "${netAssetsDesc}");
        overrideIfPresent(params.getGridAccessRationalityDesc(), resultMap, "${gridAccessRationalityDesc}");
        overrideIfPresent(params.getTechPlan(), resultMap, "${techPlan}");
        overrideIfPresent(params.getWindOrLand(), resultMap, "${windOrLand}");
        overrideIfPresent(params.getTechAdv(), resultMap, "${techAdv}");
        overrideIfPresent(params.getProjStatus(), resultMap, "${projStatus}");


        // 竞争配置自评分
        // ==================== 表格内容 ====================
        List<List<String>> selfScoreTable = new ArrayList<>();

    // ---------- 表头 ----------
        selfScoreTable.add(Arrays.asList("序号", "项目", "子项", "内容描述", "得分"));

    // ---------- 1. 企业能力 ----------
        selfScoreTable.add(Arrays.asList(
                "1", "企业能力（35）", "总资产",
                getStr(resultMap, "${totalAssetsDesc}"),
                getStr(resultMap, "${totalAssetsScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "净资产",
                getStr(resultMap, "${netAssetsDesc}"),
                getStr(resultMap, "${netAssetsScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "业绩",
                getStr(resultMap, "${performanceDesc}"),
                getStr(resultMap, "${performanceScore}")
        ));

    // ---------- 2. 支持性文件 ----------
        selfScoreTable.add(Arrays.asList(
                "2", "支持性文件（25）", "地方政府",
                getStr(resultMap, "${localGov}"),
                getStr(resultMap, "${localGovernmentScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "自然资源部门",
                getStr(resultMap, "${natResDept}"),
                getStr(resultMap, "${naturalResourcesDeptScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "林业部门",
                getStr(resultMap, "${forestryDept}"),
                getStr(resultMap, "${forestryDeptScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "环保部门",
                getStr(resultMap, "${envDept}"),
                getStr(resultMap, "${environmentalDeptScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "其他部门",
                getStr(resultMap, "${otherDept}"),
                getStr(resultMap, "${otherDeptScore}")
        ));

    // ---------- 3. 电网接入 ----------
        selfScoreTable.add(Arrays.asList(
                "3", "电网接入（10）", "接入合理性",
                getStr(resultMap, "${gridAccessRationalityDesc}"),
                getStr(resultMap, "${gridAccessRationalityScore}")
        ));

    // ---------- 4. 前期工作和以往项目推进情况 ----------
        selfScoreTable.add(Arrays.asList(
                "4", "前期工作和以往项目推进情况（30）", "项目技术方案",
                getStr(resultMap, "${techPlan}"),
                getStr(resultMap, "${projectTechnicalSchemeScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "技术设备先进性",
                getStr(resultMap, "${techAdv}"),
                getStr(resultMap, "${technicalEquipmentAdvancementScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "测风塔数据",
                getStr(resultMap, "${windOrLand}"),
                getStr(resultMap, "${windTowerDataScore}")
        ));
        selfScoreTable.add(Arrays.asList(
                "", "", "项目推进情况",
                getStr(resultMap, "${projStatus}"),
                getStr(resultMap, "${projectProgressScore}")
        ));

    // ==================== 放入结果 ====================
        // ${竞争配置自评分表} | ${selfScoreTable}
        resultMap.put("${selfScoreTable}", selfScoreTable);

        resultMap.putAll(supportFilesMap);

        return resultMap;
    }

    /**
     * 如果入参值不为空，则用它覆盖 resultMap 中已有的值
     */
    private void overrideIfPresent(String value,
                                   Map<String, Object> resultMap,
                                   String key) {
        if (StringUtils.isNotBlank(value)) {
            resultMap.put(key, value.trim());
        }
    }

    private String getStr(Map<String, Object> map, String key) {
        if (map == null) return "";
        Object o = map.get(key);
        return o == null ? "" : o.toString().trim();
    }


    /**
     * 拼接申报企业并网规模描述
     *
     * 输出示例：
     *   陕西华电新能源发电有限公司在陕取得2021-2023度并网规模234万千瓦，
     *   其中风电70万千瓦；光伏173万千瓦；
     *   建成并网规模198万千瓦，其中风电55万千瓦；光伏143万千瓦。
     *   建成并网比例达到82%。
     *
     * 规则：
     *   1. 年份范围 = List 里最小年 ~ 最大年
     *   2. 各类型（风电、光伏、基地项目、风电并网、光伏并网）按所有年份累加
     *   3. 总指标 = 风电 + 光伏 + 基地项目
     *   4. 有基地项目则显示"和基地项目"
     *   5. 比例固定 82%（或动态算）
     */
    private String buildDeclarationSummary(String enterpriseName,
                                           List<DeclarationYearSummaryRespDTO> list) {
        if (list == null || list.isEmpty()) return "";

        // ---------- 1. 年份范围：最小年 ~ 最大年 ----------
        Integer minYear = list.stream()
                .filter(d -> d != null && d.getDeclarationYear() != null)
                .map(DeclarationYearSummaryRespDTO::getDeclarationYear)
                .min(Integer::compareTo)
                .orElse(null);

        Integer maxYear = list.stream()
                .filter(d -> d != null && d.getDeclarationYear() != null)
                .map(DeclarationYearSummaryRespDTO::getDeclarationYear)
                .max(Integer::compareTo)
                .orElse(null);

        String declarationPeriod = (minYear != null && maxYear != null)
                ? (minYear.equals(maxYear) ? String.valueOf(minYear) : minYear + "-" + maxYear)
                : "";

        // ---------- 2. 各类型按所有年份累加 ----------
        BigDecimal windQuota = BigDecimal.ZERO;   // 风电指标
        BigDecimal pvQuota = BigDecimal.ZERO;     // 光伏指标
        BigDecimal baseQuota = BigDecimal.ZERO;   // 基地项目指标
        BigDecimal windGrid = BigDecimal.ZERO;    // 风电并网
        BigDecimal pvGrid = BigDecimal.ZERO;      // 光伏并网

        for (DeclarationYearSummaryRespDTO dto : list) {
            if (dto == null) continue;
            windQuota = windQuota.add(nvl(dto.getTotalWindPowerQuota()));
            pvQuota   = pvQuota.add(nvl(dto.getTotalPhotovoltaicQuota()));
            baseQuota = baseQuota.add(nvl(dto.getTotalBaseProjectQuota()));
            windGrid  = windGrid.add(nvl(dto.getTotalWindPowerGridConnected()));
            pvGrid    = pvGrid.add(nvl(dto.getTotalPhotovoltaicGridConnected()));
        }

        // ---------- 3. 总指标 = 风电 + 光伏 + 基地项目；总并网 = 风电并网 + 光伏并网 ----------
        BigDecimal totalQuota = windQuota.add(pvQuota).add(baseQuota);
        BigDecimal totalGrid = windGrid.add(pvGrid);

        // ---------- 4. 有基地项目则显示"和基地项目" ----------
        String basePart = baseQuota.compareTo(BigDecimal.ZERO) > 0 ? "和基地项目" : "";

        // ---------- 5. 拼接 ----------
        StringBuilder sb = new StringBuilder();
        sb.append(enterpriseName).append("在陕取得");
        if (!declarationPeriod.isEmpty()) {
            sb.append(declarationPeriod);
        }
        sb.append("度并网规模").append(basePart)
                .append(format(totalQuota)).append("万千瓦，")
                .append("其中风电").append(format(windQuota)).append("万千瓦；")
                .append("光伏").append(format(pvQuota)).append("万千瓦；");

        // 有基地项目时，把基地指标也列出来
        if (baseQuota.compareTo(BigDecimal.ZERO) > 0) {
            sb.append("基地项目").append(format(baseQuota)).append("万千瓦；");
        }

        sb.append("建成并网规模").append(format(totalGrid)).append("万千瓦，")
                .append("其中风电").append(format(windGrid)).append("万千瓦；")
                .append("光伏").append(format(pvGrid)).append("万千瓦。");

        // 比例固定 82%
        sb.append("建成并网比例达到82%。");

        return sb.toString();
    }

    private  BigDecimal nvl(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private  String format(BigDecimal v) {
        if (v == null) return "0";
        return v.stripTrailingZeros().toPlainString();
    }

    @Override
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


    // 提取一个 DTO 下所有 FileInfoDTO 的 filePath
    private  List<String> extractPaths(AiProjectFileRespDTO dto) {
        if (dto == null || dto.getFileUrlList() == null) {
            return Collections.emptyList();
        }
        return dto.getFileUrlList().stream()
                .filter(Objects::nonNull)
                .map(FileInfoDTO::getFilePath)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }


    private String getApprovalUnit(AiProjectFileRespDTO dto) {
        if (dto.getRecognitionContent() == null
                || dto.getRecognitionContent().getApprovalUnit() == null) {
            return "";
        }
        return dto.getRecognitionContent().getApprovalUnit();
    }



    /**
     * 假设 reportParams 中：
     *   ${wind_tower_number}      -> "23987#,9876#" 或多个塔号
     *   ${wind_tower_longitude}   -> 对应经度，多个用分隔符
     *   ${wind_tower_latitude}    -> 对应纬度，多个用分隔符
     * 输出：23987#（N35.2633000  E109.9071433）、9876#（N35.2633000  E109.9071433）
     */
    private  String buildWindTowerCoord(java.util.Map<String, String> reportParams) {
        String numbers = str(reportParams.get("${wind_tower_number}"));
        String longitudes = str(reportParams.get("${wind_tower_longitude}"));
        String latitudes = str(reportParams.get("${wind_tower_latitude}"));

        String[] numArr = split(numbers);
        String[] lonArr = split(longitudes);
        String[] latArr = split(latitudes);

        List<String> list = new ArrayList<>();
        int size = Math.max(numArr.length, Math.max(lonArr.length, latArr.length));
        for (int i = 0; i < size; i++) {
            String no  = i < numArr.length ? numArr[i].trim() : "";
            String lon = i < lonArr.length ? lonArr[i].trim() : "";
            String lat = i < latArr.length ? latArr[i].trim() : "";
            if (no.isEmpty() && lon.isEmpty() && lat.isEmpty()) continue;
            // 格式：23987#（N35.2633000  E109.9071433）
            list.add(no + "（N" + lat + "  E" + lon + "）");
        }
        return String.join("、", list);
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }

    private String[] split(String s) {
        if (s == null || s.trim().isEmpty()) return new String[0];
        // 多个值用 , ; 、 空格 等分隔，可按实际数据调整
        return s.split("[,;、\\s]+");
    }

    /**
     * 判断测风周期等级
     * 任一时间段 >= 12个月          -> 满一年
     * 任一 >= 6个月 且 < 12个月     -> 满半年及以上
     * 全部 < 6个月                  -> 不满半年
     */
    private static String judgeWindPeriod(String windPeriodStr) {
        if (windPeriodStr == null || windPeriodStr.trim().isEmpty()) {
            return "不满半年"; // 无数据时的兜底，可按业务调整
        }

        // 匹配形如 2015.07.27-2017.8.20 或 2015-07-27~2017-08-20 的时间段
        Pattern pattern = Pattern.compile(
                "(\\d{4})[.\\-/](\\d{1,2})[.\\-/](\\d{1,2})\\s*[-~至]\\s*(\\d{4})[.\\-/](\\d{1,2})[.\\-/](\\d{1,2})");
        Matcher matcher = pattern.matcher(windPeriodStr);

        long maxMonths = 0;
        boolean found = false;

        while (matcher.find()) {
            found = true;
            LocalDate start = LocalDate.of(
                    Integer.parseInt(matcher.group(1)),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)));
            LocalDate end = LocalDate.of(
                    Integer.parseInt(matcher.group(4)),
                    Integer.parseInt(matcher.group(5)),
                    Integer.parseInt(matcher.group(6)));

            long months = ChronoUnit.MONTHS.between(start, end);
            if (months > maxMonths) {
                maxMonths = months;
            }
        }

        if (!found) {
            return "不满半年";
        }

        if (maxMonths >= 12) {
            return "满一年";
        } else if (maxMonths >= 6) {
            return "满半年及以上";
        } else {
            return "不满半年";
        }
    }

}
