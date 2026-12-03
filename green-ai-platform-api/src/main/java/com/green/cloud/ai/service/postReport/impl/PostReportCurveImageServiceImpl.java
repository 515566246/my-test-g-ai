package com.green.cloud.ai.service.postReport.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.green.cloud.ai.domain.rpc.ChartRpcDomain;
import com.green.cloud.ai.entity.PostReportDeviceProcessData;
import com.green.cloud.ai.service.postReport.PostReportCurveImageService;
import com.green.cloud.ai.service.postReport.vo.PostReportCurveChartVO;
import com.green.cloud.ai.service.postReport.vo.PostReportCurveRow;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.obs.FileManageApi;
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

    @Resource
    private ChartRpcDomain chartRpcDomain;

    @Resource
    private FileManageApi fileManageApi;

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
}