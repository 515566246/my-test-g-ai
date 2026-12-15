package com.green.cloud.ai.service.postReport.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.green.cloud.ai.domain.rpc.ChartRpcDomain;
import com.green.cloud.ai.entity.PostReportDeviceProcessData;
import com.green.cloud.ai.entity.PostReview;
import com.green.cloud.ai.service.PostReviewService;
import com.green.cloud.ai.service.postReport.PostReportCurveImageService;
import com.green.cloud.ai.service.postReport.PostReportDeviceProcessDataService;
import com.green.cloud.ai.service.postReport.vo.*;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.obs.FileManageApi;
import com.green.cloud.product.basic.api.device.DeviceApi;
import com.green.cloud.product.basic.api.device.dto.resp.DeviceInfoRespDTO;
import com.green.cloud.product.basic.api.device.dto.resp.DevicePowerThrustCurveRespDTO;
import com.green.cloud.python.chart.api.dto.req.CurveChartReqDTO;
import com.green.cloud.python.chart.api.dto.req.HistogramChartReqDTO;
import com.green.cloud.python.chart.api.dto.req.PowerCurveChartReqDTO;
import com.green.cloud.python.chart.api.dto.req.basic.KVReqDTO;
import com.green.cloud.python.chart.api.dto.req.basic.SeriesReqDTO;
import com.green.cloud.python.chart.api.dto.resp.ChartRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 后评价功率曲线图生成服务实现。
 * <p>数据源：{@code PostReportDeviceProcessData.curveTableJson}。
 * <p>图一：横轴风速、纵轴理论功率；
 * <p>图二：横轴风速、纵轴理论功率与实测功率两条线。
 */
@Slf4j
@Service
public class PostReportCurveImageServiceImpl implements PostReportCurveImageService {

    private static final String COLOR_THEORY = "#68A6A2";
    private static final String COLOR_MEASURED = "#E6A23C";
    private static final String COLOR_MEASURED_GEN = "#1890FF";
    private static final String COLOR_GUARANTEED_GEN = "#FA8C16";

    @Resource
    private ChartRpcDomain chartRpcDomain;

    @Resource
    private FileManageApi fileManageApi;


    @Resource
    private PostReviewService postReviewService;

    @Resource
    private PostReportDeviceProcessDataService processDataService;

    @Resource
    private DeviceApi deviceApi;


    @Override
    public PostReportCurveChartVO generateForDevice(Long postReviewId, PostReportDeviceProcessData record) {
        if (postReviewId == null || record == null || StrUtil.isBlank(record.getCurveTableJson())) {
            return null;
        }
        List<PostReportCurveRow> rows;
        try {
            rows = JsonUtils.parseArray(record.getCurveTableJson(), PostReportCurveRow.class);
        } catch (Exception e) {
            log.error("[曲线图] 解析 curveTableJson 失败, deviceCode={}", record.getDeviceCode(), e);
            return null;
        }
        if (CollUtil.isEmpty(rows)) {
            return null;
        }
        return doGenerate(postReviewId, record.getDeviceCode(), rows);
    }

    @Override
    public List<PostReportCurveChartVO> generateForRows(Long postReviewId, List<PostReportCurveRow> rows) {
        if (CollUtil.isEmpty(rows)) {
            return Collections.emptyList();
        }
        Long rid = postReviewId == null ? 0L : postReviewId;
        Map<String, List<PostReportCurveRow>> byDevice = rows.stream()
                .filter(r -> StrUtil.isNotBlank(r.getDeviceCode()))
                .collect(Collectors.groupingBy(PostReportCurveRow::getDeviceCode,
                        LinkedHashMap::new, Collectors.toList()));
        if (byDevice.isEmpty()) {
            log.warn("[曲线图] 传入数据缺少 deviceCode，无法生成");
            return Collections.emptyList();
        }

        List<PostReportCurveChartVO> results = new ArrayList<>();
        for (Map.Entry<String, List<PostReportCurveRow>> entry : byDevice.entrySet()) {
            try {
                PostReportCurveChartVO vo = doGenerate(rid, entry.getKey(), entry.getValue());
                if (vo != null) {
                    results.add(vo);
                }
            } catch (Exception e) {
                log.error("[曲线图] deviceCode={} 生成失败", entry.getKey(), e);
            }
        }
        log.info("[曲线图] 预览生成完成, postReviewId={}, 风机数={}, 成功={}",
                rid, byDevice.size(), results.size());
        return results;
    }

