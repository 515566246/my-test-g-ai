package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.AiProjectReviewStatusUpdateReqVO;
import com.green.cloud.ai.api.dto.req.ZwApprovalCallbackReqVO;
import com.green.cloud.ai.api.dto.req.ai.*;
import com.green.cloud.ai.api.dto.resp.ai.OverviewStatisticsRespVO;
import com.green.cloud.ai.api.dto.resp.ai.ProjectOverlapRespVO;
import com.green.cloud.ai.api.dto.resp.ai.ProvinceStatisticsRespVO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.CalculationTask;
import com.green.cloud.framework.common.pojo.PageResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *  服务接口
 */
public interface AiProjectService extends IService<AiProject> {


    @Transactional(rollbackFor = Exception.class)
    Long createByUser(AiProjectCreateByUserReqVO reqVO);

    @Transactional(rollbackFor = Exception.class)
    List<Long> createByCallback(CalculationTask task, List<AiProjectCreateReqVO> callbackDataList);

    Long createAiProject(AiProject entity);

    void updateAiProject(AiProject entity);

    void deleteAiProject(Long id);

    AiProject getAiProject(Long id);

    PageResult<AiProjectRespDTO> getAiProjectPage(AiProjectPageReqVO pageQuery);

    List<AiProject> list(AiProjectPageReqVO pageQuery);

    List<AiProject> listForConfig(Byte isAssigned, Byte isVerified);

    AiProject getAiProjectByCode(String projectCode);
    /**
     * 统计接口1：获取某省下各市的容量统计
     */
    List<ProvinceStatisticsRespVO> getProvinceStatistics(ProvinceStatisticsReqVO reqVO);

    /**
     * 统计接口2：获取指定区域和阶段的多维统计数据
     */
    OverviewStatisticsRespVO getOverviewStatistics(OverviewStatisticsReqVO reqVO);

    void updateVerifyInfo(AiProjectVerifyUpdateReqVO updateReqVO);

    @Transactional(rollbackFor = Exception.class)
    void updateManagerInfo(AiProjectManagerUpdateReqVO updateReqVO);

    /**
     * 检测项目区域交叉（基于风机/升压站点位距离）。
     *
     * @param projectId 项目 ID
     * @return 交叉检测结果
     */
    ProjectOverlapRespVO checkProjectOverlap(Long projectId);

    /**
     * 检测项目区域交叉（基于场区多边形是否相交）。
     *
     * @param currentProject 当前项目，使用其 coordinate 场区范围
     * @return 交叉检测结果
     */
    ProjectOverlapRespVO checkProjectOverlap(AiProject currentProject);

    void updateProjectStage(AiProjectStageUpdateReqVO updateReqVO);

    void checkRequiredFilesAndProceed(AiProjectStageUpdateReqVO reqVO);

    void updateReviewStatus(AiProjectReviewStatusUpdateReqVO reqVO);

    void handleZwApprovalCallback(ZwApprovalCallbackReqVO reqVO);

    int deletePreliminaryProjectsByRegion(List<AiProjectCreateReqVO> callbackData);
}