package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.PolicyNewsPageReqVO;
import com.green.cloud.ai.api.dto.req.PolicyNewsSyncReqDTO;
import com.green.cloud.ai.api.dto.req.StrategyPlanPageReqVO;
import com.green.cloud.ai.api.dto.req.StrategyPlanSyncReqDTO;
import com.green.cloud.ai.api.dto.resp.PolicyNewsVO;
import com.green.cloud.ai.api.dto.resp.StrategyPlanStructureVO;
import com.green.cloud.ai.api.dto.resp.StrategyPlanTargetVO;
import com.green.cloud.ai.entity.PolicyNews;
import com.green.cloud.ai.entity.StrategyPlanData;
import com.green.cloud.ai.mapper.PolicyNewsMapper;
import com.green.cloud.ai.mapper.StrategyPlanDataMapper;
import com.green.cloud.ai.service.StrategyPlanSyncService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 战略规划/政策新闻 数据同步与查询服务实现
 */
@Slf4j
@Service
public class StrategyPlanSyncServiceImpl implements StrategyPlanSyncService {

    @Autowired
    private StrategyPlanDataMapper strategyPlanDataMapper;

    @Autowired
    private PolicyNewsMapper policyNewsMapper;

    /** 暂只支持全国/集团级，区划固定为 0 */
    private static final String DEFAULT_CITY_CODE = "0";
    private static final String DEFAULT_CITY_NAME = "全国";
    private static final Integer DEFAULT_CITY_LEVEL = 0;
    /** 数据类型: 1指标 2完成结构 */
    private static final Integer DATA_TYPE_TARGET = 1;
    private static final Integer DATA_TYPE_STRUCTURE = 2;

    @Override
    @Transactional
    public Integer syncStrategyPlan(StrategyPlanSyncReqDTO reqDTO) {
        if (reqDTO == null) {
            throw new ServiceException(500, "同步参数不能为空");
        }
        LocalDateTime syncTime = reqDTO.getSyncTime() != null ? reqDTO.getSyncTime() : LocalDateTime.now();
        int count = 0;
        // 指标（data_type=1）：增量 upsert（规划期+区划+数据类型+条目编码 唯一）
        for (StrategyPlanSyncReqDTO.TargetItem item : reqDTO.getTargets()) {
            upsert(reqDTO, syncTime, DATA_TYPE_TARGET, item.getIndicatorCode(),
                    item.getIndicatorName(), item.getUnit(),
                    item.getTargetValue(), item.getCompletedValue(),
                    null, null, item.getRemark());
            count++;
        }
        // 完成结构（data_type=2）：itemCode 存能源类型编码
        if (reqDTO.getStructures() != null) {
            for (StrategyPlanSyncReqDTO.StructureItem item : reqDTO.getStructures()) {
                String itemCode = item.getEnergyType() != null
                        ? String.valueOf(item.getEnergyType()) : item.getEnergyTypeName();
                upsert(reqDTO, syncTime, DATA_TYPE_STRUCTURE, itemCode,
                        item.getEnergyTypeName(), "万kW",
                        item.getTargetValue(), item.getActualValue(),
                        item.getSubItemName(), item.getSubItemValue(), null);
                count++;
            }
        }
        log.info("战略规划数据同步完成: planPeriod={}, batchNo={}, 共{}条",
                reqDTO.getPlanPeriod(), reqDTO.getSyncBatchNo(), count);
        return count;
    }

