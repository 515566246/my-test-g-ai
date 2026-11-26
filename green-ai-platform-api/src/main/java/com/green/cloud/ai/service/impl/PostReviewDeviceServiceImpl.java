package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewDevice;
import com.green.cloud.ai.mapper.PostReviewDeviceMapper;
import com.green.cloud.ai.service.PostReviewDeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价风机设备 服务实现类
 */
@Slf4j
@Service
public class PostReviewDeviceServiceImpl extends ServiceImpl<PostReviewDeviceMapper, PostReviewDevice>
        implements PostReviewDeviceService {

    @Override
    public List<PostReviewDevice> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewDevice>()
                .eq(PostReviewDevice::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewDevice::getId));
    }
}
