package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ai.AiProjectCreateReqVO;
import com.green.cloud.ai.api.dto.resp.ai.CalculationTaskPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.CalculationTaskRespDTO;
import com.green.cloud.ai.entity.CalculationTask;
import com.green.cloud.framework.common.pojo.PageResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *  服务接口
 */
public interface CalculationTaskService extends IService<CalculationTask> {

    String createCalculationTask(CalculationTask entity);


    @Transactional(rollbackFor = Exception.class)
    void retryCalculationTask(String taskId);

    void updateCalculationTask(CalculationTask entity);

    void deleteCalculationTask(Long id);

    CalculationTask getCalculationTask(Long id);

    PageResult<CalculationTaskRespDTO> getCalculationTaskPage(CalculationTaskPageReqVO pageQuery);

    @Transactional(rollbackFor = Exception.class)
    String generateNewTaskId();

    @Transactional(rollbackFor = Exception.class)
    void executeCalculation(String taskId);

    @Transactional(rollbackFor = Exception.class)
    void cancelCalculationTask(String taskId);

    @Transactional(rollbackFor = Exception.class)
    void handleCallback(String taskId, List<AiProjectCreateReqVO> callbackData);
}