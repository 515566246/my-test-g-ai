package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.AnnualTargetAddReqDTO;
import com.green.cloud.ai.api.dto.req.AnnualTargetPageReqVO;
import com.green.cloud.ai.api.dto.req.AnnualTargetUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.AnnualTargetVO;
import com.green.cloud.ai.api.dto.resp.GroupSummaryVO;
import com.green.cloud.ai.api.dto.resp.RegionTargetStatisticsVO;
import com.green.cloud.ai.entity.AnnualTarget;
import com.green.cloud.ai.mapper.AnnualTargetMapper;
import com.green.cloud.ai.service.AnnualTargetService;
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
import java.util.stream.Collectors;

/**
 * 年度目标表 服务实现类
 */
@Slf4j
@Service
public class AnnualTargetServiceImpl implements AnnualTargetService {

    @Autowired
    private AnnualTargetMapper annualTargetMapper;

    private static final String ROOT_PARENT_CODE = "0";

    @Override
    public Long saveAnnualTarget(AnnualTargetAddReqDTO addReqDTO) {
        if (addReqDTO == null) {
            throw new ServiceException(500, "新增参数不能为空");
        }
        // 校验唯一性：区划+年度+类型
        Long count = annualTargetMapper.selectCount(
                new LambdaQueryWrapper<AnnualTarget>()
                        .eq(AnnualTarget::getCityCode, addReqDTO.getCityCode())
                        .eq(AnnualTarget::getTargetYear, addReqDTO.getTargetYear())
                        .eq(AnnualTarget::getTargetType, addReqDTO.getTargetType()));
        if (count > 0) {
            throw new ServiceException(500, "该区划当前年度和类型的目标已存在，请勿重复添加");
        }
        AnnualTarget entity = new AnnualTarget();
        BeanUtils.copyProperties(addReqDTO, entity);
        // 全国/省级的父级默认为 0
        if (entity.getParentCityCode() == null || entity.getParentCityCode().isEmpty()) {
            entity.setParentCityCode(ROOT_PARENT_CODE);
        }
        if (entity.getCompletedMw() == null) {
            entity.setCompletedMw(BigDecimal.ZERO);
        }
        annualTargetMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public Boolean updateAnnualTargetById(AnnualTargetUpdateReqDTO updateReqDTO) {
        if (updateReqDTO == null || updateReqDTO.getId() == null) {
            throw new ServiceException(500, "更新参数不能为空");
        }
        AnnualTarget exist = annualTargetMapper.selectById(updateReqDTO.getId());
        if (exist == null) {
            throw new ServiceException(500, "年度目标不存在或已被删除");
        }
        // 若修改了区划/年度/类型，需重新校验唯一性
        boolean keyChanged = !Objects.equals(exist.getCityCode(), updateReqDTO.getCityCode())
                || !Objects.equals(exist.getTargetYear(), updateReqDTO.getTargetYear())
                || !Objects.equals(exist.getTargetType(), updateReqDTO.getTargetType());
        if (keyChanged) {
            Long count = annualTargetMapper.selectCount(
                    new LambdaQueryWrapper<AnnualTarget>()
                            .eq(AnnualTarget::getCityCode, updateReqDTO.getCityCode())
                            .eq(AnnualTarget::getTargetYear, updateReqDTO.getTargetYear())
                            .eq(AnnualTarget::getTargetType, updateReqDTO.getTargetType())
                            .ne(AnnualTarget::getId, updateReqDTO.getId()));
            if (count > 0) {
                throw new ServiceException(500, "该区划当前年度和类型的目标已存在，请勿重复添加");
            }
        }
        AnnualTarget entity = new AnnualTarget();
        BeanUtils.copyProperties(updateReqDTO, entity);
        return annualTargetMapper.updateById(entity) > 0;
    }

    @Override
    public Boolean deleteById(Long id) {
        if (id == null) {
            throw new ServiceException(500, "主键ID不能为空");
        }
        return annualTargetMapper.deleteById(id) > 0;
    }

    @Override
    public AnnualTargetVO getAnnualTargetById(Long id) {
        if (id == null) {
            throw new ServiceException(500, "主键ID不能为空");
        }
        AnnualTarget entity = annualTargetMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return buildVO(entity);
    }

    @Override
    public PageResult<AnnualTargetVO> getAnnualTargetPage(AnnualTargetPageReqVO pageReqVO) {
        Page<AnnualTarget> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<AnnualTarget> wrapper = new LambdaQueryWrapper<AnnualTarget>()
                .eq(pageReqVO.getCityCode() != null, AnnualTarget::getCityCode, pageReqVO.getCityCode())
                .eq(pageReqVO.getParentCityCode() != null, AnnualTarget::getParentCityCode, pageReqVO.getParentCityCode())
                .eq(pageReqVO.getCityLevel() != null, AnnualTarget::getCityLevel, pageReqVO.getCityLevel())
                .eq(pageReqVO.getTargetYear() != null, AnnualTarget::getTargetYear, pageReqVO.getTargetYear())
                .eq(pageReqVO.getTargetType() != null, AnnualTarget::getTargetType, pageReqVO.getTargetType())
                .orderByDesc(AnnualTarget::getTargetYear)
                .orderByAsc(AnnualTarget::getCityCode);
        Page<AnnualTarget> pageResult = annualTargetMapper.selectPage(page, wrapper);
        List<AnnualTargetVO> voList = pageResult.getRecords().stream()
                .map(this::buildVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public RegionTargetStatisticsVO getStatisticsBelowCityCode(String cityCode, Integer targetYear, Integer targetType) {
        if (cityCode == null || cityCode.isEmpty()) {
            throw new ServiceException(500, "行政区划代码不能为空");
        }
        // 1. 向下逐层收集所有区划代码（含自身），层级最多 3 层
        Set<String> allCodes = new HashSet<>();
        allCodes.add(cityCode);
        Set<String> frontier = new HashSet<>(allCodes);
        // code -> (name, level, parentCode) 取自该区划任意一条记录
        Map<String, AnnualTarget> regionInfoMap = new HashMap<>();
        while (!frontier.isEmpty()) {
            List<AnnualTarget> children = annualTargetMapper.selectList(
                    new LambdaQueryWrapper<AnnualTarget>()
                            .in(AnnualTarget::getParentCityCode, frontier));
            if (CollectionUtils.isEmpty(children)) {
                break;
            }
            Set<String> childCodes = children.stream()
                    .map(AnnualTarget::getCityCode)
                    .filter(c -> !allCodes.contains(c))
                    .collect(Collectors.toSet());
            children.forEach(c -> regionInfoMap.putIfAbsent(c.getCityCode(), c));
            if (childCodes.isEmpty()) {
                break;
            }
            allCodes.addAll(childCodes);
            frontier = childCodes;
        }

        // 2. 查询范围内（按年度/类型过滤）的所有记录
        List<AnnualTarget> records = annualTargetMapper.selectList(
                new LambdaQueryWrapper<AnnualTarget>()
                        .in(AnnualTarget::getCityCode, allCodes)
                        .eq(targetYear != null, AnnualTarget::getTargetYear, targetYear)
                        .eq(targetType != null, AnnualTarget::getTargetType, targetType));
        records.forEach(r -> regionInfoMap.putIfAbsent(r.getCityCode(), r));

        AnnualTarget self = regionInfoMap.get(cityCode);
        if (self == null) {
            throw new ServiceException(500, "未找到该行政区划的年度目标数据");
        }

        // 3. 汇总
        RegionTargetStatisticsVO result = new RegionTargetStatisticsVO();
        result.setCityCode(cityCode);
        result.setCityName(self.getCityName());
        result.setCityLevel(self.getCityLevel());
        result.setTargetYear(targetYear);
        result.setTargetType(targetType);
        result.setTotalEnsureTargetMw(sum(records, AnnualTarget::getEnsureTargetMw));
        result.setTotalCompletedMw(sum(records, AnnualTarget::getCompletedMw));
        result.setTotalCompletionRate(calcRate(result.getTotalEnsureTargetMw(), result.getTotalCompletedMw()));

        // 4. 入参未指定年度或类型时，返回按年度+类型的分组汇总
        if (targetYear == null || targetType == null) {
            Map<String, List<AnnualTarget>> grouped = records.stream()
                    .collect(Collectors.groupingBy(
                            r -> r.getTargetYear() + "_" + r.getTargetType(),
                            LinkedHashMap::new,
                            Collectors.toList()));
            List<GroupSummaryVO> summaries = new ArrayList<>();
            grouped.forEach((k, list) -> {
                GroupSummaryVO summary = new GroupSummaryVO();
                summary.setTargetYear(list.get(0).getTargetYear());
                summary.setTargetType(list.get(0).getTargetType());
                summary.setEnsureTargetMw(sum(list, AnnualTarget::getEnsureTargetMw));
                summary.setCompletedMw(sum(list, AnnualTarget::getCompletedMw));
                summary.setCompletionRate(calcRate(summary.getEnsureTargetMw(), summary.getCompletedMw()));
                summaries.add(summary);
            });
            result.setGroupSummaries(summaries);
        }

        // 5. 直接下级区划明细（每个下级统计其自身子树的合计）
        Map<String, List<AnnualTarget>> byParent = records.stream()
                .collect(Collectors.groupingBy(AnnualTarget::getParentCityCode));
        result.setChildren(buildChildStatistics(cityCode, allCodes, byParent, regionInfoMap));
        return result;
    }

    /**
     * 递归构建直接下级区划的统计（每个下级包含其子树全部记录的合计）
     */
    private List<RegionTargetStatisticsVO> buildChildStatistics(String parentCode,
                                                                Set<String> allCodes,
                                                                Map<String, List<AnnualTarget>> byParent,
                                                                Map<String, AnnualTarget> regionInfoMap) {
        // 直属 parentCode 的下级区划代码
        List<String> directChildren = byParent.getOrDefault(parentCode, Collections.emptyList()).stream()
                .map(AnnualTarget::getCityCode)
                .distinct()
                .collect(Collectors.toList());
        List<RegionTargetStatisticsVO> children = new ArrayList<>();
        for (String childCode : directChildren) {
            RegionTargetStatisticsVO child = new RegionTargetStatisticsVO();
            AnnualTarget info = regionInfoMap.get(childCode);
            child.setCityCode(childCode);
            child.setCityName(info != null ? info.getCityName() : null);
            child.setCityLevel(info != null ? info.getCityLevel() : null);
            // 子树全部记录 = 该区划自身 + 其后代区划（仍在 allCodes 与过滤后记录范围内）
            List<AnnualTarget> subtreeRecords = collectSubtreeRecords(childCode, byParent);
            child.setTotalEnsureTargetMw(sum(subtreeRecords, AnnualTarget::getEnsureTargetMw));
            child.setTotalCompletedMw(sum(subtreeRecords, AnnualTarget::getCompletedMw));
            child.setTotalCompletionRate(calcRate(child.getTotalEnsureTargetMw(), child.getTotalCompletedMw()));
            child.setChildren(buildChildStatistics(childCode, allCodes, byParent, regionInfoMap));
            children.add(child);
        }
        children.sort(Comparator.comparing(RegionTargetStatisticsVO::getCityCode,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return children;
    }

    /**
     * 收集某区划子树（含自身）的全部记录
     */
    private List<AnnualTarget> collectSubtreeRecords(String rootCode, Map<String, List<AnnualTarget>> byParent) {
        List<AnnualTarget> all = new ArrayList<>();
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

    private BigDecimal sum(List<AnnualTarget> records, java.util.function.Function<AnnualTarget, BigDecimal> getter) {
        return records.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcRate(BigDecimal target, BigDecimal completed) {
        if (target == null || target.compareTo(BigDecimal.ZERO) == 0
                || completed == null) {
            return null;
        }
        return completed.divide(target, 4, RoundingMode.HALF_UP);
    }

    private AnnualTargetVO buildVO(AnnualTarget entity) {
        AnnualTargetVO vo = new AnnualTargetVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setCompletionRate(calcRate(entity.getEnsureTargetMw(), entity.getCompletedMw()));
        return vo;
    }
}
