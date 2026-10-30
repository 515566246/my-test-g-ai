package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.green.cloud.ai.api.dto.req.PolicyNewsPageReqVO;
import com.green.cloud.ai.api.dto.req.StrategyPlanPageReqVO;
import com.green.cloud.ai.api.dto.resp.HomePageVO;
import com.green.cloud.ai.api.dto.resp.PolicyNewsVO;
import com.green.cloud.ai.api.dto.resp.StrategyPlanStructureVO;
import com.green.cloud.ai.api.dto.resp.StrategyPlanTargetVO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.AnnualInvestment;
import com.green.cloud.ai.entity.AnnualTarget;
import com.green.cloud.ai.entity.ScheduleWarning;
import com.green.cloud.ai.mapper.AiProjectMapper;
import com.green.cloud.ai.mapper.AnnualInvestmentMapper;
import com.green.cloud.ai.mapper.AnnualTargetMapper;
import com.green.cloud.ai.mapper.ScheduleWarningMapper;
import com.green.cloud.ai.service.HomePageService;
import com.green.cloud.ai.service.StrategyPlanSyncService;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 首页聚合服务实现
 */
@Slf4j
@Service
public class HomePageServiceImpl implements HomePageService {

    @Autowired
    private AiProjectMapper aiProjectMapper;

    @Autowired
    private AnnualTargetMapper annualTargetMapper;

    @Autowired
    private ScheduleWarningMapper scheduleWarningMapper;

    @Autowired
    private AnnualInvestmentMapper annualInvestmentMapper;

    @Autowired
    private StrategyPlanSyncService strategyPlanSyncService;

    @Override
    public HomePageVO getHomePage(String cityCode, Integer targetYear, Integer newsSize) {
        int year = targetYear != null ? targetYear : Year.now().getValue();
        int newsCount = newsSize != null && newsSize > 0 ? newsSize : 5;
        String region = StringUtils.hasText(cityCode) ? cityCode.trim() : null;

        HomePageVO vo = new HomePageVO();
        vo.setProjectOverview(buildProjectOverview(region));
        vo.setAnnualTargets(buildAnnualTargets(region, year));
        vo.setScheduleWarnings(buildScheduleWarnings(region, year));
        vo.setInvestments(buildInvestments(region, year));
        // 战略规划（同步数据）：取最新规划期，按区划（默认全国 '0'）
        vo.setStrategyPlanTargets(strategyPlanSyncService.getLatestTargets(null, region));
        vo.setStrategyPlanStructures(buildStrategyStructures(region));
        vo.setPolicyNewsList(buildPolicyNews(newsCount));
        return vo;
    }