    /**
     * 按 规划期+区划+数据类型+条目编码 upsert，直接覆盖为最新值
     */
    private void upsert(StrategyPlanSyncReqDTO reqDTO, LocalDateTime syncTime,
                        Integer dataType, String itemCode, String itemName, String unit,
                        BigDecimal targetValue, BigDecimal completedValue,
                        String subItemName, BigDecimal subItemValue, String remark) {
        StrategyPlanData exist = strategyPlanDataMapper.selectOne(
                new LambdaQueryWrapper<StrategyPlanData>()
                        .eq(StrategyPlanData::getPlanPeriod, reqDTO.getPlanPeriod())
                        .eq(StrategyPlanData::getCityCode, DEFAULT_CITY_CODE)
                        .eq(StrategyPlanData::getDataType, dataType)
                        .eq(StrategyPlanData::getItemCode, itemCode)
                        .last("LIMIT 1"));
        if (exist != null) {
            exist.setItemName(itemName)
                    .setUnit(unit)
                    .setTargetValue(targetValue)
                    .setCompletedValue(completedValue)
                    .setSubItemName(subItemName)
                    .setSubItemValue(subItemValue)
                    .setRemark(remark)
                    .setSourceSystem(reqDTO.getSourceSystem())
                    .setSyncBatchNo(reqDTO.getSyncBatchNo())
                    .setSyncTime(syncTime);
            strategyPlanDataMapper.updateById(exist);
        } else {
            StrategyPlanData entity = new StrategyPlanData()
                    .setPlanPeriod(reqDTO.getPlanPeriod())
                    .setDataType(dataType)
                    .setCityCode(DEFAULT_CITY_CODE)
                    .setCityName(DEFAULT_CITY_NAME)
                    .setCityLevel(DEFAULT_CITY_LEVEL)
                    .setParentCityCode(DEFAULT_CITY_CODE)
                    .setItemCode(itemCode)
                    .setItemName(itemName)
                    .setUnit(unit)
                    .setTargetValue(targetValue)
                    .setCompletedValue(completedValue)
                    .setSubItemName(subItemName)
                    .setSubItemValue(subItemValue)
                    .setRemark(remark)
                    .setSourceSystem(reqDTO.getSourceSystem())
                    .setSyncBatchNo(reqDTO.getSyncBatchNo())
                    .setSyncTime(syncTime);
            strategyPlanDataMapper.insert(entity);
        }
    }

    @Override
    @Transactional
    public Integer syncPolicyNews(PolicyNewsSyncReqDTO reqDTO) {
        if (reqDTO == null) {
            throw new ServiceException(500, "同步参数不能为空");
        }
        LocalDateTime syncTime = reqDTO.getSyncTime() != null ? reqDTO.getSyncTime() : LocalDateTime.now();
        List<PolicyNewsSyncReqDTO.NewsItem> newsList = reqDTO.getNewsList();
        int count = 0;
        for (PolicyNewsSyncReqDTO.NewsItem item : newsList) {
            PolicyNews exist = policyNewsMapper.selectOne(
                    new LambdaQueryWrapper<PolicyNews>()
                            .eq(PolicyNews::getSourceSystem, reqDTO.getSourceSystem())
                            .eq(PolicyNews::getExternalId, item.getExternalId())
                            .last("LIMIT 1"));
            if (exist != null) {
                exist.setSourceTag(item.getSourceTag())
                        .setTitle(item.getTitle())
                        .setContentUrl(item.getContentUrl())
                        .setPublishDate(item.getPublishDate())
                        .setSyncBatchNo(reqDTO.getSyncBatchNo())
                        .setSyncTime(syncTime);
                policyNewsMapper.updateById(exist);
            } else {
                PolicyNews entity = new PolicyNews()
                        .setSourceTag(item.getSourceTag())
                        .setTitle(item.getTitle())
                        .setContentUrl(item.getContentUrl())
                        .setPublishDate(item.getPublishDate())
                        .setExternalId(item.getExternalId())
                        .setSourceSystem(reqDTO.getSourceSystem())
                        .setSyncBatchNo(reqDTO.getSyncBatchNo())
                        .setSyncTime(syncTime);
                policyNewsMapper.insert(entity);
            }
            count++;
        }
        log.info("政策新闻同步完成: sourceSystem={}, batchNo={}, 共{}条",
                reqDTO.getSourceSystem(), reqDTO.getSyncBatchNo(), count);
        return count;
    }

    @Override
    public List<StrategyPlanTargetVO> getLatestTargets(String planPeriod, String cityCode) {
        String period = planPeriod;
        if (!StringUtils.hasText(period)) {
            StrategyPlanData latest = strategyPlanDataMapper.selectOne(
                    new LambdaQueryWrapper<StrategyPlanData>()
                            .eq(StrategyPlanData::getDataType, DATA_TYPE_TARGET)
                            .orderByDesc(StrategyPlanData::getSyncTime)
                            .last("LIMIT 1"));
            if (latest == null) {
                return Collections.emptyList();
            }
            period = latest.getPlanPeriod();
        }
        String code = StringUtils.hasText(cityCode) ? cityCode : DEFAULT_CITY_CODE;
        List<StrategyPlanData> list = strategyPlanDataMapper.selectList(
                new LambdaQueryWrapper<StrategyPlanData>()
                        .eq(StrategyPlanData::getPlanPeriod, period)
                        .eq(StrategyPlanData::getCityCode, code)
                        .eq(StrategyPlanData::getDataType, DATA_TYPE_TARGET)
                        .orderByAsc(StrategyPlanData::getItemCode));
        return list.stream().map(this::buildTargetVO).collect(Collectors.toList());
    }

