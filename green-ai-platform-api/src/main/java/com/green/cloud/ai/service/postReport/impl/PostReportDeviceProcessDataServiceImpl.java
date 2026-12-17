package com.green.cloud.ai.service.postReport.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.green.cloud.ai.entity.PostReportDeviceProcessData;
import com.green.cloud.ai.mapper.PostReportDeviceProcessDataMapper;
import com.green.cloud.ai.service.postReport.PostReportDeviceProcessDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 后评价风机过程数据服务实现。
 */
@Slf4j
@Service
public class PostReportDeviceProcessDataServiceImpl implements PostReportDeviceProcessDataService {

    private static final String SYSTEM_UPDATER = "system";

    @Resource
    private PostReportDeviceProcessDataMapper mapper;

    @Override
    public PostReportDeviceProcessData getByReviewAndDevice(Long postReviewId, Long postReviewDeviceId) {
        if (postReviewId == null || postReviewDeviceId == null) {
            return null;
        }
        return mapper.selectOne(new LambdaQueryWrapper<PostReportDeviceProcessData>()
                .eq(PostReportDeviceProcessData::getPostReviewId, postReviewId)
                .eq(PostReportDeviceProcessData::getPostReviewDeviceId, postReviewDeviceId)
                .last("LIMIT 1"));
    }