    /**
     * 项目概况：统计 ai_project 的项目数、容量、类型与阶段分布
     * 区划过滤：项目省/市/县代码任一等于 cityCode 即命中（区划代码各级唯一）
     */
    private HomePageVO.ProjectOverview buildProjectOverview(String cityCode) {
        List<AiProject> projects = aiProjectMapper.selectList(new LambdaQueryWrapper<>());
        if (StringUtils.hasText(cityCode)) {
            projects = projects.stream()
                    .filter(p -> cityCode.equals(p.getProvince())
                            || cityCode.equals(p.getCity())
                            || cityCode.equals(p.getDistrict()))
                    .collect(Collectors.toList());
        }
        HomePageVO.ProjectOverview overview = new HomePageVO.ProjectOverview();
        overview.setTotalProjectCount((long) projects.size());
        overview.setTotalCapacityMw(projects.stream()
                .map(AiProject::getCurrentProjectCapacity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 按类型统计
        Map<String, List<AiProject>> byType = projects.stream()
                .filter(p -> p.getItemType() != null)
                .collect(Collectors.groupingBy(AiProject::getItemType));
        List<HomePageVO.TypeStat> typeStats = new ArrayList<>();
        byType.forEach((type, list) -> {
            HomePageVO.TypeStat stat = new HomePageVO.TypeStat();
            stat.setItemType(type);
            stat.setProjectCount((long) list.size());
            stat.setCapacityMw(list.stream()
                    .map(AiProject::getCurrentProjectCapacity)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            typeStats.add(stat);
        });
        typeStats.sort(Comparator.comparing(HomePageVO.TypeStat::getItemType));
        overview.setByTypeList(typeStats);

        // 按阶段统计
        Map<String, Long> byStage = projects.stream()
                .filter(p -> p.getProjectStage() != null)
                .collect(Collectors.groupingBy(AiProject::getProjectStage, Collectors.counting()));
        List<HomePageVO.StageStat> stageStats = new ArrayList<>();
        byStage.forEach((stage, count) -> {
            HomePageVO.StageStat stat = new HomePageVO.StageStat();
            stat.setProjectStage(stage);
            stat.setProjectCount(count);
            stageStats.add(stat);
        });
        stageStats.sort(Comparator.comparing(HomePageVO.StageStat::getProjectStage));
        overview.setByStageList(stageStats);
        return overview;
    }

    /**
     * 年度目标：按类型（开发/投产）汇总，统计该区划及其下级
     */
    private List<HomePageVO.AnnualTargetSummary> buildAnnualTargets(String cityCode, int year) {
        List<AnnualTarget> records = annualTargetMapper.selectList(
                new LambdaQueryWrapper<AnnualTarget>()
                        .eq(AnnualTarget::getTargetYear, year));
        records = filterByRegion(records, cityCode,
                AnnualTarget::getCityCode, AnnualTarget::getParentCityCode);
        Map<Integer, List<AnnualTarget>> byType = records.stream()
                .collect(Collectors.groupingBy(AnnualTarget::getTargetType, TreeMap::new, Collectors.toList()));
        List<HomePageVO.AnnualTargetSummary> result = new ArrayList<>();
        byType.forEach((type, list) -> {
            HomePageVO.AnnualTargetSummary summary = new HomePageVO.AnnualTargetSummary();
            summary.setTargetType(type);
            summary.setEnsureTargetMw(sum(list, AnnualTarget::getEnsureTargetMw));
            summary.setCompletedMw(sum(list, AnnualTarget::getCompletedMw));
            summary.setCompletionRate(calcRate(summary.getEnsureTargetMw(), summary.getCompletedMw()));
            result.add(summary);
        });
        return result;
    }

    /**
     * 进度预警：按阶段汇总，统计该区划及其下级
     */
    private List<HomePageVO.ScheduleWarningSummary> buildScheduleWarnings(String cityCode, int year) {
        List<ScheduleWarning> records = scheduleWarningMapper.selectList(
                new LambdaQueryWrapper<ScheduleWarning>()
                        .eq(ScheduleWarning::getTargetYear, year));
        records = filterByRegion(records, cityCode,
                ScheduleWarning::getCityCode, ScheduleWarning::getParentCityCode);
        Map<Integer, List<ScheduleWarning>> byStage = records.stream()
                .collect(Collectors.groupingBy(ScheduleWarning::getWarningStage, TreeMap::new, Collectors.toList()));
        List<HomePageVO.ScheduleWarningSummary> result = new ArrayList<>();
        byStage.forEach((stage, list) -> {
            HomePageVO.ScheduleWarningSummary summary = new HomePageVO.ScheduleWarningSummary();
            summary.setWarningStage(stage);
            summary.setPlanMw(sum(list, ScheduleWarning::getPlanMw));
            summary.setCompletedMw(sum(list, ScheduleWarning::getCompletedMw));
            summary.setLagMw(sum(list, ScheduleWarning::getLagMw));
            result.add(summary);
        });
        return result;
    }

    /**
     * 投资概况：按类别分组，组内含项目明细与小计，统计该区划及其下级
     */
    private List<HomePageVO.InvestmentCategorySummary> buildInvestments(String cityCode, int year) {
        List<AnnualInvestment> records = annualInvestmentMapper.selectList(
                new LambdaQueryWrapper<AnnualInvestment>()
                        .eq(AnnualInvestment::getTargetYear, year));
        records = filterByRegion(records, cityCode,
                AnnualInvestment::getCityCode, AnnualInvestment::getParentCityCode);
        Map<Integer, List<AnnualInvestment>> byCategory = records.stream()
                .collect(Collectors.groupingBy(AnnualInvestment::getInvestCategory, TreeMap::new, Collectors.toList()));
        List<HomePageVO.InvestmentCategorySummary> result = new ArrayList<>();
        byCategory.forEach((category, list) -> {
            HomePageVO.InvestmentCategorySummary summary = new HomePageVO.InvestmentCategorySummary();
            summary.setInvestCategory(category);
            summary.setPlanAmount(sum(list, AnnualInvestment::getPlanAmount));
            summary.setCompletedAmount(sum(list, AnnualInvestment::getCompletedAmount));
            summary.setCompletionRate(calcRate(summary.getPlanAmount(), summary.getCompletedAmount()));
            List<HomePageVO.InvestmentItem> items = list.stream().map(r -> {
                HomePageVO.InvestmentItem item = new HomePageVO.InvestmentItem();
                item.setItemName(r.getItemName());
                item.setPlanAmount(r.getPlanAmount());
                item.setCompletedAmount(r.getCompletedAmount());
                item.setCompletionRate(calcRate(r.getPlanAmount(), r.getCompletedAmount()));
                return item;
            }).collect(Collectors.toList());
            summary.setItems(items);
            result.add(summary);
        });
        return result;
    }

    /**
     * 战略规划完成结构：取最新同步的规划期，按区划（默认全国）
     */
    private List<StrategyPlanStructureVO> buildStrategyStructures(String cityCode) {
        StrategyPlanPageReqVO pageReqVO = new StrategyPlanPageReqVO();
        pageReqVO.setCityCode(StringUtils.hasText(cityCode) ? cityCode : "0");
        pageReqVO.setPageNo(1);
        pageReqVO.setPageSize(100);
        PageResult<StrategyPlanStructureVO> page = strategyPlanSyncService.getStructurePage(pageReqVO);
        List<StrategyPlanStructureVO> records = page.getList();
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        // 同一规划期的结构数据，取第一行的规划期过滤
        String period = records.get(0).getPlanPeriod();
        return records.stream()
                .filter(r -> period.equals(r.getPlanPeriod()))
                .collect(Collectors.toList());
    }

    /**
     * 政策新闻：最新N条（区划无关）
     */
    private List<PolicyNewsVO> buildPolicyNews(int newsSize) {
        PolicyNewsPageReqVO pageReqVO = new PolicyNewsPageReqVO();
        pageReqVO.setPageNo(1);
        pageReqVO.setPageSize(newsSize);
        PageResult<PolicyNewsVO> page = strategyPlanSyncService.getNewsPage(pageReqVO);
        return page.getList();
    }

    /**
     * 按区划过滤记录：保留 cityCode 自身及其所有下级（按 parentCityCode 逐层向下推导）
     * cityCode 为空时不过滤
     */
    private <T> List<T> filterByRegion(List<T> records, String cityCode,
                                       Function<T, String> codeGetter,
                                       Function<T, String> parentGetter) {
        if (!StringUtils.hasText(cityCode)) {
            return records;
        }
        // code -> child codes
        Map<String, List<String>> childrenMap = new HashMap<>();
        Set<String> allCodes = new HashSet<>();
        for (T r : records) {
            String code = codeGetter.apply(r);
            String parent = parentGetter.apply(r);
            if (code != null) {
                allCodes.add(code);
                if (parent != null) {
                    childrenMap.computeIfAbsent(parent, k -> new ArrayList<>()).add(code);
                }
            }
        }
        // BFS 收集子树（含自身）
        Set<String> subtree = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(cityCode);
        while (!queue.isEmpty()) {
            String code = queue.poll();
            if (!subtree.add(code)) {
                continue;
            }
            childrenMap.getOrDefault(code, Collections.emptyList()).forEach(queue::add);
        }
        return records.stream()
                .filter(r -> subtree.contains(codeGetter.apply(r)))
                .collect(Collectors.toList());
    }

    private <T> BigDecimal sum(List<T> records, Function<T, BigDecimal> getter) {
        return records.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcRate(BigDecimal target, BigDecimal completed) {
        if (target == null || target.compareTo(BigDecimal.ZERO) == 0 || completed == null) {
            return null;
        }
        return completed.divide(target, 4, RoundingMode.HALF_UP);
    }
}
