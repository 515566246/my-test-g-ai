package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.ScheduleWarningAddReqDTO;
import com.green.cloud.ai.api.dto.req.ScheduleWarningPageReqVO;
import com.green.cloud.ai.api.dto.req.ScheduleWarningUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.RegionScheduleWarningStatisticsVO;
import com.green.cloud.ai.api.dto.resp.ScheduleWarningGroupSummaryVO;
import com.green.cloud.ai.api.dto.resp.ScheduleWarningVO;
import com.green.cloud.ai.entity.ScheduleWarning;
import com.green.cloud.ai.mapper.ScheduleWarningMapper;
import com.green.cloud.ai.service.ScheduleWarningService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 进度预警表 服务实现类
 */
@Slf4j
@Service
public class ScheduleWarningServiceImpl implements ScheduleWarningService {

    @Autowired
    private ScheduleWarningMapper scheduleWarningMapper;

    private static final String ROOT_PARENT_CODE = "0";

    @Override
    public Long saveScheduleWarning(ScheduleWarningAddReqDTO addReqDTO) {
        if (addReqDTO == null) {
            throw new ServiceException(500, "新增参数不能为空");
        }
        // 校验唯一性：区划+年度+阶段
        Long count = scheduleWarningMapper.selectCount(
                new LambdaQueryWrapper<ScheduleWarning>()
                        .eq(ScheduleWarning::getCityCode, addReqDTO.getCityCode())
                        .eq(ScheduleWarning::getTargetYear, addReqDTO.getTargetYear())
                        .eq(ScheduleWarning::getWarningStage, addReqDTO.getWarningStage()));
        if (count > 0) {
            throw new ServiceException(500, "该区划当前年度和阶段的进度预警已存在，请勿重复添加");
        }
        ScheduleWarning entity = new ScheduleWarning();
        BeanUtils.copyProperties(addReqDTO, entity);
        // 全国/省级的父级默认为 0
        if (entity.getParentCityCode() == null || entity.getParentCityCode().isEmpty()) {
            entity.setParentCityCode(ROOT_PARENT_CODE);
        }
        if (entity.getCompletedMw() == null) {
            entity.setCompletedMw(BigDecimal.ZERO);
        }
        scheduleWarningMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public Boolean updateScheduleWarningById(ScheduleWarningUpdateReqDTO updateReqDTO) {
        if (updateReqDTO == null || updateReqDTO.getId() == null) {
            throw new ServiceException(500, "更新参数不能为空");
        }
        ScheduleWarning exist = scheduleWarningMapper.selectById(updateReqDTO.getId());
        if (exist == null) {
            throw new ServiceException(500, "进度预警不存在或已被删除");
        }
        // 若修改了区划/年度/阶段，需重新校验唯一性
        boolean keyChanged = !Objects.equals(exist.getCityCode(), updateReqDTO.getCityCode())
                || !Objects.equals(exist.getTargetYear(), updateReqDTO.getTargetYear())
                || !Objects.equals(exist.getWarningStage(), updateReqDTO.getWarningStage());
        if (keyChanged) {
            Long count = scheduleWarningMapper.selectCount(
                    new LambdaQueryWrapper<ScheduleWarning>()
                            .eq(ScheduleWarning::getCityCode, updateReqDTO.getCityCode())
                            .eq(ScheduleWarning::getTargetYear, updateReqDTO.getTargetYear())
                            .eq(ScheduleWarning::getWarningStage, updateReqDTO.getWarningStage())
                            .ne(ScheduleWarning::getId, updateReqDTO.getId()));
            if (count > 0) {
                throw new ServiceException(500, "该区划当前年度和阶段的进度预警已存在，请勿重复添加");
            }
        }
        ScheduleWarning entity = new ScheduleWarning();
        BeanUtils.copyProperties(updateReqDTO, entity);
        return scheduleWarningMapper.updateById(entity) > 0;
    }

    @Override
    public Boolean deleteById(Long id) {
        if (id == null) {
            throw new ServiceException(500, "主键ID不能为空");
        }
        return scheduleWarningMapper.deleteById(id) > 0;
    }

    @Override
    public ScheduleWarningVO getScheduleWarningById(Long id) {
        if (id == null) {
            throw new ServiceException(500, "主键ID不能为空");
        }
        ScheduleWarning entity = scheduleWarningMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return buildVO(entity);
    }

    @Override
    public PageResult<ScheduleWarningVO> getScheduleWarningPage(ScheduleWarningPageReqVO pageReqVO) {
        Page<ScheduleWarning> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<ScheduleWarning> wrapper = new LambdaQueryWrapper<ScheduleWarning>()
                .eq(pageReqVO.getCityCode() != null, ScheduleWarning::getCityCode, pageReqVO.getCityCode())
                .eq(pageReqVO.getParentCityCode() != null, ScheduleWarning::getParentCityCode, pageReqVO.getParentCityCode())
                .eq(pageReqVO.getCityLevel() != null, ScheduleWarning::getCityLevel, pageReqVO.getCityLevel())
                .eq(pageReqVO.getTargetYear() != null, ScheduleWarning::getTargetYear, pageReqVO.getTargetYear())
                .eq(pageReqVO.getWarningStage() != null, ScheduleWarning::getWarningStage, pageReqVO.getWarningStage())
                .orderByDesc(ScheduleWarning::getTargetYear)
                .orderByAsc(ScheduleWarning::getCityCode);
        Page<ScheduleWarning> pageResult = scheduleWarningMapper.selectPage(page, wrapper);
        List<ScheduleWarningVO> voList = pageResult.getRecords().stream()
                .map(this::buildVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public RegionScheduleWarningStatisticsVO getStatisticsBelowCityCode(String cityCode, Integer targetYear, Integer warningStage) {
        if (cityCode == null || cityCode.isEmpty()) {
            throw new ServiceException(500, "行政区划代码不能为空");
        }
        // 1. 向下逐层收集所有区划代码（含自身），层级最多 3 层
        Set<String> allCodes = new HashSet<>();
        allCodes.add(cityCode);
        Set<String> frontier = new HashSet<>(allCodes);
        // code -> (name, level, parentCode) 取自该区划任意一条记录
        Map<String, ScheduleWarning> regionInfoMap = new HashMap<>();
        while (!frontier.isEmpty()) {
            List<ScheduleWarning> children = scheduleWarningMapper.selectList(
                    new LambdaQueryWrapper<ScheduleWarning>()
                            .in(ScheduleWarning::getParentCityCode, frontier));
            if (CollectionUtils.isEmpty(children)) {
                break;
            }
            Set<String> childCodes = children.stream()
                    .map(ScheduleWarning::getCityCode)
                    .filter(c -> !allCodes.contains(c))
                    .collect(Collectors.toSet());
            children.forEach(c -> regionInfoMap.putIfAbsent(c.getCityCode(), c));
            if (childCodes.isEmpty()) {
                break;
            }
            allCodes.addAll(childCodes);
            frontier = childCodes;
        }

        // 2. 查询范围内（按年度/阶段过滤）的所有记录
        List<ScheduleWarning> records = scheduleWarningMapper.selectList(
                new LambdaQueryWrapper<ScheduleWarning>()
                        .in(ScheduleWarning::getCityCode, allCodes)
                        .eq(targetYear != null, ScheduleWarning::getTargetYear, targetYear)
                        .eq(warningStage != null, ScheduleWarning::getWarningStage, warningStage));
        records.forEach(r -> regionInfoMap.putIfAbsent(r.getCityCode(), r));

        ScheduleWarning self = regionInfoMap.get(cityCode);
        if (self == null) {
            throw new ServiceException(500, "未找到该行政区划的进度预警数据");
        }

        // 3. 汇总
        RegionScheduleWarningStatisticsVO result = new RegionScheduleWarningStatisticsVO();
        result.setCityCode(cityCode);
        result.setCityName(self.getCityName());
        result.setCityLevel(self.getCityLevel());
        result.setTargetYear(targetYear);
        result.setWarningStage(warningStage);
        result.setTotalPlanMw(sum(records, ScheduleWarning::getPlanMw));
        result.setTotalCompletedMw(sum(records, ScheduleWarning::getCompletedMw));
        result.setTotalLagMw(sum(records, ScheduleWarning::getLagMw));

        // 4. 入参未指定年度或阶段时，返回按年度+阶段的分组汇总
        if (targetYear == null || warningStage == null) {
            Map<String, List<ScheduleWarning>> grouped = records.stream()
                    .collect(Collectors.groupingBy(
                            r -> r.getTargetYear() + "_" + r.getWarningStage(),
                            LinkedHashMap::new,
                            Collectors.toList()));
            List<ScheduleWarningGroupSummaryVO> summaries = new ArrayList<>();
            grouped.forEach((k, list) -> {
                ScheduleWarningGroupSummaryVO summary = new ScheduleWarningGroupSummaryVO();
                summary.setTargetYear(list.get(0).getTargetYear());
                summary.setWarningStage(list.get(0).getWarningStage());
                summary.setPlanMw(sum(list, ScheduleWarning::getPlanMw));
                summary.setCompletedMw(sum(list, ScheduleWarning::getCompletedMw));
                summary.setLagMw(sum(list, ScheduleWarning::getLagMw));
                summaries.add(summary);
            });
            result.setGroupSummaries(summaries);
        }

        // 5. 直接下级区划明细（每个下级统计其自身子树的合计）
        Map<String, List<ScheduleWarning>> byParent = records.stream()
                .collect(Collectors.groupingBy(ScheduleWarning::getParentCityCode));
        result.setChildren(buildChildStatistics(cityCode, byParent, regionInfoMap));
        return result;
    }

    /**
     * 递归构建直接下级区划的统计（每个下级包含其子树全部记录的合计）
     */
    private List<RegionScheduleWarningStatisticsVO> buildChildStatistics(String parentCode,
                                                                        Map<String, List<ScheduleWarning>> byParent,
                                                                        Map<String, ScheduleWarning> regionInfoMap) {
        // 直属 parentCode 的下级区划代码
        List<String> directChildren = byParent.getOrDefault(parentCode, Collections.emptyList()).stream()
                .map(ScheduleWarning::getCityCode)
                .distinct()
                .collect(Collectors.toList());
        List<RegionScheduleWarningStatisticsVO> children = new ArrayList<>();
        for (String childCode : directChildren) {
            RegionScheduleWarningStatisticsVO child = new RegionScheduleWarningStatisticsVO();
            ScheduleWarning info = regionInfoMap.get(childCode);
            child.setCityCode(childCode);
            child.setCityName(info != null ? info.getCityName() : null);
            child.setCityLevel(info != null ? info.getCityLevel() : null);
            // 子树全部记录 = 该区划自身 + 其后代区划（仍在过滤后记录范围内）
            List<ScheduleWarning> subtreeRecords = collectSubtreeRecords(childCode, byParent);
            child.setTotalPlanMw(sum(subtreeRecords, ScheduleWarning::getPlanMw));
            child.setTotalCompletedMw(sum(subtreeRecords, ScheduleWarning::getCompletedMw));
            child.setTotalLagMw(sum(subtreeRecords, ScheduleWarning::getLagMw));
            child.setChildren(buildChildStatistics(childCode, byParent, regionInfoMap));
            children.add(child);
        }
        children.sort(Comparator.comparing(RegionScheduleWarningStatisticsVO::getCityCode,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return children;
    }

    /**
     * 收集某区划子树（含自身）的全部记录
     */
    private List<ScheduleWarning> collectSubtreeRecords(String rootCode, Map<String, List<ScheduleWarning>> byParent) {
        List<ScheduleWarning> all = new ArrayList<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(rootCode);
        Set<String> visited = new HashSet<>();
        while (!queue.isEmpty()) {
            String code = queue.poll();
            if (!visited.add(code)) {
                continue;
            }
            byParent.getOrDefault(code, Collections.emptyList())
                    .forEach(r -> {
                        all.add(r);
                        if (!r.getCityCode().equals(code)) {
                            queue.add(r.getCityCode());
                        }
                    });
        }
        return all;
    }

    private BigDecimal sum(List<ScheduleWarning> records, Function<ScheduleWarning, BigDecimal> getter) {
        return records.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcLagRate(BigDecimal planMw, BigDecimal lagMw) {
        if (planMw == null || planMw.compareTo(BigDecimal.ZERO) == 0 || lagMw == null) {
            return null;
        }
        return lagMw.divide(planMw, 4, RoundingMode.HALF_UP);
    }

    private ScheduleWarningVO buildVO(ScheduleWarning entity) {
        ScheduleWarningVO vo = new ScheduleWarningVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setLagRate(calcLagRate(entity.getPlanMw(), entity.getLagMw()));
        return vo;
    }
}
