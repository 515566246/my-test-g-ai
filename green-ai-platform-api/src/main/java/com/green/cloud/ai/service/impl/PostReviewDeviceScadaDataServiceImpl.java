package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewDevice;
import com.green.cloud.ai.entity.PostReviewDeviceScadaData;
import com.green.cloud.ai.mapper.PostReviewDeviceScadaDataMapper;
import com.green.cloud.ai.service.PostReviewDeviceScadaDataService;
import com.green.cloud.ai.service.PostReviewDeviceService;
import com.green.cloud.framework.common.util.json.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 后评价风机Scada数据 服务实现类。
 * 缓存按后评价和风机拆开，避免一次查出全部风机的时序数据。
 */
@Slf4j
@Service
public class PostReviewDeviceScadaDataServiceImpl extends ServiceImpl<PostReviewDeviceScadaDataMapper, PostReviewDeviceScadaData>
        implements PostReviewDeviceScadaDataService {

    private static final String CACHE_KEY_PREFIX = "post-review:scada:";
    private static final long CACHE_TTL_HOURS = 12L;

    @Resource
    private PostReviewDeviceService postReviewDeviceService;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public List<PostReviewDeviceScadaData> listByPostReviewDeviceIds(List<Long> postReviewDeviceIds) {
        if (CollUtil.isEmpty(postReviewDeviceIds)) {
            return Collections.emptyList();
        }
        List<Long> deviceIds = postReviewDeviceIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (deviceIds.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, PostReviewDevice> deviceById = postReviewDeviceService.listByIds(deviceIds).stream()
                .collect(Collectors.toMap(PostReviewDevice::getId, device -> device, (left, right) -> left));
        List<PostReviewDeviceScadaData> result = new ArrayList<>();
        for (Long deviceId : deviceIds) {
            PostReviewDevice device = deviceById.get(deviceId);
            if (device == null || device.getPostReviewId() == null) {
                result.addAll(listFromDb(deviceId));
                continue;
            }
            result.addAll(listByPostReviewIdAndDeviceId(device.getPostReviewId(), deviceId));
        }
        return result;
    }

    @Override
    public List<PostReviewDeviceScadaData> listByPostReviewId(Long postReviewId) {
        if (postReviewId == null) {
            return Collections.emptyList();
        }
        List<PostReviewDevice> devices = postReviewDeviceService.listByPostReviewId(postReviewId);
        if (CollUtil.isEmpty(devices)) {
            return Collections.emptyList();
        }
        List<PostReviewDeviceScadaData> result = new ArrayList<>();
        for (PostReviewDevice device : devices) {
            result.addAll(listByPostReviewIdAndDeviceId(postReviewId, device.getId()));
        }
        return result;
    }

    @Override
    public List<PostReviewDeviceScadaData> listByPostReviewIdAndDeviceId(Long postReviewId, Long postReviewDeviceId) {
        if (postReviewId == null || postReviewDeviceId == null) {
            return Collections.emptyList();
        }
        String cacheKey = cacheKey(postReviewId, postReviewDeviceId);
        List<PostReviewDeviceScadaData> cached = readCache(cacheKey);
        if (cached != null) {
            log.debug("Scada缓存命中, postReviewId={}, deviceId={}, size={}", postReviewId, postReviewDeviceId, cached.size());
            return cached;
        }
        List<PostReviewDeviceScadaData> dbList = listFromDb(postReviewDeviceId);
        writeCache(cacheKey, dbList);
        log.info("Scada缓存未命中，已从库加载并写入缓存, postReviewId={}, deviceId={}, size={}",
                postReviewId, postReviewDeviceId, dbList.size());
        return dbList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveParsedData(Long postReviewId, List<PostReviewDeviceScadaData> dataList, int invalidRowCount) {
        if (CollUtil.isEmpty(dataList)) {
            log.warn("Scada数据解析结果为空, postReviewId={}", postReviewId);
            return;
        }
        List<Long> deviceIds = dataList.stream()
                .map(PostReviewDeviceScadaData::getPostReviewDeviceId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<String, Long> idByKey = new HashMap<>();
        for (PostReviewDeviceScadaData exist : listByPostReviewDeviceIds(deviceIds)) {
            idByKey.put(dataKey(exist.getPostReviewDeviceId(), exist.getDataTime()), exist.getId());
        }
        for (PostReviewDeviceScadaData data : dataList) {
            Long id = idByKey.get(dataKey(data.getPostReviewDeviceId(), data.getDataTime()));
            if (id != null) {
                data.setId(id);
            }
        }
        int batchSize = 1000;
        for (int from = 0; from < dataList.size(); from += batchSize) {
            int to = Math.min(from + batchSize, dataList.size());
            saveOrUpdateBatch(dataList.subList(from, to), batchSize);
        }
        log.info("Scada数据入库完成, postReviewId={}, 条数={}, 非法行={}", postReviewId, dataList.size(), invalidRowCount);
    }

    private String dataKey(Long deviceId, LocalDateTime dataTime) {
        return deviceId + "|" + dataTime;
    }

    @Override
    public boolean saveOrUpdateBatch(Collection<PostReviewDeviceScadaData> entityList, int batchSize) {
        boolean saved = super.saveOrUpdateBatch(entityList, batchSize);
        evictAfterCommit(entityList);
        return saved;
    }

    @Override
    public boolean saveBatch(Collection<PostReviewDeviceScadaData> entityList, int batchSize) {
        boolean saved = super.saveBatch(entityList, batchSize);
        evictAfterCommit(entityList);
        return saved;
    }

    private List<PostReviewDeviceScadaData> listFromDb(Long postReviewDeviceId) {
        return list(new LambdaQueryWrapper<PostReviewDeviceScadaData>()
                .eq(PostReviewDeviceScadaData::getPostReviewDeviceId, postReviewDeviceId)
                .orderByAsc(PostReviewDeviceScadaData::getDataTime)
                .orderByAsc(PostReviewDeviceScadaData::getId));
    }

    private List<PostReviewDeviceScadaData> readCache(String cacheKey) {
        try {
            String json = redisTemplate.opsForValue().get(cacheKey);
            if (json == null) {
                return null;
            }
            return JsonUtils.parseArray(json, PostReviewDeviceScadaData.class);
        } catch (Exception e) {
            log.warn("读取Scada缓存失败, key={}", cacheKey, e);
            return null;
        }
    }

    private void writeCache(String cacheKey, List<PostReviewDeviceScadaData> dataList) {
        try {
            redisTemplate.opsForValue().set(cacheKey, JsonUtils.toJsonString(dataList), CACHE_TTL_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("写入Scada缓存失败, key={}, size={}", cacheKey, dataList.size(), e);
        }
    }

    private void evictAfterCommit(Collection<PostReviewDeviceScadaData> dataList) {
        if (CollUtil.isEmpty(dataList)) {
            return;
        }
        Set<Long> deviceIds = dataList.stream()
                .map(PostReviewDeviceScadaData::getPostReviewDeviceId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (deviceIds.isEmpty()) {
            return;
        }
        Runnable evict = () -> evictByDeviceIds(deviceIds);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    evict.run();
                }
            });
            return;
        }
        evict.run();
    }

    private void evictByDeviceIds(Set<Long> deviceIds) {
        try {
            List<String> keys = postReviewDeviceService.listByIds(deviceIds).stream()
                    .filter(device -> device.getPostReviewId() != null && device.getId() != null)
                    .map(device -> cacheKey(device.getPostReviewId(), device.getId()))
                    .collect(Collectors.toList());
            if (CollUtil.isNotEmpty(keys)) {
                redisTemplate.delete(keys);
                log.info("已清理Scada缓存, keys={}", keys);
            }
        } catch (Exception e) {
            log.warn("清理Scada缓存失败, deviceIds={}", deviceIds, e);
        }
    }

    private String cacheKey(Long postReviewId, Long postReviewDeviceId) {
        return CACHE_KEY_PREFIX + postReviewId + ":" + postReviewDeviceId;
    }
}
