package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.AiProjectReviewStatusUpdateReqVO;
import com.green.cloud.ai.api.dto.req.ZwApprovalCallbackReqVO;
import com.green.cloud.ai.api.dto.req.ai.*;
import com.green.cloud.ai.api.dto.resp.ai.OverviewStatisticsRespVO;
import com.green.cloud.ai.api.dto.resp.ai.ProjectOverlapRespVO;
import com.green.cloud.ai.api.dto.resp.ai.ProvinceStatisticsRespVO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.ai.entity.CalculationTask;
import com.green.cloud.ai.enums.ApprovalStatusEnum;
import com.green.cloud.ai.enums.CreateFromEnum;
import com.green.cloud.ai.enums.ProjectStageEnum;
import com.green.cloud.ai.enums.UserShowEnum;
import com.green.cloud.ai.infrastructure.configuration.WuhuanConfig;
import com.green.cloud.ai.infrastructure.enums.ProjectReviewStageEnum;
import com.green.cloud.ai.infrastructure.enums.ReviewStatusEnum;
import com.green.cloud.ai.mapper.AiProjectMapper;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 *  服务实现类
 */

@Slf4j
@Service
public class AiProjectServiceImpl extends ServiceImpl<AiProjectMapper, AiProject> implements AiProjectService {

    @Autowired
    private  WuhuanConfig wuhuanConfig;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private  AiProjectFileService aiProjectFileService;
    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory(new PrecisionModel(), 0);


    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createByUser(AiProjectCreateByUserReqVO reqVO) {
        AiProject entity = new AiProject();
        // 1. 复制基础属性
        BeanUtil.copyProperties(reqVO, entity);
        // 2. 强制设置来源
        entity.setCreateFrom(CreateFromEnum.USER.getCode());
        // 设置用户可见
        entity.setIsUserShow(UserShowEnum.VISIBLE.getCode());
        // 3. 调用核心入口
        return createAiProject(entity);
    }


