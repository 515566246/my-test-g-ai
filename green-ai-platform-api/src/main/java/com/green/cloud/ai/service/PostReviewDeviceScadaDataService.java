package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewDeviceScadaData;

import java.util.List;

/**
 * 后评价风机Scada数据 服务接口
 */
public interface PostReviewDeviceScadaDataService extends IService<PostReviewDeviceScadaData> {

    /**
     * 按风机设备ID列表查询已入库的Scada数据
     */
    List<PostReviewDeviceScadaData> listByPostReviewDeviceIds(List<Long> postReviewDeviceIds);

    /**
     * 按后评价ID查询已入库的Scada数据
     */
    List<PostReviewDeviceScadaData> listByPostReviewId(Long postReviewId);

    /**
     * 按后评价（项目）和风机查询 Scada 数据，优先读缓存
     */
    List<PostReviewDeviceScadaData> listByPostReviewIdAndDeviceId(Long postReviewId, Long postReviewDeviceId);

    /**
     * 按风机和时间匹配已有记录后分批入库
     */
    void saveParsedData(Long postReviewId, List<PostReviewDeviceScadaData> dataList, int invalidRowCount);
}