    @Override
    public PageResult<StrategyPlanTargetVO> getTargetPage(StrategyPlanPageReqVO pageReqVO) {
        Page<StrategyPlanData> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<StrategyPlanData> wrapper = new LambdaQueryWrapper<StrategyPlanData>()
                .eq(StrategyPlanData::getDataType, DATA_TYPE_TARGET)
                .eq(StringUtils.hasText(pageReqVO.getPlanPeriod()), StrategyPlanData::getPlanPeriod, pageReqVO.getPlanPeriod())
                .eq(StringUtils.hasText(pageReqVO.getCityCode()), StrategyPlanData::getCityCode, pageReqVO.getCityCode())
                .eq(StringUtils.hasText(pageReqVO.getIndicatorCode()), StrategyPlanData::getItemCode, pageReqVO.getIndicatorCode())
                .orderByDesc(StrategyPlanData::getUpdateTime);
        Page<StrategyPlanData> pageResult = strategyPlanDataMapper.selectPage(page, wrapper);
        List<StrategyPlanTargetVO> voList = pageResult.getRecords().stream()
                .map(this::buildTargetVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public PageResult<StrategyPlanStructureVO> getStructurePage(StrategyPlanPageReqVO pageReqVO) {
        Page<StrategyPlanData> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<StrategyPlanData> wrapper = new LambdaQueryWrapper<StrategyPlanData>()
                .eq(StrategyPlanData::getDataType, DATA_TYPE_STRUCTURE)
                .eq(StringUtils.hasText(pageReqVO.getPlanPeriod()), StrategyPlanData::getPlanPeriod, pageReqVO.getPlanPeriod())
                .eq(StringUtils.hasText(pageReqVO.getCityCode()), StrategyPlanData::getCityCode, pageReqVO.getCityCode())
                .orderByAsc(StrategyPlanData::getItemCode);
        Page<StrategyPlanData> pageResult = strategyPlanDataMapper.selectPage(page, wrapper);
        List<StrategyPlanStructureVO> voList = pageResult.getRecords().stream()
                .map(this::buildStructureVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public PageResult<PolicyNewsVO> getNewsPage(PolicyNewsPageReqVO pageReqVO) {
        Page<PolicyNews> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<PolicyNews> wrapper = new LambdaQueryWrapper<PolicyNews>()
                .eq(StringUtils.hasText(pageReqVO.getSourceTag()), PolicyNews::getSourceTag, pageReqVO.getSourceTag())
                .like(StringUtils.hasText(pageReqVO.getTitle()), PolicyNews::getTitle, pageReqVO.getTitle())
                .ge(pageReqVO.getPublishDateBegin() != null, PolicyNews::getPublishDate, pageReqVO.getPublishDateBegin())
                .le(pageReqVO.getPublishDateEnd() != null, PolicyNews::getPublishDate, pageReqVO.getPublishDateEnd())
                .orderByDesc(PolicyNews::getPublishDate)
                .orderByDesc(PolicyNews::getId);
        Page<PolicyNews> pageResult = policyNewsMapper.selectPage(page, wrapper);
        List<PolicyNewsVO> voList = pageResult.getRecords().stream()
                .map(entity -> {
                    PolicyNewsVO vo = new PolicyNewsVO();
                    BeanUtils.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    private StrategyPlanTargetVO buildTargetVO(StrategyPlanData entity) {
        StrategyPlanTargetVO vo = new StrategyPlanTargetVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setIndicatorCode(entity.getItemCode());
        vo.setIndicatorName(entity.getItemName());
        vo.setCompletionRate(calcRate(entity.getTargetValue(), entity.getCompletedValue()));
        return vo;
    }

    private StrategyPlanStructureVO buildStructureVO(StrategyPlanData entity) {
        StrategyPlanStructureVO vo = new StrategyPlanStructureVO();
        BeanUtils.copyProperties(entity, vo);
        try {
            vo.setEnergyType(Integer.valueOf(entity.getItemCode()));
        } catch (NumberFormatException ignore) {
            vo.setEnergyType(null);
        }
        vo.setEnergyTypeName(entity.getItemName());
        // 结构的"实际完成"映射自 completed_value
        vo.setActualValue(entity.getCompletedValue());
        vo.setCompletionRate(calcRate(entity.getTargetValue(), entity.getCompletedValue()));
        return vo;
    }

    private BigDecimal calcRate(BigDecimal target, BigDecimal completed) {
        if (target == null || target.compareTo(BigDecimal.ZERO) == 0 || completed == null) {
            return null;
        }
        return completed.divide(target, 4, RoundingMode.HALF_UP);
    }
}
