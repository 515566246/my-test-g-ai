package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ai.AiProjectCreateReqVO;
import com.green.cloud.ai.api.dto.resp.ai.CalculationTaskPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.CalculationTaskRespDTO;
import com.green.cloud.ai.controller.dto.CalculationTaskRequestDTO;
import com.green.cloud.ai.controller.dto.WindSpeedDeviceDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.CalculationTask;
import com.green.cloud.ai.entity.SiteSelectionConfig;
import com.green.cloud.ai.enums.CalculationTaskEnum;
import com.green.cloud.ai.infrastructure.configuration.WuhuanConfig;
import com.green.cloud.ai.mapper.CalculationTaskMapper;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.CalculationTaskService;
import com.green.cloud.ai.service.SiteSelectionConfigService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *  服务实现类
 */
@Slf4j
@Service
public class CalculationTaskServiceImpl extends ServiceImpl<CalculationTaskMapper, CalculationTask> implements CalculationTaskService {

    @Autowired
    private SiteSelectionConfigService siteSelectionConfigService;

    @Autowired
    private AiProjectService aiProjectService;

    @Autowired
    private WuhuanConfig wuhuanConfig;
    @Autowired
    private  RestTemplate restTemplate;

    private static final String TASK_PREFIX = "TASK";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");


    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createCalculationTask(CalculationTask entity) {
        // 1. 基础校验与数据准备
        SiteSelectionConfig lastSiteSelectionConfig = siteSelectionConfigService.getLastSiteSelectionConfig();
        entity.setConfigContent(lastSiteSelectionConfig);
        entity.setCalculationStatus(CalculationTaskEnum.IN_PROGRESS.getCode());
        entity.setTaskId(generateNewTaskId());

        // 2. 插入任务记录
        baseMapper.insert(entity);

        try {
            // 3. 调用核心执行逻辑
            executeCalculation(entity.getTaskId());
        } catch (Exception e) {
            log.error("创建任务后调用接口失败, taskId: {}", entity.getTaskId(), e);
            // 抛出异常以触发事务回滚（如果希望任务创建也回滚，则抛出；否则捕获异常仅更新状态）
            throw new RuntimeException("任务创建失败", e);
        }

        return entity.getTaskId();
    }