    /**
     * 处理回调并创建项目
     * 建议在 handleCallback 中调用此方法
     */

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<Long> createByCallback(CalculationTask task, List<AiProjectCreateReqVO> callbackDataList) {
        List<Long> projectIds = new ArrayList<>();
        // 遍历回调返回的项目列表（因为一次计算可能产生多个推荐方案）
        for (AiProjectCreateReqVO callbackItem : callbackDataList) {
            AiProject entity = new AiProject();

            // 1. 复制属性 (假设 VO 结构兼容，如果不兼容，需要定义专门的 CallbackDTO)
            BeanUtil.copyProperties(callbackItem, entity);

            // 2. 【关键】强制设置来源为智能选址
            entity.setCreateFrom(CreateFromEnum.AI_CALCULATION.getCode());
            // 默认设置用户可见 gis计算后收益率，容量都会得到，直接可见
            entity.setIsUserShow(UserShowEnum.VISIBLE.getCode());

            if (StringUtil.isBlank(callbackItem.getProjectName())) {
                // 3. 默认项目名称，暂定 todo
                String projectName = generateName(callbackItem.getProvinceName(), callbackItem.getCityName(), callbackItem.getDistrictName(), null, new BigDecimal(10), callbackItem.getItemType(), "华电");
                entity.setProjectName(projectName);
            }
            entity.setProjectStage(ProjectStageEnum.PRELIMINARY_SELECTION.getCode());
            // 3. 补全回调特有的业务关联
            // 例如：将项目与任务关联，方便后续溯源
            // entity.setRelatedTaskId(task.getTaskId());
            // 如果需要标记项目是根据哪个配置生成的
            // entity.setConfigSnapshot(task.getConfigContent());

            // 4. 调用核心入口
            Long projectId = createAiProject(entity);
            projectIds.add(projectId);
        }
        return projectIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAiProject(AiProject entity) {
        // TODO 可在此处补充业务校验（例如唯一性检查）
        // 1. 处理项目编号 (如果为空则生成)
        if (StrUtil.isBlank(entity.getProjectCode())) {
            String newCode = generateProjectCode(entity.getItemType());
            entity.setProjectCode(newCode);
        } else {
            // 如果填写了，校验唯一性（可选，视业务严格程度而定）
            AiProject existProject = getAiProjectByCode(entity.getProjectCode());
            if (existProject != null) {
                throw new ServiceException(400, "项目编号已存在: " + entity.getProjectCode());
            }
        }

        // 2. 设置默认值 (未填时赋值)
        // 状态类：默认为 否 (0)
        if (entity.getIsAssigned() == null) {
            entity.setIsAssigned((byte) 0);
        }
        if (entity.getIsReserved() == null) {
            entity.setIsReserved((byte) 0);
        }
        if (entity.getIsVerified() == null) {
            entity.setIsVerified((byte) 0);
        }
        if (entity.getIsEstablished() == null) {
            entity.setIsEstablished((byte) 0);
        }
        if (entity.getInitiationReviewStatus() == null) {
            entity.setInitiationReviewStatus(ReviewStatusEnum.PENDING.getCode());
        }
        if (entity.getFeasibilityReviewStatus() == null) {
            entity.setFeasibilityReviewStatus(ReviewStatusEnum.PENDING.getCode());
        }
        if (entity.getInvestmentReviewStatus() == null) {
            entity.setInvestmentReviewStatus(ReviewStatusEnum.PENDING.getCode());
        }


        // 结论类：默认为 否 (空字符串或特定标识，这里设为 null 或空串，根据需求)
        if (StrUtil.isBlank(entity.getVerificationConclusion())) {
            entity.setVerificationConclusion(null); // 或者 "否"
        }

        // 重跑标识：默认为 1 (需要重跑)
        if (entity.getIsReturnProject() == null) {
            entity.setIsReturnProject((byte) 1);
        }
        // 1. 校验项目阶段是否合法
        if (StrUtil.isNotEmpty(entity.getProjectStage())) {
            ProjectStageEnum stageEnum = ProjectStageEnum.fromCode(entity.getProjectStage());
            if (stageEnum == null) {
                throw new ServiceException(400, "项目阶段不合法");
            }
        } else {
            // 可选：如果创建时必须有阶段，可以设置默认值，例如“初步遴选”
            entity.setProjectStage(ProjectStageEnum.PRELIMINARY_SELECTION.getCode());
        }
        entity.setApprovalStatus(ApprovalStatusEnum.NO_APPROVAL.getCode());
        baseMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateAiProject(AiProject entity) {
        baseMapper.updateById(entity);
//        syncUnavailablePointsToThirdParty(entity);//等 三方写好在调用
    }

    @Override
    public void deleteAiProject(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public AiProject getAiProject(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public PageResult<AiProjectRespDTO> getAiProjectPage(AiProjectPageReqVO pageQuery) {
        LambdaQueryWrapper<AiProject> queryWrapper = buildQueryWrapper(pageQuery);
        PageResult<AiProject> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);


        PageResult<AiProjectRespDTO> pageResult = new PageResult<>();
        pageResult.setList(BeanUtil.copyToList(selectPageResult.getList(), AiProjectRespDTO.class));
        pageResult.setTotal(selectPageResult.getTotal());
        pageResult.setPageNo(selectPageResult.getPageNo());
        pageResult.setPageSize(selectPageResult.getPageSize());
        return pageResult;
    }

    @Override
    public List<AiProject> list(AiProjectPageReqVO pageQuery) {
        LambdaQueryWrapper<AiProject> wrapper = buildQueryWrapper(pageQuery);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<AiProject> listForConfig(Byte isAssigned, Byte isVerified) {
        LambdaQueryWrapperX<AiProject> wrapper = new LambdaQueryWrapperX<>();
        // excludeAssigned=1 表示"排除已分配"，此时已分配的项目作为避让对象；
        // excludeAssigned=0 表示"不排除已分配"，则不应把 isAssigned=0 的项目当作避让对象
        boolean needAssign = isAssigned != null && isAssigned == 1;
        boolean needVerify = isVerified != null && isVerified == 1;
        wrapper.and(w -> {
            if (needAssign) {
                w.eq(AiProject::getIsAssigned, (byte) 1).or();
            }
            if (needVerify) {
                w.eq(AiProject::getIsVerified, (byte) 1).or();
            }
            w.eq(AiProject::getIsReserved, (byte) 1).or()
                    .eq(AiProject::getIsEstablished, (byte) 1);
        });
        return baseMapper.selectList(wrapper);
    }


    private LambdaQueryWrapper<AiProject> buildQueryWrapper(AiProjectPageReqVO query) {
        LambdaQueryWrapperX<AiProject> wrapper = new LambdaQueryWrapperX<>();

        // 1. 主键
        wrapper.eqIfPresent(AiProject::getId, query.getId());

        // 2. String 类型 -> 建议使用 like (模糊查询)
        // 如果业务必须精确匹配（如 projectCode），请将 .likeIfPresent 改回 .eqIfPresent
        wrapper.eqIfPresent(AiProject::getProjectCode, query.getProjectCode()); // 编号通常精确
        wrapper.eqIfPresent(AiProject::getItemType, query.getItemType());
        wrapper.likeIfPresent(AiProject::getProjectName, query.getProjectName());
        wrapper.likeIfPresent(AiProject::getProvince, query.getProvince());
        wrapper.likeIfPresent(AiProject::getCity, query.getCity());
        wrapper.likeIfPresent(AiProject::getDistrict, query.getDistrict());
        wrapper.likeIfPresent(AiProject::getAddress, query.getAddress());

        // 3. BigDecimal 类型 -> 精确查询
        wrapper.eqIfPresent(AiProject::getCurrentProjectCapacity, query.getCurrentProjectCapacity());
        wrapper.eqIfPresent(AiProject::getCapitalFinancialRate, query.getCapitalFinancialRate());

        // 4. String (状态/阶段) -> 建议使用 like，除非是枚举且前端传参规范
        wrapper.likeIfPresent(AiProject::getProjectStage, query.getProjectStage());
        wrapper.likeIfPresent(AiProject::getApprovalStatus, query.getApprovalStatus());

        // 5. String (JSON内容存储) -> 精确匹配或模糊匹配
        // coordinate 和 windTurbinePoints 在数据库是 text 类型，存的是 JSON 字符串
        wrapper.likeIfPresent(AiProject::getCoordinate, query.getCoordinate());
        wrapper.likeIfPresent(AiProject::getWindTurbinePoints, query.getWindTurbinePoints());

        // 6. Object (数据库 jsonb 类型) -> 精确匹配
        // 注意：MyBatis-Plus 默认会将 Object 序列化为字符串进行比较，适合精确查找特定 JSON 结构
        wrapper.eqIfPresent(AiProject::getBoosterStationLocations, query.getBoosterStationLocations());
        wrapper.likeIfPresent(AiProject::getAccessSubstationName, query.getAccessSubstationName());
        wrapper.eqIfPresent(AiProject::getAccessSubstationPoints, query.getAccessSubstationPoints());
        wrapper.eqIfPresent(AiProject::getFileCollection, query.getFileCollection());

        // 7. Byte (状态标记 0/1) -> 精确匹配
        wrapper.eqIfPresent(AiProject::getIsAssigned, query.getIsAssigned());
        wrapper.eqIfPresent(AiProject::getIsReserved, query.getIsReserved());
        wrapper.eqIfPresent(AiProject::getIsVerified, query.getIsVerified());
        wrapper.eqIfPresent(AiProject::getIsEstablished, query.getIsEstablished());
        wrapper.eqIfPresent(AiProject::getCreateFrom, query.getCreateFrom());
        wrapper.eqIfPresent(AiProject::getIsReturnProject, query.getIsReturnProject());

        // 8. Integer/String (负责人信息) -> 混合类型处理
        wrapper.eqIfPresent(AiProject::getManagerId, query.getManagerId());
        wrapper.likeIfPresent(AiProject::getManagerName, query.getManagerName());
        wrapper.likeIfPresent(AiProject::getManagerCompany, query.getManagerCompany());

        // 9. String/Object (核查信息)
        wrapper.likeIfPresent(AiProject::getVerificationConclusion, query.getVerificationConclusion());
        wrapper.eqIfPresent(AiProject::getVerificationAttachments, query.getVerificationAttachments());

        // 10. 备注 -> 模糊查询
        wrapper.likeIfPresent(AiProject::getNotes, query.getNotes());

        wrapper.betweenIfPresent(AiProject::getCreateTime, query.getCreateTimeStart(), query.getCreateTimeEnd());

        wrapper.eqIfPresent(AiProject::getIsUserShow, UserShowEnum.VISIBLE.getCode());

        // 处理容量排序
        if (StrUtil.isNotBlank(query.getCapacitySort())) {
            if ("asc".equalsIgnoreCase(query.getCapacitySort())) {
                wrapper.orderByAsc(AiProject::getCurrentProjectCapacity);
            } else if ("desc".equalsIgnoreCase(query.getCapacitySort())) {
                wrapper.orderByDesc(AiProject::getCurrentProjectCapacity);
            }
        }

        // 处理收益率排序
        if (StrUtil.isNotBlank(query.getRateSort())) {
            if ("asc".equalsIgnoreCase(query.getRateSort())) {
                wrapper.orderByAsc(AiProject::getCapitalFinancialRate);
            } else if ("desc".equalsIgnoreCase(query.getRateSort())) {
                wrapper.orderByDesc(AiProject::getCapitalFinancialRate);
            }
        }

        // 默认排序：如果前端没有传入任何自定义排序，则按创建时间倒序
        if (StrUtil.isBlank(query.getCapacitySort()) && StrUtil.isBlank(query.getRateSort())) {
            wrapper.orderByDesc(AiProject::getCreateTime);
        }

        return wrapper;
    }

    @Override
    public AiProject getAiProjectByCode(String projectCode) {
        return baseMapper.selectOne(new LambdaQueryWrapper<AiProject>()
                .eq(AiProject::getProjectCode, projectCode)
                .last("LIMIT 1"));
    }

    public synchronized String generateProjectCode(String itemType) {
        String prefix = itemType; // 默认前缀，防止 item 为空

        int maxRetries = 3;
        for (int i = 0; i < maxRetries; i++) {
            // 生成候选项: GF + 时间戳后8位 + 3位随机数 (例如 GF230912345)
            String timestampPart = String.valueOf(System.currentTimeMillis()).substring(7); // 取时间戳后几位
            String randomPart = String.valueOf((int) ((Math.random() * 9 + 1) * 100)); // 100-999 随机数
            String candidateCode = prefix + timestampPart + randomPart;

            // 查重
            AiProject exist = getAiProjectByCode(candidateCode);
            if (exist == null) {
                return candidateCode; // 唯一，返回
            }
            log.warn("项目编号生成碰撞，重试中: {}, 次数: {}", candidateCode, i + 1);
        }

        // 如果重试多次仍然失败（极低概率），使用 UUID 保证绝对成功
        log.error("项目编号常规生成失败，降级使用UUID前缀");
        return prefix + IdUtil.simpleUUID().substring(0, 8).toUpperCase();
    }


    /**
     * 生成项目名称
     *
     * @param province        省份 (例如: "陕西省")
     * @param city            城市 (例如: "咸阳市")
     * @param district        区县 (例如: "白水县")
     * @param townList        镇列表 (用于判断是否跨镇)
     * @param capacityMW      装机容量 (单位: MW, 例如: 150.00)
     * @param itemType        项目类型 (例如: "风电", "光伏")
     * @param investorName    投资主体/公司名 (例如: "华电", 可选)
     * @return 生成的项目名称
     */
    public static String generateName(String province, String city, String district,
                                      List<String> townList,
                                      BigDecimal capacityMW,
                                      String itemType,
                                      String investorName) {

//        TianDIGeocoder geocoder = TianDITUUtils.getGeocoder("白水县");
//        System.out.println(geocoder);
        // 1. 基础参数校验
        if (StrUtil.isBlank(province) || StrUtil.isBlank(district) || capacityMW == null) {
            log.warn("生成项目名称缺少必要参数: province={}, district={}, capacity={}", province, district, capacityMW);
            return null;
        }

        // 2. 清理省份前缀 (例如 "陕西省" -> "陕西")
        String provinceShort = province.replace("省", "").replace("自治区", "").replace("壮族", "").replace("维吾尔", "").replace("回族", "");

        // 3. 处理投资主体 (如果有)
        StringBuilder nameBuilder = new StringBuilder(provinceShort);
        if (StrUtil.isNotBlank(investorName)) {
            nameBuilder.append(investorName);
        } else {
            nameBuilder.append("华电");
        }
        // 如果需要带上市名（如咸阳），可以放开下面注释
        // if (StrUtil.isNotBlank(city)) {
        //     nameBuilder.append(city.replace("市", ""));
        // }

        // 4. 处理县/区名称 (去掉 "县" 或 "区")
        String districtShort = district.replace("县", "").replace("区", "");
        nameBuilder.append(districtShort);

        // 5. 判断是否跨镇，决定是否拼接镇名
        // 规则：如果只在一个镇，则命名精确到镇；跨多个镇，则以县区命名
        boolean isCrossTown = false;
        if (townList != null && townList.size() > 1) {
            isCrossTown = true;
        } else if (townList != null && townList.size() == 1) {
            // 如果只有一个镇，且镇名不为空，则拼接镇名
            String town = townList.get(0);
            if (StrUtil.isNotBlank(town)) {
                nameBuilder.append(town.replace("镇", "").replace("乡", ""));
            }
        }
        // 如果 townList 为空，默认视为县/区级项目，不拼接镇名

        // 6. 处理容量 (保留逻辑：展示为万千瓦)
        // 假设数据库存的是 MW (兆瓦)，直接取整即可
        // 如果数据库存的是 kW (千瓦)，则需要除以 1000
        int capacity = capacityMW.intValue();
        nameBuilder.append(capacity).append("万千瓦");

        // 7. 拼接项目类型
        if (StrUtil.isNotBlank(itemType)) {
            nameBuilder.append(itemType);
        }

        // 8. 后缀
        nameBuilder.append("项目");

        return nameBuilder.toString();
    }

    // ==================== 测试用例 ====================

    public static void main(String[] args) {
        // 场景1：跨多个镇 -> 白水县 (不带镇名)1=-
        List<String> towns1 = List.of("杜康镇", "西固镇");
        String name1 = generateName("陕西省", "咸阳市", "白水县", towns1, new BigDecimal("150000"), "风电", "华电"); // 注意容量如果是KW需调整
        // 注意：示例150000如果是KW，也就是15万千瓦。上面代码假设入参是MW。这里模拟入参15
        String name1_fixed = generateName("陕西省", "咸阳市", "白水县", towns1, new BigDecimal("15"), "风电", "华电");
        System.out.println("场景1 (跨镇): " + name1_fixed);
        // 期望输出: 陕西华电白水15万千瓦风电项目

        // 场景2：单个镇 -> 常宁镇 (带镇名)
        List<String> towns2 = List.of("常宁镇");
        String name2 = generateName("陕西省", "咸阳市", "永寿县", towns2, new BigDecimal("10"), "风电", "华电");
        System.out.println("场景2 (单镇): " + name2);
        // 期望输出: 陕西华电永寿常宁镇10万千瓦风电项目
    }

    @Override
    public List<ProvinceStatisticsRespVO> getProvinceStatistics(ProvinceStatisticsReqVO reqVO) {
        LambdaQueryWrapper<AiProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiProject::getProvince, reqVO.getProvinceCode());
        if (StrUtil.isNotBlank(reqVO.getProjectStage())) {
            wrapper.eq(AiProject::getProjectStage, reqVO.getProjectStage());
        }
        // 修复①：把 cityName 一起 select 出来
        wrapper.select(AiProject::getCity,
                AiProject::getCityName,
                AiProject::getCurrentProjectCapacity);
        List<AiProject> list = this.list(wrapper);

        Map<String, List<AiProject>> groupByCity = list.stream()
                .filter(p -> StrUtil.isNotBlank(p.getCity()))   // 防 NPE
                .collect(Collectors.groupingBy(AiProject::getCity));

        return groupByCity.entrySet().stream().map(entry -> {
                    String cityCode = entry.getKey();
                    List<AiProject> cityProjects = entry.getValue();
                    // 修复②：优先取 cityName，兜底才回退 cityCode
                    String cityName = StrUtil.blankToDefault(
                            cityProjects.get(0).getCityName(), cityCode);

                    BigDecimal totalCapacity = cityProjects.stream()
                            .map(AiProject::getCurrentProjectCapacity)
                            .filter(java.util.Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    ProvinceStatisticsRespVO vo = new ProvinceStatisticsRespVO();
                    vo.setRegionCode(cityCode);
                    vo.setRegionName(cityName);
                    vo.setTotalCapacity(totalCapacity);
                    return vo;
                })
                .sorted((e1, e2) -> e2.getTotalCapacity().compareTo(e1.getTotalCapacity()))
                .collect(Collectors.toList());
    }

    // ==================== 统计接口 2：多维概览统计 ====================

    @Override
    public OverviewStatisticsRespVO getOverviewStatistics(OverviewStatisticsReqVO reqVO) {
        // 1. 构建查询条件
        LambdaQueryWrapper<AiProject> wrapper = new LambdaQueryWrapper<>();
        // 筛选阶段
        wrapper.eq(AiProject::getProjectStage, reqVO.getProjectStage());

        // 根据区域类型筛选
        if ("PROVINCE".equalsIgnoreCase(reqVO.getRegionType())) {
            wrapper.eq(AiProject::getProvince, reqVO.getRegionCode());
        } else if ("CITY".equalsIgnoreCase(reqVO.getRegionType())) {
            wrapper.eq(AiProject::getCity, reqVO.getRegionCode());
        } else {
            // 如果 regionType 传入错误，可以考虑抛出异常或返回空数据，这里返回空结果
            return new OverviewStatisticsRespVO();
        }

        // 2. 查询数据
        List<AiProject> list = this.list(wrapper);

        // 3. 初始化响应对象
        OverviewStatisticsRespVO vo = new OverviewStatisticsRespVO();

        // 如果没数据，直接返回默认值（0）
        if (CollUtil.isEmpty(list)) {
            return vo;
        }

        // 4. 统计总容量和总数
        BigDecimal totalCapacity = list.stream()
                .map(AiProject::getCurrentProjectCapacity)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalCapacity(totalCapacity);
        vo.setTotalCount(list.size());

        // 5. 分别统计风电 (FD) 和 光伏 (GF)

        // 过滤出风电项目
        List<AiProject> windProjects = list.stream()
                .filter(p -> "FD".equals(p.getItemType()))
                .collect(Collectors.toList());

        BigDecimal windCapacity = windProjects.stream()
                .map(AiProject::getCurrentProjectCapacity)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setWindCapacity(windCapacity);
        vo.setWindCount(windProjects.size());

        // 过滤出光伏项目
        List<AiProject> solarProjects = list.stream()
                .filter(p -> "GF".equals(p.getItemType()))
                .collect(Collectors.toList());

        BigDecimal solarCapacity = solarProjects.stream()
                .map(AiProject::getCurrentProjectCapacity)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setSolarCapacity(solarCapacity);
        vo.setSolarCount(solarProjects.size());

        return vo;
    }

    /**
     * 处理项目阶段变更的时间记录
     *
     * @param project 项目实体对象
     * @param newStageCode 新的项目阶段代码
     */
    private void handleStageTimeUpdate(AiProject project, String newStageCode) {
        // 1. 获取当前时间
        LocalDateTime now = LocalDateTime.now();

        // 2. 将字符串代码转换为枚举
        ProjectStageEnum stageEnum = ProjectStageEnum.fromCode(newStageCode);

        // 3. 如果枚举转换失败，则不处理
        if (stageEnum == null) {
            return;
        }

        // 4. 根据 Enum 常量判断并设置对应的时间字段
        switch (stageEnum) {
            case PROJECT_RESERVE:
                project.setProjectReserveTime(now);
                break;
            case PROJECT_INITIATION:
                project.setProjectInitiationTime(now);
                break;
            case FEASIBILITY_REVIEW:
                project.setFeasibilityReviewTime(now);
                break;
            case INVESTMENT_DECISION:
                project.setInvestmentDecisionTime(now);
                break;
            case PROJECT_CONSTRUCTION:
                project.setProjectConstructionTime(now);
                break;
            case PROJECT_OPERATION:
                project.setProjectOperationTime(now);
                break;
            default:
                break;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVerifyInfo(AiProjectVerifyUpdateReqVO reqVO) {
        AiProject project = baseMapper.selectById(reqVO.getId());
        if (project == null) {
            throw new ServiceException(400, "项目不存在");
        }
        Byte finalIsVerified = reqVO.getIsVerified();
        if (StrUtil.isNotBlank(reqVO.getVerificationConclusion())) {
            finalIsVerified = 1;
        } else if (finalIsVerified == null) {
            finalIsVerified = 0;
        }
        // 必须走 updateById，让 @TableField(typeHandler = JacksonTypeHandler.class) 生效；
        // LambdaUpdateWrapper.set() 不会应用字段 typeHandler，直接传 List 会导致 PG 报 ArrayList 类型推断失败。
        AiProject updateEntity = new AiProject();
        updateEntity.setId(reqVO.getId());
        updateEntity.setIsVerified(finalIsVerified);
        updateEntity.setVerificationConclusion(reqVO.getVerificationConclusion());
        updateEntity.setVerificationAttachments(reqVO.getVerificationAttachments());
        updateEntity.setLandformFeature(reqVO.getLandformFeature());
        updateEntity.setHorstType(reqVO.getHorstType());
        updateEntity.setIsSensitive(reqVO.getIsSensitive());
        baseMapper.updateById(updateEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateManagerInfo(AiProjectManagerUpdateReqVO updateReqVO) {
        // 1. 校验项目是否存在
        AiProject project = baseMapper.selectById(updateReqVO.getId());
        if (project == null) {
            throw new ServiceException(400, "项目不存在");
        }

        // 2. 【核心逻辑】根据 managerId 自动设置 isAssigned
        Byte finalIsAssigned = (byte) 0; // 默认未分配
        if (updateReqVO.getManagerId() != null) {
            finalIsAssigned = 1; // 只要传了ID，就视为已分配
        }

        // 3. 构建更新条件
        LambdaUpdateWrapper<AiProject> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AiProject::getId, updateReqVO.getId())
                .set(AiProject::getManagerId, updateReqVO.getManagerId())
                .set(AiProject::getManagerName, updateReqVO.getManagerName())
                .set(AiProject::getManagerCompanyId, updateReqVO.getManagerCompanyId())
                .set(AiProject::getManagerCompany, updateReqVO.getManagerCompany())
                .set(AiProject::getNotes, updateReqVO.getManagerNote())
                .set(AiProject::getIsAssigned, finalIsAssigned); // 自动更新状态

        // 4. 执行更新
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public ProjectOverlapRespVO checkProjectOverlap(Long projectId) {
        // 1. 获取当前项目
        AiProject currentProject = baseMapper.selectById(projectId);
        if (currentProject == null) {
            throw new ServiceException(400, "项目不存在");
        }

        // 获取当前项目的点位 (风机 + 升压站)
        List<WindTurbinePointDTO> currentTurbines = currentProject.getWindTurbinePoints();
        List<BoosterStationLocationDTO> currentBoosters = currentProject.getBoosterStationLocations();

        if (CollUtil.isEmpty(currentTurbines) && CollUtil.isEmpty(currentBoosters)) {
            return ProjectOverlapRespVO.builder().hasOverlap(false).build();
        }

        // 2. 获取所有非初步遴选阶段的其他项目
        LambdaQueryWrapper<AiProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(AiProject::getProjectStage, ProjectStageEnum.PRELIMINARY_SELECTION.getCode())
                .ne(AiProject::getId, projectId);
        List<AiProject> otherProjects = baseMapper.selectList(wrapper);

        if (CollUtil.isEmpty(otherProjects)) {
            return ProjectOverlapRespVO.builder().hasOverlap(false).build();
        }

        // 3. 循环对比
        for (AiProject other : otherProjects) {
            List<WindTurbinePointDTO> otherTurbines = other.getWindTurbinePoints();
            List<BoosterStationLocationDTO> otherBoosters = other.getBoosterStationLocations();

            if (CollUtil.isEmpty(otherTurbines) && CollUtil.isEmpty(otherBoosters)) {
                continue;
            }

            // 核心逻辑：只要有一个点位距离 < 300米，即认为交叉
            if (hasOverlapSimple(currentTurbines, currentBoosters, otherTurbines, otherBoosters)) {
                // 构造冲突详情
                ProjectOverlapRespVO.OverlapItem item = ProjectOverlapRespVO.OverlapItem.builder()
                        .conflictProjectId(other.getId())
                        .conflictProjectCode(other.getProjectCode())
                        .conflictProjectName(other.getProjectName())
                        .build();

                // 直接返回第一个发现的冲突（或者你可以收集后返回，这里按需返回）
                return ProjectOverlapRespVO.builder()
                        .hasOverlap(true)
                        .conflictList(new ArrayList<>(Collections.singletonList(item)))
                        .build();
            }
        }

        // 4. 无交叉
        return ProjectOverlapRespVO.builder().hasOverlap(false).build();
    }

    /**
     * 根据场区多边形检测项目区域交叉。
     *
     * @param currentProject 当前项目，使用其 coordinate 场区范围
     * @return 交叉检测结果
     */
    @Override
    public ProjectOverlapRespVO checkProjectOverlap(AiProject currentProject) {
        if (currentProject == null) {
            throw new ServiceException(400, "项目不存在");
        }

        List<Geometry> currentPolygons = buildPolygons(currentProject.getCoordinate());
        if (CollUtil.isEmpty(currentPolygons)) {
            return ProjectOverlapRespVO.builder().hasOverlap(false).build();
        }

        LambdaQueryWrapper<AiProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(AiProject::getProjectStage, ProjectStageEnum.PRELIMINARY_SELECTION.getCode());
        if (currentProject.getId() != null) {
            wrapper.ne(AiProject::getId, currentProject.getId());
        }
        List<AiProject> otherProjects = baseMapper.selectList(wrapper);
        if (CollUtil.isEmpty(otherProjects)) {
            return ProjectOverlapRespVO.builder().hasOverlap(false).build();
        }

        for (AiProject other : otherProjects) {
            List<Geometry> otherPolygons = buildPolygons(other.getCoordinate());
            if (CollUtil.isEmpty(otherPolygons)) {
                continue;
            }
            if (hasPolygonOverlap(currentPolygons, otherPolygons)) {
                ProjectOverlapRespVO.OverlapItem item = ProjectOverlapRespVO.OverlapItem.builder()
                        .conflictProjectId(other.getId())
                        .conflictProjectCode(other.getProjectCode())
                        .conflictProjectName(other.getProjectName())
                        .build();
                return ProjectOverlapRespVO.builder()
                        .hasOverlap(true)
                        .conflictList(new ArrayList<>(Collections.singletonList(item)))
                        .build();
            }
        }

        return ProjectOverlapRespVO.builder().hasOverlap(false).build();
    }

    /**
     * 将场区坐标按 regionCode 分组并构建多边形列表。
     *
     * @param coordinates 场区范围坐标点
     * @return 可参与相交判断的多边形列表，无效数据返回空列表
     */
    private List<Geometry> buildPolygons(List<RegionPointDTO> coordinates) {
        if (CollUtil.isEmpty(coordinates)) {
            return Collections.emptyList();
        }

        Map<Integer, List<RegionPointDTO>> grouped = new LinkedHashMap<>();
        for (RegionPointDTO point : coordinates) {
            if (point == null || StrUtil.isBlank(point.getLongitude()) || StrUtil.isBlank(point.getLatitude())) {
                continue;
            }
            Integer regionCode = point.getRegionCode() == null ? 0 : point.getRegionCode();
            grouped.computeIfAbsent(regionCode, key -> new ArrayList<>()).add(point);
        }

        List<Geometry> polygons = new ArrayList<>();
        for (List<RegionPointDTO> ringPoints : grouped.values()) {
            Geometry polygon = toPolygon(ringPoints);
            if (polygon != null && !polygon.isEmpty()) {
                polygons.add(polygon);
            }
        }
        return polygons;
    }

    /**
     * 将一组场区坐标点转换为 JTS 多边形。
     *
     * @param ringPoints 同一 regionCode 下的坐标点（按顺序构成闭合环）
     * @return 多边形；点数不足或坐标非法时返回 null
     */
    private Geometry toPolygon(List<RegionPointDTO> ringPoints) {
        if (CollUtil.isEmpty(ringPoints) || ringPoints.size() < 3) {
            return null;
        }

        try {
            List<Coordinate> coords = new ArrayList<>(ringPoints.size() + 1);
            for (RegionPointDTO point : ringPoints) {
                double lng = Double.parseDouble(point.getLongitude().trim());
                double lat = Double.parseDouble(point.getLatitude().trim());
                coords.add(new Coordinate(lng, lat));
            }

            Coordinate first = coords.get(0);
            Coordinate last = coords.get(coords.size() - 1);
            if (!first.equals2D(last)) {
                coords.add(new Coordinate(first));
            }
            if (coords.size() < 4) {
                return null;
            }

            Polygon polygon = GEOMETRY_FACTORY.createPolygon(coords.toArray(new Coordinate[0]));
            if (!polygon.isValid()) {
                return polygon.buffer(0);
            }
            return polygon;
        } catch (Exception ex) {
            log.warn("构建场区多边形失败: {}", ex.getMessage());
            return null;
        }
    }

    /**
     * 判断两组多边形是否存在相交（先 bbox 粗筛，再精确相交）。
     *
     * @param polygons1 当前项目多边形列表
     * @param polygons2 对比项目多边形列表
     * @return true 表示存在相交
     */
    private boolean hasPolygonOverlap(List<Geometry> polygons1, List<Geometry> polygons2) {
        for (Geometry g1 : polygons1) {
            for (Geometry g2 : polygons2) {
                if (!g1.getEnvelopeInternal().intersects(g2.getEnvelopeInternal())) {
                    continue;
                }
                if (g1.intersects(g2)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProjectStage(AiProjectStageUpdateReqVO reqVO) {
        // 1. 校验项目是否存在
        AiProject project = baseMapper.selectById(reqVO.getId());
        if (project == null) {
            throw new ServiceException(400, "项目不存在");
        }

        // 2. 校验阶段是否合法
        ProjectStageEnum newStageEnum = ProjectStageEnum.fromCode(reqVO.getNewStage());
        if (newStageEnum == null) {
            throw new ServiceException(400, "项目阶段不合法");
        }
        // 3. 构建更新条件
        LambdaUpdateWrapper<AiProject> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AiProject::getId, reqVO.getId())
                .set(AiProject::getProjectStage, reqVO.getNewStage());

        // 4. 更新阶段时间（根据新阶段设置对应的时间字段）
        handleStageTimeUpdate(project, reqVO.getNewStage());
        // 5. 执行更新
        baseMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkRequiredFilesAndProceed(AiProjectStageUpdateReqVO reqVO) {
        Long aiProjectId=reqVO.getId();
        String currentStage=reqVO.getNewStage();
        // 1. 查询当前阶段下，标记为必传 的文件记录
        List<AiProjectFile> requiredFiles = aiProjectFileService.list(Wrappers.lambdaQuery(AiProjectFile.class)
                .eq(AiProjectFile::getAiProjectId, aiProjectId)
                .eq(AiProjectFile::getFirstBusinessTitle, reqVO.getFirstBusinessTitle())
                .eq(AiProjectFile::getIsRequiredUpload, true)
        );

        if(CollUtil.isEmpty(requiredFiles)){
            throw new ServiceException(400, "当前阶段缺少必传文件");
        }

        // 2. 遍历检查是否有未上传的文件 (这里假设 fileUrl 或 uploadFileName 不为空代表已上传)
        for (AiProjectFile file : requiredFiles) {
            if (CollUtil.isEmpty(file.getFileUrlList())) {
                // 抛出异常，拦截接口，提示具体缺失的文件类型
                throw new ServiceException(400,String.format("当前阶段 [%s] 存在必传文件 [%s] 尚未上传，无法进行下一阶段操作",
                        currentStage, file.getFileTypeTag()));
            }
        }

        // 3. 如果校验通过，调用变更阶段状态的方法
        AiProjectStageUpdateReqVO updateReqVO = new AiProjectStageUpdateReqVO();
        updateReqVO.setId(aiProjectId);
        updateReqVO.setNewStage(currentStage);
        updateProjectStage(updateReqVO);
    }

    /**
     * 简化的交叉判断逻辑 (距离 < 300米)
     */
    private boolean hasOverlapSimple(List<?> points1A, List<?> points1B, List<?> points2A, List<?> points2B) {
        double thresholdMeters = 300.0;

        // 将当前项目点位合并为一个列表方便遍历
        List<List<?>> group1 = new ArrayList<>();
        if (CollUtil.isNotEmpty(points1A)) group1.add(points1A);
        if (CollUtil.isNotEmpty(points1B)) group1.add(points1B);

        // 将对比项目点位合并为一个列表
        List<List<?>> group2 = new ArrayList<>();
        if (CollUtil.isNotEmpty(points2A)) group2.add(points2A);
        if (CollUtil.isNotEmpty(points2B)) group2.add(points2B);

        for (List<?> list1 : group1) {
            for (Object p1 : list1) {
                double lng1 = getLongitude(p1);
                double lat1 = getLatitude(p1);

                // 如果经纬度无效，跳过
                if (lng1 == 0.0 || lat1 == 0.0) continue;

                for (List<?> list2 : group2) {
                    for (Object p2 : list2) {
                        double lng2 = getLongitude(p2);
                        double lat2 = getLatitude(p2);

                        if (lng2 == 0.0 || lat2 == 0.0) continue;

                        // 计算距离
                        double dist = calculateDistance(lng1, lat1, lng2, lat2);
                        if (dist < thresholdMeters) {
                            return true; // 发现交叉
                        }
                    }
                }
            }
        }
        return false;
    }
    /**
     * 获取经度
     */
    private double getLongitude(Object point) {
        if (point instanceof WindTurbinePointDTO) {
            return ((WindTurbinePointDTO) point).getLongitude().doubleValue();
        } else if (point instanceof BoosterStationLocationDTO) {
            return ((BoosterStationLocationDTO) point).getLng().doubleValue();
        }
        return 0.0;
    }

    /**
     * 获取纬度
     */
    private double getLatitude(Object point) {
        if (point instanceof WindTurbinePointDTO) {
            return ((WindTurbinePointDTO) point).getLatitude().doubleValue();
        } else if (point instanceof BoosterStationLocationDTO) {
            return ((BoosterStationLocationDTO) point).getLat().doubleValue();
        }
        return 0.0;
    }

    /**
     * 计算距离 (Haversine 公式)
     */
    private double calculateDistance(double lng1, double lat1, double lng2, double lat2) {
        final double EARTH_RADIUS = 6371393; // 米
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double deltaLat = radLat1 - radLat2;
        double deltaLng = Math.toRadians(lng1 - lng2);
        double distance = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(deltaLat / 2), 2) +
                Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(deltaLng / 2), 2)));
        return distance * EARTH_RADIUS;
    }

    @Override
    public void updateReviewStatus(AiProjectReviewStatusUpdateReqVO reqVO) {
        AiProject project = baseMapper.selectById(reqVO.getId());
        if (Objects.isNull(project)) {
            throw new ServiceException(400, "项目不存在");
        }
        ProjectReviewStageEnum stageEnum = ProjectReviewStageEnum.getByCode(reqVO.getReviewStage());
        if (Objects.isNull(stageEnum)) {
            throw new ServiceException(400, "审查阶段不合法");
        }
        ReviewStatusEnum statusEnum = ReviewStatusEnum.getByCode(reqVO.getReviewStatus());
        if (Objects.isNull(statusEnum)) {
            throw new ServiceException(400, "审查状态不合法");
        }
        LambdaUpdateWrapper<AiProject> updateWrapper = Wrappers.lambdaUpdate(AiProject.class)
                .eq(AiProject::getId, reqVO.getId());
        switch (stageEnum) {
            case INITIATION:
                updateWrapper.set(AiProject::getInitiationReviewStatus, reqVO.getReviewStatus());
                break;
            case FEASIBILITY:
                updateWrapper.set(AiProject::getFeasibilityReviewStatus, reqVO.getReviewStatus());
                break;
            case INVESTMENT:
                updateWrapper.set(AiProject::getInvestmentReviewStatus, reqVO.getReviewStatus());
                break;
            default:
                throw new ServiceException(400, "暂不支持的审查阶段");
        }
        baseMapper.update(null, updateWrapper);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleZwApprovalCallback(ZwApprovalCallbackReqVO reqVO) {
        AiProject project = baseMapper.selectById(reqVO.getId());
        if (project == null) {
            throw new ServiceException(400, "项目不存在, id=" + reqVO.getId());
        }
        ApprovalStatusEnum statusEnum = ApprovalStatusEnum.getByCode(reqVO.getApprovalStatus());
        if (statusEnum == null) {
            throw new ServiceException(400, "非法的审批状态: " + reqVO.getApprovalStatus());
        }
        if (statusEnum == ApprovalStatusEnum.APPROVED) {
            // 审批通过：进入项目储备阶段
            project.setApprovalStatus(ApprovalStatusEnum.APPROVED.getCode());
            project.setIsReserved((byte) 1);
            project.setProjectStage(ProjectStageEnum.PROJECT_RESERVE.getCode());
            // PROJECT_RESERVE 分支会设置 projectReserveTime = now
            handleStageTimeUpdate(project, ProjectStageEnum.PROJECT_RESERVE.getCode());
            baseMapper.updateById(project);
            log.info("[作为回调] 审批通过, aiProjectId={}, newStage={}, projectReserveTime={}",
                    project.getId(), project.getProjectStage(), project.getProjectReserveTime());
        } else {
            // 审批不通过：停留当前阶段，清空储备时间与储备标记
            // 注意：projectReserveTime 需要置空，直接用 updateById 因 null 字段策略不会更新，改用 LambdaUpdateWrapper
            baseMapper.update(null, Wrappers.lambdaUpdate(AiProject.class)
                    .eq(AiProject::getId, project.getId())
                    .set(AiProject::getApprovalStatus, ApprovalStatusEnum.REJECTED.getCode())
                    .set(AiProject::getIsReserved, (byte) 0)
                    .set(AiProject::getProjectReserveTime, null));
            log.info("[作为回调] 审批不通过, aiProjectId={}, 停留阶段={}",
                    project.getId(), project.getProjectStage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deletePreliminaryProjectsByRegion(List<AiProjectCreateReqVO> callbackData) {
        if (CollUtil.isEmpty(callbackData)) {
            return 0;
        }
        // 按 province + city + district 去重
        Set<String> regionKeys = new LinkedHashSet<>();
        for (AiProjectCreateReqVO item : callbackData) {
            if (item == null) {
                continue;
            }
            String province = StrUtil.nullToEmpty(item.getProvince());
            String city = StrUtil.nullToEmpty(item.getCity());
            String district = StrUtil.nullToEmpty(item.getDistrict());
            if (province.isEmpty() && city.isEmpty() && district.isEmpty()) {
                // 全空时不处理，避免误删范围过大的数据
                log.warn("[智能选址回调] 回调项 province/city/district 全为空，跳过, projectName={}",
                        item.getProjectName());
                continue;
            }
            regionKeys.add(province + "|" + city + "|" + district);
        }
        if (regionKeys.isEmpty()) {
            return 0;
        }

        int totalDeleted = 0;
        for (String key : regionKeys) {
            String[] parts = key.split("\\|", -1);
            String province = parts[0];
            String city = parts[1];
            String district = parts[2];

            LambdaQueryWrapper<AiProject> wrapper = Wrappers.lambdaQuery(AiProject.class)
                    .eq(AiProject::getProvince, province)
                    .eq(AiProject::getCity, city)
                    .eq(AiProject::getDistrict, district)
                    .eq(AiProject::getProjectStage, ProjectStageEnum.PRELIMINARY_SELECTION.getCode())
                    .eq(AiProject::getIsVerified, (byte) 0)
                    .eq(AiProject::getIsAssigned, (byte) 0)
                    .eq(AiProject::getCreateFrom, CreateFromEnum.AI_CALCULATION.getCode());

            List<AiProject> toDelete = baseMapper.selectList(wrapper);
            if (CollUtil.isEmpty(toDelete)) {
                continue;
            }
            List<Long> ids = toDelete.stream()
                    .map(AiProject::getId)
                    .collect(Collectors.toList());
            baseMapper.deleteBatchIds(ids);
            totalDeleted += ids.size();
            log.info("[智能选址回调] 清理旧智能选址项目完成, province={}, city={}, district={}, count={}, ids={}",
                    province, city, district, ids.size(), ids);
        }
        return totalDeleted;
    }

    /**
     * 将项目中的不可用点位（isAvailable = 0）同步至第三方接口
     * <p>
     * 该调用为"尽力而为"：任何异常仅记录日志，不影响项目更新主流程。
     *
     * @param aiProject   已合并最新修改后的项目实体
     */
    private void syncUnavailablePointsToThirdParty(AiProject aiProject) {
        Long aiProjectId = aiProject.getId();
        List<WindTurbinePointDTO> unavailableTurbines = aiProject.getWindTurbinePoints() == null
                ? Collections.emptyList()
                : aiProject.getWindTurbinePoints().stream()
                .filter(Objects::nonNull)
                .filter(v -> Integer.valueOf(0).equals(v.getIsAvailable()))
                .collect(Collectors.toList());

        List<BoosterStationLocationDTO> unavailableBoosters = aiProject.getBoosterStationLocations() == null
                ? Collections.emptyList()
                : aiProject.getBoosterStationLocations().stream()
                .filter(Objects::nonNull)
                .filter(v -> Integer.valueOf(0).equals(v.getIsAvailable()))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(unavailableTurbines) && CollUtil.isEmpty(unavailableBoosters)) {
            log.info("[更新项目] 无不可用点位，跳过第三方通知, aiProjectId={}", aiProjectId);
            return;
        }

        String url = wuhuanConfig.getUnavailablePointsNotifyUrl();
        if (url == null || url.trim().isEmpty()) {
            log.warn("[更新项目] 未配置第三方不可用点位通知地址(wuhuan.unavailable-points-notify-url)，跳过通知, aiProjectId={}",
                    aiProjectId);
            return;
        }

        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("aiProjectId", aiProjectId);
            body.put("unavailableTurbinePoints", unavailableTurbines);
            body.put("unavailableBoosterStations", unavailableBoosters);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            log.info("[更新项目] 通知第三方不可用点位, url={}, aiProjectId={}, turbineCount={}, boosterCount={}",
                    url, aiProjectId, unavailableTurbines.size(), unavailableBoosters.size());
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
            log.info("[更新项目] 第三方不可用点位通知完成, aiProjectId={}, status={}, body={}",
                    aiProjectId, response.getStatusCode(), response.getBody());
        } catch (Exception e) {
            log.error("[更新项目] 第三方不可用点位通知失败（已忽略，不影响主流程）, aiProjectId={}",
                    aiProjectId, e);
        }
    }
}