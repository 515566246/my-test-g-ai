package com.green.cloud.ai.service.postReport.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.*;
import com.green.cloud.ai.enums.PostReviewFileEnum;
import com.green.cloud.ai.infrastructure.configuration.PostReportAsyncConfig;
import com.green.cloud.ai.mapper.PostReviewMonthlyPowerGenerationMapper;
import com.green.cloud.ai.service.PostReviewService;
import com.green.cloud.ai.service.postReport.PostReportCurveImageService;
import com.green.cloud.ai.service.postReport.PostReportDeviceProcessDataService;
import com.green.cloud.ai.service.postReport.PostReportProcessService;
import com.green.cloud.ai.service.postReport.support.FullYearTruncator;
import com.green.cloud.ai.service.postReport.support.LinearInterpolator;
import com.green.cloud.ai.service.postReport.support.PowerCurve;
import com.green.cloud.ai.service.postReport.support.WindYearClassifier;
import com.green.cloud.ai.service.postReport.vo.*;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.product.basic.api.device.DeviceApi;
import com.green.cloud.product.basic.api.device.dto.resp.DevicePowerThrustCurveRespDTO;
import com.green.cloud.sx.dto.DevicePointDTO;
import com.green.cloud.sx.dto.SxMesoscaleClimateFileRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 后评价数据处理流程实现。
 */
@Slf4j
@Service
public class PostReportProcessServiceImpl implements PostReportProcessService {

    @Resource
    private PostReviewService postReviewService;
    @Resource
    private PostReviewMonthlyPowerGenerationMapper monthlyPowerGenerationMapper;
    @Override
    public List<PostReviewDeviceScadaData> step1LoadScadaData(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        PostReview postReview = postReviewService.getById(postReviewId);
        if (postReview == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewId);
        }

        log.info("[后评价-第一步] 开始加载SCADA时序数据, postReviewId={}, 机型编码={}",
                postReviewId, postReview.getDeviceCode());

        List<Object> rawList = postReviewService.listFileDataByType(
                postReviewId, PostReviewFileEnum.DEVICE_SCADA_WIND_SPEED_POWER_DATA.getCode());

        List<PostReviewDeviceScadaData> dataList = rawList == null ? new ArrayList<>()
                : rawList.stream()
                    .filter(PostReviewDeviceScadaData.class::isInstance)
                    .map(PostReviewDeviceScadaData.class::cast)
                    .collect(Collectors.toList());

        logSummary(postReviewId, dataList);

        log.info("[后评价-第一步] 加载完成, postReviewId={}, 总条数={}", postReviewId, dataList.size());
        return dataList;
    }

    /**
     * 以日志形式留痕：总条数、风机数、时间范围、每台风机条数、样例数据。
     * 后续若需要落表，在此处补充过程数据写入即可，方法对外契约不变。
     */
    private void logSummary(Long postReviewId, List<PostReviewDeviceScadaData> dataList) {
        if (CollUtil.isEmpty(dataList)) {
            log.warn("[后评价-第一步] 未加载到SCADA数据, postReviewId={}", postReviewId);
            return;
        }

        // 1. 按风机编号分组统计条数（保持原顺序）
        Map<String, Long> countByDevice = dataList.stream()
                .map(PostReviewDeviceScadaData::getDeviceCode)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.groupingBy(code -> code, LinkedHashMap::new, Collectors.counting()));
        long deviceCount = countByDevice.size();

        // 2. 时间范围
        LocalDateTime minTime = dataList.stream()
                .map(PostReviewDeviceScadaData::getDataTime)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
        LocalDateTime maxTime = dataList.stream()
                .map(PostReviewDeviceScadaData::getDataTime)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);

        log.info("[后评价-第一步] 数据摘要: postReviewId={}, 总条数={}, 风机数={}, 时间范围=[{}, {}]",
                postReviewId, dataList.size(), deviceCount, minTime, maxTime);
        log.info("[后评价-第一步] 各风机条数: postReviewId={}, detail={}", postReviewId, countByDevice);

        // 3. 样例数据，便于人工核对列顺序与格式
        int sampleSize = Math.min(3, dataList.size());
        for (int i = 0; i < sampleSize; i++) {
            PostReviewDeviceScadaData d = dataList.get(i);
            log.info("[后评价-第一步] 样例[{}]: deviceCode={}, deviceType={}, dataTime={}, avgWindSpeed={}, avgGridActivePower={}",
                    i, d.getDeviceCode(), d.getDeviceType(), d.getDataTime(),
                    d.getAvgWindSpeed(), d.getAvgGridActivePower());
        }
    }

    @Resource
    private DeviceApi deviceApi;

