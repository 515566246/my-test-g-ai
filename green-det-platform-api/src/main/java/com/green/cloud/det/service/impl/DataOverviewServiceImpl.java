package com.green.cloud.det.service.impl;

import com.green.cloud.det.api.dto.req.MonthlyVolumeDTO;
import com.green.cloud.det.controller.admin.respdto.DataOverviewRespDTO;
import com.green.cloud.det.entity.*;
import com.green.cloud.det.enums.ConstructionStatusEnum;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import com.green.cloud.det.mapper.*;
import com.green.cloud.det.service.DataOverviewService;
import org.springframework.util.CollectionUtils;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 数据总览服务实现类
 * <p>
 * 按项目维度聚合跨域数据, 涉及四大施工域:
 * <ul>
 *   <li>道路: {@link RoadSectionConstructionDataPO} + {@link DesignRoadTypeEntity}（含设计长度）</li>
 *   <li>风机: {@link DeviceConstructionDataPO}</li>
 *   <li>吊装平台: {@link HoistPlatformConstructionDataPO}</li>
 *   <li>升压站: {@link SubstationConstructionDataPO}</li>
 * </ul>
 * <p>
 * 接口返回 {@link DataOverviewRespDTO}, 包含6个数据模块:
 * <ol>
 *   <li>挖填方统计（柱状图）- 四域土石方总量及月度趋势</li>
 *   <li>项目施工情况（表格）- 各域的完工/施工中/待启动数量与进度</li>
 *   <li>项目施工进度（折线图）- 按月累计的完工百分比趋势</li>
 *   <li>道路对比分析 - 已完成路段的设计值 vs 实际值偏差</li>
 *   <li>风机基础及吊装平台对比分析 - 已完成设备的设计值 vs 实际值偏差</li>
 *   <li>升压站对比分析 - 已完成建筑的设计值 vs 实际值偏差</li>
 * </ol>
 *
 * <h3>性能优化: CompletableFuture 并行执行</h3>
 * <p>
 * 为减少接口响应时间, 本服务采用两阶段异步并行策略:
 * <ol>
 *   <li><b>数据加载阶段:</b> 4个Mapper查询(道路/风机/吊装/升压站)通过 {@code CompletableFuture.supplyAsync()} 并行提交至专用线程池,
 *       待全部完成后进入下一阶段</li>
 *   <li><b>模块构建阶段:</b> 6个业务模块各自独立构建, 同样异步并行, 全部完成后组装最终结果返回</li>
 * </ol>
 * 设计数据(道路设计类型)依赖道路数据, 因此在数据加载阶段之后串行查询
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataOverviewServiceImpl implements DataOverviewService {

    // ==================== Mapper 依赖注入 ====================

    /** 道路路段施工数据 Mapper */
    private final RoadSectionConstructionDataMapper roadSectionConstructionDataMapper;

    /** 风机基础施工数据 Mapper */
    private final DeviceConstructionDataMapper deviceConstructionDataMapper;

    /** 吊装平台施工数据 Mapper */
    private final HoistPlatformConstructionDataMapper hoistPlatformConstructionDataMapper;

    /** 升压站施工数据 Mapper */
    private final SubstationConstructionDataMapper substationConstructionDataMapper;

    /** 道路设计类型 Mapper (用于获取道路设计长度) */
    private final DesignRoadTypeMapper designRoadTypeMapper;

    // ==================== 常量定义 ====================

    /** 百分比计算常量: 100 */
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    /** 月份格式化器, 格式为 "yyyy-MM" (如 "2026-01") */
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    /**
     * 数据总览专用线程池
     * <p>
     * 线程池参数说明:
     * <ul>
     *   <li>核心线程数 6: 匹配数据加载(4个)+模块构建(最多6个)的并行需求</li>
     *   <li>最大线程数 10: 应对瞬时峰值</li>
     *   <li>空闲线程回收时间 60s</li>
     *   <li>队列容量 100: 足够缓冲日常请求</li>
     *   <li>线程命名 "data-overview-worker": 方便日志排查和监控</li>
     *   <li>守护线程(daemon): 应用关闭时可自动终止</li>
     *   <li>拒绝策略 CallerRunsPolicy: 队列满时降级由调用线程执行, 避免任务丢失</li>
     * </ul>
     */
    private final Executor overviewExecutor = new ThreadPoolExecutor(
            6, 10, 60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(100),
            r -> {
                Thread t = new Thread(r, "data-overview-worker");
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.CallerRunsPolicy());

    // ==================== 核心入口方法 ====================

    /**
     * 按项目ID获取数据总览
     * <p>
     * 执行流程分为两个阶段:
     * <ol>
     *   <li><b>阶段一 - 并行数据加载:</b> 同时发起4个数据库查询(道路/风机/吊装/升压站), 等待全部完成后,
     *       再根据道路数据的designRoadTypeId串行加载设计类型数据</li>
     *   <li><b>阶段二 - 并行模块构建:</b> 将已加载的数据同时分发给6个构建方法, 各自独立计算:
     *       {@link #buildEarthworkStats}, {@link #buildConstructionOverview},
     *       {@link #buildProgressTrend}, {@link #buildRoadComparison},
     *       {@link #buildTurbineHoistComparison}, {@link #buildSubstationComparison}</li>
     * </ol>
     * 最终将各模块结果组装到 {@link DataOverviewRespDTO} 返回
     *
     * @param projectId 项目ID, 用于筛选该项目的全部施工数据
     * @return 数据总览响应对象, 包含6个模块的计算结果
     */
    @Override
    public DataOverviewRespDTO getOverview(Long projectId) {
        log.info("【数据总览】开始查询, projectId={}", projectId);

        // ========== 阶段一: 并行加载四大域施工数据 ==========
        // 使用 CompletableFuture.supplyAsync 将4个DB查询任务提交到 overviewExecutor 线程池并行执行

        // 异步查询道路路段施工数据
        CompletableFuture<List<RoadSectionConstructionDataPO>> roadFuture = CompletableFuture.supplyAsync(
                () -> roadSectionConstructionDataMapper.selectList(
                        new LambdaQueryWrapperX<RoadSectionConstructionDataPO>()
                                .eq(RoadSectionConstructionDataPO::getProjectId, projectId)),
                overviewExecutor);

        // 异步查询风机基础施工数据
        CompletableFuture<List<DeviceConstructionDataPO>> deviceFuture = CompletableFuture.supplyAsync(
                () -> deviceConstructionDataMapper.selectList(
                        new LambdaQueryWrapperX<DeviceConstructionDataPO>()
                                .eq(DeviceConstructionDataPO::getProjectId, projectId)),
                overviewExecutor);

        // 异步查询吊装平台施工数据
        CompletableFuture<List<HoistPlatformConstructionDataPO>> hoistFuture = CompletableFuture.supplyAsync(
                () -> hoistPlatformConstructionDataMapper.selectList(
                        new LambdaQueryWrapperX<HoistPlatformConstructionDataPO>()
                                .eq(HoistPlatformConstructionDataPO::getProjectId, projectId)),
                overviewExecutor);

        // 异步查询升压站施工数据
        CompletableFuture<List<SubstationConstructionDataPO>> substationFuture = CompletableFuture.supplyAsync(
                () -> substationConstructionDataMapper.selectList(
                        new LambdaQueryWrapperX<SubstationConstructionDataPO>()
                                .eq(SubstationConstructionDataPO::getProjectId, projectId)),
                overviewExecutor);

        // 阻塞等待所有数据加载Future完成 (任一异常将直接抛出)
        log.debug("【数据总览】等待4大域数据加载完成...");
        CompletableFuture.allOf(roadFuture, deviceFuture, hoistFuture, substationFuture).join();

        // 提取各域数据列表
        List<RoadSectionConstructionDataPO> roadDataList = roadFuture.join();
        List<DeviceConstructionDataPO> deviceDataList = deviceFuture.join();
        List<HoistPlatformConstructionDataPO> hoistDataList = hoistFuture.join();
        List<SubstationConstructionDataPO> substationDataList = substationFuture.join();

        log.info("【数据总览】数据加载完成, 道路={}, 风机={}, 吊装={}, 升压站={}",
                roadDataList.size(), deviceDataList.size(), hoistDataList.size(), substationDataList.size());

        // 加载设计数据（道路设计类型及设计长度）
        // 注意: 此步骤依赖 roadDataList 的结果, 因此在数据加载阶段之后串行执行
        List<Long> designRoadTypeIds = roadDataList.stream()
                .map(RoadSectionConstructionDataPO::getDesignRoadTypeId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        List<DesignRoadTypeEntity> roadTypeList = CollectionUtils.isEmpty(designRoadTypeIds)
                ? Collections.emptyList()
                : designRoadTypeMapper.selectList(
                        new LambdaQueryWrapperX<DesignRoadTypeEntity>()
                                .in(DesignRoadTypeEntity::getId, designRoadTypeIds));

        // ========== 阶段二: 六个模块异步并行构建 ==========
        // 每个模块独立提交到线程池, 充分利用多核CPU并行计算

        // 模块1: 挖填方统计（柱状图数据）- 聚合四域的填方/挖方总量及月度分布
        CompletableFuture<DataOverviewRespDTO.EarthworkStats> earthworkFuture = CompletableFuture.supplyAsync(
                () -> buildEarthworkStats(roadDataList, deviceDataList, hoistDataList, substationDataList),
                overviewExecutor);

        // 模块2: 项目施工情况（表格数据）- 统计各域的完工/施工中/待启动数量及整体进度
        CompletableFuture<DataOverviewRespDTO.ConstructionOverview> constructionFuture = CompletableFuture.supplyAsync(
                () -> buildConstructionOverview(roadDataList, deviceDataList, hoistDataList, substationDataList, roadTypeList),
                overviewExecutor);

        // 模块3: 项目施工进度（折线图数据）- 计算按月累计的完工百分比趋势
        CompletableFuture<DataOverviewRespDTO.ProgressTrend> progressFuture = CompletableFuture.supplyAsync(
                () -> buildProgressTrend(roadDataList, deviceDataList, hoistDataList, substationDataList),
                overviewExecutor);

        // 模块4: 道路对比分析 - 已完成路段的设计值 vs 实际值偏差对比
        CompletableFuture<DataOverviewRespDTO.RoadComparison> roadComparisonFuture = CompletableFuture.supplyAsync(
                () -> buildRoadComparison(roadDataList),
                overviewExecutor);

        // 模块5: 风机基础及吊装平台对比分析 - 已完成设备的设计值 vs 实际值偏差对比
        CompletableFuture<DataOverviewRespDTO.TurbineHoistComparison> turbineHoistFuture = CompletableFuture.supplyAsync(
                () -> buildTurbineHoistComparison(deviceDataList, hoistDataList),
                overviewExecutor);

        // 模块6: 升压站对比分析 - 已完成建筑的设计值 vs 实际值偏差对比
        CompletableFuture<DataOverviewRespDTO.SubstationComparison> substationComparisonFuture = CompletableFuture.supplyAsync(
                () -> buildSubstationComparison(substationDataList),
                overviewExecutor);

        // 阻塞等待所有6个模块构建Future完成
        log.debug("【数据总览】等待6个模块构建完成...");
        CompletableFuture.allOf(earthworkFuture, constructionFuture, progressFuture,
                roadComparisonFuture, turbineHoistFuture, substationComparisonFuture).join();

        // 组装最终响应对象
        DataOverviewRespDTO respDTO = new DataOverviewRespDTO();
        respDTO.setEarthworkStats(earthworkFuture.join());
        respDTO.setConstructionOverview(constructionFuture.join());
        respDTO.setProgressTrend(progressFuture.join());
        respDTO.setRoadComparison(roadComparisonFuture.join());
        respDTO.setTurbineHoistComparison(turbineHoistFuture.join());
        respDTO.setSubstationComparison(substationComparisonFuture.join());

        log.info("【数据总览】查询完成, projectId={}", projectId);
        return respDTO;
    }

    // ==================== 模块1: 挖填方统计（柱状图） ====================

    /**
     * 构建挖填方统计数据
     * <p>
     * 聚合四大域(道路/风机/吊装平台/升压站)的全部土石方数据, 输出:
     * <ul>
     *   <li>总填方量 / 总挖方量 (m³)</li>
     *   <li>按月度拆分的填方/挖方明细, 分为三个维度: 道路、风机+吊装(合并)、升压站</li>
     * </ul>
     *
     * @param roadList      道路路段施工数据列表
     * @param deviceList    风机基础施工数据列表
     * @param hoistList     吊装平台施工数据列表
     * @param substationList 升压站施工数据列表
     * @return 挖填方统计对象, 含总量和月度明细
     */
    private DataOverviewRespDTO.EarthworkStats buildEarthworkStats(
            List<RoadSectionConstructionDataPO> roadList,
            List<DeviceConstructionDataPO> deviceList,
            List<HoistPlatformConstructionDataPO> hoistList,
            List<SubstationConstructionDataPO> substationList) {

        DataOverviewRespDTO.EarthworkStats stats = new DataOverviewRespDTO.EarthworkStats();

        // ---- 总量汇总: 累加四域的填方和挖方 ----
        BigDecimal totalFill = BigDecimal.ZERO;
        BigDecimal totalExcavation = BigDecimal.ZERO;

        // 道路填方/挖方
        totalFill = totalFill.add(sumTotalFill(roadList));
        totalExcavation = totalExcavation.add(sumTotalExcavation(roadList));
        // 风机填方/挖方
        totalFill = totalFill.add(sumTotalFill(deviceList));
        totalExcavation = totalExcavation.add(sumTotalExcavation(deviceList));
        // 吊装平台填方/挖方
        totalFill = totalFill.add(sumTotalFill(hoistList));
        totalExcavation = totalExcavation.add(sumTotalExcavation(hoistList));
        // 升压站填方/挖方
        totalFill = totalFill.add(sumTotalFill(substationList));
        totalExcavation = totalExcavation.add(sumTotalExcavation(substationList));

        stats.setTotalFillVolume(totalFill);
        stats.setTotalExcavationVolume(totalExcavation);

        // ---- 月度分组聚合 ----
        // 使用 TreeMap 保证月份按时间正序排列
        // 数组索引对应关系: [0]roadFill [1]roadExcavation [2]turbineHoistFill [3]turbineHoistExcavation [4]substationFill [5]substationExcavation
        Map<String, BigDecimal[]> monthMap = new TreeMap<>();

        // 道路月度数据 → 填入索引0,1
        aggregateMonthly(roadList, monthMap, 0, 1);
        // 风机+吊装月度数据 → 合并填入索引2,3 (前端展示时风机与吊装合并为一组)
        aggregateMonthly(deviceList, monthMap, 2, 3);
        aggregateMonthly(hoistList, monthMap, 2, 3);
        // 升压站月度数据 → 填入索引4,5
        aggregateMonthly(substationList, monthMap, 4, 5);

        // 将 TreeMap 转换为前端友好的列表结构
        List<DataOverviewRespDTO.MonthlyEarthworkItem> monthlyData = new ArrayList<>();
        monthMap.forEach((yearMonth, vals) -> {
            DataOverviewRespDTO.MonthlyEarthworkItem item = new DataOverviewRespDTO.MonthlyEarthworkItem();
            item.setYearMonth(yearMonth);
            item.setRoadFill(vals[0]);
            item.setRoadExcavation(vals[1]);
            item.setTurbineHoistFill(vals[2]);
            item.setTurbineHoistExcavation(vals[3]);
            item.setSubstationFill(vals[4]);
            item.setSubstationExcavation(vals[5]);
            monthlyData.add(item);
        });
        stats.setMonthlyData(monthlyData);

        return stats;
    }

    /**
     * 将单个施工实体的月度进度数据聚合到目标 map 中
     * <p>
     * 每条施工记录可能包含多个 {@link MonthlyVolumeDTO} 月度明细,
     * 本方法遍历这些明细并累加到对应月份的数组槽位中。
     * 数组共6个槽位, 分别存储不同维度的填方/挖方数据。
     *
     * @param dataList 施工数据列表 (支持四种 PO 类型)
     * @param monthMap 目标聚合 Map, key=年月字符串("yyyy-MM"), value=6元素BigDecimal数组
     * @param fillIdx  该维度填方数据在数组中的索引位置 (0-5)
     * @param excavIdx 该维度挖方数据在数组中的索引位置 (0-5)
     */
    private void aggregateMonthly(List<?> dataList, Map<String, BigDecimal[]> monthMap, int fillIdx, int excavIdx) {
        for (Object obj : dataList) {
            List<MonthlyVolumeDTO> monthlyList = getMonthlyProgressList(obj);
            if (CollectionUtils.isEmpty(monthlyList)) {
                continue;
            }
            for (MonthlyVolumeDTO mv : monthlyList) {
                if (mv.getYearMonth() == null) {
                    continue; // 跳过年月为空的脏数据
                }
                // 若该月份首次出现, 初始化全零数组
                BigDecimal[] vals = monthMap.computeIfAbsent(mv.getYearMonth(),
                        k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
                if (mv.getTotalFillVolume() != null) {
                    vals[fillIdx] = vals[fillIdx].add(mv.getTotalFillVolume());
                }
                if (mv.getTotalExcavationVolume() != null) {
                    vals[excavIdx] = vals[excavIdx].add(mv.getTotalExcavationVolume());
                }
            }
        }
    }

    /**
     * 从施工实体中提取月度进度列表 (monthlyProgressList 字段)
     * <p>
     * 由于四种施工 PO 都有同名字段但无公共接口, 通过 instanceof 类型判断进行安全提取。
     *
     * @param obj 施工实体对象 (RoadSection/Device/HoistPlatform/SubstationConstructionDataPO 之一)
     * @return 月度进度 DTO 列表, 类型不匹配时返回空列表
     */
    @SuppressWarnings("unchecked")
    private List<MonthlyVolumeDTO> getMonthlyProgressList(Object obj) {
        if (obj instanceof RoadSectionConstructionDataPO) {
            return ((RoadSectionConstructionDataPO) obj).getMonthlyProgressList();
        } else if (obj instanceof DeviceConstructionDataPO) {
            return ((DeviceConstructionDataPO) obj).getMonthlyProgressList();
        } else if (obj instanceof HoistPlatformConstructionDataPO) {
            return ((HoistPlatformConstructionDataPO) obj).getMonthlyProgressList();
        } else if (obj instanceof SubstationConstructionDataPO) {
            return ((SubstationConstructionDataPO) obj).getMonthlyProgressList();
        }
        return Collections.emptyList();
    }

    // ==================== 模块2: 项目施工情况（表格） ====================

    /**
     * 构建项目施工情况概览
     * <p>
     * 统计四大域各自的施工状态分布 (已完工/施工中/待启动) 及整体完工进度百分比。
     * 道路域额外关联设计长度(km), 其他域以数量(基/套/个)为单位。
     *
     * @param roadList      道路路段施工数据列表
     * @param deviceList    风机基础施工数据列表
     * @param hoistList     吊装平台施工数据列表
     * @param substationList 升压站施工数据列表
     * @param roadTypeList  道路设计类型列表 (用于获取设计总长度)
     * @return 施工情况概览对象, 含四个域的状态统计
     */
    private DataOverviewRespDTO.ConstructionOverview buildConstructionOverview(
            List<RoadSectionConstructionDataPO> roadList,
            List<DeviceConstructionDataPO> deviceList,
            List<HoistPlatformConstructionDataPO> hoistList,
            List<SubstationConstructionDataPO> substationList,
            List<DesignRoadTypeEntity> roadTypeList) {

        DataOverviewRespDTO.ConstructionOverview overview = new DataOverviewRespDTO.ConstructionOverview();

        // ---- 道路域: 以长度(km)为单位 ----
        // 计算所有设计类型的道路总长度
        BigDecimal totalLength = roadTypeList.stream()
                .map(DesignRoadTypeEntity::getRoadLength)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        overview.setRoad(buildDomainStatusForRoad(roadList, totalLength));

        // ---- 风机域: 以"基"为单位 ----
        overview.setTurbine(buildDomainStatus(deviceList, "基"));

        // ---- 吊装平台域: 以"套"为单位 ----
        overview.setHoistPlatform(buildDomainStatus(hoistList, "套"));

        // ---- 升压站域: 以"个"为单位 ----
        overview.setSubstation(buildDomainStatus(substationList, "个"));

        return overview;
    }

    /**
     * 构建道路域的施工状态统计
     * <p>
     * 道路域特殊处理: 以设计长度(km)作为总值单位,
     * 已完工长度按照"完工数量占总数量的比例 × 设计总长度"来估算。
     *
     * @param list       道路路段施工数据列表
     * @param totalLength 设计总长度 (km)
     * @return 道路域施工状态对象
     */
    private DataOverviewRespDTO.DomainConstructionStatus buildDomainStatusForRoad(
            List<RoadSectionConstructionDataPO> list, BigDecimal totalLength) {
        DataOverviewRespDTO.DomainConstructionStatus status = new DataOverviewRespDTO.DomainConstructionStatus();
        status.setUnitDesc("km");
        status.setTotalValue(totalLength);

        // 按 ConstructionStatusEnum 分组统计各状态数量
        long completed = list.stream().filter(d -> d.getConstructionStatus() != null && d.getConstructionStatus() == ConstructionStatusEnum.COMPLETED.getStatus()).count();
        long inProgress = list.stream().filter(d -> d.getConstructionStatus() != null && d.getConstructionStatus() == ConstructionStatusEnum.IN_PROGRESS.getStatus()).count();
        long notStarted = list.stream().filter(d -> d.getConstructionStatus() == null || d.getConstructionStatus() == ConstructionStatusEnum.NOT_STARTED.getStatus()).count();

        // 已完工长度 = (已完成数 / 总数) × 设计总长度, 按比例估算
        int total = list.size();
        BigDecimal completedLength = total > 0
                ? totalLength.multiply(BigDecimal.valueOf(completed)).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        status.setCompletedValue(completedLength);
        status.setInProgressCount((int) inProgress);
        status.setNotStartedCount((int) notStarted);

        // 完工进度百分比 = (已完成数 / 总数) × 100
        BigDecimal progress = total > 0
                ? BigDecimal.valueOf(completed).multiply(HUNDRED).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        status.setProgressPercent(progress);

        return status;
    }

    /**
     * 构建通用域的施工状态统计 (适用于风机/吊装平台/升压站)
     * <p>
     * 以数量为单位统计各状态分布及完工百分比。
     *
     * @param list     施工数据列表 (支持多种 PO 类型)
     * @param unitDesc 单位描述文字 (如 "基"/"套"/"个")
     * @return 该域的施工状态对象
     */
    private DataOverviewRespDTO.DomainConstructionStatus buildDomainStatus(
            List<?> list, String unitDesc) {
        DataOverviewRespDTO.DomainConstructionStatus status = new DataOverviewRespDTO.DomainConstructionStatus();
        status.setUnitDesc(unitDesc);

        int total = list.size();
        long completed = list.stream().filter(d -> getConstructionStatus(d) != null && getConstructionStatus(d) == ConstructionStatusEnum.COMPLETED.getStatus()).count();
        long inProgress = list.stream().filter(d -> getConstructionStatus(d) != null && getConstructionStatus(d) == ConstructionStatusEnum.IN_PROGRESS.getStatus()).count();
        long notStarted = list.stream().filter(d -> getConstructionStatus(d) == null || getConstructionStatus(d) == ConstructionStatusEnum.NOT_STARTED.getStatus()).count();

        status.setTotalValue(BigDecimal.valueOf(total));
        status.setCompletedValue(BigDecimal.valueOf(completed));
        status.setInProgressCount((int) inProgress);
        status.setNotStartedCount((int) notStarted);

        BigDecimal progress = total > 0
                ? BigDecimal.valueOf(completed).multiply(HUNDRED).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        status.setProgressPercent(progress);

        return status;
    }

    /**
     * 安全地从任意施工实体中提取施工状态码
     *
     * @param obj 施工实体对象 (四种 PO 之一)
     * @return 施工状态枚举值, 类型不匹配或字段为null时返回null
     */
    private Integer getConstructionStatus(Object obj) {
        if (obj instanceof RoadSectionConstructionDataPO) return ((RoadSectionConstructionDataPO) obj).getConstructionStatus();
        if (obj instanceof DeviceConstructionDataPO) return ((DeviceConstructionDataPO) obj).getConstructionStatus();
        if (obj instanceof HoistPlatformConstructionDataPO) return ((HoistPlatformConstructionDataPO) obj).getConstructionStatus();
        if (obj instanceof SubstationConstructionDataPO) return ((SubstationConstructionDataPO) obj).getConstructionStatus();
        return null;
    }

    // ==================== 模块3: 项目施工进度（折线图） ====================

    /**
     * 构建项目施工进度趋势数据
     * <p>
     * 计算从最早有完工记录的月份起, 到当前月份为止,
     * 每月末四大域各自的<strong>累计完工百分比</strong>。
     * 用于前端绘制折线图展示施工进度随时间的演变。
     *
     * @param roadList      道路路段施工数据列表
     * @param deviceList    风机基础施工数据列表
     * @param hoistList     吊装平台施工数据列表
     * @param substationList 升压站施工数据列表
     * @return 进度趋势对象, 包含每月的累计完工百分比
     */
    private DataOverviewRespDTO.ProgressTrend buildProgressTrend(
            List<RoadSectionConstructionDataPO> roadList,
            List<DeviceConstructionDataPO> deviceList,
            List<HoistPlatformConstructionDataPO> hoistList,
            List<SubstationConstructionDataPO> substationList) {

        DataOverviewRespDTO.ProgressTrend trend = new DataOverviewRespDTO.ProgressTrend();

        // ---- 收集所有域中有完工时间的日期点 ----
        List<LocalDate> allFinishDates = new ArrayList<>();
        addFinishDates(roadList, allFinishDates);
        addFinishDates(deviceList, allFinishDates);
        addFinishDates(hoistList, allFinishDates);
        addFinishDates(substationList, allFinishDates);

        // 无任何完工记录则直接返回空数据
        if (allFinishDates.isEmpty()) {
            trend.setMonthlyData(new ArrayList<>());
            return trend;
        }

        // ---- 确定 X轴月份范围 ----
        LocalDate minDate = allFinishDates.stream().min(Comparator.naturalOrder()).orElse(LocalDate.now());
        LocalDate maxDate = allFinishDates.stream().max(Comparator.naturalOrder()).orElse(LocalDate.now());

        YearMonth startMonth = YearMonth.from(minDate);
        // 结束月份取 maxDate 和 当前月份 中较晚的一个, 确保包含最新数据
        YearMonth endMonth = YearMonth.from(maxDate).isBefore(YearMonth.now())
                ? YearMonth.from(maxDate) : YearMonth.now();

        // ---- 按月迭代计算累计完工进度 ----
        int roadTotal = roadList.size();          // 道路总数 (分母)
        int deviceTotal = deviceList.size();      // 风机总数 (分母)
        int hoistTotal = hoistList.size();        // 吊装平台总数 (分母)
        int substationTotal = substationList.size(); // 升压站总数 (分母)

        List<DataOverviewRespDTO.MonthlyProgressItem> items = new ArrayList<>();
        for (YearMonth ym = startMonth; !ym.isAfter(endMonth); ym = ym.plusMonths(1)) {
            LocalDate monthEnd = ym.atEndOfMonth(); // 当月最后一天

            DataOverviewRespDTO.MonthlyProgressItem item = new DataOverviewRespDTO.MonthlyProgressItem();
            item.setYearMonth(ym.format(MONTH_FMT));

            // 计算截止到当月末, 各域的累计完工百分比
            item.setRoadProgress(calcProgress(roadList, monthEnd, roadTotal));
            item.setTurbineProgress(calcProgress(deviceList, monthEnd, deviceTotal));
            item.setHoistProgress(calcProgress(hoistList, monthEnd, hoistTotal));
            item.setSubstationProgress(calcProgress(substationList, monthEnd, substationTotal));

            items.add(item);
        }

        trend.setMonthlyData(items);
        return trend;
    }

    /**
     * 从施工数据列表中提取所有非空的完工时间, 加入目标日期集合
     *
     * @param list  施工数据列表
     * @param dates 目标日期集合 (收集器)
     */
    private void addFinishDates(List<?> list, List<LocalDate> dates) {
        for (Object obj : list) {
            LocalDateTime finishTime = getFinishTime(obj);
            if (finishTime != null) {
                dates.add(finishTime.toLocalDate());
            }
        }
    }

    /**
     * 计算截止到指定月末某域的累计完工百分比
     * <p>
     * 算法: 统计 finishTime <= monthEnd 的记录数 ÷ 总数 × 100%
     *
     * @param list     施工数据列表
     * @param monthEnd 截止日期 (月末)
     * @param total    该域总数量 (分母)
     * @return 累计完工百分比 (保留2位小数), 总数为0时返回0
     */
    private BigDecimal calcProgress(List<?> list, LocalDate monthEnd, int total) {
        if (total == 0) return BigDecimal.ZERO;
        long completed = list.stream()
                .filter(d -> {
                    LocalDateTime ft = getFinishTime(d);
                    // finishTime 不为空且不晚于截止日期, 视为已在该月或之前完工
                    return ft != null && !ft.toLocalDate().isAfter(monthEnd);
                })
                .count();
        return BigDecimal.valueOf(completed).multiply(HUNDRED)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    /**
     * 安全地从任意施工实体中提取完工时间 (finishConstructionTime)
     *
     * @param obj 施工实体对象
     * @return 完工时间, 类型不匹配或字段为null时返回null
     */
    private LocalDateTime getFinishTime(Object obj) {
        if (obj instanceof RoadSectionConstructionDataPO) return ((RoadSectionConstructionDataPO) obj).getFinishConstructionTime();
        if (obj instanceof DeviceConstructionDataPO) return ((DeviceConstructionDataPO) obj).getFinishConstructionTime();
        if (obj instanceof HoistPlatformConstructionDataPO) return ((HoistPlatformConstructionDataPO) obj).getFinishConstructionTime();
        if (obj instanceof SubstationConstructionDataPO) return ((SubstationConstructionDataPO) obj).getFinishConstructionTime();
        return null;
    }

    // ==================== 模块4: 道路对比分析 ====================

    /**
     * 构建道路对比分析数据
     * <p>
     * 仅针对<strong>已完工</strong>的道路路段进行设计值与实际值的对比分析,
     * 因为只有完工路段才有完整的实际施工数据。
     * 目前主要对比土石方指标 (开挖量/回填量的设计值vs实际值及偏差率),
     * 其他检测项(长度/宽度/纵断面高程/路面横坡)预留占位待后续算法完善。
     *
     * @param roadList 道路路段施工数据列表 (含全部状态的记录)
     * @return 道路对比分析对象
     */
    private DataOverviewRespDTO.RoadComparison buildRoadComparison(
            List<RoadSectionConstructionDataPO> roadList) {

        DataOverviewRespDTO.RoadComparison comparison = new DataOverviewRespDTO.RoadComparison();

        // 筛选已完工的路段 (仅完工路段有完整的实际施工数据可供对比)
        List<RoadSectionConstructionDataPO> completedList = roadList.stream()
                .filter(d -> d.getConstructionStatus() != null
                        && d.getConstructionStatus() == ConstructionStatusEnum.COMPLETED.getStatus())
                .collect(Collectors.toList());

        comparison.setTotalSections(roadList.size());
        comparison.setCompletedSections(completedList.size());

        // 土石方对比: 设计开挖/回填 vs 实际开挖/回填 + 偏差率
        comparison.setEarthwork(buildEarthworkComparison(completedList));

        // 以下检测项预留占位, 待算法完善后补充实际数据
        comparison.setLengthComparison(new DataOverviewRespDTO.RoadLengthComparison());
        comparison.setWidthComparison(new DataOverviewRespDTO.RoadWidthComparison());
        comparison.setElevationComparison(new DataOverviewRespDTO.RoadElevationComparison());
        comparison.setCrossSlopeComparison(new DataOverviewRespDTO.RoadCrossSlopeComparison());

        return comparison;
    }

    // ==================== 模块5: 风机基础及吊装平台对比分析 ====================

    /**
     * 构建风机基础及吊装平台对比分析数据
     * <p>
     * 分别统计风机基础和吊装平台的:
     * <ul>
     *   <li>总数量 vs 已完工数量</li>
     *   <li>已完工设备的土石方设计值 vs 实际值偏差率</li>
     * </ul>
     * 尺寸检测和垂直度检测预留占位待后续算法完善。
     *
     * @param deviceList 风机基础施工数据列表
     * @param hoistList  吊装平台施工数据列表
     * @return 风机+吊装对比分析对象
     */
    private DataOverviewRespDTO.TurbineHoistComparison buildTurbineHoistComparison(
            List<DeviceConstructionDataPO> deviceList,
            List<HoistPlatformConstructionDataPO> hoistList) {

        DataOverviewRespDTO.TurbineHoistComparison comparison = new DataOverviewRespDTO.TurbineHoistComparison();

        // 筛选已完工的风机和吊装平台
        List<DeviceConstructionDataPO> completedDevice = deviceList.stream()
                .filter(d -> d.getConstructionStatus() != null
                        && d.getConstructionStatus() == ConstructionStatusEnum.COMPLETED.getStatus())
                .collect(Collectors.toList());

        List<HoistPlatformConstructionDataPO> completedHoist = hoistList.stream()
                .filter(d -> d.getConstructionStatus() != null
                        && d.getConstructionStatus() == ConstructionStatusEnum.COMPLETED.getStatus())
                .collect(Collectors.toList());

        comparison.setTotalTurbines(deviceList.size());
        comparison.setCompletedTurbineBases(completedDevice.size());
        comparison.setCompletedPlatforms(completedHoist.size());

        // 分别计算两类设备的土石方对比 (使用不同的专用方法, 因字段名略有差异)
        comparison.setHoistPlatformEarthwork(buildEarthworkComparisonForHoistOrSub(completedHoist));
        comparison.setTurbineEarthwork(buildEarthworkComparisonForDevice(completedDevice));

        // 尺寸检测/垂直度检测预留占位
        comparison.setDimensionComparison(new DataOverviewRespDTO.TurbineDimensionComparison());
        comparison.setVerticalityComparison(new DataOverviewRespDTO.TurbineVerticalityComparison());

        return comparison;
    }

    // ==================== 模块6: 升压站对比分析 ====================

    /**
     * 构建升压站对比分析数据
     * <p>
     * 统计升压站建筑物/构筑物的总数量与已完工数量,
     * 以及已完工建筑的土石方设计值 vs 实际值偏差率。
     * 各类建筑明细对比预留占位待后续完善。
     *
     * @param substationList 升压站施工数据列表
     * @return 升压站对比分析对象
     */
    private DataOverviewRespDTO.SubstationComparison buildSubstationComparison(
            List<SubstationConstructionDataPO> substationList) {

        DataOverviewRespDTO.SubstationComparison comparison = new DataOverviewRespDTO.SubstationComparison();

        // 筛选已完工的升压站建筑
        List<SubstationConstructionDataPO> completedList = substationList.stream()
                .filter(d -> d.getConstructionStatus() != null
                        && d.getConstructionStatus() == ConstructionStatusEnum.COMPLETED.getStatus())
                .collect(Collectors.toList());

        comparison.setTotalBuildings(substationList.size());
        comparison.setCompletedBuildings(completedList.size());

        // 土石方对比
        comparison.setEarthwork(buildEarthworkComparisonForHoistOrSub(completedList));

        // 建筑明细对比预留占位
        comparison.setBuildingDetails(new ArrayList<>());

        return comparison;
    }

    // ==================== 对比分析辅助方法 ====================

    /**
     * 构建道路已完工路段的土石方对比结果
     * <p>
     * 汇总已完成路段的:
     * <ul>
     *   <li>设计开挖量 / 设计回填量 (来自 designExcavationVolume / designFillVolume)</li>
     *   <li>实际开挖量 / 实际回填量 (来自 totalExcavationVolume / totalFillVolume)</li>
     *   <li>偏差率 = (实际 - 设计) / 设计 × 100%</li>
     * </ul>
     *
     * @param completedList 已完工道路路段列表
     * @return 土石方对比结果对象
     */
    private DataOverviewRespDTO.EarthworkComparison buildEarthworkComparison(
            List<RoadSectionConstructionDataPO> completedList) {
        BigDecimal designExcavation = completedList.stream()
                .map(RoadSectionConstructionDataPO::getDesignExcavationVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal designFill = completedList.stream()
                .map(RoadSectionConstructionDataPO::getDesignFillVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actualExcavation = completedList.stream()
                .map(RoadSectionConstructionDataPO::getTotalExcavationVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actualFill = completedList.stream()
                .map(RoadSectionConstructionDataPO::getTotalFillVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return buildComparisonResult(designExcavation, designFill, actualExcavation, actualFill);
    }

    /**
     * 构建已完工风机基础的土石方对比结果
     *
     * @param completedList 已完工风机基础列表
     * @return 土石方对比结果对象
     */
    private DataOverviewRespDTO.EarthworkComparison buildEarthworkComparisonForDevice(
            List<DeviceConstructionDataPO> completedList) {
        BigDecimal designExcavation = completedList.stream()
                .map(DeviceConstructionDataPO::getDesignExcavationVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal designFill = completedList.stream()
                .map(DeviceConstructionDataPO::getDesignFillVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actualExcavation = completedList.stream()
                .map(DeviceConstructionDataPO::getTotalExcavationVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actualFill = completedList.stream()
                .map(DeviceConstructionDataPO::getTotalFillVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return buildComparisonResult(designExcavation, designFill, actualExcavation, actualFill);
    }

    /**
     * 构建已完工吊装平台或升压站的土石方对比结果
     * <p>
     * 吊装平台({@link HoistPlatformConstructionDataPO}) 和 升压站({@link SubstationConstructionDataPO})
     * 共用此方法, 因两者继承同一 BaseEntity 且字段名一致。
     *
     * @param completedList 已完工实体列表 (HoistPlatform 或 SubstationConstructionDataPO)
     * @return 土石方对比结果对象
     */
    private DataOverviewRespDTO.EarthworkComparison buildEarthworkComparisonForHoistOrSub(
            List<? extends BaseEntity> completedList) {
        BigDecimal designExcavation = BigDecimal.ZERO;
        BigDecimal designFill = BigDecimal.ZERO;
        BigDecimal actualExcavation = BigDecimal.ZERO;
        BigDecimal actualFill = BigDecimal.ZERO;

        for (BaseEntity entity : completedList) {
            if (entity instanceof HoistPlatformConstructionDataPO po) {
                designExcavation = designExcavation.add(po.getDesignExcavationVolume() != null ? po.getDesignExcavationVolume() : BigDecimal.ZERO);
                designFill = designFill.add(po.getDesignFillVolume() != null ? po.getDesignFillVolume() : BigDecimal.ZERO);
                actualExcavation = actualExcavation.add(po.getTotalExcavationVolume() != null ? po.getTotalExcavationVolume() : BigDecimal.ZERO);
                actualFill = actualFill.add(po.getTotalFillVolume() != null ? po.getTotalFillVolume() : BigDecimal.ZERO);
            } else if (entity instanceof SubstationConstructionDataPO po) {
                designExcavation = designExcavation.add(po.getDesignExcavationVolume() != null ? po.getDesignExcavationVolume() : BigDecimal.ZERO);
                designFill = designFill.add(po.getDesignFillVolume() != null ? po.getDesignFillVolume() : BigDecimal.ZERO);
                actualExcavation = actualExcavation.add(po.getTotalExcavationVolume() != null ? po.getTotalExcavationVolume() : BigDecimal.ZERO);
                actualFill = actualFill.add(po.getTotalFillVolume() != null ? po.getTotalFillVolume() : BigDecimal.ZERO);
            }
        }

        return buildComparisonResult(designExcavation, designFill, actualExcavation, actualFill);
    }

    /**
     * 通用的土石方对比结果组装方法
     * <p>
     * 根据设计量和实际量计算偏差率:
     * <ul>
     *   <li>挖方偏差率 = (实际开挖 - 设计开挖) / 设计开挖 × 100% (负值表示少挖)</li>
     *   <li>填方偏差率 = (实际回填 - 设计回填) / 设计回填 × 100%</li>
     * </ul>
     * 当设计量为0时不计算偏差率 (避免除零异常)
     *
     * @param designExcavation 设计开挖总量
     * @param designFill       设计回填总量
     * @param actualExcavation 实际开挖总量
     * @param actualFill       实际回填总量
     * @return 组装完成的土石方对比结果
     */
    private DataOverviewRespDTO.EarthworkComparison buildComparisonResult(
            BigDecimal designExcavation, BigDecimal designFill,
            BigDecimal actualExcavation, BigDecimal actualFill) {
        DataOverviewRespDTO.EarthworkComparison result = new DataOverviewRespDTO.EarthworkComparison();
        result.setDesignExcavation(designExcavation);
        result.setDesignFill(designFill);
        result.setActualExcavation(actualExcavation);
        result.setActualFill(actualFill);

        // 挖方偏差率 = (实际开挖 - 设计开挖) / 设计开挖 × 100%
        if (designExcavation.compareTo(BigDecimal.ZERO) != 0) {
            result.setExcavationDeviationRate(
                    actualExcavation.subtract(designExcavation)
                            .multiply(HUNDRED)
                            .divide(designExcavation, 2, RoundingMode.HALF_UP));
        }
        // 填方偏差率 = (实际回填 - 设计回填) / 设计回填 × 100%
        if (designFill.compareTo(BigDecimal.ZERO) != 0) {
            result.setFillDeviationRate(
                    actualFill.subtract(designFill)
                            .multiply(HUNDRED)
                            .divide(designFill, 2, RoundingMode.HALF_UP));
        }

        return result;
    }

    // ==================== 通用聚合辅助方法 ====================

    /**
     * 计算施工数据列表的总填方量之和
     * <p>
     * 遍历列表中每个实体的 getTotalFillVolume() 并求和, 自动跳过null值。
     * 支持四种 PO 类型的统一处理。
     *
     * @param list 施工数据列表 (任意一种 PO 类型)
     * @return 总填方量, 列表为空或全null时返回 ZERO
     */
    private BigDecimal sumTotalFill(List<?> list) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Object obj : list) {
            if (obj instanceof RoadSectionConstructionDataPO po) {
                BigDecimal v = po.getTotalFillVolume();
                if (v != null) sum = sum.add(v);
            } else if (obj instanceof DeviceConstructionDataPO po) {
                BigDecimal v = po.getTotalFillVolume();
                if (v != null) sum = sum.add(v);
            } else if (obj instanceof HoistPlatformConstructionDataPO po) {
                BigDecimal v = po.getTotalFillVolume();
                if (v != null) sum = sum.add(v);
            } else if (obj instanceof SubstationConstructionDataPO po) {
                BigDecimal v = po.getTotalFillVolume();
                if (v != null) sum = sum.add(v);
            }
        }
        return sum;
    }

    /**
     * 计算施工数据列表的总挖方量之和
     * <p>
     * 遍历列表中每个实体的 getTotalExcavationVolume() 并求和, 自动跳过null值。
     * 支持四种 PO 类型的统一处理。
     *
     * @param list 施工数据列表 (任意一种 PO 类型)
     * @return 总挖方量, 列表为空或全null时返回 ZERO
     */
    private BigDecimal sumTotalExcavation(List<?> list) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Object obj : list) {
            if (obj instanceof RoadSectionConstructionDataPO po) {
                BigDecimal v = po.getTotalExcavationVolume();
                if (v != null) sum = sum.add(v);
            } else if (obj instanceof DeviceConstructionDataPO po) {
                BigDecimal v = po.getTotalExcavationVolume();
                if (v != null) sum = sum.add(v);
            } else if (obj instanceof HoistPlatformConstructionDataPO po) {
                BigDecimal v = po.getTotalExcavationVolume();
                if (v != null) sum = sum.add(v);
            } else if (obj instanceof SubstationConstructionDataPO po) {
                BigDecimal v = po.getTotalExcavationVolume();
                if (v != null) sum = sum.add(v);
            }
        }
        return sum;
    }
}
