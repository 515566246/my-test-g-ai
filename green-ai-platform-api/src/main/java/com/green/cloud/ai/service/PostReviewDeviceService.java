package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewDevice;

import java.util.List;

/**
 * 后评价风机设备 服务接口
 */
public interface PostReviewDeviceService extends IService<PostReviewDevice> {

    /**
     * 查询某后评价下的全部风机设备
     */
    List<PostReviewDevice> listByPostReviewId(Long postReviewId);
}