@Override
public List<PostReviewDeviceScadaData> step2TruncateAndClean(Long postReviewId) {
    if (postReviewId == null) {
        throw new ServiceException(400, "后评价ID不能为空");
    }
    List<PostReviewDeviceScadaData> raw = loadRaw(postReviewId);
    if (CollUtil.isEmpty(raw)) {
        log.warn("[后评价-第二步] 原始数据为空, postReviewId={}", postReviewId);
        return new ArrayList<>();
    }

    // 全场统一完整年：以 post_review_monthly_power_generation.stat_month 月度范围计算
    FullYearTruncator.Range range = resolveFullYearRange(postReviewId);
    if (range == null) {
        log.warn("[后评价-第二步] 无法确定全场完整年区间, postReviewId={}", postReviewId);
        return new ArrayList<>();
    }
    log.info("[后评价-第二步] 全场统一完整年={}, postReviewId={}", range, postReviewId);

    // 按风机分组，每台风机共用同一完整年区间
    Map<String, List<PostReviewDeviceScadaData>> byDevice = raw.stream()
            .filter(d -> StrUtil.isNotBlank(d.getDeviceCode()))
            .filter(d -> d.getPostReviewDeviceId() != null)
            .collect(Collectors.groupingBy(PostReviewDeviceScadaData::getDeviceCode,
                    LinkedHashMap::new, Collectors.toList()));

    List<PostReviewDeviceScadaData> result = new ArrayList<>();
    for (Map.Entry<String, List<PostReviewDeviceScadaData>> entry : byDevice.entrySet()) {
        String deviceCode = entry.getKey();
        List<PostReviewDeviceScadaData> deviceRaw = entry.getValue();
        Long deviceId = deviceRaw.get(0).getPostReviewDeviceId();

        List<PostReviewDeviceScadaData> deviceCleaned = deviceRaw.stream()
                .filter(d -> range.contains(d.getDataTime()))
                .filter(d -> isPositive(d.getAvgWindSpeed()))
                .filter(d -> isPositive(d.getAvgGridActivePower()))
                .sorted(Comparator.comparing(PostReviewDeviceScadaData::getDataTime))
                .collect(Collectors.toList());
        if (deviceCleaned.isEmpty()) {
            log.warn("[后评价-第二步] 风机完整年内无有效数据, deviceCode={}, 区间={}", deviceCode, range);
            continue;
        }

        // 注册过程数据
        PostReportDeviceProcessData record = processDataService.registerIfAbsent(
                postReviewId, deviceId, deviceCode, deviceRaw.get(0).getDeviceType(), null);

        // 统计间隔
        List<LocalDateTime> times = deviceCleaned.stream()
                .map(PostReviewDeviceScadaData::getDataTime)
                .filter(Objects::nonNull).sorted().collect(Collectors.toList());
        int intervalMinutes = detectIntervalMinutesFromTimes(times);
        int intervalCount = (intervalMinutes > 0 && 60 % intervalMinutes == 0)
                ? 60 / intervalMinutes : 0;

        // 完整年平均风速
        BigDecimal avgWindSpeed = average(deviceCleaned.stream()
                .map(PostReviewDeviceScadaData::getAvgWindSpeed).collect(Collectors.toList()));

        // 保存到表
        processDataService.saveScadaStat(record.getId(),
                range.getStart().atStartOfDay(), range.getEnd().atTime(23, 59, 59),
                deviceCleaned.size(), avgWindSpeed, intervalMinutes, intervalCount);

        log.info("[后评价-第二步] 风机处理完成: deviceCode={}, 原始条数={}, 保留条数={}, 区间={}, 间隔={}分钟, 间隔数={}, 均速={}",
                deviceCode, deviceRaw.size(), deviceCleaned.size(), range,
                intervalMinutes, intervalCount, avgWindSpeed);

        result.addAll(deviceCleaned);
    }
    log.info("[后评价-第二步] 截取清洗完成: postReviewId={}, 原始条数={}, 保留条数={}, 风机数={}",
            postReviewId, raw.size(), result.size(), byDevice.size());
    return result;
}

    @Override
    public PowerCurve step3LoadDeviceCurve(Long postReviewId) {
        PowerCurve curve = fetchCurve(postReviewId);
        if (curve == null || curve.isEmpty()) {
            return curve;
        }
        PostReview postReview = postReviewService.getById(postReviewId);
        String modelCode = postReview.getDeviceCode();
        for (PostReportDeviceProcessData record : processDataService.listByReview(postReviewId)) {
            processDataService.saveCurveInfo(record.getId(), modelCode, curve.size());
        }
        log.info("[后评价-第三步] 功率曲线信息回写: postReviewId={}, 机型={}, 点数={}",
                postReviewId, modelCode, curve.size());
        return curve;
    }

    @Override
    public List<PostReportScadaCalcRow> step6CalculateColumns(Long postReviewId) {
        List<PostReviewDeviceScadaData> cleaned = step2TruncateAndClean(postReviewId);
        if (CollUtil.isEmpty(cleaned)) {
            log.warn("[后评价-第六步] 清洗后数据为空, postReviewId={}", postReviewId);
            return new ArrayList<>();
        }
        PowerCurve curve = fetchCurve(postReviewId);
        if (curve == null || curve.isEmpty()) {
            throw new ServiceException(400, "机型功率曲线为空，无法计算理论功率");
        }

        // 修正系数从过程表读；若尚未计算则触发 step5
        Map<String, BigDecimal> correctRatioByDevice = readCorrectRatioFromTable(postReviewId);
        if (correctRatioByDevice.isEmpty()) {
            try {
                for (PostReportMesoscaleAnalysis analysis : step5AnalyzeMesoscale(postReviewId)) {
                    if (analysis.getDeviceCode() != null && analysis.getCorrectRatio() != null) {
                        correctRatioByDevice.put(analysis.getDeviceCode(), analysis.getCorrectRatio());
                    }
                }
            } catch (Exception e) {
                log.warn("[后评价-第六步] 获取修正系数失败，全部回退为1, postReviewId={}, err={}",
                        postReviewId, e.getMessage());
            }
        }
        log.info("[后评价-第六步] 各风机修正系数={}", correctRatioByDevice);

        Map<String, List<PostReviewDeviceScadaData>> byDevice = cleaned.stream()
                .collect(Collectors.groupingBy(PostReviewDeviceScadaData::getDeviceCode,
                        LinkedHashMap::new, Collectors.toList()));

        List<PostReportScadaCalcRow> allRows = new ArrayList<>();
        for (Map.Entry<String, List<PostReviewDeviceScadaData>> entry : byDevice.entrySet()) {
            String deviceCode = entry.getKey();
            List<PostReviewDeviceScadaData> deviceData = entry.getValue();
            BigDecimal correctRatio = correctRatioByDevice.getOrDefault(deviceCode, BigDecimal.ONE);

            Map<BigDecimal, BigDecimal> measured = buildMeasuredCurveFromScada(deviceData);
            List<BigDecimal> mSpeeds = new ArrayList<>(measured.keySet());
            List<BigDecimal> mPowers = new ArrayList<>();
            for (BigDecimal s : mSpeeds) {
                mPowers.add(measured.get(s));
            }

            for (PostReviewDeviceScadaData d : deviceData) {
                PostReportScadaCalcRow row = new PostReportScadaCalcRow()
                        .setDeviceCode(d.getDeviceCode())
                        .setDeviceType(d.getDeviceType())
                        .setDataTime(d.getDataTime())
                        .setAvgWindSpeed(d.getAvgWindSpeed())
                        .setAvgGridActivePower(d.getAvgGridActivePower());
                row.setTheoryPower(curve.interpolate(d.getAvgWindSpeed()));
                row.setCorrectedWindSpeed(d.getAvgWindSpeed().multiply(correctRatio));
                if (mSpeeds.isEmpty()) {
                    row.setCorrectedPower(row.getTheoryPower());
                } else {
                    row.setCorrectedPower(LinearInterpolator.interpolate(mSpeeds, mPowers, row.getCorrectedWindSpeed()));
                }
                allRows.add(row);
            }
            log.info("[后评价-第六步] 风机计算: deviceCode={}, 行数={}, 修正系数={}",
                    deviceCode, deviceData.size(), correctRatio);
        }
        log.info("[后评价-第六步] 计算完成: postReviewId={}, 行数={}, 风机数={}",
                postReviewId, allRows.size(), byDevice.size());
        return allRows;
    }

    @Override
    public List<PostReportDeviceStat> step7CalculateGenerationStat(Long postReviewId) {
        List<PostReportScadaCalcRow> rows = step6CalculateColumns(postReviewId);
        if (CollUtil.isEmpty(rows)) {
            return new ArrayList<>();
        }
        Map<String, List<PostReportScadaCalcRow>> byDevice = rows.stream()
                .collect(Collectors.groupingBy(PostReportScadaCalcRow::getDeviceCode,
                        LinkedHashMap::new, Collectors.toList()));
        Map<String, PostReportDeviceProcessData> recordByDevice = mapRecordByDeviceCode(postReviewId);

        List<PostReportDeviceStat> result = new ArrayList<>();
        for (Map.Entry<String, List<PostReportScadaCalcRow>> entry : byDevice.entrySet()) {
            String deviceCode = entry.getKey();
            List<PostReportScadaCalcRow> deviceRows = entry.getValue();

            int intervalMinutes = detectIntervalMinutes(deviceRows);
            if (intervalMinutes <= 0 || 60 % intervalMinutes != 0) {
                throw new ServiceException(400, "无法识别SCADA间隔时长(分钟): " + intervalMinutes);
            }
            int intervalCount = 60 / intervalMinutes;

            BigDecimal avgWindSpeed = average(
                    deviceRows.stream().map(PostReportScadaCalcRow::getAvgWindSpeed).collect(Collectors.toList()));
            BigDecimal theorySum = sum(
                    deviceRows.stream().map(PostReportScadaCalcRow::getTheoryPower).collect(Collectors.toList()));
            BigDecimal correctedSum = sum(
                    deviceRows.stream().map(PostReportScadaCalcRow::getCorrectedPower).collect(Collectors.toList()));

            BigDecimal guaranteed = theorySum
                    .divide(BigDecimal.valueOf(intervalCount), 4, RoundingMode.HALF_UP)
                    .divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP);
            BigDecimal converted = correctedSum
                    .divide(BigDecimal.valueOf(intervalCount), 4, RoundingMode.HALF_UP)
                    .divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP);
            BigDecimal k = BigDecimal.ZERO;
            if (guaranteed.compareTo(BigDecimal.ZERO) > 0) {
                k = converted.multiply(BigDecimal.valueOf(100))
                        .divide(guaranteed, 4, RoundingMode.HALF_UP);
            }

            result.add(new PostReportDeviceStat()
                    .setDeviceCode(deviceCode)
                    .setIntervalMinutes(intervalMinutes)
                    .setIntervalCount(intervalCount)
                    .setAvgWindSpeed(avgWindSpeed)
                    .setGuaranteedGeneration(guaranteed)
                    .setConvertedGeneration(converted)
                    .setKRatio(k));

            PostReportDeviceProcessData record = recordByDevice.get(deviceCode);
            if (record != null) {
                processDataService.saveGenerationStat(record.getId(),
                        theorySum, correctedSum, guaranteed, converted, k);
            }

            log.info("[后评价-第七步] 风机统计: deviceCode={}, 间隔={}分钟, 间隔数={}, 年均风速={}, 理论功率累加={}, 修正功率累加={}, 保证发电量={}MWh, 折算发电量={}MWh, K={}%",
                    deviceCode, intervalMinutes, intervalCount, avgWindSpeed,
                    theorySum, correctedSum, guaranteed, converted, k);
        }
        return result;
    }

    @Override
    public List<PostReportCurveRow> step8BuildCurveTable(Long postReviewId) {
        List<PostReportScadaCalcRow> rows = step6CalculateColumns(postReviewId);
        if (CollUtil.isEmpty(rows)) {
            return new ArrayList<>();
        }
        PowerCurve curve = fetchCurve(postReviewId);
        if (curve == null || curve.isEmpty()) {
            throw new ServiceException(400, "机型功率曲线为空，无法生成曲线表格");
        }
        Map<String, List<PostReportScadaCalcRow>> byDevice = rows.stream()
                .collect(Collectors.groupingBy(PostReportScadaCalcRow::getDeviceCode,
                        LinkedHashMap::new, Collectors.toList()));
        Map<String, PostReportDeviceProcessData> recordByDevice = mapRecordByDeviceCode(postReviewId);

        List<PostReportCurveRow> result = new ArrayList<>();
        List<BigDecimal> curveSpeeds = curve.getSpeeds();
        List<BigDecimal> curvePowers = curve.getPowers();

        for (Map.Entry<String, List<PostReportScadaCalcRow>> entry : byDevice.entrySet()) {
            String deviceCode = entry.getKey();
            List<PostReportScadaCalcRow> deviceRows = entry.getValue();
            Map<BigDecimal, BigDecimal> measured = buildMeasuredCurveFromCalcRows(deviceRows);
            List<BigDecimal> mSpeeds = new ArrayList<>(measured.keySet());
            List<BigDecimal> mPowers = new ArrayList<>();
            for (BigDecimal s : mSpeeds) {
                mPowers.add(measured.get(s));
            }

            List<PostReportCurveRow> deviceCurveRows = new ArrayList<>();
            for (int i = 0; i < curveSpeeds.size(); i++) {
                BigDecimal hubSpeed = curveSpeeds.get(i);
                deviceCurveRows.add(new PostReportCurveRow()
                        .setDeviceCode(deviceCode)
                        .setSeq(i + 1)
                        .setHubWindSpeed(hubSpeed)
                        .setTheoryPower(curvePowers.get(i))
                        .setMeasuredPower(mSpeeds.isEmpty() ? null
                                : LinearInterpolator.interpolate(mSpeeds, mPowers, hubSpeed))
                        .setDataCount(countInRange(deviceRows, curveSpeeds, i)));
            }
            deviceCurveRows.add(new PostReportCurveRow()
                    .setDeviceCode(deviceCode)
                    .setSeq(curveSpeeds.size() + 1)
                    .setDataCount(countAbove(deviceRows, curveSpeeds)));

            result.addAll(deviceCurveRows);

            PostReportDeviceProcessData record = recordByDevice.get(deviceCode);
            if (record != null) {
                processDataService.saveCurveTable(record.getId(), JsonUtils.toJsonString(deviceCurveRows));
            }
        }
        log.info("[后评价-第八步] 曲线表格生成: postReviewId={}, 风机数={}, 总行数={}",
                postReviewId, byDevice.size(), result.size());
        return result;
    }

    /**
     * 加载原始 SCADA 数据，不打摘要日志（供内部调用避免重复）。
     */
    private List<PostReviewDeviceScadaData> loadRaw(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        PostReview postReview = postReviewService.getById(postReviewId);
        if (postReview == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewId);
        }
        List<Object> rawList = postReviewService.listFileDataByType(
                postReviewId, PostReviewFileEnum.DEVICE_SCADA_WIND_SPEED_POWER_DATA.getCode());
        if (rawList == null) {
            return new ArrayList<>();
        }
        return rawList.stream()
                .filter(PostReviewDeviceScadaData.class::isInstance)
                .map(PostReviewDeviceScadaData.class::cast)
                .collect(Collectors.toList());
    }

    /**
     * 从机型编码获取功率曲线。
     */
    private PowerCurve fetchCurve(Long postReviewId) {
        PostReview postReview = postReviewService.getById(postReviewId);
        if (postReview == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewId);
        }
        String deviceCode = postReview.getDeviceCode();
        if (StrUtil.isBlank(deviceCode)) {
            throw new ServiceException(400, "后评价未配置机型编号: " + postReviewId);
        }
        DevicePowerThrustCurveRespDTO resp = deviceApi.getCurveByCode(deviceCode).getCheckedData();
        if (resp == null || CollUtil.isEmpty(resp.getCurveDetail())) {
            throw new ServiceException(400, "机型功率曲线为空: " + deviceCode);
        }
        List<BigDecimal> speeds = new ArrayList<>();
        List<BigDecimal> powers = new ArrayList<>();
        for (DevicePowerThrustCurveRespDTO.CurveDetailRespDTO detail : resp.getCurveDetail()) {
            speeds.add(detail.getWs());
            powers.add(detail.getVal());
        }
        PowerCurve curve = PowerCurve.of(speeds, powers);
        log.info("[后评价-第三步] 功率曲线加载: postReviewId={}, 机型={}, 点数={}",
                postReviewId, deviceCode, curve.size());
        return curve;
    }

    /**
     * 从 SCADA 原始数据构建实测曲线：相同风速取平均功率，按风速升序。
     */
    private Map<BigDecimal, BigDecimal> buildMeasuredCurveFromScada(List<PostReviewDeviceScadaData> data) {
        Map<BigDecimal, List<BigDecimal>> grouped = new TreeMap<>();
        for (PostReviewDeviceScadaData d : data) {
            if (d.getAvgWindSpeed() == null || d.getAvgGridActivePower() == null) {
                continue;
            }
            grouped.computeIfAbsent(d.getAvgWindSpeed(), k -> new ArrayList<>()).add(d.getAvgGridActivePower());
        }
        return aggregateAverage(grouped);
    }

    /**
     * 从计算行构建实测曲线：与 buildMeasuredCurveFromScada 等价，入参形态不同。
     */
    private Map<BigDecimal, BigDecimal> buildMeasuredCurveFromCalcRows(List<PostReportScadaCalcRow> rows) {
        Map<BigDecimal, List<BigDecimal>> grouped = new TreeMap<>();
        for (PostReportScadaCalcRow r : rows) {
            if (r.getAvgWindSpeed() == null || r.getAvgGridActivePower() == null) {
                continue;
            }
            grouped.computeIfAbsent(r.getAvgWindSpeed(), k -> new ArrayList<>()).add(r.getAvgGridActivePower());
        }
        return aggregateAverage(grouped);
    }

    private Map<BigDecimal, BigDecimal> aggregateAverage(Map<BigDecimal, List<BigDecimal>> grouped) {
        Map<BigDecimal, BigDecimal> curve = new TreeMap<>();
        grouped.forEach((speed, powers) -> {
            BigDecimal sum = powers.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avg = sum.divide(BigDecimal.valueOf(powers.size()), 6, RoundingMode.HALF_UP);
            curve.put(speed, avg);
        });
        return curve;
    }

    /**
     * 统计某档区间内的数据个数。
     * <p>index=0: 风速 ≤ curveSpeeds[0]；index>0: curveSpeeds[index-1] < 风速 ≤ curveSpeeds[index]。
     */
    private int countInRange(List<PostReportScadaCalcRow> rows, List<BigDecimal> curveSpeeds, int index) {
        BigDecimal lower = index == 0 ? null : curveSpeeds.get(index - 1);
        BigDecimal upper = curveSpeeds.get(index);
        int count = 0;
        for (PostReportScadaCalcRow row : rows) {
            BigDecimal s = row.getAvgWindSpeed();
            if (s == null) {
                continue;
            }
            boolean aboveLower = lower == null || s.compareTo(lower) > 0;
            if (aboveLower && s.compareTo(upper) <= 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * 统计风速 > 最大曲线风速的数据个数。
     */
    private int countAbove(List<PostReportScadaCalcRow> rows, List<BigDecimal> curveSpeeds) {
        BigDecimal last = curveSpeeds.get(curveSpeeds.size() - 1);
        int count = 0;
        for (PostReportScadaCalcRow row : rows) {
            BigDecimal s = row.getAvgWindSpeed();
            if (s != null && s.compareTo(last) > 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * 识别 SCADA 间隔时长（分钟）：相邻时间差取众数。
     */
    private int detectIntervalMinutes(List<PostReportScadaCalcRow> rows) {
        List<LocalDateTime> times = rows.stream()
                .map(PostReportScadaCalcRow::getDataTime)
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.toList());
        if (times.size() < 2) {
            return 0;
        }
        Map<Long, Long> diffCount = new HashMap<>();
        for (int i = 1; i < times.size(); i++) {
            long minutes = Duration.between(times.get(i - 1), times.get(i)).toMinutes();
            if (minutes > 0) {
                diffCount.merge(minutes, 1L, Long::sum);
            }
        }
        if (diffCount.isEmpty()) {
            return 0;
        }
        return diffCount.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .map(e -> e.getKey().intValue())
                .orElse(0);
    }

    private boolean isPositive(BigDecimal v) {
        return v != null && v.compareTo(BigDecimal.ZERO) > 0;
    }

    private BigDecimal sum(List<BigDecimal> values) {
        return values.stream().filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal average(List<BigDecimal> values) {
        List<BigDecimal> nonNull = values.stream().filter(Objects::nonNull).collect(Collectors.toList());
        if (nonNull.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal s = nonNull.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return s.divide(BigDecimal.valueOf(nonNull.size()), 4, RoundingMode.HALF_UP);
    }

    @Resource
    private ReportSxResultApi reportSxResultApi;

    @Resource
    private RestTemplate restTemplate;

    @Override
    public PostReportMesoscaleFile step4GenerateMesoscaleFile(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        PostReview postReview = postReviewService.getById(postReviewId);
        if (postReview == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewId);
        }

        // 1. 已成功生成过，直接复用
        PostReportDeviceProcessData exist = processDataService.getSuccessMesoscale(postReviewId);
        if (exist != null) {
            log.info("[后评价-第四步] 复用已生成的中尺度文件, postReviewId={}, objectKey={}",
                    postReviewId, exist.getMesoObjectKey());
            return toMesoscaleFile(exist);
        }

        // 2. 抢占生成锁
        boolean locked = processDataService.tryLockMesoscale(postReviewId, null);
        if (!locked) {
            // 可能是并发下已被他人抢占；再查一次
            PostReportDeviceProcessData again = processDataService.getSuccessMesoscale(postReviewId);
            if (again != null) {
                log.info("[后评价-第四步] 抢占失败但已存在成功结果, postReviewId={}", postReviewId);
                return toMesoscaleFile(again);
            }
            throw new ServiceException(409, "中尺度文件正在生成中，请稍后重试");
        }

        // 3. 调用接口
        try {
            PostReportMesoscaleFile file = doGenerateMesoscale(postReviewId);

            // 4. 回写成功
            PostReportDeviceProcessData snapshot = new PostReportDeviceProcessData()
                    .setMesoReqPointsJson(file.getReqPointsJson())
                    .setMesoReqPointCount(file.getReqPointCount())
                    .setMesoLongitude(file.getMesoLongitude() == null ? null : BigDecimal.valueOf(file.getMesoLongitude()))
                    .setMesoLatitude(file.getMesoLatitude() == null ? null : BigDecimal.valueOf(file.getMesoLatitude()))
                    .setMesoObjectKey(file.getObjectKey())
                    .setMesoPublicObjectKey(file.getPublicObjectKey())
                    .setMesoType(file.getType());
            processDataService.saveMesoscaleSuccess(postReviewId, snapshot);
            return file;
        } catch (Exception e) {
            processDataService.saveMesoscaleFailure(postReviewId, e.getMessage());
            throw e;
        }
    }

@Override
public List<PostReportMesoscaleAnalysis> step5AnalyzeMesoscale(Long postReviewId) {
    if (postReviewId == null) {
        throw new ServiceException(400, "后评价ID不能为空");
    }

    // 1. 确保中尺度文件已生成
    PostReportMesoscaleFile file = step4GenerateMesoscaleFile(postReviewId);
    PostReportDeviceProcessData meso = processDataService.getSuccessMesoscale(postReviewId);

    // 2. 解析中尺度文件获取完整时间序列（必须解析，因为不同风机需要截取不同同期数据）
    String content = downloadMesoscaleContent(file);
    ParsedMesoscale parsed = parseMesoscaleContent(content);
    if (parsed.timeList.isEmpty()) {
        throw new ServiceException(500, "中尺度文件无有效数据: " + file.getObjectKey());
    }

    LocalDateTime originStart = parsed.timeList.get(0);
    LocalDateTime originEnd = parsed.timeList.get(parsed.timeList.size() - 1);
    LocalDateTime sliceStart = originEnd.minusYears(20);
    LocalDateTime sliceEnd = originEnd;

    // 3. 计算/获取 20 年平均风速
    BigDecimal avg20y = meso == null ? null : meso.getMesoAvgWindSpeed20y();
    if (avg20y == null) {
        List<BigDecimal> speeds20y = new ArrayList<>();
        for (int i = 0; i < parsed.timeList.size(); i++) {
            LocalDateTime t = parsed.timeList.get(i);
            BigDecimal s = parsed.speedList.get(i);
            if (s != null && !t.isBefore(sliceStart) && !t.isAfter(sliceEnd)) {
                speeds20y.add(s);
            }
        }
        if (speeds20y.isEmpty()) {
            throw new ServiceException(500, "中尺度文件近20年无有效数据: " + file.getObjectKey());
        }
        avg20y = average(speeds20y);
        processDataService.saveMesoscaleAnalysis(postReviewId, avg20y,
                originStart, originEnd, sliceStart, sliceEnd, parsed.timeList.size());
        log.info("[后评价-第五步] 首次解析中尺度文件, 20年区间=[{}, {}], avg20y={}", sliceStart, sliceEnd, avg20y);
    } else {
        log.info("[后评价-第五步] 复用表内中尺度分析结果, avg20y={}, 20年区间=[{}, {}]", avg20y, sliceStart, sliceEnd);
    }

    // 3.5 新增：生成 20 年逐年风速均值 JSON（以全场统一完整年的月份模式为基准）
    FullYearTruncator.Range fullYearRange = resolveFullYearRange(postReviewId);
    String yearly20yJson = null;
    if (fullYearRange != null) {
        yearly20yJson = build20yYearlyWindSpeedJson(parsed, fullYearRange);
        log.info("[后评价-第五步] 20年逐年风速JSON生成, postReviewId={}, 完整年={}, jsonSize={}",
                postReviewId, fullYearRange, yearly20yJson.length());
    } else {
        log.warn("[后评价-第五步] 无法确定全场完整年区间，跳过20年逐年JSON生成, postReviewId={}", postReviewId);
    }

    // 4. 每台风机计算
    List<PostReportDeviceProcessData> records = processDataService.listByReview(postReviewId);
    if (CollUtil.isEmpty(records)) {
        log.warn("[后评价-第五步] 过程数据表无记录, postReviewId={}", postReviewId);
        return new ArrayList<>();
    }

    List<PostReportMesoscaleAnalysis> results = new ArrayList<>();
    int index = 0;
    for (PostReportDeviceProcessData record : records) {
        index++;
        LocalDateTime scadaStart = record.getScadaYearStart();
        LocalDateTime scadaEnd = record.getScadaYearEnd();

        if (scadaStart == null || scadaEnd == null) {
            log.warn("[后评价-第五步] deviceCode={} 的SCADA起止时间为空，跳过", record.getDeviceCode());
            continue;
        }

        // 4.1 强制按天对齐（起点为当天00:00:00，终点为当天23:59:59）
        LocalDateTime alignedStart = scadaStart.toLocalDate().atStartOfDay();
        LocalDateTime alignedEnd = scadaEnd.toLocalDate().atTime(23, 59, 59);

        // 4.2 截取中尺度同期数据，计算同期平均风速
        List<BigDecimal> samePeriodSpeeds = new ArrayList<>();
        for (int i = 0; i < parsed.timeList.size(); i++) {
            LocalDateTime t = parsed.timeList.get(i);
            BigDecimal s = parsed.speedList.get(i);
            if (s != null && !t.isBefore(alignedStart) && !t.isAfter(alignedEnd)) {
                samePeriodSpeeds.add(s);
            }
        }

        if (samePeriodSpeeds.isEmpty()) {
            log.warn("[后评价-第五步] deviceCode={} 在同期中尺度文件中无有效数据，跳过", record.getDeviceCode());
            continue;
        }
        BigDecimal samePeriodMesoscaleAvg = average(samePeriodSpeeds);

        // 4.3 计算偏差与修正系数
        BigDecimal deviation = avg20y.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : samePeriodMesoscaleAvg.subtract(avg20y).divide(avg20y, 6, RoundingMode.HALF_UP);

        Pair<String, String> windYear = WindYearClassifier.classify(deviation);

        BigDecimal correctRatio;
        if (WindYearClassifier.FLAT.equals(windYear.getLeft())) {
            correctRatio = BigDecimal.ONE;
        } else {
            correctRatio = avg20y.divide(samePeriodMesoscaleAvg, 6, RoundingMode.HALF_UP);
        }

        // 4.4 落表
        processDataService.saveWindYear(record.getId(), avg20y, samePeriodMesoscaleAvg, deviation,
                windYear.getLeft(), windYear.getRight(), correctRatio);

        // 4.5 组装返回结果
        results.add(new PostReportMesoscaleAnalysis()
                .setDeviceCode(record.getDeviceCode())
                .setYearStart(alignedStart)
                .setYearEnd(alignedEnd)
                .setOriginStartTime(originStart)
                .setOriginEndTime(originEnd)
                .setSliceStart(sliceStart)
                .setSliceEnd(sliceEnd)
                .setAvgWindSpeed20y(avg20y)
                .setScadaAvgWindSpeed(record.getScadaAvgWindSpeed())
                .setMesoscaleSamePeriodAvgWindSpeed(samePeriodMesoscaleAvg)
                .setDeviationRatio(deviation)
                .setWindYearType(windYear.getLeft())
                .setWindYearDesc(windYear.getRight())
                .setCorrectRatio(correctRatio)
                .setDataPointCount(parsed.timeList.size()));

        log.info("[后评价-第五步] 分析完成 ({}/{}) deviceCode={}, SCADA均速={}, 中尺度20年均速={}, 中尺度同期均速={}, 偏差={}, 风年={}, 修正系数={}",
                index, records.size(), record.getDeviceCode(), record.getScadaAvgWindSpeed(),
                avg20y, samePeriodMesoscaleAvg, deviation, windYear.getLeft(), correctRatio);
    }

    // 5. 新增：20 年逐年风速 JSON 落库（每台风机一行，全场一份）
    if (yearly20yJson != null) {
        for (PostReportDeviceProcessData record : records) {
            processDataService.saveMesoscale20yYearlyJson(record.getId(), yearly20yJson);
        }
        log.info("[后评价-第五步] 20年逐年风速JSON落库完成, postReviewId={}, 风机数={}",
                postReviewId, records.size());
    }

    log.info("[后评价-第五步] 全部完成, postReviewId={}, 风机数={}", postReviewId, results.size());
    return results;
}

    /**
     * 分析单台风机的中尺度文件。
     */
    private PostReportMesoscaleAnalysis buildDeviceAnalysis(PostReportMesoscaleFile file,
                                                            DeviceScadaStat stat,
                                                            LocalDateTime originStart,
                                                            LocalDateTime originEnd,
                                                            LocalDateTime sliceStart,
                                                            LocalDateTime sliceEnd,
                                                            BigDecimal avg20y,
                                                            int mesoscaleDataPointCount) {
        BigDecimal scadaAvg = stat.avgWindSpeed;

        // 偏差比例
        BigDecimal deviation = BigDecimal.ZERO;
        if (avg20y.compareTo(BigDecimal.ZERO) != 0) {
            deviation = scadaAvg.subtract(avg20y).divide(avg20y, 6, RoundingMode.HALF_UP);
        }
        Pair<String, String> windYear = WindYearClassifier.classify(deviation);

        // 修正系数：平风年为1；否则 avg20y / scadaAvg_i
        BigDecimal correctRatio;
        if (WindYearClassifier.FLAT.equals(windYear.getLeft())) {
            correctRatio = BigDecimal.ONE;
        } else if (scadaAvg.compareTo(BigDecimal.ZERO) == 0) {
            log.warn("[后评价-第五步] deviceCode={} 的SCADA完整年均速为0，修正系数回退为1", stat.deviceCode);
            correctRatio = BigDecimal.ONE;
        } else {
            correctRatio = avg20y.divide(scadaAvg, 6, RoundingMode.HALF_UP);
        }

        return new PostReportMesoscaleAnalysis()
                .setDeviceCode(stat.deviceCode)
                .setYearStart(stat.range.getStart().atStartOfDay())
                .setYearEnd(stat.range.getEnd().atTime(23, 59, 59))
                .setOriginStartTime(originStart)
                .setOriginEndTime(originEnd)
                .setSliceStart(sliceStart)
                .setSliceEnd(sliceEnd)
                .setAvgWindSpeed20y(avg20y)
                .setScadaAvgWindSpeed(scadaAvg)
                .setDeviationRatio(deviation)
                .setWindYearType(windYear.getLeft())
                .setWindYearDesc(windYear.getRight())
                .setCorrectRatio(correctRatio)
                .setDataPointCount(mesoscaleDataPointCount);
    }

    /**
     * 下载中尺度文件内容，优先 publicObjectKey，退化到 objectKey 临时地址。
     */
    private String downloadMesoscaleContent(PostReportMesoscaleFile file) {
        String url = file.getPublicObjectKey();
        if (StrUtil.isBlank(url) && StrUtil.isNotBlank(file.getObjectKey())) {
            url = file.getObjectKey();
        }
        if (StrUtil.isBlank(url)) {
            throw new ServiceException(400, "中尺度文件地址为空 deviceCode=" + file.getDeviceCode());
        }
        try {
            String content = restTemplate.getForObject(url, String.class);
            if (StrUtil.isBlank(content)) {
                throw new ServiceException(500, "中尺度文件下载为空 deviceCode=" + file.getDeviceCode());
            }
            log.info("[后评价-第五步] 下载中尺度文件成功 deviceCode={}, 大小={}字符", file.getDeviceCode(), content.length());
            return content;
        } catch (Exception e) {
            throw new ServiceException(500, "中尺度文件下载失败 deviceCode=" + file.getDeviceCode() + ": " + e.getMessage());
        }
    }

    /**
     * 解析中尺度文件：7 行元数据 + 表头 + CSV 数据行。
     * 数据行格式：{@code 1995-01-01T00:00:00,5.10109,342.46890,...}
     */
    private ParsedMesoscale parseMesoscaleContent(String content) {
        List<LocalDateTime> timeList = new ArrayList<>();
        List<BigDecimal> speedList = new ArrayList<>();
        boolean headerFound = false;
        for (String rawLine : content.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("Date/time")) {
                headerFound = true;
                continue;
            }
            if (!headerFound) {
                continue;
            }
            int comma = line.indexOf(',');
            if (comma <= 0) {
                continue;
            }
            String timeText = line.substring(0, comma).trim();
            String speedText = line.substring(comma + 1, line.indexOf(',', comma + 1) > 0
                    ? line.indexOf(',', comma + 1) : line.length()).trim();
            try {
                LocalDateTime t = LocalDateTime.parse(timeText);
                BigDecimal speed = new BigDecimal(speedText);
                timeList.add(t);
                speedList.add(speed);
            } catch (Exception ignored) {
                // 单行解析失败跳过
            }
        }
        return new ParsedMesoscale(timeList, speedList);
    }

    /**
     * 从原始 SCADA 数据确定完整年区间。
     */
    private DeviceScadaStat buildDeviceScadaStat(String deviceCode, List<PostReviewDeviceScadaData> deviceRaw) {
        if (CollUtil.isEmpty(deviceRaw)) {
            return null;
        }
        LocalDateTime minTime = deviceRaw.stream()
                .map(PostReviewDeviceScadaData::getDataTime).filter(Objects::nonNull)
                .min(Comparator.naturalOrder()).orElse(null);
        LocalDateTime maxTime = deviceRaw.stream()
                .map(PostReviewDeviceScadaData::getDataTime).filter(Objects::nonNull)
                .max(Comparator.naturalOrder()).orElse(null);
        if (maxTime == null) {
            log.warn("[后评价-第五步] 风机无有效时间数据, deviceCode={}", deviceCode);
            return null;
        }
        FullYearTruncator.Range range = FullYearTruncator.truncate(minTime, maxTime);
        List<BigDecimal> speeds = deviceRaw.stream()
                .filter(d -> range.contains(d.getDataTime()))
                .filter(d -> isPositive(d.getAvgWindSpeed()))
                .filter(d -> isPositive(d.getAvgGridActivePower()))
                .map(PostReviewDeviceScadaData::getAvgWindSpeed)
                .collect(Collectors.toList());
        if (speeds.isEmpty()) {
            log.warn("[后评价-第五步] 风机完整年内无有效数据, deviceCode={}, 区间={}", deviceCode, range);
            return null;
        }
        return new DeviceScadaStat(deviceCode, range, average(speeds), speeds.size());
    }

    /**
     * 按风机计算 SCADA 完整年平均风速。
     */
    private Map<String, DeviceScadaStat> calcDeviceScadaStats(Long postReviewId) {
        List<PostReviewDeviceScadaData> raw = loadRaw(postReviewId);
        if (CollUtil.isEmpty(raw)) {
            return Collections.emptyMap();
        }
        Map<String, List<PostReviewDeviceScadaData>> byDevice = raw.stream()
                .filter(d -> StrUtil.isNotBlank(d.getDeviceCode()))
                .collect(Collectors.groupingBy(PostReviewDeviceScadaData::getDeviceCode,
                        LinkedHashMap::new, Collectors.toList()));
        Map<String, DeviceScadaStat> result = new LinkedHashMap<>();
        byDevice.forEach((code, list) -> {
            DeviceScadaStat stat = buildDeviceScadaStat(code, list);
            if (stat != null) {
                result.put(code, stat);
            }
        });
        return result;
    }

    /**
     * 坐标解析：仅支持十进制数值，失败抛出明确异常。
     */
    private Double parseCoordinate(String text, String field) {
        if (StrUtil.isBlank(text)) {
            throw new ServiceException(400, "风机" + field + "为空");
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new ServiceException(400, "风机" + field + "格式非法: " + text + "（当前仅支持十进制数值）");
        }
    }

    /**
     * 中尺度文件解析结果。
     */
    private static final class ParsedMesoscale {
        private final List<LocalDateTime> timeList;
        private final List<BigDecimal> speedList;

        private ParsedMesoscale(List<LocalDateTime> timeList, List<BigDecimal> speedList) {
            this.timeList = timeList;
            this.speedList = speedList;
        }
    }

    private static final class DeviceScadaStat {
        private final String deviceCode;
        private final FullYearTruncator.Range range;
        private final BigDecimal avgWindSpeed;
        private final int dataPointCount;

        private DeviceScadaStat(String deviceCode, FullYearTruncator.Range range,
                                BigDecimal avgWindSpeed, int dataPointCount) {
            this.deviceCode = deviceCode;
            this.range = range;
            this.avgWindSpeed = avgWindSpeed;
            this.dataPointCount = dataPointCount;
        }
    }

    @Resource
    private PostReportDeviceProcessDataService processDataService;

    private PostReportMesoscaleFile doGenerateMesoscale(Long postReviewId) {
        List<Object> rawList = postReviewService.listFileDataByType(
                postReviewId, PostReviewFileEnum.SCADA_DEVICE_COORDINATE_MAPPING.getCode());
        List<PostReviewDevice> devices = rawList == null ? new ArrayList<>()
                : rawList.stream()
                    .filter(PostReviewDevice.class::isInstance)
                    .map(PostReviewDevice.class::cast)
                    .collect(Collectors.toList());
        if (CollUtil.isEmpty(devices)) {
            throw new ServiceException(400, "未上传风机坐标数据，无法生成中尺度文件");
        }

        Map<String, PostReviewDevice> deviceMap = devices.stream()
                .filter(d -> StrUtil.isNotBlank(d.getDeviceCode()))
                .collect(Collectors.toMap(
                        PostReviewDevice::getDeviceCode, d -> d,
                        (a, b) -> a, LinkedHashMap::new));

        List<DevicePointDTO> points = new ArrayList<>(deviceMap.size());
        for (PostReviewDevice device : deviceMap.values()) {
            points.add(new DevicePointDTO(
                    parseCoordinate(device.getLongitude(), "经度"),
                    parseCoordinate(device.getLatitude(), "纬度")));
        }

        String reqJson = JsonUtils.toJsonString(points);
        log.info("[后评价-第四步] 调用中尺度接口, postReviewId={}, 风机数={}, 点位数={}",
                postReviewId, deviceMap.size(), points.size());

        long start = System.currentTimeMillis();
        CommonResult<SxMesoscaleClimateFileRespDTO> resp;
        try {
            resp = reportSxResultApi.generateMesoscaleClimateFile(points);
        } catch (Exception e) {
            log.error("[后评价-第四步] 接口调用异常, postReviewId={}", postReviewId, e);
            throw new ServiceException(500, "中尺度接口调用失败: " + e.getMessage());
        }
        long cost = System.currentTimeMillis() - start;

        if (resp == null || resp.getData() == null) {
            String msg = resp == null ? "响应为空" : resp.getMsg();
            throw new ServiceException(500, "中尺度文件生成失败: " + msg);
        }

        SxMesoscaleClimateFileRespDTO data = resp.getData();
        PostReportMesoscaleFile file = new PostReportMesoscaleFile()
                .setPostReviewId(postReviewId)
                .setDeviceCode(null)
                .setReqPointCount(points.size())
                .setReqPointsJson(reqJson)
                .setMesoLongitude(data.getMesoscalePoint() == null ? null : data.getMesoscalePoint().getLongitude())
                .setMesoLatitude(data.getMesoscalePoint() == null ? null : data.getMesoscalePoint().getLatitude())
                .setObjectKey(data.getObjectKey())
                .setPublicObjectKey(data.getPublicObjectKey())
                .setType(data.getType());
        log.info("[后评价-第四步] 生成成功, postReviewId={}, 耗时={}ms, 点位数={}, 中尺度点位=({}, {}), objectKey={}",
                postReviewId, cost, points.size(),
                file.getMesoLongitude(), file.getMesoLatitude(), file.getObjectKey());
        return file;
    }

    /**
     * 过程数据记录转中尺度文件对象。
     */
    private PostReportMesoscaleFile toMesoscaleFile(PostReportDeviceProcessData record) {
        return new PostReportMesoscaleFile()
                .setPostReviewId(record.getPostReviewId())
                .setDeviceCode(null)
                .setReqPointCount(record.getMesoReqPointCount())
                .setReqPointsJson(record.getMesoReqPointsJson())
                .setMesoLongitude(record.getMesoLongitude() == null ? null : record.getMesoLongitude().doubleValue())
                .setMesoLatitude(record.getMesoLatitude() == null ? null : record.getMesoLatitude().doubleValue())
                .setObjectKey(record.getMesoObjectKey())
                .setPublicObjectKey(record.getMesoPublicObjectKey())
                .setType(record.getMesoType());
    }

    private Map<String, BigDecimal> readCorrectRatioFromTable(Long postReviewId) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (PostReportDeviceProcessData record : processDataService.listByReview(postReviewId)) {
            if (StrUtil.isNotBlank(record.getDeviceCode()) && record.getCorrectRatio() != null) {
                result.put(record.getDeviceCode(), record.getCorrectRatio());
            }
        }
        return result;
    }

    /**
     * 按 deviceCode 建立过程数据记录索引。
     */
    private Map<String, PostReportDeviceProcessData> mapRecordByDeviceCode(Long postReviewId) {
        Map<String, PostReportDeviceProcessData> result = new LinkedHashMap<>();
        for (PostReportDeviceProcessData record : processDataService.listByReview(postReviewId)) {
            if (StrUtil.isNotBlank(record.getDeviceCode())) {
                result.put(record.getDeviceCode(), record);
            }
        }
        return result;
    }

    /**
     * 由时间列表识别 SCADA 间隔时长（分钟）：相邻时间差取众数。
     */
    private int detectIntervalMinutesFromTimes(List<LocalDateTime> times) {
        if (times == null || times.size() < 2) {
            return 0;
        }
        Map<Long, Long> diffCount = new HashMap<>();
        for (int i = 1; i < times.size(); i++) {
            long minutes = Duration.between(times.get(i - 1), times.get(i)).toMinutes();
            if (minutes > 0) {
                diffCount.merge(minutes, 1L, Long::sum);
            }
        }
        if (diffCount.isEmpty()) {
            return 0;
        }
        return diffCount.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .map(e -> e.getKey().intValue())
                .orElse(0);
    }

    @Resource
    private PostReportAsyncConfig.PostReportAsyncExecutor postReportAsyncExecutor;

    @Override
    public String executeAllAsync(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        PostReview postReview = postReviewService.getById(postReviewId);
        if (postReview == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewId);
        }
        // 简单防重：有任一记录处于"处理中"则拒绝
        List<PostReportDeviceProcessData> records = processDataService.listByReview(postReviewId);
        boolean running = records.stream().anyMatch(r -> r.getStatus() != null && r.getStatus() == 1);
        if (running) {
            throw new ServiceException(409, "该后评价正在处理中，请勿重复提交");
        }
        String processNo = "P" + System.currentTimeMillis();
        log.info("[全流程] 提交异步任务, postReviewId={}, processNo={}", postReviewId, processNo);
        postReportAsyncExecutor.execute(postReviewId);
        return processNo;
    }

    @Override
    public PostReportExecuteResultVO executeAll(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        PostReview postReview = postReviewService.getById(postReviewId);
        if (postReview == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewId);
        }

        String processNo = "P" + System.currentTimeMillis();
        long start = System.currentTimeMillis();
        PostReportExecuteResultVO result = new PostReportExecuteResultVO()
                .setPostReviewId(postReviewId)
                .setProcessNo(processNo);
        String currentStage = "init";
        log.info("[全流程] 开始, postReviewId={}, processNo={}, 机型={}",
                postReviewId, processNo, postReview.getDeviceCode());

        try {
            currentStage = "step1-加载SCADA";
            log.info("[全流程] {} 开始", currentStage);
            step1LoadScadaData(postReviewId);

            currentStage = "step2-截取清洗";
            log.info("[全流程] {} 开始", currentStage);
            step2TruncateAndClean(postReviewId);

            currentStage = "step3-功率曲线";
            log.info("[全流程] {} 开始", currentStage);
            step3LoadDeviceCurve(postReviewId);

            currentStage = "step4-中尺度文件";
            log.info("[全流程] {} 开始", currentStage);
            step4GenerateMesoscaleFile(postReviewId);

            currentStage = "step5-中尺度分析";
            log.info("[全流程] {} 开始", currentStage);
            step5AnalyzeMesoscale(postReviewId);

            currentStage = "step6-计算列";
            log.info("[全流程] {} 开始", currentStage);
            step6CalculateColumns(postReviewId);

            currentStage = "step7-发电量统计";
            log.info("[全流程] {} 开始", currentStage);
            List<PostReportDeviceStat> stats = step7CalculateGenerationStat(postReviewId);

            currentStage = "step8-功率曲线表格";
            log.info("[全流程] {} 开始", currentStage);
            List<PostReportCurveRow> curveRows = step8BuildCurveTable(postReviewId);

            currentStage = "step9-功率曲线图";
            log.info("[全流程] {} 开始", currentStage);
            List<PostReportCurveChartVO> charts = step9BuildCurveChart(postReviewId);
            currentStage = "step10-功率曲线推力图";
            log.info("[全流程] {} 开始", currentStage);
            List<PostReportDeviceImageVO> thrustCharts = step10BuildPowerThrustChart(postReviewId);

            result.setSuccess(true)
                    .setDeviceCount(stats == null ? 0 : stats.size())
                    .setCurveRowCount(curveRows == null ? 0 : curveRows.size())
                    .setChartCount(charts == null ? 0 : charts.size()+thrustCharts.size())
                    .setStatusDesc("执行成功");
            markAllStatus(postReviewId, 2, null);
            log.info("[全流程] 完成, postReviewId={}, 风机数={}, 表格行数={}, 图表数={}, 耗时={}ms",
                    postReviewId, result.getDeviceCount(), result.getCurveRowCount(),
                    result.getChartCount(), System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.error("[全流程] 失败, postReviewId={}, stage={}", postReviewId, currentStage, e);
            result.setSuccess(false)
                    .setFailedStage(currentStage)
                    .setErrorMsg(e.getMessage())
                    .setStatusDesc("执行失败：" + currentStage);
            markAllStatus(postReviewId, 3, currentStage + " -> " + e.getMessage());
        }
        result.setCostMs(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public PostReportExecuteResultVO queryStatus(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        List<PostReportDeviceProcessData> records = processDataService.listByReview(postReviewId);
        PostReportExecuteResultVO result = new PostReportExecuteResultVO().setPostReviewId(postReviewId);
        if (CollUtil.isEmpty(records)) {
            return result.setSuccess(false).setStatusDesc("尚无过程数据，请先执行");
        }
        long running = records.stream().filter(r -> r.getStatus() != null && r.getStatus() == 1).count();
        long failed = records.stream().filter(r -> r.getStatus() != null && r.getStatus() == 3).count();
        long success = records.stream().filter(r -> r.getStatus() != null && r.getStatus() == 2).count();
        result.setDeviceCount(records.size());
        if (running > 0) {
            return result.setSuccess(false)
                    .setStatusDesc("处理中：" + running + "/" + records.size());
        }
        if (failed > 0) {
            String errorMsg = records.stream()
                    .filter(r -> r.getStatus() != null && r.getStatus() == 3)
                    .map(PostReportDeviceProcessData::getErrorMsg)
                    .filter(StrUtil::isNotBlank)
                    .findFirst().orElse("未知错误");
            return result.setSuccess(false)
                    .setStatusDesc("失败：" + failed + "/" + records.size())
                    .setErrorMsg(errorMsg);
        }
        if (success == records.size()) {
            return result.setSuccess(true).setStatusDesc("执行成功");
        }
        return result.setSuccess(false)
                .setStatusDesc("部分未开始：" + success + "/" + records.size());
    }

    /**
     * 批量更新该后评价下所有过程记录的状态。
     */
    private void markAllStatus(Long postReviewId, int status, String errorMsg) {
        for (PostReportDeviceProcessData record : processDataService.listByReview(postReviewId)) {
            processDataService.markStatus(record.getId(), status, errorMsg);
        }
    }

    @Resource
    private PostReportCurveImageService curveImageService;

    @Override
    public List<PostReportCurveChartVO> step9BuildCurveChart(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        List<PostReportDeviceProcessData> records = processDataService.listByReview(postReviewId);
        if (CollUtil.isEmpty(records)) {
            log.warn("[后评价-第九步] 无过程数据, postReviewId={}", postReviewId);
            return new ArrayList<>();
        }

        List<PostReportCurveChartVO> results = new ArrayList<>();
        int index = 0;
        for (PostReportDeviceProcessData record : records) {
            index++;
            if (StrUtil.isBlank(record.getCurveTableJson())) {
                log.warn("[后评价-第九步] ({}/{}) deviceCode={} 缺少curveTableJson，跳过",
                        index, records.size(), record.getDeviceCode());
                continue;
            }
            try {
                PostReportCurveChartVO vo = curveImageService.generateForDevice(postReviewId, record);
                if (vo != null) {
                    processDataService.saveCurveImage(record.getId(), vo.getImage1Key(), vo.getImage2Key());
                    results.add(vo);
                    log.info("[后评价-第九步] ({}/{}) deviceCode={}, 图一={}, 图二={}",
                            index, records.size(), record.getDeviceCode(),
                            vo.getImage1Key(), vo.getImage2Key());
                }
            } catch (Exception e) {
                // 单台失败不中断其他风机
                log.error("[后评价-第九步] ({}/{}) deviceCode={} 生成图表失败",
                        index, records.size(), record.getDeviceCode(), e);
            }
        }
        log.info("[后评价-第九步] 完成, postReviewId={}, 成功={}/{}", postReviewId, results.size(), records.size());
        return results;
    }

    @Override
    public List<PostReportDeviceImageVO> step10BuildPowerThrustChart(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        List<PostReportDeviceProcessData> records = processDataService.listByReview(postReviewId);
        if (CollUtil.isEmpty(records)) {
            log.warn("[后评价-第十步] 无过程数据, postReviewId={}", postReviewId);
            return new ArrayList<>();
        }
        log.info("[后评价-第十步] 开始生成功率-推力对比图, postReviewId={}, 风机数={}",
                postReviewId, records.size());
        List<PostReportDeviceImageVO> images;
        try {
            images = curveImageService.buildPowerThrustCharts(postReviewId);
        } catch (Exception e) {
            // 机型推力曲线缺失等全局问题：不阻断全流程
            log.error("[后评价-第十步] 功率-推力对比图生成失败, postReviewId={}", postReviewId, e);
            return new ArrayList<>();
        }
        log.info("[后评价-第十步] 完成, postReviewId={}, 成功={}/{}",
                postReviewId, images.size(), records.size());
        return images;
    }

    /**
     * 从 post_review_monthly_power_generation.stat_month 的月度范围计算全场统一完整年。
     * <p>沿用 FullYearTruncator 的逻辑：以 stat_month 最大月份为基准往前取 12 个整月（不含最大月）；
     * 若 stat_month 最小月份晚于起始月，按实际最小月份起点开始。
     *
     * @param postReviewId 后评价ID
     * @return 全场统一完整年区间；月发电量数据为空时返回 null
     */
    private FullYearTruncator.Range resolveFullYearRange(Long postReviewId) {
        List<PostReviewMonthlyPowerGeneration> monthlyList = monthlyPowerGenerationMapper.selectList(
                new LambdaQueryWrapper<PostReviewMonthlyPowerGeneration>()
                        .eq(PostReviewMonthlyPowerGeneration::getPostReviewId, postReviewId)
                        .isNotNull(PostReviewMonthlyPowerGeneration::getStatMonth)
                        .orderByAsc(PostReviewMonthlyPowerGeneration::getStatMonth));
        if (CollUtil.isEmpty(monthlyList)) {
            log.warn("[后评价-完整年] 月发电量数据为空，无法确定完整年, postReviewId={}", postReviewId);
            return null;
        }
        LocalDateTime minTime = monthlyList.get(0).getStatMonth().atStartOfDay();
        LocalDateTime maxTime = monthlyList.get(monthlyList.size() - 1).getStatMonth().atStartOfDay();
        FullYearTruncator.Range range = FullYearTruncator.truncate(minTime, maxTime);
        log.info("[后评价-完整年] 全场统一完整年={}, statMonth范围=[{}, {}], postReviewId={}",
                range, minTime, maxTime, postReviewId);
        return range;
    }

    /**
     * 生成中尺度近20年逐年风速均值 JSON。
     * <p>规则：
     * <ul>
     *   <li>以完整年区间为基准（月份粒度），第 N 年 = [endMonth - 12*N - 11, endMonth - 12*N]</li>
     *   <li>年份 key = 区间结束年（如 2024-07~2025-06 标 "2025"），按年份大到小排列</li>
     *   <li>区间内实际有多少中尺度数据点就算多少点；0 点为 null</li>
     *   <li>"20年风速均值" = 20 个有效年均值的算术平均</li>
     *   <li>风速保留 3 位小数</li>
     * </ul>
     */
    private String build20yYearlyWindSpeedJson(ParsedMesoscale parsed, FullYearTruncator.Range fullYearRange) {
        YearMonth baseEnd = YearMonth.from(fullYearRange.getEnd());
        Map<String, Object> json = new LinkedHashMap<>();
        List<BigDecimal> yearlyValues = new ArrayList<>();

        for (int n = 0; n < 20; n++) {
            YearMonth curEnd = baseEnd.minusMonths(12L * n);
            YearMonth curStart = curEnd.minusMonths(11);
            LocalDateTime curStartTime = curStart.atDay(1).atStartOfDay();
            LocalDateTime curEndTime = curEnd.atEndOfMonth().atTime(23, 59, 59);

            List<BigDecimal> speeds = new ArrayList<>();
            for (int i = 0; i < parsed.timeList.size(); i++) {
                LocalDateTime t = parsed.timeList.get(i);
                BigDecimal s = parsed.speedList.get(i);
                if (s == null) {
                    continue;
                }
                if (!t.isBefore(curStartTime) && !t.isAfter(curEndTime)) {
                    speeds.add(s);
                }
            }

            String yearKey = String.valueOf(curEnd.getYear());
            if (speeds.isEmpty()) {
                json.put(yearKey, null);
                yearlyValues.add(null);
            } else {
                BigDecimal sum = speeds.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal avg = sum.divide(BigDecimal.valueOf(speeds.size()), 3, RoundingMode.HALF_UP);
                json.put(yearKey, avg);
                yearlyValues.add(avg);
            }
        }

        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (BigDecimal v : yearlyValues) {
            if (v != null) {
                sum = sum.add(v);
                count++;
            }
        }
        if (count > 0) {
            json.put("20年风速均值", sum.divide(BigDecimal.valueOf(count), 3, RoundingMode.HALF_UP));
        } else {
            json.put("20年风速均值", null);
        }

        return JsonUtils.toJsonString(json);
    }
}