package com.green.cloud.ai.service.impl;


import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.ShanxiProjectConstant;
import com.green.cloud.ai.api.dto.req.ai.BoosterStationLocationDTO;
import com.green.cloud.ai.api.dto.req.ai.WindTurbinePointDTO;
import com.green.cloud.ai.controller.dto.ShanxiProjectRequestDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.enums.ProjectRelationCreateTypeEnum;
import com.green.cloud.ai.infrastructure.enums.WindSpeedDeviceEnum;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.ai.service.ReportProjectService;
import com.green.cloud.ai.util.ShanxiDynamicParamCalculator;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.product.wind.api.project.ProjectApi;
import com.green.cloud.product.wind.api.project.ProjectDetailApi;
import com.green.cloud.product.wind.api.project.dto.req.EditProjectWindReqDTO;
import com.green.cloud.product.wind.api.project.dto.req.ProjectDetailSaveReqDTO;
import com.green.cloud.product.wind.api.project.dto.resp.ProjectBaseRespDTO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ShanxiProjectIntegrationServiceImpl {

    @Autowired
    private ProjectApi projectApi; // Feign客户端
    @Autowired
    private AiProjectService aiProjectService; // Feign客户端

    @Autowired
    private ProjectDetailApi projectDetailApi; // Feign客户端

    @Autowired
    private ProjectRelationService projectRelationService;

    @Autowired
    private ShanxiDynamicParamCalculator paramCalculator;

    @Autowired
    private ReportProjectService reportProjectService;

    @Value("${green.ai.default-report-user-id:1}")
    private Long defaultReportUserId;

    /**
     * 根据 ai_project 记录创建可研项目
     * @param aiProjectId 陕西项目ID（ai_project 的主键）
     * @return 可研项目ID
     */
    public Long createProjectFromAiProject(Long aiProjectId) {
        log.info("【陕西项目集成】根据 ai_project ID 创建可研项目，aiProjectId: {}", aiProjectId);
        AiProject aiProject = aiProjectService.getAiProject(aiProjectId);
        if (aiProject == null) {
            throw new ServiceException(400,"ai_project 记录不存在，ID: " + aiProjectId);
        }

        // 过滤不可用点位：isAvailable = 0 的点位不参与创建
        List<WindTurbinePointDTO> availableTurbines = aiProject.getWindTurbinePoints() == null
                ? Collections.emptyList()
                : aiProject.getWindTurbinePoints().stream()
                    .filter(Objects::nonNull)
                    .filter(v -> v.getIsAvailable() == null || v.getIsAvailable() == 1)
                    .filter(v -> !Integer.valueOf(1).equals(v.getIsReserve()))
                    .collect(Collectors.toList());

        List<BoosterStationLocationDTO> availableBoosters = aiProject.getBoosterStationLocations() == null
                ? Collections.emptyList()
                : aiProject.getBoosterStationLocations().stream()
                    .filter(Objects::nonNull)
                    .filter(v -> v.getIsAvailable() == null || v.getIsAvailable() == 1)
                    .filter(v -> Integer.valueOf(1).equals(v.getIsBest()))
                    .collect(Collectors.toList());

        log.info("【陕西项目集成】可用点位过滤完成, aiProjectId={}, availableTurbineCount={}, availableBoosterCount={}",
                aiProjectId, availableTurbines.size(), availableBoosters.size());

        ShanxiProjectRequestDTO request = new ShanxiProjectRequestDTO();
        request.setProjectName(aiProject.getProjectName());
        request.setCoordinate(JSONUtil.toJsonStr(aiProject.getCoordinate()));
        request.setDevicePoints(JSONUtil.toJsonStr(availableTurbines));
        request.setBoosterStationLocations(JSONUtil.toJsonStr(availableBoosters));
        request.setCurrentProjectCapacity(aiProject.getCurrentProjectCapacity());
        request.setAiProjectId(aiProjectId);
        request.setCompanyId(defaultReportUserId);
        request.setRecommendedModel(aiProject.getRecommendedModel());
        log.info("【陕西项目集成】推荐机型透传, aiProjectId={}, recommendedModel={}",
                aiProjectId, aiProject.getRecommendedModel());
        return createProject(request);
    }

    /**
     * 创建陕西项目（完整三步）
     */
    public Long createProject(ShanxiProjectRequestDTO request) {
        log.info("【陕西项目集成】开始创建项目，外部ID: {}", request.getAiProjectId());

        // 1. 参数校验
        validateRequest(request);

        // 2. 动态计算参数
        BigDecimal capacity = request.getCurrentProjectCapacity();
        Integer voltage = paramCalculator.calculateSubstationVoltage(capacity);
        Integer sendOutType = paramCalculator.calculateSendOutType(voltage);
        Integer sendOutUnitPrice = paramCalculator.calculateSendOutUnitPrice(voltage);
        Integer fixNumPerson = paramCalculator.calculateFixNumPerson(capacity);

        log.info("动态参数计算结果: voltage={}, sendOutType={}, sendOutUnitPrice={}, fixNumPerson={}",
                voltage, sendOutType, sendOutUnitPrice, fixNumPerson);

        // 3. 构造文件模拟参数
        String obsPath = generateObsPath();
        String regionFileJson = buildFileJson("coordinate_data.json", obsPath + "coordinate.json", ".json");
        String deviceFileJson = buildFileJson("device_points.json", obsPath + "device_points.json", ".json");

        // 4. 第一步：创建项目（草稿状态）
        EditProjectWindReqDTO step1Req = buildStep1Request(request, obsPath, regionFileJson, deviceFileJson);
        Long projectId = projectApi.insertProject(step1Req).getCheckedData();
        log.info("第一步完成，项目ID: {}", projectId);

        // 5. 第二步：更新项目（补充接入信息等）
        EditProjectWindReqDTO step2Req = buildStep2Request(projectId, voltage, sendOutType, sendOutUnitPrice);
        projectApi.updateProjectById(step2Req).getCheckedData();
        log.info("第二步完成，项目ID: {}", projectId);

        // 6. 第三步：保存财务/经济参数
        ProjectDetailSaveReqDTO step3Req = buildStep3Request(projectId, fixNumPerson);
        projectDetailApi.saveOrUpdate(step3Req).getCheckedData();
        log.info("第三步完成，项目ID: {}", projectId);

        log.info("【陕西项目集成】项目创建成功，可研项目ID: {}", projectId);

        // 7. 保存项目关联关系
        saveProjectRelation(request.getAiProjectId(), projectId);
        // 8. 更新状态
        reportProjectService.updatePowerRunWayById(projectId,3);

        log.info("更新可研PowerRunWay=3: {}", projectId);

        // 9.开始计算
        CommonResult<Boolean> booleanCommonResult = projectApi.startCalculate(projectId);
        log.info("发起计算：: {}", booleanCommonResult);

        return projectId;
    }

    // ---------- 私有辅助方法 ----------
    private void validateRequest(ShanxiProjectRequestDTO request) {
        Assert.notNull(request.getProjectName(), "项目名称不能为空");
        Assert.notNull(request.getCoordinate(), "厂区坐标不能为空");
        Assert.notNull(request.getDevicePoints(), "风机点位不能为空");
        Assert.notNull(request.getCurrentProjectCapacity(), "装机容量不能为空");
        // 可选：JSON格式校验
        // 公司ID校验，如果为空则使用默认
        if (request.getCompanyId() == null) {
            request.setCompanyId(ShanxiProjectConstant.DEFAULT_COMPANY_ID);
            log.warn("未传入公司ID，使用默认公司ID: {}", ShanxiProjectConstant.DEFAULT_COMPANY_ID);
        }
    }

    private String generateObsPath() {
        return "shanxi/project_" + System.currentTimeMillis() + "/";
    }

    private String buildFileJson(String fileName, String filePath, String suffix) {
        return "[{\"fileName\":\"" + fileName + "\",\"filePath\":\"" + filePath + "\",\"suffix\":\"" + suffix + "\"}]";
    }
    /**
     * 构建第一步（项目基本信息）的请求参数
     *
     * 对应 green-product 中 EditProjectWindReqDTO 的字段，
     * 用于创建风电可研项目的初始草稿。
     *
     * @param request         陕西侧传入的项目参数
     * @param obsPath         文件存储路径（模拟）
     * @param regionFileJson  厂区范围文件的模拟JSON（仅用于满足接口格式）
     * @param deviceFileJson  风机点位文件的模拟JSON（仅用于满足接口格式）
     * @return 组装好的 EditProjectWindReqDTO 对象
     */
    private EditProjectWindReqDTO buildStep1Request(ShanxiProjectRequestDTO request, String obsPath,
                                                    String regionFileJson, String deviceFileJson) {
        EditProjectWindReqDTO dto = new EditProjectWindReqDTO();

        // ===== 固定业务参数 =====
        // 项目类型：1-风电可研（对应 ProjectTypeEnum.WIND_POWER_PROJECT）
        dto.setItemType(ShanxiProjectConstant.ITEM_TYPE);
        // 运行方式：3-自动布机（目前暂未启用，根据后续需求放开）
        // dto.setPowerRunWay(ShanxiProjectConstant.POWER_RUN_WAY); // todo: 待确认是否需要传入
        // 轮毂类型：1-指定（0-倾向, 1-指定）
        dto.setHubType(ShanxiProjectConstant.HUB_TYPE);
        // 轮毂高度：140米
        dto.setPreferHubHeight(ShanxiProjectConstant.PREFER_HUB_HEIGHT);
        // 储能配置：3-不配置（1-自建, 2-租借, 3-不配置）
        dto.setEnergyStorage(ShanxiProjectConstant.ENERGY_STORAGE);
        // 储能容量占比（%），不配置时填0
        dto.setCapacityProportion(ShanxiProjectConstant.CAPACITY_PROPORTION);
        // 储能时长（小时），不配置时填0
        dto.setStorageHours(ShanxiProjectConstant.STORAGE_HOURS);
        // 储能租赁单价（万元/MWh/年），不配置时填0
        dto.setRentalUnitPrice(ShanxiProjectConstant.RENTAL_UNIT_PRICE);
        // 倾向设备编码：优先使用 ai_project.recommended_model，为空时保持空串 写入到 Version 中，防止出问题
        if (StrUtil.isNotEmpty(request.getRecommendedModel())) {
            log.info("【陕西项目集成】使用推荐机型: recommendedModel={}", request.getRecommendedModel());
            WindSpeedDeviceEnum byDeviceCode = WindSpeedDeviceEnum.getByDeviceCode(request.getRecommendedModel());
            if (byDeviceCode != null) {
                log.info("【陕西项目集成】推荐机型对应设备枚举 deviceCode={}, ratedPowerMw={}", byDeviceCode.getDeviceCode(), byDeviceCode.getRatedPowerMw());
                //Uu5omo2u,6.25,1
                String preferDeviceCodes =byDeviceCode.getDeviceCode() + "," + byDeviceCode.getRatedPowerMw() + ",1";
                dto.setPreferDeviceCodes(preferDeviceCodes);
            }
        }


        // ===== 步骤与标识 =====
        dto.setStep(1);                // 第一步
        dto.setIsDraft(false);         // 非草稿（直接保存为正式状态）
        dto.setProjectAdjustFlag(false); // 非调整项目
        dto.setProjectAdjustOneStepFlag("false"); // 非一键调整
        dto.setUniqueIdentification(UUID.randomUUID().toString()); // 防重复提交标识

        // ===== 文件/资源标识（均置空或默认） =====
        dto.setIsTerrainImage(0);          // 无地形图
        dto.setIsHaveDevicePoints(0);      // 无风机点位文件标识（实际点位通过 devicePoints 字段传入）
        dto.setTerrainImageFile("[]");     // 地形图文件为空
        dto.setBoosterStationLocations(request.getBoosterStationLocations()); // 升压站坐标为空
        dto.setUserBoosterStationAreaPoint("[]"); // 用户上传升压站区域为空
        dto.setDevicePointsPlane("[]");    // 风机点位平面坐标为空
        dto.setBoosterStationFilePath("[]"); // 升压站文件为空
        dto.setPreferDeviceCodes("");       // 倾向设备编码为空

        // ===== 动态参数（由陕西系统传入） =====
        dto.setProjectName(request.getProjectName());                // 项目名称
        dto.setCoordinate(request.getCoordinate());                  // 厂区拐点坐标（JSON字符串）
        dto.setDevicePoints(request.getDevicePoints());              // 风机点位（JSON字符串）
        dto.setTotalProjectCapacity(request.getCurrentProjectCapacity()); // 总规划容量（=本期容量）
        dto.setCurrentProjectCapacity(request.getCurrentProjectCapacity()); // 本期规划容量

        // ===== 文件路径模拟（仅用于满足接口格式，实际文件并不存在） =====
        dto.setObsPath(obsPath);                                      // OBS存储路径
        dto.setRegionFilePath(regionFileJson);                       // 厂区范围文件信息（模拟JSON）
        dto.setDeviceWindFilePath(deviceFileJson);                   // 风机点位文件信息（模拟JSON）

        // ===== 归属公司 =====
        dto.setCompanyId(request.getCompanyId()); // 公司ID（项目归属）
        log.info("【陕西智能选址，构建科研参数1】buildStep1Request: dto={}", JSONUtil.toJsonStr(dto));
        return dto;
    }

    /**
     * 构建第二步（接入信息与工程条件）的请求参数
     *
     * 对应 green-product 中 EditProjectWindReqDTO 的第二部分字段，
     * 主要补充升压站电压等级、送出工程方式、单价以及各类文件标识。
     *
     * @param projectId         可研项目ID
     * @param voltage           拟接入电压等级（由动态计算得出）
     * @param sendOutType       送出工程接入方式（1-架空线路, 2-电缆铺设）
     * @param sendOutUnitPrice  送出工程单价（万元/km）
     * @return 组装好的 EditProjectWindReqDTO 对象
     */
    private EditProjectWindReqDTO buildStep2Request(Long projectId, Integer voltage, Integer sendOutType, Integer sendOutUnitPrice) {
        EditProjectWindReqDTO dto = new EditProjectWindReqDTO();
        dto.setId(projectId);
        dto.setStep(2);                                        // 第二步
        dto.setItemType(ShanxiProjectConstant.ITEM_TYPE);      // 项目类型：风电

        // ===== 动态计算的参数 =====
        dto.setSubstationRatedVoltage(voltage);               // 拟接入电压等级（kV）
        dto.setSendOutType(sendOutType);                      // 送出工程接入方式
        dto.setSendOutUnitPrice(BigDecimal.valueOf(sendOutUnitPrice)); // 送出工程单价

        // ===== 固定参数（均设置为0或默认值，表示未配置/无文件） =====
        dto.setIsAnemometerTowerData(0);          // 无测风塔数据
        dto.setIsGeologicalSurveyReport(0);       // 无地质勘查报告
        dto.setIsTopographicMap(0);               // 无地形图
        dto.setIsSystemReport(0);                 // 无系统报告
        dto.setIsWeatherStationData(0);           // 无气象站数据
        dto.setIsEiaReport(0);                    // 无环评报告
        dto.setIsWaterConservationReport(0);      // 无水保报告
        dto.setIsAvoidAreasData(0);               // 无避让区域数据
        dto.setIsCanDeployableAreaData(0);        // 无可布机区域数据

        // 电缆铺设方式：0-未配置（1-电缆铺设, 2-架空线路）
        dto.setCableLayingMethod(ShanxiProjectConstant.CABLE_LAYING_METHOD);
        // 覆冰厚度：999-未配置
        dto.setIceThickness(ShanxiProjectConstant.ICE_THICKNESS);
        // 污秽等级：0-未配置
        dto.setDirtyLevel(ShanxiProjectConstant.DIRTY_LEVEL);
        // 征地类型：0-未配置
        dto.setLandAcquisitionType(ShanxiProjectConstant.LAND_ACQUISITION_TYPE);
        // 地质报告类型：1-本场区
        dto.setGeologicalReportType(ShanxiProjectConstant.GEOLOGICAL_REPORT_TYPE);

        dto.setIsMesoscaleFile(0);                // 无中尺度文件
        dto.setAccessSubstationName("");          // 拟接入变电站名称（空）
        dto.setAccessSubstationPoints("");        // 拟接入变电站坐标（空）

        // ===== 所有文件参数置空数组或空字符串 =====
        dto.setAnemometerTowerFile("[]");
        dto.setGeologicalReportFile("[]");
        dto.setTopographicMapFile("[]");
        dto.setSystemReportFile("[]");
        dto.setWeatherStationFile("[]");
        dto.setEiaReportFile("[]");
        dto.setWaterConservationReportFile("[]");
        dto.setAvoidAreasDataJson("[]");
        dto.setCanDeployableAreaDataJson("[]");
        dto.setWeatherStationImageFile("[]");
        dto.setCftPointList("[]");
        dto.setMesoscaleFilePath("");
        dto.setEachHeightSpeed("");

        // 存储路径沿用第一步的（此处留空，系统可能自行处理）
        dto.setObsPath("");

        return dto;
    }

    /**
     * 构建第三步（财务/经济参数）的请求参数
     *
     * 对应 green-product 中 ProjectDetailSaveReqDTO 的字段，
     * 主要包含设备单价、资金比例、运维费用、用地费用等。
     * 所有固定值均从 ShanxiProjectConstant 读取，便于统一维护。
     *
     * @param projectId     可研项目ID
     * @param fixNumPerson  定员人数（由动态计算得出）
     * @return 组装好的 ProjectDetailSaveReqDTO 对象
     */
    private ProjectDetailSaveReqDTO buildStep3Request(Long projectId, Integer fixNumPerson) {
        ProjectDetailSaveReqDTO dto = new ProjectDetailSaveReqDTO();
        dto.setProjectId(projectId);

        // ===== 设备相关单价 =====
        dto.setWindTurbineUnitPrice(ShanxiProjectConstant.WIND_TURBINE_UNIT_PRICE);
        dto.setTowerBarrelUnitPrice(ShanxiProjectConstant.TOWER_BARREL_UNIT_PRICE);
        dto.setMainTransformerUnitPrice(ShanxiProjectConstant.MAIN_TRANSFORMER_UNIT_PRICE);
        dto.setBoxTransformerUnitPrice(ShanxiProjectConstant.BOX_TRANSFORMER_UNIT_PRICE);
        dto.setSvgUnitPrice(ShanxiProjectConstant.SVG_UNIT_PRICE);

        // ===== 资金与费率 =====
        dto.setSendOutTotalPrice(ShanxiProjectConstant.SEND_OUT_TOTAL_PRICE);
        dto.setFundingRatio(ShanxiProjectConstant.FUNDING_RATIO);
        dto.setLongLoanRate(ShanxiProjectConstant.LONG_LOAN_RATE);
        dto.setShortLoanRate(ShanxiProjectConstant.SHORT_LOAN_RATE);
        dto.setBasicContingencyRate(ShanxiProjectConstant.BASIC_CONTINGENCY_RATE);
        dto.setPreConstructionFee(ShanxiProjectConstant.PRE_CONSTRUCTION_FEE);

        // ===== 运维与人员 =====
        dto.setFixNumPerson(fixNumPerson); // 动态计算，不从常量读取
        dto.setWages(ShanxiProjectConstant.WAGES);
        dto.setDeviceWarranty(ShanxiProjectConstant.DEVICE_WARRANTY);
        dto.setWarrantyInMaterial(ShanxiProjectConstant.WARRANTY_IN_MATERIAL);
        dto.setWarrantyOutMaterial(ShanxiProjectConstant.WARRANTY_OUT_MATERIAL);
        dto.setOtherFee(ShanxiProjectConstant.OTHER_FEE);
        dto.setSafeRate(ShanxiProjectConstant.SAFE_RATE);
        dto.setWarrantyInFix(ShanxiProjectConstant.WARRANTY_IN_FIX);
        dto.setWarrantyOutFix(ShanxiProjectConstant.WARRANTY_OUT_FIX);
        dto.setDepreciationPeriod(ShanxiProjectConstant.DEPRECIATION_PERIOD);
        dto.setDepreciationResidual(ShanxiProjectConstant.DEPRECIATION_RESIDUAL);

        // ===== 用地相关费用 =====
        dto.setLandAcquisitionFee(ShanxiProjectConstant.LAND_ACQUISITION_FEE);
        dto.setLongLandAcquisitionFee(ShanxiProjectConstant.LONG_LAND_ACQUISITION_FEE);
        dto.setLandCompensation(ShanxiProjectConstant.LAND_COMPENSATION);
        dto.setTempLandRentalFee(ShanxiProjectConstant.TEMP_LAND_RENTAL_FEE);
        dto.setLandUseTax(ShanxiProjectConstant.LAND_USE_TAX);
        dto.setLandReclamationFee(ShanxiProjectConstant.LAND_RECLAMATION_FEE);
        dto.setYoungCropCompensationFee(ShanxiProjectConstant.YOUNG_CROP_COMPENSATION_FEE);
        dto.setForestLandCompensationFee(ShanxiProjectConstant.FOREST_LAND_COMPENSATION_FEE);
        dto.setFarmlandOccupiedTax(ShanxiProjectConstant.FARMLAND_OCCUPIED_TAX);

        // ===== 电价与限电 =====
        dto.setFeedInTariff(BigDecimal.valueOf(ShanxiProjectConstant.FEED_IN_TARIFF));
        dto.setPowerRationingRatio(BigDecimal.valueOf(ShanxiProjectConstant.POWER_RATIONING_RATIO));

        return dto;
    }

    private void saveProjectRelation(Long aiProjectId, Long projectId) {
        ProjectRelation relation = new ProjectRelation();
        relation.setAiProjectId(aiProjectId);
        relation.setReportProjectId(projectId);
        relation.setCreateType(ProjectRelationCreateTypeEnum.AI_CALCULATION.getCode()); // 0 系统默认创建
        // 装机容量：project_relation 的本期/总规划容量均取 ai_project.currentProjectCapacity
        AiProject aiProject = aiProjectService.getAiProject(aiProjectId);
        if (Objects.nonNull(aiProject) && Objects.nonNull(aiProject.getCurrentProjectCapacity())) {
            BigDecimal capacity = aiProject.getCurrentProjectCapacity();
            relation.setCurrentProjectCapacity(capacity);
            relation.setTotalProjectCapacity(capacity);
        } else {
            log.warn("[项目关联] ai_project 容量为空，跳过容量字段写入, aiProjectId={}", aiProjectId);
        }
        // 获取可研项目编号，通过 Feign 查询
        String projectCode = null;
        try {
            // 假设 ProjectApi 中有根据ID查询项目的方法，返回 ProjectBaseRespDTO
            ProjectBaseRespDTO projectInfo = projectApi.getById(projectId).getCheckedData();
            if (projectInfo != null) {
                projectCode = projectInfo.getProjectCode();
                relation.setReportProjectName(projectInfo.getProjectName());
            }
        } catch (Exception e) {
            log.warn("获取可研项目编号失败，projectId: {}", projectId, e);
            // 不抛出异常，允许继续保存，编号留空
        }
        relation.setReportProjectCode(projectCode);
        projectRelationService.createProjectRelation(relation);
        log.info("项目关联关系保存成功，陕西项目ID: {}, 可研项目ID: {}, 可研项目编号: {}",
                aiProjectId, projectId, projectCode);
    }
    @GetMapping("/defaultReportUserId")
    @ApiOperation("查询默认可研项目创建用户ID(配置项: green.ai.default-report-user-id)")
    public CommonResult<Long> getDefaultReportUserId() {
        return CommonResult.success(defaultReportUserId);
    }
}