    /**
     * 核心生成逻辑：入参是已解析好的 rows。
     */
    private PostReportCurveChartVO doGenerate(Long postReviewId, String deviceCode, List<PostReportCurveRow> rows) {
        // 有效数据点：hubWindSpeed 与 theoryPower 均非空，且按风速升序
        List<PostReportCurveRow> valid = rows.stream()
                .filter(r -> r.getHubWindSpeed() != null && r.getTheoryPower() != null)
                .sorted(Comparator.comparing(PostReportCurveRow::getHubWindSpeed))
                .collect(Collectors.toList());
        if (valid.isEmpty()) {
            log.warn("[曲线图] deviceCode={} 无有效曲线数据", deviceCode);
            return null;
        }

        Long rid = postReviewId == null ? 0L : postReviewId;
        String key1 = drawTheoryChart(rid, deviceCode, valid);
        String key2 = drawCompareChart(rid, deviceCode, valid);

        return new PostReportCurveChartVO()
                .setDeviceCode(deviceCode)
                .setImage1Key(key1)
                .setImage2Key(key2);
    }

    /**
     * 图一：仅理论功率曲线。
     */
    private String drawTheoryChart(Long postReviewId, String deviceCode, List<PostReportCurveRow> valid) {
        List<KVReqDTO<BigDecimal>> values = valid.stream()
                .map(r -> toKv(r.getHubWindSpeed(), r.getTheoryPower()))
                .collect(Collectors.toList());

        SeriesReqDTO<BigDecimal> series = new SeriesReqDTO<>();
        series.setName("理论功率");
        series.setColor(COLOR_THEORY);
        series.setValues(values);

        PowerCurveChartReqDTO req = new PowerCurveChartReqDTO();
        req.setXLabel("风速（m/s）");
        req.setYLabel("功率（kW）");
        req.setShowLegend(false);
        req.setSeries(List.of(series));

        ChartRespDTO resp = chartRpcDomain.drawPowerCurveChart(req);
        String objectKey = buildObjectKey(postReviewId, deviceCode, "power");
        uploadImage(resp == null ? null : resp.getImage(), objectKey);
        log.info("[曲线图] 图一生成完成, deviceCode={}, objectKey={}", deviceCode, objectKey);
        return objectKey;
    }

    /**
     * 图二：理论功率 + 实测功率两条线。
     * <p>实测点过滤：null / 负值 / 超过理论功率最大值的点跳过。
     */
    private String drawCompareChart(Long postReviewId, String deviceCode, List<PostReportCurveRow> valid) {
        BigDecimal maxTheory = valid.stream()
                .map(PostReportCurveRow::getTheoryPower)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        List<KVReqDTO<BigDecimal>> theoryValues = valid.stream()
                .map(r -> toKv(r.getHubWindSpeed(), r.getTheoryPower()))
                .collect(Collectors.toList());

        List<KVReqDTO<BigDecimal>> measuredValues = valid.stream()
                .filter(r -> r.getMeasuredPower() != null)
                .filter(r -> r.getMeasuredPower().compareTo(BigDecimal.ZERO) >= 0)
                .filter(r -> r.getMeasuredPower().compareTo(maxTheory) <= 0)
                .map(r -> toKv(r.getHubWindSpeed(), r.getMeasuredPower()))
                .collect(Collectors.toList());

        SeriesReqDTO<BigDecimal> theorySeries = new SeriesReqDTO<>();
        theorySeries.setName("理论功率");
        theorySeries.setColor(COLOR_THEORY);
        theorySeries.setValues(theoryValues);

        SeriesReqDTO<BigDecimal> measuredSeries = new SeriesReqDTO<>();
        measuredSeries.setName("实测功率");
        measuredSeries.setColor(COLOR_MEASURED);
        measuredSeries.setValues(measuredValues);

        PowerCurveChartReqDTO req = new PowerCurveChartReqDTO();
        req.setXLabel("风速（m/s）");
        req.setYLabel("功率（kW）");
        req.setShowLegend(true);
        req.setSeries(List.of(theorySeries, measuredSeries));

        ChartRespDTO resp = chartRpcDomain.drawPowerCurveChart(req);
        String objectKey = buildObjectKey(postReviewId, deviceCode, "power_measured");
        uploadImage(resp == null ? null : resp.getImage(), objectKey);
        log.info("[曲线图] 图二生成完成, deviceCode={}, 实测点数={}, objectKey={}",
                deviceCode, measuredValues.size(), objectKey);
        return objectKey;
    }