    /**
     * 单独调用 / 重复调用
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void retryCalculationTask(String taskId) {
        CalculationTask task = getTaskByTaskId(taskId);
        if (task == null) {
            throw new IllegalArgumentException("任务不存在，ID: " + taskId);
        }
        // 重新将状态置为进行中
        task.setCalculationStatus(CalculationTaskEnum.IN_PROGRESS.getCode());
        task.setFailureReason(null);
        baseMapper.updateById(task);

        executeCalculation(taskId);
    }


    @Override
    public void updateCalculationTask(CalculationTask entity) {
        baseMapper.updateById(entity);
    }

    @Override
    public void deleteCalculationTask(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public CalculationTask getCalculationTask(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public PageResult<CalculationTaskRespDTO> getCalculationTaskPage(CalculationTaskPageReqVO pageQuery) {
        LambdaQueryWrapperX<CalculationTask> queryWrapper = new LambdaQueryWrapperX<>();

//        queryWrapper.eqIfPresent(CalculationTask::getId, pageQuery.getId());
//        queryWrapper.eqIfPresent(CalculationTask::getTaskId, pageQuery.getTaskId());
//        queryWrapper.eqIfPresent(CalculationTask::getCalculationAreaCode, pageQuery.getCalculationAreaCode());
//        queryWrapper.eqIfPresent(CalculationTask::getCalculationStatus, pageQuery.getCalculationStatus());
//        queryWrapper.eqIfPresent(CalculationTask::getStartTime, pageQuery.getStartTime());
//        queryWrapper.eqIfPresent(CalculationTask::getEndTime, pageQuery.getEndTime());
//        queryWrapper.eqIfPresent(CalculationTask::getConfigContent, pageQuery.getConfigContent());
//        queryWrapper.eqIfPresent(CalculationTask::getThirdPartyApiUrl, pageQuery.getThirdPartyApiUrl());
//        queryWrapper.eqIfPresent(CalculationTask::getFailureReason, pageQuery.getFailureReason());
//        queryWrapper.eqIfPresent(CalculationTask::getRequestParams, pageQuery.getRequestParams());
//        queryWrapper.eqIfPresent(CalculationTask::getThirdPartyApiResponse, pageQuery.getThirdPartyApiResponse());
//        queryWrapper.eqIfPresent(CalculationTask::getCallbackData, pageQuery.getCallbackData());
//        queryWrapper.eqIfPresent(CalculationTask::getCallbackTime, pageQuery.getCallbackTime());
        queryWrapper.orderByDesc(CalculationTask::getCreateTime);


        PageResult<CalculationTask> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);


        PageResult<CalculationTaskRespDTO> pageResult = new PageResult<>();
        pageResult.setList(BeanUtil.copyToList(selectPageResult.getList(), CalculationTaskRespDTO.class));
        pageResult.setTotal(selectPageResult.getTotal());
        pageResult.setPageNo(selectPageResult.getPageNo());
        pageResult.setPageSize(selectPageResult.getPageSize());
        return pageResult;
    }


    public CalculationTask getTaskByTaskId(String taskId) {
        // 查询当前日期的最大序号
        LambdaQueryWrapper<CalculationTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CalculationTask::getTaskId, taskId)
                .last("LIMIT 1");
        CalculationTask task = this.getOne(wrapper);
        if (task == null) {
            throw new ServiceException(404,"任务不存在");
        }
        return task;
    }


    /**
     * 生成新的任务编号，自动查重并递增
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public synchronized String generateNewTaskId() {
        // 1. 获取环境标识 (如 dev, prod)
        String env = wuhuanConfig.getEnv();

        // 2. 获取当前日期
        String dateStr = LocalDate.now().format(DATE_FORMATTER);

        // 3. 构造查询前缀 (例如: TASK-dev-20231027-)
        String prefix = TASK_PREFIX + "-" + env + "-" + dateStr + "-";

        // 4. 查询当前环境、当前日期的最大序号
        LambdaQueryWrapper<CalculationTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(CalculationTask::getTaskId, prefix)
                .orderByDesc(CalculationTask::getTaskId)
                .last("LIMIT 1");

        CalculationTask lastTask = this.getOne(wrapper);

        // 5. 计算下一个序号
        int nextSequence = 1;
        if (lastTask != null && lastTask.getTaskId() != null) {
            try {
                String lastId = lastTask.getTaskId();
                // 截取最后一个横杠后的部分作为序号
                String lastSequenceStr = lastId.substring(lastId.lastIndexOf("-") + 1);
                int lastSequence = Integer.parseInt(lastSequenceStr);
                nextSequence = lastSequence + 1;
            } catch (NumberFormatException e) {
                log.warn("解析上一个任务ID序号失败，重置为1。LastID: {}", lastTask.getTaskId());
                nextSequence = 1;
            }
        }

        // 6. 格式化序号为3位数字
        String sequenceStr = String.format("%03d", nextSequence);
        String newTaskId = prefix + sequenceStr;

        // 7. 检查新生成的ID是否已存在（防止并发）
        if (this.lambdaQuery().eq(CalculationTask::getTaskId, newTaskId).exists()) {
            return generateNewTaskId(); // 递归重试
        }

        return newTaskId;
    }


    /**
     * 核心通用逻辑：组装参数、调用接口、记录结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeCalculation(String taskId) {
        // 1. 重新查询任务，确保获取最新数据
        CalculationTask task = getTaskByTaskId(taskId);
        if (task == null) {
            throw new ServiceException(400,"任务数据异常，无法找到taskId: " + taskId);
        }

        // 2. 动态获取最新的数据（确保重试时拿到最新的配置和项目列表，而非创建时的快照）
        // 如果需求是严格使用创建时的数据，这部分逻辑应改为从 task 对象中获取
        SiteSelectionConfig configToUse = task.getConfigContent();
        if (configToUse == null) {
            configToUse = siteSelectionConfigService.getLastSiteSelectionConfig();
            configToUse.setCapacity(BigDecimal.valueOf(0));
            task.setConfigContent(configToUse);
        }
        List<AiProject> aiProjects = aiProjectService.listForConfig(configToUse.getExcludeAssigned(),configToUse.getExcludeVerified());

        // 3. 组装DTO
        CalculationTaskRequestDTO requestDTO = new CalculationTaskRequestDTO();
        requestDTO.setConfigContent(configToUse);
        requestDTO.setTaskId(task.getTaskId());
        requestDTO.setAiProjects(aiProjects);
        requestDTO.setCalculationAreaCode(task.getCalculationAreaCode());
        requestDTO.setDevices(WindSpeedDeviceDTO.all());
        // 构造回调地址 (示例：根据当前任务ID构造回调路径)
//        String callbackUrl = wuhuanConfig.getTaskUrl() + "/callback/" + task.getTaskId();
//        requestDTO.setCallbackUrl(callbackUrl);

        String requestJson = null;
        try {
            // 4. 序列化请求参数并记录
            requestJson = JsonUtils.toJsonString(requestDTO);
            task.setRequestParams(requestDTO); // 更新实体中的请求参数字段
            task.setStartTime(LocalDateTime.now());
            task.setThirdPartyApiUrl(wuhuanConfig.getTaskUrl());

            // 先更新一次状态（请求开始）
            baseMapper.updateById(task);

            // 5. 发起HTTP请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestJson, headers);

            log.info("开始调用第三方计算接口，URL: {}, TaskId: {}", wuhuanConfig.getTaskUrl(), task.getTaskId());
            log.info("开始调用第三方计算接口，requestEntity: {}", requestEntity);
            ResponseEntity<String> response = restTemplate.exchange(
                    wuhuanConfig.getTaskUrl(),
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            // 6. 处理响应
            String responseBody = response.getBody();
            task.setThirdPartyApiResponse(responseBody);

            if (response.getStatusCode() == HttpStatus.OK) {
                task.setCalculationStatus(CalculationTaskEnum.IN_PROGRESS.getCode());
                log.info("接口调用成功，TaskId: {}  responseBody: {}", task.getTaskId(), responseBody);
            } else {
                task.setCalculationStatus(CalculationTaskEnum.FAILED.getCode());
                task.setFailureReason("接口返回非200状态码: " + response.getStatusCode());
                log.warn("接口调用失败，状态码: {}, TaskId: {} , responseBody: {}", response.getStatusCode(), task.getTaskId(), responseBody);
            }

        } catch (Exception e) {
            log.error("调用接口发生异常，TaskId: {}", task.getTaskId(), e);
            task.setCalculationStatus(CalculationTaskEnum.FAILED.getCode());
            task.setFailureReason("调用异常: " + e.getMessage());
            // 注意：这里不抛出异常，而是更新数据库状态，保证事务正常提交记录失败信息
        } finally {
            // 7. 记录结束时间并最终更新
            baseMapper.updateById(task);
        }
    }


    // 引入 RestTemplate 和 HttpStatus 等依赖

    @Transactional(rollbackFor = Exception.class)
    public void cancelCalculationTask(String taskId) {
        // 1. 查询任务
        CalculationTask task = getTaskByTaskId(taskId);
        if (task == null) {
            throw new ServiceException(404, "任务不存在");
        }

        // 2. 校验状态
        if (!CalculationTaskEnum.IN_PROGRESS.getCode().equals(task.getCalculationStatus())) {
            throw new ServiceException(400, "只有进行中的任务才能取消");
        }

        // 3. 更新本地状态
        task.setCalculationStatus(CalculationTaskEnum.CANCELED.getCode());
        task.setEndTime(LocalDateTime.now());
        baseMapper.updateById(task);

        // 4. 调用第三方取消接口
        try {
            String cancelUrl = wuhuanConfig.getCancel(); // 假设的取消接口地址
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 构造请求体，通常需要传递 taskId
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("taskId", taskId);

            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

            log.info("开始调用第三方取消接口，URL: {}, TaskId: {}", cancelUrl, taskId);
            ResponseEntity<String> response = restTemplate.exchange(
                    cancelUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );
            log.info("第三方取消接口调用结果，responseBody: {}", response.getBody());
            if (response.getStatusCode() != HttpStatus.OK) {
                log.warn("第三方取消接口返回非200状态码: {}, TaskId: {}", response.getStatusCode(), taskId);
                // 根据业务需求，可以决定是否抛出异常回滚本地状态，或者仅记录日志
            } else {
                log.info("第三方取消接口调用成功，TaskId: {}", taskId);
            }
        } catch (Exception e) {
            log.error("调用第三方取消接口异常，TaskId: {}", taskId, e);
            // 此处可以选择抛出异常回滚，或者捕获异常保证本地状态已更新为取消
        }
    }

    /**
     * 处理回调数据
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handleCallback(String taskId, List<AiProjectCreateReqVO> callbackData) {
        CalculationTask task = getTaskByTaskId(taskId);
        if (task == null) {
            log.warn("回调失败，任务不存在，ID: {}", taskId);
            throw new ServiceException(404, "任务不存在");
        }
        task.setCallbackData(callbackData);
        task.setCallbackTime(LocalDateTime.now());
        task.setEndTime(LocalDateTime.now());
        String statusFromCallback = extractStatusFromCallback(callbackData);
        if ("SUCCESS".equalsIgnoreCase(statusFromCallback)) {
            task.setCalculationStatus(CalculationTaskEnum.COMPLETED.getCode());
            try {
                // 先清理同区域的旧智能选址项目（未核查 + 未分配 + 智能选址阶段），避免与新结果重复
                int deleted = aiProjectService.deletePreliminaryProjectsByRegion(callbackData);
                log.info("[智能选址回调] 清理旧智能选址项目完成, taskId={}, deleted={}", taskId, deleted);
                // 再创建新项目
                List<Long> projectIds = aiProjectService.createByCallback(task, callbackData);
                task.setCallbackAfterCreateProjectIds(projectIds);
            } catch (Exception e) {
                log.error("回调成功，但创建AI项目失败, taskId: {}，callbackData: {}", taskId, callbackData, e);
                throw new ServiceException(500, "回调数据异常，无法创建项目");
            }
        } else if ("FAILED".equalsIgnoreCase(statusFromCallback)) {
            task.setCalculationStatus(CalculationTaskEnum.FAILED.getCode());
            task.setFailureReason("三方回调返回失败");
        }
        baseMapper.updateById(task);
        log.info("任务回调处理完成，TaskId: {}, Status: {}", task.getTaskId(), task.getCalculationStatus());
        notifySubsequentTasks(task);
    }

    /**
     * 预留接口：回调后通知执行其他任务
     */
    private void notifySubsequentTasks(CalculationTask task) {
        log.info("触发后续任务通知，TaskId: {}", task.getTaskId());
        // TODO: 实现具体的后续业务逻辑，例如发送消息队列、调用其他服务、触发数据入库等
        // 示例：
        // if (CalculationTaskEnum.SUCCESS.getCode().equals(task.getCalculationStatus())) {
        //     otherService.processSuccessResult(task);
        // }
    }

    // 辅助方法：从回调对象中提取状态，具体实现依赖回调数据结构
    private String extractStatusFromCallback(List<AiProjectCreateReqVO> callbackData) {
        if (CollUtil.isNotEmpty(callbackData)) {
            return "SUCCESS";
        } else {
            log.warn("回调数据为空");
            return "FAILED";
        }
//        if (callbackData instanceof Map) {
//            return (String) ((Map<?, ?>) callbackData).get("status");
//        }
        // 如果是JSON字符串，可以用 JsonUtils 解析
    }
}