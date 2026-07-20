package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ai.AiProjectCreateByUserReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectCreateReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectPageReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectRespDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.CalculationTask;
import com.green.cloud.ai.enums.ApprovalStatusEnum;
import com.green.cloud.ai.enums.CreateFromEnum;
import com.green.cloud.ai.enums.ProjectStageEnum;
import com.green.cloud.ai.enums.UserShowEnum;
import com.green.cloud.ai.mapper.AiProjectMapper;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 *  服务实现类
 */
@Slf4j
@Service
public class AiProjectServiceImpl extends ServiceImpl<AiProjectMapper, AiProject> implements AiProjectService {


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
                String projectName=generateName(callbackItem.getProvinceName(),callbackItem.getCityName(),callbackItem.getDistrictName(),null,new BigDecimal(10),callbackItem.getItemType(),"华电");
                entity.setProjectName(projectName);
            }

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
                throw new ServiceException(400,"项目阶段不合法");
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
        // 1. 构建 Wrapper
        LambdaQueryWrapperX<AiProject> wrapper = new LambdaQueryWrapperX<>();

        wrapper.and(w -> {
            // 条件 1: isAssigned = 1
            // 使用 eq 需要注意判空，如果不为空则加入 or 条件
            w.eq(AiProject::getIsAssigned, isAssigned)
                    // 条件 2: isVerified = 1
                    .or()
                    .eq(AiProject::getIsVerified, isVerified)
                    // 条件 3: isReserved = 1
                    .or()
                    .eq(AiProject::getIsReserved, (byte) 1)
                    // 条件 4: isEstablished = 1
                    .or()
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
        // 默认排序：按创建时间倒序
        wrapper.orderByDesc(AiProject::getCreateTime);
        return wrapper;
    }

    @Override
    public AiProject getAiProjectByCode(String projectCode) {
        return baseMapper.selectOne(new LambdaQueryWrapper<AiProject>()
                .eq(AiProject::getProjectCode, projectCode)
                .last("LIMIT 1"));
    }

    public   synchronized String  generateProjectCode(String itemType) {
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
        }else {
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
        // 场景1：跨多个镇 -> 白水县 (不带镇名)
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
}