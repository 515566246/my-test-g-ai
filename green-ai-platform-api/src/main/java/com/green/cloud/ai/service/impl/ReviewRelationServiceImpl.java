package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.ReviewRelationAddReqDTO;
import com.green.cloud.ai.api.dto.req.ReviewRelationUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.ReviewRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.api.dto.resp.ReviewRelationVO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.entity.ReviewRelation;
import com.green.cloud.ai.enums.ProjectRelationCreateTypeEnum;
import com.green.cloud.ai.mapper.ReviewRelationMapper;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.ai.service.ReviewRelationService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.product.wind.api.project.ProjectApi;
import com.green.cloud.product.wind.api.project.ProjectDetailApi;
import com.green.cloud.product.wind.api.project.ProjectGeographicApi;
import com.green.cloud.product.wind.api.project.dto.resp.ProjectBaseRespDTO;
import com.green.cloud.product.wind.api.project.dto.resp.ProjectGeographicInfoRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 智能评审报告关联表 服务实现类
 * </p>
 *
 * @author glei
 */
@Slf4j
@Service
public class ReviewRelationServiceImpl implements ReviewRelationService {

    @Autowired
    private ReviewRelationMapper reviewRelationMapper;

    @Autowired
    private ProjectApi projectApi; // Feign客户端
    @Autowired
    private AiProjectService aiProjectService;
    @Autowired
    private ProjectDetailApi projectDetailApi; // Feign客户端
    @Resource
    private ProjectRelationService projectRelationService;
    @Autowired
    private ProjectGeographicApi projectGeographicApi;


    @Override
    @Transactional
    public void saveAndUpateReviewRelation(ReviewRelationAddReqDTO addReqDTO) {
        // 校验关联是否已存在
        ReviewRelation result = checkDuplicate(addReqDTO.getAiProjectId(), addReqDTO.getOriginalProjectId(),
                addReqDTO.getReviewProjectId(), null);
        ProjectGeographicInfoRespDTO projectGeographicInfo = projectGeographicApi.getProjectGeoByProjectId(addReqDTO.getReviewProjectId()).getCheckedData();

        if (Objects.isNull(result)) {
            ReviewRelation entity = new ReviewRelation();
            entity.setCityCode(projectGeographicInfo.getCityCode());
            entity.setProvinceCode(projectGeographicInfo.getProvinceCode());
            entity.setDistrictCode(projectGeographicInfo.getDistrictCode());
            BeanUtils.copyProperties(addReqDTO, entity);
            reviewRelationMapper.insert(entity);
        }else{
            result.setCityCode(projectGeographicInfo.getCityCode());
            result.setProvinceCode(projectGeographicInfo.getProvinceCode());
            result.setDistrictCode(projectGeographicInfo.getDistrictCode());
            reviewRelationMapper.updateById(result);
        }

        //插入关联信息表
        saveAndProjectRelation(addReqDTO.getAiProjectId(), addReqDTO.getReviewProjectId());

    }

    public void saveAndProjectRelation(Long aiProjectId, Long projectId) {
        ProjectRelation relation = new ProjectRelation();
        relation.setAiProjectId(aiProjectId);
        relation.setReportProjectId(projectId);
        relation.setCreateType(ProjectRelationCreateTypeEnum.AI_REVIEW.getCode()); // 智能评审
        // 装机容量：project_relation 的本期/总规划容量均取 ai_project.currentProjectCapacity
        AiProject aiProject = aiProjectService.getAiProject(aiProjectId);
        if (Objects.nonNull(aiProject) && Objects.nonNull(aiProject.getCurrentProjectCapacity())) {
            BigDecimal capacity = aiProject.getCurrentProjectCapacity();
            relation.setCurrentProjectCapacity(capacity);
            relation.setTotalProjectCapacity(capacity);
        } else {
            log.warn("[项目关联] ai_project 容量为空，跳过容量字段写入, aiProjectId={}", aiProjectId);
        }
        // 获取可研项目编号，通过 Feign 查询
        String projectCode = null;
        try {
            // 假设 ProjectApi 中有根据ID查询项目的方法，返回 ProjectBaseRespDTO
            ProjectBaseRespDTO projectInfo = projectApi.getById(projectId).getCheckedData();
            if (projectInfo != null) {
                projectCode = projectInfo.getProjectCode();
                relation.setReportProjectName(projectInfo.getProjectName());
            }

        } catch (Exception e) {
            log.warn("获取可研项目编号失败，projectId: {}", projectId, e);
            // 不抛出异常，允许继续保存，编号留空
        }
        relation.setReportProjectCode(projectCode);

        ProjectRelation existRelation = projectRelationService.getReviewProjectByParams(aiProjectId, projectId, ProjectRelationCreateTypeEnum.USER.getCode());
        if (Objects.nonNull(existRelation)) {
            existRelation.setCurrentProjectCapacity(relation.getCurrentProjectCapacity());
            existRelation.setTotalProjectCapacity(relation.getTotalProjectCapacity());
            existRelation.setReportProjectName(relation.getReportProjectName());
            existRelation.setReportProjectCode(relation.getReportProjectCode());
            existRelation.setCreateType(ProjectRelationCreateTypeEnum.AI_REVIEW.getCode());
            projectRelationService.updateProjectRelation(existRelation);
        }else{
            relation.setCreateType(ProjectRelationCreateTypeEnum.AI_REVIEW.getCode());
            projectRelationService.createProjectRelation(relation);
        }
        log.info("项目关联关系保存成功，陕西项目ID: {}, 可研项目ID: {}, 可研项目编号: {}",
                aiProjectId, projectId, projectCode);
    }