    @Override
    public List<PostReportDeviceProcessData> listByReview(Long postReviewId) {
        if (postReviewId == null) {
            return Collections.emptyList();
        }
        return mapper.selectList(new LambdaQueryWrapper<PostReportDeviceProcessData>()
                .eq(PostReportDeviceProcessData::getPostReviewId, postReviewId)
                .orderByAsc(PostReportDeviceProcessData::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostReportDeviceProcessData registerIfAbsent(Long postReviewId, Long postReviewDeviceId,
                                                        String deviceCode, String deviceType, String processNo) {
        PostReportDeviceProcessData exist = getByReviewAndDevice(postReviewId, postReviewDeviceId);
        if (exist != null) {
            return exist;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setPostReviewId(postReviewId)
                .setPostReviewDeviceId(postReviewDeviceId)
                .setDeviceCode(deviceCode)
                .setDeviceType(deviceType)
                .setProcessNo(processNo)
                .setStatus(0)
                .setMesoGenerateStatus(0);
        try {
            mapper.insert(entity);
            return entity;
        } catch (DuplicateKeyException e) {
            // 并发下已被他人插入，回查已有记录
            log.info("[过程数据] 并发插入冲突，回查已有记录, postReviewId={}, deviceId={}",
                    postReviewId, postReviewDeviceId);
            PostReportDeviceProcessData fallback = getByReviewAndDevice(postReviewId, postReviewDeviceId);
            if (fallback == null) {
                throw e;
            }
            return fallback;
        }
    }

    @Override
    public void saveScadaStat(Long id, LocalDateTime yearStart, LocalDateTime yearEnd,
                              int dataCount, BigDecimal avgWindSpeed, int intervalMinutes, int intervalCount) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setScadaYearStart(yearStart)
                .setScadaYearEnd(yearEnd)
                .setScadaDataCount(dataCount)
                .setScadaAvgWindSpeed(avgWindSpeed)
                .setIntervalMinutes(intervalMinutes)
                .setIntervalCount(intervalCount);
        mapper.updateById(entity);
    }

    @Override
    public void saveCurveInfo(Long id, String modelDeviceCode, int curvePointCount) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setModelDeviceCode(modelDeviceCode)
                .setCurvePointCount(curvePointCount);
        mapper.updateById(entity);
    }

    @Override
    public PostReportDeviceProcessData getSuccessMesoscale(Long postReviewId) {
        if (postReviewId == null) {
            return null;
        }
        return mapper.selectOne(new LambdaQueryWrapper<PostReportDeviceProcessData>()
                .eq(PostReportDeviceProcessData::getPostReviewId, postReviewId)
                .eq(PostReportDeviceProcessData::getMesoGenerateStatus, 2)
                .isNotNull(PostReportDeviceProcessData::getMesoObjectKey)
                .last("LIMIT 1"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean tryLockMesoscale(Long postReviewId, String processNo) {
        if (postReviewId == null) {
            return false;
        }
        int rows = mapper.lockMesoscaleGeneration(postReviewId, processNo, SYSTEM_UPDATER);
        if (rows > 0) {
            log.info("[过程数据] 中尺度生成锁抢占成功, postReviewId={}, processNo={}, 影响行数={}",
                    postReviewId, processNo, rows);
            return true;
        }
        log.info("[过程数据] 中尺度生成锁抢占失败（已有实例在生成或已成功）, postReviewId={}, processNo={}",
                postReviewId, processNo);
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMesoscaleSuccess(Long postReviewId, PostReportDeviceProcessData snapshot) {
        if (postReviewId == null || snapshot == null) {
            return;
        }
        int rows = mapper.finishMesoscaleGeneration(postReviewId, snapshot, SYSTEM_UPDATER);
        log.info("[过程数据] 中尺度结果回写, postReviewId={}, 影响行数={}", postReviewId, rows);
        if (rows == 0) {
            log.warn("[过程数据] 中尺度结果回写未命中任何记录，请检查该后评价是否已注册风机, postReviewId={}",
                    postReviewId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMesoscaleFailure(Long postReviewId, String errorMsg) {
        if (postReviewId == null) {
            return;
        }
        int rows = mapper.failMesoscaleGeneration(postReviewId, errorMsg, SYSTEM_UPDATER);
        log.warn("[过程数据] 中尺度生成失败回写, postReviewId={}, 影响行数={}, errorMsg={}",
                postReviewId, rows, errorMsg);
    }

    @Override
    public void saveWindYear(Long id, BigDecimal avg20y,  BigDecimal mesoscaleSamePeriodAvgWindSpeed,BigDecimal deviation,
                             String windYearType, String windYearDesc, BigDecimal correctRatio) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setMesoAvgWindSpeed20y(avg20y)
                .setDeviationRatio(deviation)
                .setWindYearType(windYearType)
                .setWindYearDesc(windYearDesc)
                .setCorrectRatio(correctRatio);
        mapper.updateById(entity);
    }

    @Override
    public void saveGenerationStat(Long id, BigDecimal theorySum, BigDecimal correctedSum,
                                   BigDecimal guaranteed, BigDecimal converted, BigDecimal kRatio) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setTheoryPowerSum(theorySum)
                .setCorrectedPowerSum(correctedSum)
                .setGuaranteedGeneration(guaranteed)
                .setConvertedGeneration(converted)
                .setKRatio(kRatio);
        mapper.updateById(entity);
    }

    @Override
    public void saveCurveTable(Long id, String curveTableJson) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setCurveTableJson(curveTableJson);
        mapper.updateById(entity);
    }

    @Override
    public void markStatus(Long id, int status, String errorMsg) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setStatus(status)
                .setErrorMsg(errorMsg);
        if (status == 2) {
            entity.setCalcTime(LocalDateTime.now());
        }
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMesoscaleAnalysis(Long postReviewId, BigDecimal avg20y,
                                      LocalDateTime originStart, LocalDateTime originEnd,
                                      LocalDateTime sliceStart, LocalDateTime sliceEnd,
                                      int dataPointCount) {
        if (postReviewId == null) {
            return;
        }
        int rows = mapper.saveMesoscaleAnalysis(postReviewId, avg20y,
                originStart, originEnd, sliceStart, sliceEnd, dataPointCount, SYSTEM_UPDATER);
        log.info("[过程数据] 中尺度分析结果回写, postReviewId={}, avg20y={}, 影响行数={}",
                postReviewId, avg20y, rows);
    }

    @Override
    public void saveCurveImage(Long id, String image1Key, String image2Key) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setCurveImage1Key(image1Key)
                .setCurveImage2Key(image2Key);
        mapper.updateById(entity);
    }

    @Override
    public void saveExtraCharts(Long id, String generationBarKey, String powerThrustKey) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setGenerationBarImageKey(generationBarKey)
                .setPowerThrustImageKey(powerThrustKey);
        mapper.updateById(entity);
    }

    @Override
    public void savePowerThrustDataJson(Long id, String dataJson) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setPowerThrustDataJson(dataJson);
        mapper.updateById(entity);
    }

    @Override
    public void saveMesoscale20yYearlyJson(Long id, String yearlyJson) {
        if (id == null) {
            return;
        }
        PostReportDeviceProcessData entity = new PostReportDeviceProcessData()
                .setId(id)
                .setMesoAvgWindSpeed20yYearlyJson(yearlyJson);
        mapper.updateById(entity);
    }
}