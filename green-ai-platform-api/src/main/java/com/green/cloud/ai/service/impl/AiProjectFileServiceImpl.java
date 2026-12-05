package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ai.*;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiFileGenerateTask;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.ai.entity.ConfigData;
import com.green.cloud.ai.enums.ProjectStageFileEnum;
import com.green.cloud.ai.enums.geography.AiGenerateStatusEnum;
import com.green.cloud.ai.mapper.AiProjectFileMapper;
import com.green.cloud.ai.service.AiFileGenerateTaskService;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.ai.service.AiProjectReportService;
import com.green.cloud.ai.service.ConfigDataService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 *  服务实现类
 */
@Slf4j
@Service
public class AiProjectFileServiceImpl extends ServiceImpl<AiProjectFileMapper, AiProjectFile> implements AiProjectFileService {
    @Autowired
    private ConfigDataService configDataService;
    @Autowired
    private AiProjectReportService aiProjectReportService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAiProjectFile(AiProjectFile entity) {
        // TODO 可在此处补充业务校验（例如唯一性检查）
        baseMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateAiProjectFile(AiProjectFile entity) {
        baseMapper.updateById(entity);
    }

    @Override
    public void deleteAiProjectFile(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public AiProjectFile getAiProjectFile(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public PageResult<AiProjectFileRespDTO> getAiProjectFilePage(AiProjectFilePageReqVO pageQuery) {
        LambdaQueryWrapperX<AiProjectFile> queryWrapper = new LambdaQueryWrapperX<>();
        // 动态查询条件...


        queryWrapper.eqIfPresent(AiProjectFile::getId, pageQuery.getId());
        queryWrapper.eqIfPresent(AiProjectFile::getProjectStage, pageQuery.getProjectStage());
        queryWrapper.eqIfPresent(AiProjectFile::getFirstBusinessTitle, pageQuery.getFirstBusinessTitle());
        queryWrapper.eqIfPresent(AiProjectFile::getSecondaryBusinessTitle, pageQuery.getSecondaryBusinessTitle());
        queryWrapper.eqIfPresent(AiProjectFile::getFileTypeTag, pageQuery.getFileTypeTag());
        queryWrapper.eqIfPresent(AiProjectFile::getIsRequiredUpload, pageQuery.getIsRequiredUpload());
        queryWrapper.eqIfPresent(AiProjectFile::getUploaderName, pageQuery.getUploaderName());
        queryWrapper.eqIfPresent(AiProjectFile::getAssignedUploaderId, pageQuery.getAssignedUploaderId());
        queryWrapper.eqIfPresent(AiProjectFile::getAssignedUploaderName, pageQuery.getAssignedUploaderName());
        queryWrapper.eqIfPresent(AiProjectFile::getAssignedUploadTime, pageQuery.getAssignedUploadTime());
        queryWrapper.eqIfPresent(AiProjectFile::getRecognitionContent, pageQuery.getRecognitionContent());
        queryWrapper.eqIfPresent(AiProjectFile::getNotes, pageQuery.getNotes());
        queryWrapper.eqIfPresent(AiProjectFile::getAiProjectId, pageQuery.getAiProjectId());


        PageResult<AiProjectFile> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);


        PageResult<AiProjectFileRespDTO> pageResult = new PageResult<>();
        pageResult.setList(BeanUtil.copyToList(selectPageResult.getList(), AiProjectFileRespDTO.class));
        pageResult.setTotal(selectPageResult.getTotal());
        pageResult.setPageNo(selectPageResult.getPageNo());
        pageResult.setPageSize(selectPageResult.getPageSize());
        return pageResult;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createAiProjectFile(AiProjectFileSaveReqVO createReqVO) {
        validateFileTypeTagUnique(createReqVO.getAiProjectId(), createReqVO.getFirstBusinessTitle(), createReqVO.getFileTypeTag(), null);

        AiProjectFile entity = BeanUtil.copyProperties(createReqVO, AiProjectFile.class);
        // 默认值设置
        if (entity.getIsVisible() == null) {
            entity.setIsVisible(true);
        }
        baseMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateAiProjectFile(AiProjectFileSaveReqVO updateReqVO) {
        validateFileTypeTagUnique(updateReqVO.getAiProjectId(), updateReqVO.getFirstBusinessTitle(), updateReqVO.getFileTypeTag(), updateReqVO.getId());

        AiProjectFile entity = BeanUtil.copyProperties(updateReqVO, AiProjectFile.class);
        // projectStage 传入才维护，不传（null 或空串）不维护
        if (StrUtil.isBlank(updateReqVO.getProjectStage())) {
            entity.setProjectStage(null);
        }
        baseMapper.updateById(entity);
    }

    @Transactional
    @Override
    public List<AiProjectFileRespDTO> getListByProjectIdAndStage(Long aiProjectId, String firstBusinessTitle) {
        LambdaQueryWrapperX<AiProjectFile> wrapper = new LambdaQueryWrapperX<>();
        wrapper.eq(AiProjectFile::getAiProjectId, aiProjectId);
        wrapper.eqIfPresent(AiProjectFile::getFirstBusinessTitle, firstBusinessTitle);
        // 可以根据需要按 is_visible 过滤 / 用户移除文件类型，不删除文件，只隐藏
//        wrapper.eqIfPresent(AiProjectFile::getIsVisible, true);
        wrapper.orderByDesc(AiProjectFile::getCreateTime);

        List<AiProjectFile> list = baseMapper.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {

            ProjectStageFileEnum fileEnum = ProjectStageFileEnum.fromCodeOrDesc(firstBusinessTitle);
            if (fileEnum != null) {
                initByConfigDataParentId(aiProjectId, fileEnum.getCode(), "必要文件", fileEnum.getConfigDataId());
            }
        }
        list = baseMapper.selectList(wrapper);
        return BeanUtil.copyToList(list, AiProjectFileRespDTO.class);
    }


    /**
     * 校验文件类型标签在指定项目和阶段下的唯一性
     */
    private void validateFileTypeTagUnique(Long aiProjectId, String projectStage, String fileTypeTag, Long currentId) {
        Long count = baseMapper.selectCount(Wrappers.lambdaQuery(AiProjectFile.class)
                .eq(AiProjectFile::getAiProjectId, aiProjectId)
                .eq(AiProjectFile::getFirstBusinessTitle, projectStage)
                .eq(AiProjectFile::getFileTypeTag, fileTypeTag)
                // 如果是修改操作，排除掉当前正在修改的记录本身
                .ne(currentId != null, AiProjectFile::getId, currentId)
        );
        if (count > 0) {
//            throw new ServiceException(400, String.format("项目ID[%s]下的阶段[%s]已存在文件类型[%s]，请勿重复添加", aiProjectId, projectStage, fileTypeTag));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> createAiProjectFileBatch(List<AiProjectFileSaveReqVO> createReqList) {
        if (createReqList == null || createReqList.isEmpty()) {
            return new java.util.ArrayList<>();
        }

        List<Long> ids = new java.util.ArrayList<>();
        for (AiProjectFileSaveReqVO createReqVO : createReqList) {
            // 1. 唯一性校验
            validateFileTypeTagUnique(createReqVO.getAiProjectId(), createReqVO.getFirstBusinessTitle(), createReqVO.getFileTypeTag(), null);

            // 2. 对象转换
            AiProjectFile entity = BeanUtil.copyProperties(createReqVO, AiProjectFile.class);

            // 3. 默认值设置
            if (entity.getIsVisible() == null) {
                entity.setIsVisible(true);
            }

            // 4. 插入数据库
            baseMapper.insert(entity);
            ids.add(entity.getId());
        }
        return ids;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAiProjectFileBatch(List<AiProjectFileSaveReqVO> updateReqList) {
        if (updateReqList == null || updateReqList.isEmpty()) {
            return;
        }

        for (AiProjectFileSaveReqVO updateReqVO : updateReqList) {
            // 0. 基础校验：修改必须包含ID
            if (updateReqVO.getId() == null) {
                throw new ServiceException(400, "批量修改失败：数据 ID 不能为空");
            }

            // 1. 唯一性校验 (排除当前ID)
            validateFileTypeTagUnique(updateReqVO.getAiProjectId(), updateReqVO.getFirstBusinessTitle(), updateReqVO.getFileTypeTag(), updateReqVO.getId());

            // 2. 对象转换
            AiProjectFile entity = BeanUtil.copyProperties(updateReqVO, AiProjectFile.class);

            // 3. projectStage 传入才维护，不传（null 或空串）不维护
            if (StrUtil.isBlank(updateReqVO.getProjectStage())) {
                entity.setProjectStage(null);
            }

            // 4. 更新数据库
            baseMapper.updateById(entity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSetTaskAndNotification(AiProjectFileBatchSetReqVO reqVO) {
        if (CollUtil.isEmpty(reqVO.getItems())) {
            return;
        }

        for (AiProjectFileBatchSetReqVO.AiProjectFileBatchSetItemReqVO item : reqVO.getItems()) {
            Long id = item.getId();
            LocalDateTime assignedUploadTime = item.getAssignedUploadTime();
            Integer advanceDays = item.getAdvanceDays();

            // 1. 计算期望的通知时间
            LocalDateTime expectedNotificationTime = assignedUploadTime.minusDays(advanceDays);

            // 2. 确定最终的通知时间
            LocalDateTime finalNotificationTime;
            if (LocalDateTime.now().isAfter(expectedNotificationTime)) {
                finalNotificationTime = LocalDateTime.now();
                log.info("[批量设置任务] 截止时间较近，文件ID {} 将被立即触发通知", id);
            } else {
                finalNotificationTime = expectedNotificationTime;
            }


            // 3. 逐条更新数据库
            boolean updateSuccess = this.update(Wrappers.<AiProjectFile>lambdaUpdate()
                    .set(AiProjectFile::getAssignedUploaderId, item.getAssignedUploaderId())
                    .set(AiProjectFile::getAssignedUploaderName, item.getAssignedUploaderName())
                    .set(AiProjectFile::getAssignedUploadTime, item.getAssignedUploadTime())
                    .set(AiProjectFile::getAssignedUploaderCompanyId, item.getAssignedUploaderCompanyId())
                    .set(AiProjectFile::getAssignedUploaderCompanyName, item.getAssignedUploaderCompanyName())
                    .set(AiProjectFile::getNotificationTime, finalNotificationTime)
                    .set(AiProjectFile::getIsNotified, 0) // 重置为未通知
                    .set(AiProjectFile::getNotificationStatus, 0) // 重置为待通知
                    .eq(AiProjectFile::getId, id)
            );
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean processNotification(AiProjectFile file) {
        Long fileId = file.getId();
        try {
            log.info("[定时任务通知] 开始处理文件ID: {}, 分配给: {}", fileId, file.getAssignedUploaderName());

            // TODO: 这里预留调用其他业务的接口
            // 传递完整的 file 对象，方便后续使用
            // externalNotificationService.sendNotification(file);
            log.info("[定时任务通知] 模拟调用业务接口成功，文件ID: {}", fileId);

            // 通知成功，更新状态
            update(Wrappers.lambdaUpdate(AiProjectFile.class)
                    .eq(AiProjectFile::getId, fileId)
                    .set(AiProjectFile::getIsNotified, 1)
                    .set(AiProjectFile::getNotificationStatus, 1) // 1: 成功
            );
            return true;

        } catch (Exception e) {
            log.error("[定时任务通知] 处理文件ID: {} 失败", fileId, e);

            // 通知失败，更新状态，不再重试
            update(Wrappers.lambdaUpdate(AiProjectFile.class)
                    .eq(AiProjectFile::getId, fileId)
                    .set(AiProjectFile::getIsNotified, 1)
                    .set(AiProjectFile::getNotificationStatus, 2) // 2: 失败
            );
            return false;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<AiProjectFileRespDTO> initByConfigDataParentId(Long aiProjectId, String firstBusinessTitle, String secondaryBusinessTitle, Long configDataParentId) {
        ConfigDataDto configData = new ConfigDataDto();
        configData.setParentId(configDataParentId);
        List<ConfigData> configDataList = configDataService.listConfigData(configData);
        log.info("[初始化项目文件] 配置项数量: {}, 项目ID: {}, 一级业务标题: {}, 配置项父ID: {}", configDataList.size(), aiProjectId, firstBusinessTitle, configDataParentId);
        if (CollUtil.isEmpty(configDataList)) {
            return List.of();
        }
        List<AiProjectFileSaveReqVO> createReqList = new ArrayList<>();
        configDataList.forEach(configDataItem -> {
            AiProjectFileSaveReqVO reqVO = new AiProjectFileSaveReqVO();
            reqVO.setAiProjectId(aiProjectId);
            reqVO.setFirstBusinessTitle(firstBusinessTitle);
            reqVO.setSecondaryBusinessTitle(secondaryBusinessTitle);
            reqVO.setFileTypeTag(configDataItem.getName());
            reqVO.setIsRequiredUpload(true);
            reqVO.setNotes("通过字典初始化");
            createReqList.add(reqVO);
        });
        createAiProjectFileBatch(createReqList);
        return getListByProjectIdAndStage(aiProjectId, firstBusinessTitle);
    }

    /**
     * 回调处理逻辑（修改版：只接收 taskId）
     */
    @Override
public void handleGenerateCallback(String taskId, boolean isSuccess, List<FileInfoDTO> fileList, String errorMsg) {
    AiProjectFile file = baseMapper.selectOne(Wrappers.lambdaQuery(AiProjectFile.class)
            .eq(AiProjectFile::getTaskId, taskId)
            .last("LIMIT 1"));
    if (file == null) {
        log.warn("[文件生成] 回调未找到绑定行（可能已被重新触发）, taskId: {}", taskId);
        return;
    }
    // 报告库联动统一由 AiFileGenerateTaskServiceImpl.writeBack 处理，此处只负责回写 ai_project_file
    if (isSuccess) {
        List<FileInfoDTO> urlList = new ArrayList<>(file.getFileUrlList() == null
                ? Collections.emptyList() : file.getFileUrlList());
        urlList.removeIf(item -> taskId.equals(item.getFileId()));
        urlList.addAll(fileList == null ? Collections.emptyList() : fileList);
        baseMapper.update(null, Wrappers.lambdaUpdate(AiProjectFile.class)
                .eq(AiProjectFile::getId, file.getId())
                .eq(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.GENERATING.getStatus())
                .set(AiProjectFile::getFileUrlList, urlList)
                .set(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.SUCCESS.getStatus())
                .set(AiProjectFile::getGeneratedTime, LocalDateTime.now()));
    } else {
        baseMapper.update(null, Wrappers.lambdaUpdate(AiProjectFile.class)
                .eq(AiProjectFile::getId, file.getId())
                .eq(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.GENERATING.getStatus())
                .set(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.FAILED.getStatus())
                .set(AiProjectFile::getGenerateErrorMsg,
                        errorMsg == null ? "生成失败" : StrUtil.sub(errorMsg, 0, 500)));
    }
    log.info("[文件生成] 行表回调完成, taskId: {}, fileId: {}, 结果: {}",
            taskId, file.getId(), isSuccess ? "SUCCESS" : "FAILED");
}




    /**
     * 生成任务服务；本类 triggerFileGenerate 链路反向依赖它，@Lazy 防循环依赖
     */
    @Resource
    @Lazy
    private AiFileGenerateTaskService aiFileGenerateTaskService;

    @Override
public String startGenerate(Long id) {
    AiProjectFile file = baseMapper.selectById(id);
    if (file == null) {
        throw new ServiceException(404, "文件记录不存在: " + id);
    }
    String reportType = resolveReportTypeFromFileTypeTag(file.getFileTypeTag());
    if (StrUtil.isBlank(reportType)) {
        throw new ServiceException(400, "文件类型标签[" + file.getFileTypeTag()
                + "]无法映射到报告类型，无法触发生成");
    }
    AiFileGenerateTask task = new AiFileGenerateTask();
    task.setGenerateType(reportType);
    task.setAiProjectId(file.getAiProjectId());
    task.setProjectFileId(file.getId());
    Map<String, Object> params = new HashMap<>();
    params.put("aiProjectId", file.getAiProjectId());
    params.put("firstBusinessTitle", file.getFirstBusinessTitle());
    params.put("secondaryBusinessTitle", file.getSecondaryBusinessTitle());
    params.put("fileTypeTag", file.getFileTypeTag());
    params.put("notes", file.getNotes());
    task.setParams(JsonUtils.toJsonString(params));
    String taskNo = aiFileGenerateTaskService.createTask(task);
    int rows = baseMapper.update(null, Wrappers.lambdaUpdate(AiProjectFile.class)
            .eq(AiProjectFile::getId, id)
            .and(w -> w.isNull(AiProjectFile::getGenerateStatus)
                    .or()
                    .ne(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.GENERATING.getStatus()))
            .set(AiProjectFile::getGenerateStatus, AiGenerateStatusEnum.GENERATING.getStatus())
            .set(AiProjectFile::getTaskId, taskNo)
            .set(AiProjectFile::getGenerateErrorMsg, null));
    if (rows == 0) {
        aiFileGenerateTaskService.update(Wrappers.lambdaUpdate(AiFileGenerateTask.class)
                .eq(AiFileGenerateTask::getTaskNo, taskNo)
                .eq(AiFileGenerateTask::getStatus, AiGenerateStatusEnum.PENDING.getStatus())
                .set(AiFileGenerateTask::getStatus, AiGenerateStatusEnum.FAILED.getStatus())
                .set(AiFileGenerateTask::getErrorMsg, "并发触发，该任务已被取消"));
        throw new ServiceException(400, "该文件正在生成中，请勿重复触发");
    }
    Long taskId = task.getId();
    CompletableFuture.runAsync(() -> {
        try {
            AiFileGenerateTask loaded = aiFileGenerateTaskService.getById(taskId);
            if (loaded != null && aiFileGenerateTaskService.claimTask(loaded.getId())) {
                aiFileGenerateTaskService.executeTask(loaded);
            }
        } catch (Exception e) {
            log.warn("[文件生成] 触发后立即执行失败, 等待调度器兜底, taskNo: {}", taskNo, e);
        }
    });
    log.info("[文件生成] 触发生成成功, fileId: {}, taskNo: {}, generateType: {}",
            id, taskNo, reportType);
    return taskNo;
}

private String resolveReportTypeFromFileTypeTag(String fileTypeTag) {
    if (StrUtil.isBlank(fileTypeTag)) {
        return null;
    }
    if (com.green.cloud.ai.enums.report.ReportTypeEnum.getByCode(fileTypeTag) != null) {
        return fileTypeTag;
    }
    for (com.green.cloud.ai.enums.report.ReportTypeEnum type
            : com.green.cloud.ai.enums.report.ReportTypeEnum.values()) {
        if (type.getDesc().equals(fileTypeTag)) {
            return type.getCode();
        }
    }
    return null;
}

    @Transactional
    @Override
    public List<AiProjectFileRespDTO> getListByProjectIdAndStage(Long aiProjectId, String projectStage, String firstBusinessTitle) {
        LambdaQueryWrapperX<AiProjectFile> wrapper = new LambdaQueryWrapperX<>();
        wrapper.eq(AiProjectFile::getAiProjectId, aiProjectId);
        wrapper.eqIfPresent(AiProjectFile::getProjectStage, projectStage);
        wrapper.eqIfPresent(AiProjectFile::getFirstBusinessTitle, firstBusinessTitle);
        wrapper.orderByDesc(AiProjectFile::getCreateTime);

        List<AiProjectFile> list = baseMapper.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {
            ProjectStageFileEnum fileEnum = ProjectStageFileEnum.fromCodeOrDesc(firstBusinessTitle);
            if (fileEnum != null) {
                initByConfigDataParentId(aiProjectId, fileEnum.getCode(), "必要文件", fileEnum.getConfigDataId());
            }
        }
        list = baseMapper.selectList(wrapper);
        return BeanUtil.copyToList(list, AiProjectFileRespDTO.class);
    }
}