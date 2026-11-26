package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewDevice;
import com.green.cloud.ai.entity.PostReviewDeviceScadaData;
import com.green.cloud.ai.mapper.PostReviewDeviceScadaDataMapper;
import com.green.cloud.ai.service.PostReviewDeviceScadaDataService;
import com.green.cloud.ai.service.PostReviewDeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 后评价风机Scada数据 服务实现类
 */
@Slf4j
@Service
public class PostReviewDeviceScadaDataServiceImpl extends ServiceImpl<PostReviewDeviceScadaDataMapper, PostReviewDeviceScadaData>
        implements PostReviewDeviceScadaDataService {

    @Resource
    private PostReviewDeviceService postReviewDeviceService;

    @Override
    public List<PostReviewDeviceScadaData> listByPostReviewDeviceIds(List<Long> postReviewDeviceIds) {
        if (CollUtil.isEmpty(postReviewDeviceIds)) {
            return Collections.emptyList();
        }
        return list(new LambdaQueryWrapper<PostReviewDeviceScadaData>()
                .in(PostReviewDeviceScadaData::getPostReviewDeviceId, postReviewDeviceIds));
    }

    @Override
    public List<PostReviewDeviceScadaData> listByPostReviewId(Long postReviewId) {
        List<PostReviewDevice> devices = postReviewDeviceService.listByPostReviewId(postReviewId);
        if (CollUtil.isEmpty(devices)) {
            return Collections.emptyList();
        }
        List<Long> deviceIds = devices.stream()
                .map(PostReviewDevice::getId)
                .collect(Collectors.toList());
        return listByPostReviewDeviceIds(deviceIds);
    }
}