    private KVReqDTO<BigDecimal> toKv(BigDecimal speed, BigDecimal power) {
        KVReqDTO<BigDecimal> kv = new KVReqDTO<>();
        kv.setK(speed);
        kv.setV(power);
        return kv;
    }

    /**
     * objectKey 规则：{@code fd/postReview/chart/{postReviewId}/{deviceCode}_{suffix}.png}。
     * <p>deviceCode 中的 # 等特殊字符替换为 _。
     */
    private String buildObjectKey(Long postReviewId, String deviceCode, String suffix) {
        String safeCode = deviceCode == null ? "unknown" : deviceCode.replaceAll("[#＃\\s/\\\\]", "_");
        return String.format("fd/postReview/chart/%d/%s_%s.png", postReviewId, safeCode, suffix);
    }

    /**
     * 上传图表 base64 到 OSS。
     * <p>兼容带 {@code data:image/png;base64,} 前缀的返回值。
     */
    private void uploadImage(String imageBase64, String objectKey) {
        if (StrUtil.isBlank(imageBase64)) {
            throw new ServiceException(500, "图表base64为空, objectKey=" + objectKey);
        }
        String pure = imageBase64;
        int comma = imageBase64.indexOf(',');
        if (imageBase64.startsWith("data:") && comma > 0) {
            pure = imageBase64.substring(comma + 1);
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(pure);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(500, "图表base64解码失败, objectKey=" + objectKey);
        }
        try {
            MultipartFile file = new ByteArrayMultipartFile("file", "chart.png", "image/png", bytes);
            fileManageApi.uploadFileToObsMultipartFile(objectKey, file);
            log.info("[曲线图] 上传成功, objectKey={}, 大小={}字节", objectKey, bytes.length);
        } catch (Exception e) {
            log.error("[曲线图] 上传失败, objectKey={}", objectKey, e);
            throw new ServiceException(500, "图表上传失败: " + e.getMessage());
        }
    }

