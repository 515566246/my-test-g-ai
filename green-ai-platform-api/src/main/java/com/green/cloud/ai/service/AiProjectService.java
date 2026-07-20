package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ai.AiProjectCreateByUserReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectCreateReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectPageReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectRespDTO;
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
}