package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewFile;

import java.util.List;

/**
 * 后评价资料文件 服务接口
 */
public interface PostReviewFileService extends IService<PostReviewFile> {

    /**
     * 新增后评价资料文件
     *
     * @return 新记录ID
     */
    Long createPostReviewFile(PostReviewFile entity);

    /**
     * 根据ID更新后评价资料文件
     */
    void updatePostReviewFile(PostReviewFile entity);

    /**
     * 根据ID删除后评价资料文件（逻辑删除）
     */
    void deletePostReviewFile(Long id);

    /**
     * 根据ID查询后评价资料文件详情
     */
    PostReviewFile getPostReviewFile(Long id);

    /**
     * 查询某后评价下的所有资料文件
     */
    List<PostReviewFile> listByPostReviewId(Long postReviewId);

    /**
     * 删除某后评价下指定文件类型的资料文件（逻辑删除）
     */
    void removeByPostReviewIdAndFileType(Long postReviewId, Integer fileType);
}
