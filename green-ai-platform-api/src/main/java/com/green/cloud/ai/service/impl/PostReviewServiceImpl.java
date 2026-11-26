package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.PostReviewPageReqVO;
import com.green.cloud.ai.controller.dto.PostReviewSaveOrUpDateDTO;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.PostReview;
import com.green.cloud.ai.entity.PostReviewFile;
import com.green.cloud.ai.enums.PostReviewFileEnum;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.ai.enums.report.ReportTypeEnum;
import com.green.cloud.ai.mapper.PostReviewMapper;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.ai.service.PostReviewFileService;
import com.green.cloud.ai.service.PostReviewService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 后评价 服务实现类
 */
@Slf4j
@Service
public class PostReviewServiceImpl extends ServiceImpl<PostReviewMapper, PostReview>
        implements PostReviewService {

    @Resource
    private PostReviewFileService postReviewFileService;

    @Resource
    private AiProjectReportService aiProjectReportService;

    @Override
    @Transactional
    public Long createPostReview(PostReviewSaveOrUpDateDTO postReviewSaveDTO) {
        if (postReviewSaveDTO.getAiProjectId() == null) {
            throw new ServiceException(400, "新增参数缺少ai项目ID");
        }

        // 1. 保存后评价主表
        PostReview entity = new PostReview();
        BeanUtils.copyProperties(postReviewSaveDTO, entity);
        save(entity);
        Long postReviewId = entity.getId();

        // 2. 保存资料文件
        saveFiles(postReviewId, postReviewSaveDTO.getPostFileList());

        // 3.在 ai_project_report 创建关联关系数据（后评价报告）
        createReportRelation(postReviewSaveDTO.getAiProjectId(), postReviewId);

        return postReviewId;
    }

    @Override
    @Transactional
    public void updatePostReview(PostReviewSaveOrUpDateDTO postReviewUpdateDTO) {
        if (postReviewUpdateDTO.getPostReviewId() == null) {
            throw new ServiceException(400, "更新参数缺少ID");
        }
        if (getById(postReviewUpdateDTO.getPostReviewId()) == null) {
            throw new ServiceException(400, "后评价不存在: " + postReviewUpdateDTO.getPostReviewId());
        }

        // 1. 更新后评价主表
        PostReview entity = new PostReview();
        BeanUtils.copyProperties(postReviewUpdateDTO, entity);
        entity.setId(postReviewUpdateDTO.getPostReviewId());
        updateById(entity);

        // 2. 文件有更新时（saveOrUpdateFlag=1），按文件类型先删除再新增
        updateFiles(postReviewUpdateDTO.getPostReviewId(), postReviewUpdateDTO.getPostFileList());
    }

    @Override
    public void deletePostReview(Long id) {
        if (getById(id) == null) {
            throw new ServiceException(400, "后评价不存在: " + id);
        }
        removeById(id);
    }

    @Override
    public PostReview getPostReview(Long id) {
        PostReview entity = getById(id);
        if (entity == null) {
            throw new ServiceException(400, "后评价不存在: " + id);
        }
        return entity;
    }

    @Override
    public PageResult<PostReview> getPostReviewPage(PostReviewPageReqVO pageReqVO) {
        Page<PostReview> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<PostReview> wrapper = new LambdaQueryWrapper<PostReview>()
                .eq(pageReqVO.getDeviceCode() != null, PostReview::getDeviceCode, pageReqVO.getDeviceCode())
                .orderByDesc(PostReview::getId);
        Page<PostReview> pageResult = page(page, wrapper);
        List<PostReview> records = pageResult.getRecords();
        return new PageResult<>(records, pageResult.getTotal());
    }

    /**
     * 保存资料文件列表
     */
    private void saveFiles(Long postReviewId, List<PostReviewSaveOrUpDateDTO.PostFile> postFileList) {
        if (CollUtil.isEmpty(postFileList)) {
            return;
        }
        List<PostReviewFile> fileList = postFileList.stream()
                .map(postFile -> buildFileEntity(postReviewId, postFile))
                .collect(Collectors.toList());
        postReviewFileService.saveBatch(fileList);
    }

    /**
     * 更新资料文件：saveOrUpdateFlag=1 的文件按类型先删除再新增，其余直接新增
     */
    private void updateFiles(Long postReviewId, List<PostReviewSaveOrUpDateDTO.PostFile> postFileList) {
        if (CollUtil.isEmpty(postFileList)) {
            return;
        }
        // 有更新标记的文件类型，先删除该类型下的旧数据
        List<Integer> updateFileTypes = postFileList.stream()
                .filter(postFile -> Objects.equals(postFile.getSaveOrUpdateFlag(), 1))
                .map(PostReviewSaveOrUpDateDTO.PostFile::getFileType)
                .distinct()
                .collect(Collectors.toList());
        updateFileTypes.forEach(fileType ->
                postReviewFileService.removeByPostReviewIdAndFileType(postReviewId, fileType));

        // 再统一保存本次提交的文件
        saveFiles(postReviewId, postFileList);
    }

    private PostReviewFile buildFileEntity(Long postReviewId, PostReviewSaveOrUpDateDTO.PostFile postFile) {
        if (postFile.getFileType() == null || PostReviewFileEnum.getByCode(postFile.getFileType()) == null) {
            throw new ServiceException(400, "非法的文件类型: " + postFile.getFileType());
        }
        return new PostReviewFile()
                .setPostReviewId(postReviewId)
                .setFileType(postFile.getFileType())
                .setFileName(postFile.getFileName())
                .setFilePath(postFile.getFilePath())
                .setFileSuffix(postFile.getFileSuffix());
    }

    /**
     * 在 ai_project_report 创建后评价关联关系数据
     */
    private void createReportRelation(Long aiProjectId, Long postReviewId) {
        AiProjectReport report = new AiProjectReport();
        report.setAiProjectId(aiProjectId);
        report.setPostReviewId(postReviewId);
        report.setReportType(ReportTypeEnum.POST_EVALUATION.getCode());
        report.setSourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode());
        aiProjectReportService.createReport(report);
    }
}