    /**
     * 轻量 MultipartFile 实现，避免依赖 spring-test 的 MockMultipartFile。
     */
    private static class ByteArrayMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        ByteArrayMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content == null || content.length == 0;
        }

        @Override
        public long getSize() {
            return content == null ? 0 : content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(File dest) {
            throw new UnsupportedOperationException("transferTo 不支持");
        }
    }

    @Override
    public List<PostReportDeviceImageVO> buildGenerationBarCharts(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        List<PostReportDeviceProcessData> records = processDataService.listByReview(postReviewId);
        if (CollUtil.isEmpty(records)) {
            throw new ServiceException(400, "无过程数据，请先执行全流程");
        }

        List<PostReportDeviceImageVO> results = new ArrayList<>();
        int index = 0;
        for (PostReportDeviceProcessData r : records) {
            index++;
            if (r.getScadaAvgWindSpeed() == null
                    || r.getConvertedGeneration() == null
                    || r.getGuaranteedGeneration() == null) {
                log.warn("[发电量柱状图] ({}/{}) deviceCode={} 风速或发电量缺失，跳过",
                        index, records.size(), r.getDeviceCode());
                continue;
            }
            try {
                String objectKey = drawGenerationBarForOne(postReviewId, r.getDeviceCode(),
                        r.getScadaAvgWindSpeed(), r.getConvertedGeneration(), r.getGuaranteedGeneration());
                processDataService.saveExtraCharts(r.getId(), objectKey, null);
                results.add(new PostReportDeviceImageVO()
                        .setDeviceCode(r.getDeviceCode())
                        .setImageKey(objectKey));
                log.info("[发电量柱状图] ({}/{}) deviceCode={}, 风速={}, 实测={}, 保证={}, objectKey={}",
                        index, records.size(), r.getDeviceCode(), r.getScadaAvgWindSpeed(),
                        r.getConvertedGeneration(), r.getGuaranteedGeneration(), objectKey);
            } catch (Exception e) {
                log.error("[发电量柱状图] ({}/{}) deviceCode={} 失败",
                        index, records.size(), r.getDeviceCode(), e);
            }
        }
        log.info("[发电量柱状图] 完成, postReviewId={}, 成功={}/{}", postReviewId, results.size(), records.size());
        return results;
    }


    /**
     * String 类型 K 的 KV 构造，供直方图使用。
     */
    private KVReqDTO<String> toKvString(String k, BigDecimal v) {
        KVReqDTO<String> kv = new KVReqDTO<>();
        kv.setK(k);
        kv.setV(v);
        return kv;
    }

    @Override
    public List<PostReportDeviceImageVO> buildPowerThrustCharts(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "后评价ID不能为空");
        }
        PostReview postReview = postReviewService.getById(postReviewId);
        if (postReview == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewId);
        }
        String modelCode = postReview.getDeviceCode();
        if (StrUtil.isBlank(modelCode)) {
            throw new ServiceException(400, "后评价未配置机型编号: " + postReviewId);
        }

        // 机型库推力曲线（全场一份，只取一次）
        DevicePowerThrustCurveRespDTO curveResp;
        try {
            curveResp = deviceApi.getCurveByCode(modelCode).getCheckedData();
        } catch (Exception e) {
            log.error("[功率-推力图] 调机型库曲线失败, modelCode={}", modelCode, e);
            throw new ServiceException(500, "获取机型库曲线失败: " + e.getMessage());
        }
        if (curveResp == null || CollUtil.isEmpty(curveResp.getThrustDetail())) {
            throw new ServiceException(500, "机型推力曲线为空: " + modelCode);
        }
        List<KVReqDTO<Integer>> thrustValues = curveResp.getThrustDetail().stream()
                .filter(d -> d.getWs() != null && d.getVal() != null)
                .sorted(Comparator.comparing(DevicePowerThrustCurveRespDTO.CurveDetailRespDTO::getWs))
                .map(d -> toKvInt(d.getWs().intValue(), d.getVal()))
                .collect(Collectors.toList());
        if (thrustValues.isEmpty()) {
            throw new ServiceException(500, "机型推力系数无有效数据: " + modelCode);
        }
        DeviceInfoRespDTO deviceInfoRespDTO = deviceApi.getByDeviceCode(modelCode).getCheckedData();
        // 空气密度（机型库属性，作为 JSON 元数据落库）
        BigDecimal airDensity = deviceInfoRespDTO.getAirDensity();

        List<PostReportDeviceProcessData> records = processDataService.listByReview(postReviewId);
        List<PostReportDeviceImageVO> results = new ArrayList<>();
        int index = 0;
        for (PostReportDeviceProcessData r : records) {
            index++;
            if (StrUtil.isBlank(r.getCurveTableJson())) {
                log.warn("[功率-推力图] ({}/{}) deviceCode={} 缺少curve_table_json，跳过",
                        index, records.size(), r.getDeviceCode());
                continue;
            }
            try {
                List<PostReportCurveRow> rows = JsonUtils.parseArray(r.getCurveTableJson(), PostReportCurveRow.class);
                List<KVReqDTO<Integer>> powerValues = rows.stream()
                        .filter(row -> row.getHubWindSpeed() != null && row.getTheoryPower() != null)
                        .sorted(Comparator.comparing(PostReportCurveRow::getHubWindSpeed))
                        .map(row -> toKvInt(row.getHubWindSpeed().intValue(), row.getTheoryPower()))
                        .collect(Collectors.toList());
                if (powerValues.isEmpty()) {
                    log.warn("[功率-推力图] ({}/{}) deviceCode={} 理论功率为空，跳过",
                            index, records.size(), r.getDeviceCode());
                    continue;
                }
                String objectKey = buildObjectKey(postReviewId, r.getDeviceCode(), "power_thrust");
                doDrawPowerThrustChart(objectKey, powerValues, thrustValues);
                processDataService.saveExtraCharts(r.getId(), null, objectKey);

                // 新增：本次绘图使用的原始数据（机型名称/空气密度/曲线点）一并落库
                try {
                    String dataJson = buildPowerThrustDataJson(modelCode, airDensity, powerValues, thrustValues);
                    processDataService.savePowerThrustDataJson(r.getId(), dataJson);
                } catch (Exception jsonEx) {
                    // 落库失败不阻断图生成
                    log.warn("[功率-推力图] 写入原始数据JSON失败, deviceCode={}", r.getDeviceCode(), jsonEx);
                }

                results.add(new PostReportDeviceImageVO()
                        .setDeviceCode(r.getDeviceCode())
                        .setImageKey(objectKey));
                log.info("[功率-推力图] ({}/{}) deviceCode={}, 功率点数={}, 推力点数={}, objectKey={}",
                        index, records.size(), r.getDeviceCode(), powerValues.size(), thrustValues.size(), objectKey);
            } catch (Exception e) {
                log.error("[功率-推力图] ({}/{}) deviceCode={} 失败",
                        index, records.size(), r.getDeviceCode(), e);
            }
        }
        log.info("[功率-推力图] 完成, postReviewId={}, 成功={}/{}", postReviewId, results.size(), records.size());
        return results;
    }

    /**
     * 组装功率-推力图使用的原始数据 JSON。
     * <p>结构：{@code {"modelName":"MySE3.0-156","airDensity":1.199,"points":[{"ws":2.5,"power":39,"thrust":0.876},...]}}。
     * <p>points 按风速升序取功率曲线与推力曲线风速的并集；某侧缺失时对应字段为 null。
     */
    private String buildPowerThrustDataJson(String modelName,
                                            BigDecimal airDensity,
                                            List<KVReqDTO<Integer>> powerValues,
                                            List<KVReqDTO<Integer>> thrustValues) {
        Map<Integer, BigDecimal> powerMap = new LinkedHashMap<>();
        for (KVReqDTO<Integer> kv : powerValues) {
            if (kv.getK() != null) {
                powerMap.put(kv.getK(), kv.getV());
            }
        }
        Map<Integer, BigDecimal> thrustMap = new LinkedHashMap<>();
        for (KVReqDTO<Integer> kv : thrustValues) {
            if (kv.getK() != null) {
                thrustMap.put(kv.getK(), kv.getV());
            }
        }
        TreeSet<Integer> wsSet = new TreeSet<>();
        wsSet.addAll(powerMap.keySet());
        wsSet.addAll(thrustMap.keySet());

        List<Map<String, Object>> points = new ArrayList<>(wsSet.size());
        for (Integer ws : wsSet) {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("ws", ws);
            point.put("power", powerMap.get(ws));
            point.put("thrust", thrustMap.get(ws));
            points.add(point);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("modelName", modelName);
        data.put("airDensity", airDensity);
        data.put("points", points);
        return JsonUtils.toJsonString(data);
    }

    @Override
    public String buildPowerThrustChartFromData(Long postReviewId, PowerThrustChartPreviewReq req) {
        if (req == null || CollUtil.isEmpty(req.getPowerCurve()) || CollUtil.isEmpty(req.getThrustCurve())) {
            throw new ServiceException(400, "功率曲线和推力曲线均不能为空");
        }
        List<KVReqDTO<Integer>> powerValues = req.getPowerCurve().stream()
                .filter(p -> p.getWs() != null && p.getVal() != null)
                .sorted(Comparator.comparing(PowerThrustChartPreviewReq.CurvePoint::getWs))
                .map(p -> toKvInt(p.getWs().intValue(), p.getVal()))
                .collect(Collectors.toList());
        List<KVReqDTO<Integer>> thrustValues = req.getThrustCurve().stream()
                .filter(p -> p.getWs() != null && p.getVal() != null)
                .sorted(Comparator.comparing(PowerThrustChartPreviewReq.CurvePoint::getWs))
                .map(p -> toKvInt(p.getWs().intValue(), p.getVal()))
                .collect(Collectors.toList());
        if (powerValues.isEmpty() || thrustValues.isEmpty()) {
            throw new ServiceException(400, "过滤后功率或推力数据为空");
        }

        Long rid = postReviewId == null ? 0L : postReviewId;
        String objectKey = buildObjectKey(rid, "ALL", "power_thrust_preview");
        return doDrawPowerThrustChart(objectKey, powerValues, thrustValues);
    }

    /**
     * 组装双 Y 轴曲线并上传。
     * <p>左轴：功率（kW）；右轴：推力系数。
     */
    private String doDrawPowerThrustChart(String objectKey,
                                          List<KVReqDTO<Integer>> powerValues,
                                          List<KVReqDTO<Integer>> thrustValues) {
        SeriesReqDTO<Integer> powerSeries = new SeriesReqDTO<>();
        powerSeries.setName("理论功率");
        powerSeries.setColor(COLOR_THEORY);
        powerSeries.setValues(powerValues);

        SeriesReqDTO<Integer> thrustSeries = new SeriesReqDTO<>();
        thrustSeries.setName("推力系数");
        thrustSeries.setColor(COLOR_MEASURED);
        thrustSeries.setValues(thrustValues);

        CurveChartReqDTO req = new CurveChartReqDTO();
        req.setXLabel("风速（m/s）");
        req.setYLabel("功率（kW）");
        req.setY2Label("推力系数");
        req.setShowLegend(true);
        req.setSeries(List.of(powerSeries, thrustSeries));

        ChartRespDTO resp;
        try {
            resp = chartRpcDomain.drawCurveChart(req);
        } catch (Exception e) {
            log.error("[功率-推力图] 调用图表服务失败", e);
            throw new ServiceException(500, "图表服务调用失败: " + e.getMessage());
        }
        if (resp == null || StrUtil.isBlank(resp.getImage())) {
            throw new ServiceException(500, "功率-推力图生成失败：图表服务返回空");
        }
        uploadImage(resp.getImage(), objectKey);
        log.info("[功率-推力图] 完成, objectKey={}, 功率点数={}, 推力点数={}",
                objectKey, powerValues.size(), thrustValues.size());
        return objectKey;
    }

    /**
     * Integer 类型 K 的 KV 构造，供双 Y 轴曲线图使用。
     */
    private KVReqDTO<Integer> toKvInt(Integer k, BigDecimal v) {
        KVReqDTO<Integer> kv = new KVReqDTO<>();
        kv.setK(k);
        kv.setV(v);
        return kv;
    }

    @Override
    public String buildGenerationBarFromData(Long postReviewId, GenerationBarPreviewReq req) {
        if (req == null || req.getConvertedGeneration() == null || req.getGuaranteedGeneration() == null) {
            throw new ServiceException(400, "实测推算/保证推算年发电量不能为空");
        }
        if (req.getScadaAvgWindSpeed() == null) {
            throw new ServiceException(400, "年平均风速不能为空");
        }
        Long rid = postReviewId == null ? 0L : postReviewId;
        String deviceCode = StrUtil.isBlank(req.getDeviceCode()) ? "PREVIEW" : req.getDeviceCode();
        return drawGenerationBarForOne(rid, deviceCode,
                req.getScadaAvgWindSpeed(), req.getConvertedGeneration(), req.getGuaranteedGeneration());
    }

    /**
     * 单台风机发电量柱状图：横轴该风机风速，两根柱子对比。
     */
    private String drawGenerationBarForOne(Long postReviewId, String deviceCode,
                                           BigDecimal avgSpeed, BigDecimal measuredGen, BigDecimal guaranteedGen) {
        String speedLabel = avgSpeed.stripTrailingZeros().toPlainString();

        SeriesReqDTO<String> s1 = new SeriesReqDTO<>();
        s1.setName("实测推算年发电量");
        s1.setColor(COLOR_MEASURED_GEN);
        s1.setValues(List.of(toKvString(speedLabel, measuredGen)));

        SeriesReqDTO<String> s2 = new SeriesReqDTO<>();
        s2.setName("保证推算年发电量");
        s2.setColor(COLOR_GUARANTEED_GEN);
        s2.setValues(List.of(toKvString(speedLabel, guaranteedGen)));

        HistogramChartReqDTO req = new HistogramChartReqDTO();
        req.setXLabel("年平均风速（m/s）");
        req.setYLabel("年发电量（MWh）");
        req.setShowLegend(true);
        req.setSeries(List.of(s1, s2));

        ChartRespDTO resp = chartRpcDomain.drawHistogramChart(req);
        if (resp == null || StrUtil.isBlank(resp.getImage())) {
            throw new ServiceException(500, "柱状图生成失败, deviceCode=" + deviceCode);
        }
        String objectKey = buildObjectKey(postReviewId, deviceCode, "generation_bar");
        uploadImage(resp.getImage(), objectKey);
        return objectKey;
    }
}