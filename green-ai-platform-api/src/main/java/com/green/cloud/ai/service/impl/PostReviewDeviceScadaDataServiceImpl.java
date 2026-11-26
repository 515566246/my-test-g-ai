package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewDeviceScadaData;
import com.green.cloud.ai.mapper.PostReviewDeviceScadaDataMapper;
import com.green.cloud.ai.service.PostReviewDeviceScadaDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 后评价风机Scada数据 服务实现类
 */
@Slf4j
@Service
public class PostReviewDeviceScadaDataServiceImpl extends ServiceImpl<PostReviewDeviceScadaDataMapper, PostReviewDeviceScadaData>
        implements PostReviewDeviceScadaDataService {

    @Override
    public List<PostReviewDeviceScadaData> listByPostReviewDeviceIds(List<Long> postReviewDeviceIds) {
        if (CollUtil.isEmpty(postReviewDeviceIds)) {
            return Collections.emptyList();
        }
        return list(new LambdaQueryWrapper<PostReviewDeviceScadaData>()
                .in(PostReviewDeviceScadaData::getPostReviewDeviceId, postReviewDeviceIds));
    }
}
