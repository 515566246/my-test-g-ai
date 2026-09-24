package com.green.cloud.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.api.dto.resp.ProjectPerformanceVO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.service.*;
import com.green.cloud.ai.service.param.process.ReportParamProcessService;
import com.green.cloud.framework.security.core.dto.AdminUserRespDTO;
import com.green.cloud.framework.security.core.dto.LoginUser;
import com.green.cloud.framework.security.core.util.SecurityFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    private CompanyBasicInfoService basicInfoService;
    @Autowired
    private CompanyFinancialAuditService financialAuditService;
    @Autowired
    private CompanyProjectPerformanceService performanceService;
    @Autowired
    private AiProjectFileService aiProjectFileService;
    @Autowired
    private CompanyFileService companyFileService;

    @Autowired
    private ReportParamProcessService reportParamProcessService;


    // 判断关键字常量（模糊匹配）
    private static final String TAG_SUPPORT_BUILD = "支持建设";
    private static final String DEPT_NAT_RES = "自然资源";
    private static final String DEPT_FORESTRY = "林业";
    private static final String DEPT_ENV = "生态环境";

    private static final Long ENTERPRISE_ID = 2L; //todo 默认 陕西华电新能源发电有限公司 id
    private static final Long GROUP_ID = 1L; //todo 默认 中国华电集团 id



    @Override
    public Map<String, Object> calcCompetitiveAllocation(Map<String, Object> params) {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        AdminUserRespDTO adminUser = loginUser.getAdminUser();
        String nickname = adminUser.getNickname();
        String mobile = adminUser.getMobile();

        Long fsProjectId = (Long) params.get("${FsProjectId}");//可研项目id
        //TODO:  获取  引用的报告处理后的参数需要完善
        Map<String, Object> reportParams=new HashMap<>();

        Long aiProjectId = (Long) params.get("${aiProjectId}");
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


        //todo 可能有多个，根据多个进行判断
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
        Object contractObj = params.get("${has_contract_invoice}");
        boolean hasContractInvoice = contractObj != null
                && ("是".equals(contractObj.toString())
                || "true".equalsIgnoreCase(contractObj.toString())
                || "1".equals(contractObj.toString()));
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


        // TODO: 2026/9/21
        // ${项目推进情况} | ${projStatus}
        resultMap.put("${projStatus}", "");


        //陕西华电新能源发电有限公司 默认这个企业
        Map<String, Object> enterpriseMap = shanxiReportParamCalcService.calcEnterpriseInfo(ENTERPRISE_ID);
        resultMap.putAll(enterpriseMap);
        resultMap.putAll(supportFilesMap);
        return resultMap;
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
    private  String buildWindTowerCoord(java.util.Map<String, Object> reportParams) {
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
