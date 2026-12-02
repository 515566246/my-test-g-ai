package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.PostReviewPageReqVO;
import com.green.cloud.ai.controller.dto.PostReviewSaveOrUpDateDTO;
import com.green.cloud.ai.entity.PostReview;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 后评价 服务接口
 */
public interface PostReviewService extends IService<PostReview> {

    /**
     * 新增后评价
     *
     * @return 新记录ID
     */
    Long createPostReview(PostReviewSaveOrUpDateDTO entity);

    /**
     * 根据ID更新后评价
     */
    void updatePostReview(PostReviewSaveOrUpDateDTO entity);

    /**
     * 根据ID删除后评价（逻辑删除）
     */
    void deletePostReview(Long id);

    /**
     * 根据ID查询后评价详情
     */
    PostReview getPostReview(Long id);

    /**
     * 分页查询后评价
     */
    PageResult<PostReview> getPostReviewPage(PostReviewPageReqVO pageReqVO);

    /**
     * 解析后评价资料文件（风机坐标 Excel、各风机 Scada CSV）并入库
     */
    void parsePostReviewFiles(Long postReviewId);

    /**
     * 按后评价ID和文件类型查询已入库的解析数据
     */
    List<Object> listFileDataByType(Long postReviewId, Integer fileType);

    void startCalPostReview(Long id);
}
