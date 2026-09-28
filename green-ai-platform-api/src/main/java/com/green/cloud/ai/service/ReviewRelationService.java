package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.ReviewRelationAddReqDTO;
import com.green.cloud.ai.api.dto.req.ReviewRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.api.dto.resp.ReviewRelationVO;
import com.green.cloud.ai.entity.ReviewRelation;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 * <p>
 * 智能评审报告关联表 服务接口
 * </p>
 *
 * @author glei
 */
public interface ReviewRelationService {

    /**
     * 新增智能评审报告关联
     *
     * @param addReqDTO 新增请求DTO
     * @return 主键ID
     */
    void saveAndUpateReviewRelation(ReviewRelationAddReqDTO addReqDTO);


    /**
     * 根据ID删除智能评审报告关联
     *
     * @param id 主键ID
     * @return 是否成功
     */
    Boolean deleteById(Long id);


    /**
     * 根据智能评审项目id删除关联
     *
     * @param reviewProjectId 智能评审项目id
     * @return 是否成功
     */
    Boolean deleteByReviewProjectId(Long reviewProjectId);

    /**
     * 根据智能评审项目id查询
     *
     * @param reviewProjectId 智能评审项目id
     * @return 是否成功
     */
    ReviewRelation getReviewRelationByReviewProjectId(Long reviewProjectId);

    /**
     * 根据ID获取智能评审报告关联详情
     *
     * @param reviewId 智能评审ID
     * @return 关联VO
     */
    ProjectRelationRespDTO getReviewRelationByReviewId(Long reviewId);


    /**
     * 分页查询智能评审报告关联
     *
     * @param pageReqVO 分页查询请求
     * @return 分页结果
     */
    PageResult<ReviewRelationVO> getReviewRelationPage(ReviewRelationPageReqVO pageReqVO);
}