    @Override
    @Transactional
    public Boolean deleteById(Long id) {
        ReviewRelation entity = reviewRelationMapper.selectById(id);
        if (Objects.isNull(entity)) {
            log.warn("该id:{}数据不存在", id);
            return false;
        }
        reviewRelationMapper.deleteById(id);
        projectRelationService.deleteProjectRelation(entity.getReviewProjectId(),ProjectRelationCreateTypeEnum.AI_REVIEW.getCode());
        return true;
    }

    @Override
    @Transactional
    public Boolean deleteByReviewProjectId(Long reviewProjectId) {
        LambdaQueryWrapper<ReviewRelation> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ReviewRelation::getReviewProjectId, reviewProjectId);
        List<ReviewRelation> list = reviewRelationMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            log.warn("根据 reviewProjectId={} 未查询到智能评审报告关联数据", reviewProjectId);
            return false;
        }

        List<Long> ids = list.stream().map(ReviewRelation::getId).toList();
        reviewRelationMapper.deleteBatchIds(ids);
        projectRelationService.deleteProjectRelation(reviewProjectId,ProjectRelationCreateTypeEnum.AI_REVIEW.getCode());
        return true;
    }

    @Override
    public ReviewRelation getReviewRelationByReviewProjectId(Long reviewProjectId) {
        LambdaQueryWrapper<ReviewRelation> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ReviewRelation::getReviewProjectId, reviewProjectId);
        List<ReviewRelation> list = reviewRelationMapper.selectList(wrapper);
        ReviewRelation reviewRelation = list.get(0);
        return reviewRelation;
    }

    @Override
    public ProjectRelationRespDTO getReviewRelationByReviewId(Long reviewProjectId) {
        LambdaQueryWrapper<ReviewRelation> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ReviewRelation::getReviewProjectId, reviewProjectId);
        ReviewRelation entity = reviewRelationMapper.selectOne(wrapper);
        if (Objects.isNull(entity)) {
            return null;
        }
        ProjectRelation existRelation = projectRelationService.getReviewProjectByParams(entity.getAiProjectId(), entity.getReviewProjectId(), ProjectRelationCreateTypeEnum.AI_REVIEW.getCode());
        return BeanUtil.copyProperties(existRelation, ProjectRelationRespDTO.class);
    }


    @Override
    public PageResult<ReviewRelationVO> getReviewRelationPage(ReviewRelationPageReqVO pageReqVO) {
        Page<ReviewRelation> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());

        IPage<ReviewRelationVO> pageResult = reviewRelationMapper.selectReviewRelationPage(page, pageReqVO);

        List<ReviewRelationVO> records = pageResult.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(Collections.emptyList(), pageResult.getTotal());
        }

        return new PageResult<>(records, pageResult.getTotal());
    }

    /**
     * 校验关联是否已存在
     */
    private ReviewRelation checkDuplicate(Long aiProjectId, Long originalProjectId, Long reviewProjectId, Long excludeId) {
        LambdaQueryWrapper<ReviewRelation> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ReviewRelation::getAiProjectId, aiProjectId);
        wrapper.eq(ReviewRelation::getOriginalProjectId, originalProjectId);
        wrapper.eq(ReviewRelation::getReviewProjectId, reviewProjectId);
        if (excludeId != null) {
            wrapper.ne(ReviewRelation::getId, excludeId);
        }
        ReviewRelation result = reviewRelationMapper.selectOne(wrapper);

        return result;
    }

    /**
     * 构建VO
     */
    private ReviewRelationVO buildReviewRelationVO(ReviewRelation entity) {
        ReviewRelationVO vo = new ReviewRelationVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

}