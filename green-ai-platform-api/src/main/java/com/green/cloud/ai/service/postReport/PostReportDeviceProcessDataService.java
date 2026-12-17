package com.green.cloud.ai.service.postReport;

import com.green.cloud.ai.entity.PostReportDeviceProcessData;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 后评价风机过程数据服务。
 * <p>每台风机一条记录，通过 (postReviewId, postReviewDeviceId) 唯一确定。
 * <p>中尺度字段冗余存每行，任一行状态为成功即视为该后评价已完成中尺度生成。
 */
public interface PostReportDeviceProcessDataService {

    /**
     * 按后评价ID + 风机设备ID查询。
     *
     * @return 不存在时返回 null
     */
    PostReportDeviceProcessData getByReviewAndDevice(Long postReviewId, Long postReviewDeviceId);

    /**
     * 查询该后评价下所有活跃记录。
     */
    List<PostReportDeviceProcessData> listByReview(Long postReviewId);

    /**
     * 幂等注册：不存在则插入，存在则直接返回。
     * <p>依赖唯一索引兜底并发。
     */
    PostReportDeviceProcessData registerIfAbsent(Long postReviewId, Long postReviewDeviceId,
                                                 String deviceCode, String deviceType, String processNo);

    /**
     * 保存第二步 SCADA 完整年统计。
     */
    void saveScadaStat(Long id, LocalDateTime yearStart, LocalDateTime yearEnd,
                       int dataCount, BigDecimal avgWindSpeed, int intervalMinutes, int intervalCount);

    /**
     * 保存第三步机型功率曲线信息。
     */
    void saveCurveInfo(Long id, String modelDeviceCode, int curvePointCount);

    /**
     * 查询该后评价已成功生成的中尺度记录。
     *
     * @return 从未成功生成过返回 null
     */
    PostReportDeviceProcessData getSuccessMesoscale(Long postReviewId);

    /**
     * 抢占中尺度生成锁。
     *
     * @return true=抢占成功需要调用接口；false=已有实例在生成或已成功，调用方应直接读表
     */
    boolean tryLockMesoscale(Long postReviewId, String processNo);

    /**
     * 保存第四步中尺度成功结果（批量更新全场记录）。
     *
     * @param snapshot 需包含 mesoXxx 全部字段，postReviewId 从方法参数取
     */
    void saveMesoscaleSuccess(Long postReviewId, PostReportDeviceProcessData snapshot);

    /**
     * 保存第四步中尺度失败状态（批量更新全场记录）。
     */
    void saveMesoscaleFailure(Long postReviewId, String errorMsg);

    /**
     * 保存第五步风年判定与修正系数。
     */
    void saveWindYear(Long id, BigDecimal avg20y,  BigDecimal mesoscaleSamePeriodAvgWindSpeed,BigDecimal deviation,
                      String windYearType, String windYearDesc, BigDecimal correctRatio);

    /**
     * 保存第七步发电量统计。
     */
    void saveGenerationStat(Long id, BigDecimal theorySum, BigDecimal correctedSum,
                            BigDecimal guaranteed, BigDecimal converted, BigDecimal kRatio);

    /**
     * 保存第八步功率曲线表格 JSON。
     */
    void saveCurveTable(Long id, String curveTableJson);

    /**
     * 更新整体状态：0未开始 1处理中 2成功 3失败。
     */
    void markStatus(Long id, int status, String errorMsg);

    void saveMesoscaleAnalysis(Long postReviewId, java.math.BigDecimal avg20y,
                               java.time.LocalDateTime originStart, java.time.LocalDateTime originEnd,
                               java.time.LocalDateTime sliceStart, java.time.LocalDateTime sliceEnd,
                               int dataPointCount);

    void saveCurveImage(Long id, String image1Key, String image2Key);

    void saveExtraCharts(Long id, String generationBarKey, String powerThrustKey);

    void savePowerThrustDataJson(Long id, String dataJson);

    void saveMesoscale20yYearlyJson(Long id, String yearlyJson);
}