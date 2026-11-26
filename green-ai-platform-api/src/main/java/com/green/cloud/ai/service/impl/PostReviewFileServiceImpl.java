package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewFile;
import com.green.cloud.ai.mapper.PostReviewFileMapper;
import com.green.cloud.ai.service.PostReviewFileService;
import com.green.cloud.framework.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 后评价资料文件 服务实现类
 */
@Slf4j
@Service
public class PostReviewFileServiceImpl extends ServiceImpl<PostReviewFileMapper, PostReviewFile>
        implements PostReviewFileService {

    @Override
    @Transactional
    public Long createPostReviewFile(PostReviewFile entity) {
        save(entity);
        return entity.getId();
    }

    @Override
    public void updatePostReviewFile(PostReviewFile entity) {
        if (entity.getId() == null) {
            throw new ServiceException(400, "更新参数缺少ID");
        }
        if (getById(entity.getId()) == null) {
            throw new ServiceException(400, "后评价资料文件不存在: " + entity.getId());
        }
        updateById(entity);
    }

    @Override
    public void deletePostReviewFile(Long id) {
        if (getById(id) == null) {
            throw new ServiceException(400, "后评价资料文件不存在: " + id);
        }
        removeById(id);
    }

    @Override
    public PostReviewFile getPostReviewFile(Long id) {
        PostReviewFile entity = getById(id);
        if (entity == null) {
            throw new ServiceException(400, "后评价资料文件不存在: " + id);
        }
        return entity;
    }

    @Override
    public List<PostReviewFile> listByPostReviewId(Long postReviewId) {
        if (postReviewId == null) {
            throw new ServiceException(400, "查询参数缺少后评价ID");
        }
        LambdaQueryWrapper<PostReviewFile> wrapper = new LambdaQueryWrapper<PostReviewFile>()
                .eq(PostReviewFile::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewFile::getFileType)
                .orderByAsc(PostReviewFile::getId);
        return list(wrapper);
    }

    @Override
    public void removeByPostReviewIdAndFileType(Long postReviewId, Integer fileType) {
        LambdaQueryWrapper<PostReviewFile> wrapper = new LambdaQueryWrapper<PostReviewFile>()
                .eq(PostReviewFile::getPostReviewId, postReviewId)
                .eq(PostReviewFile::getFileType, fileType);
        remove(wrapper);
    }
}
