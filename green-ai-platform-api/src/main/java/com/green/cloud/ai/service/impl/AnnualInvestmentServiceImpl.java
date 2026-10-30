package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.AnnualInvestmentAddReqDTO;
import com.green.cloud.ai.api.dto.req.AnnualInvestmentPageReqVO;
import com.green.cloud.ai.api.dto.req.AnnualInvestmentUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.AnnualInvestmentVO;
import com.green.cloud.ai.api.dto.resp.InvestmentGroupSummaryVO;
import com.green.cloud.ai.api.dto.resp.RegionInvestmentStatisticsVO;
import com.green.cloud.ai.entity.AnnualInvestment;
import com.green.cloud.ai.mapper.AnnualInvestmentMapper;
import com.green.cloud.ai.service.AnnualInvestmentService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 投资概况表 服务实现类
 */
@Slf4j
@Service
public class AnnualInvestmentServiceImpl implements AnnualInvestmentService {

    @Autowired
    private AnnualInvestmentMapper annualInvestmentMapper;

    private static final String ROOT_PARENT_CODE = "0";

    @Override
    public Long saveAnnualInvestment(AnnualInvestmentAddReqDTO addReqDTO) {
        if (addReqDTO == null) {
            throw new ServiceException(500, "新增参数不能为空");
        }
        // 校验唯一性：区划+年度+类别+项目名称
        Long count = annualInvestmentMapper.selectCount(
                new LambdaQueryWrapper<AnnualInvestment>()
                        .eq(AnnualInvestment::getCityCode, addReqDTO.getCityCode())
                        .eq(AnnualInvestment::getTargetYear, addReqDTO.getTargetYear())
                        .eq(AnnualInvestment::getInvestCategory, addReqDTO.getInvestCategory())
                        .eq(AnnualInvestment::getItemName, addReqDTO.getItemName()));
        if (count > 0) {
            throw new ServiceException(500, "该区划当前年度、类别下的项目已存在，请勿重复添加");
        }
        AnnualInvestment entity = new AnnualInvestment();
        BeanUtils.copyProperties(addReqDTO, entity);
        // 全国/省级的父级默认为 0
        if (entity.getParentCityCode() == null || entity.getParentCityCode().isEmpty()) {
            entity.setParentCityCode(ROOT_PARENT_CODE);
        }
        if (entity.getCompletedAmount() == null) {
            entity.setCompletedAmount(BigDecimal.ZERO);
        }
        annualInvestmentMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public Boolean updateAnnualInvestmentById(AnnualInvestmentUpdateReqDTO updateReqDTO) {
        if (updateReqDTO == null || updateReqDTO.getId() == null) {
            throw new ServiceException(500, "更新参数不能为空");
        }
        AnnualInvestment exist = annualInvestmentMapper.selectById(updateReqDTO.getId());
        if (exist == null) {
            throw new ServiceException(500, "投资概况不存在或已被删除");
        }
        // 若修改了区划/年度/类别/项目名称，需重新校验唯一性
        boolean keyChanged = !Objects.equals(exist.getCityCode(), updateReqDTO.getCityCode())
                || !Objects.equals(exist.getTargetYear(), updateReqDTO.getTargetYear())
                || !Objects.equals(exist.getInvestCategory(), updateReqDTO.getInvestCategory())
                || !Objects.equals(exist.getItemName(), updateReqDTO.getItemName());
        if (keyChanged) {
            Long count = annualInvestmentMapper.selectCount(
                    new LambdaQueryWrapper<AnnualInvestment>()
                            .eq(AnnualInvestment::getCityCode, updateReqDTO.getCityCode())
                            .eq(AnnualInvestment::getTargetYear, updateReqDTO.getTargetYear())
                            .eq(AnnualInvestment::getInvestCategory, updateReqDTO.getInvestCategory())
                            .eq(AnnualInvestment::getItemName, updateReqDTO.getItemName())
                            .ne(AnnualInvestment::getId, updateReqDTO.getId()));
            if (count > 0) {
                throw new ServiceException(500, "该区划当前年度、类别下的项目已存在，请勿重复添加");
            }
        }
        AnnualInvestment entity = new AnnualInvestment();
        BeanUtils.copyProperties(updateReqDTO, entity);
        return annualInvestmentMapper.updateById(entity) > 0;
    }

    @Override
    public Boolean deleteById(Long id) {
        if (id == null) {
            throw new ServiceException(500, "主键ID不能为空");
        }
        return annualInvestmentMapper.deleteById(id) > 0;
    }

    @Override
    public AnnualInvestmentVO getAnnualInvestmentById(Long id) {
        if (id == null) {
            throw new ServiceException(500, "主键ID不能为空");
        }
        AnnualInvestment entity = annualInvestmentMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return buildVO(entity);
    }

    @Override
    public PageResult<AnnualInvestmentVO> getAnnualInvestmentPage(AnnualInvestmentPageReqVO pageReqVO) {
        Page<AnnualInvestment> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<AnnualInvestment> wrapper = new LambdaQueryWrapper<AnnualInvestment>()
                .eq(pageReqVO.getCityCode() != null, AnnualInvestment::getCityCode, pageReqVO.getCityCode())
                .eq(pageReqVO.getParentCityCode() != null, AnnualInvestment::getParentCityCode, pageReqVO.getParentCityCode())
                .eq(pageReqVO.getCityLevel() != null, AnnualInvestment::getCityLevel, pageReqVO.getCityLevel())
                .eq(pageReqVO.getTargetYear() != null, AnnualInvestment::getTargetYear, pageReqVO.getTargetYear())
                .eq(pageReqVO.getInvestCategory() != null, AnnualInvestment::getInvestCategory, pageReqVO.getInvestCategory())
                .like(StringUtils.hasText(pageReqVO.getItemName()), AnnualInvestment::getItemName, pageReqVO.getItemName())
                .orderByDesc(AnnualInvestment::getTargetYear)
                .orderByAsc(AnnualInvestment::getCityCode);
        Page<AnnualInvestment> pageResult = annualInvestmentMapper.selectPage(page, wrapper);
        List<AnnualInvestmentVO> voList = pageResult.getRecords().stream()
                .map(this::buildVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public RegionInvestmentStatisticsVO getStatisticsBelowCityCode(String cityCode, Integer targetYear, Integer investCategory) {
        if (cityCode == null || cityCode.isEmpty()) {
            throw new ServiceException(500, "行政区划代码不能为空");
        }
        // 1. 向下逐层收集所有区划代码（含自身），层级最多 3 层
        Set<String> allCodes = new HashSet<>();
        allCodes.add(cityCode);
        Set<String> frontier = new HashSet<>(allCodes);
        // code -> (name, level, parentCode) 取自该区划任意一条记录
        Map<String, AnnualInvestment> regionInfoMap = new HashMap<>();
        while (!frontier.isEmpty()) {
            List<AnnualInvestment> children = annualInvestmentMapper.selectList(
                    new LambdaQueryWrapper<AnnualInvestment>()
                            .in(AnnualInvestment::getParentCityCode, frontier));
            if (CollectionUtils.isEmpty(children)) {
                break;
            }
            Set<String> childCodes = children.stream()
                    .map(AnnualInvestment::getCityCode)
                    .filter(c -> !allCodes.contains(c))
                    .collect(Collectors.toSet());
            children.forEach(c -> regionInfoMap.putIfAbsent(c.getCityCode(), c));
            if (childCodes.isEmpty()) {
                break;
            }
            allCodes.addAll(childCodes);
            frontier = childCodes;
        }

        // 2. 查询范围内（按年度/类别过滤）的所有记录
        List<AnnualInvestment> records = annualInvestmentMapper.selectList(
                new LambdaQueryWrapper<AnnualInvestment>()
                        .in(AnnualInvestment::getCityCode, allCodes)
                        .eq(targetYear != null, AnnualInvestment::getTargetYear, targetYear)
                        .eq(investCategory != null, AnnualInvestment::getInvestCategory, investCategory));
        records.forEach(r -> regionInfoMap.putIfAbsent(r.getCityCode(), r));

        AnnualInvestment self = regionInfoMap.get(cityCode);
        if (self == null) {
            throw new ServiceException(500, "未找到该行政区划的投资概况数据");
        }

        // 3. 汇总
        RegionInvestmentStatisticsVO result = new RegionInvestmentStatisticsVO();
        result.setCityCode(cityCode);
        result.setCityName(self.getCityName());
        result.setCityLevel(self.getCityLevel());
        result.setTargetYear(targetYear);
        result.setInvestCategory(investCategory);
        result.setTotalPlanAmount(sum(records, AnnualInvestment::getPlanAmount));
        result.setTotalCompletedAmount(sum(records, AnnualInvestment::getCompletedAmount));
        result.setTotalCompletionRate(calcRate(result.getTotalPlanAmount(), result.getTotalCompletedAmount()));

        // 4. 入参未指定年度或类别时，返回按年度+类别的分组汇总
        if (targetYear == null || investCategory == null) {
            Map<String, List<AnnualInvestment>> grouped = records.stream()
                    .collect(Collectors.groupingBy(
                            r -> r.getTargetYear() + "_" + r.getInvestCategory(),
                            LinkedHashMap::new,
                            Collectors.toList()));
            List<InvestmentGroupSummaryVO> summaries = new ArrayList<>();
            grouped.forEach((k, list) -> {
                InvestmentGroupSummaryVO summary = new InvestmentGroupSummaryVO();
                summary.setTargetYear(list.get(0).getTargetYear());
                summary.setInvestCategory(list.get(0).getInvestCategory());
                summary.setPlanAmount(sum(list, AnnualInvestment::getPlanAmount));
                summary.setCompletedAmount(sum(list, AnnualInvestment::getCompletedAmount));
                summary.setCompletionRate(calcRate(summary.getPlanAmount(), summary.getCompletedAmount()));
                summaries.add(summary);
            });
            result.setGroupSummaries(summaries);
        }

        // 5. 直接下级区划明细（每个下级统计其自身子树的合计）
        Map<String, List<AnnualInvestment>> byParent = records.stream()
                .collect(Collectors.groupingBy(AnnualInvestment::getParentCityCode));
        result.setChildren(buildChildStatistics(cityCode, byParent, regionInfoMap));
        return result;
    }

    /**
     * 递归构建直接下级区划的统计（每个下级包含其子树全部记录的合计）
     */
    private List<RegionInvestmentStatisticsVO> buildChildStatistics(String parentCode,
                                                                    Map<String, List<AnnualInvestment>> byParent,
                                                                    Map<String, AnnualInvestment> regionInfoMap) {
        // 直属 parentCode 的下级区划代码
        List<String> directChildren = byParent.getOrDefault(parentCode, Collections.emptyList()).stream()
                .map(AnnualInvestment::getCityCode)
                .distinct()
                .collect(Collectors.toList());
        List<RegionInvestmentStatisticsVO> children = new ArrayList<>();
        for (String childCode : directChildren) {
            RegionInvestmentStatisticsVO child = new RegionInvestmentStatisticsVO();
            AnnualInvestment info = regionInfoMap.get(childCode);
            child.setCityCode(childCode);
            child.setCityName(info != null ? info.getCityName() : null);
            child.setCityLevel(info != null ? info.getCityLevel() : null);
            // 子树全部记录 = 该区划自身 + 其后代区划（仍在过滤后记录范围内）
            List<AnnualInvestment> subtreeRecords = collectSubtreeRecords(childCode, byParent);
            child.setTotalPlanAmount(sum(subtreeRecords, AnnualInvestment::getPlanAmount));
            child.setTotalCompletedAmount(sum(subtreeRecords, AnnualInvestment::getCompletedAmount));
            child.setTotalCompletionRate(calcRate(child.getTotalPlanAmount(), child.getTotalCompletedAmount()));
            child.setChildren(buildChildStatistics(childCode, byParent, regionInfoMap));
            children.add(child);
        }
        children.sort(Comparator.comparing(RegionInvestmentStatisticsVO::getCityCode,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return children;
    }

    /**
     * 收集某区划子树（含自身）的全部记录
     */
    private List<AnnualInvestment> collectSubtreeRecords(String rootCode, Map<String, List<AnnualInvestment>> byParent) {
        List<AnnualInvestment> all = new ArrayList<>();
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

    private BigDecimal sum(List<AnnualInvestment> records, Function<AnnualInvestment, BigDecimal> getter) {
        return records.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcRate(BigDecimal plan, BigDecimal completed) {
        if (plan == null || plan.compareTo(BigDecimal.ZERO) == 0 || completed == null) {
            return null;
        }
        return completed.divide(plan, 4, RoundingMode.HALF_UP);
    }

    private AnnualInvestmentVO buildVO(AnnualInvestment entity) {
        AnnualInvestmentVO vo = new AnnualInvestmentVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setCompletionRate(calcRate(entity.getPlanAmount(), entity.getCompletedAmount()));
        return vo;
    }
}
