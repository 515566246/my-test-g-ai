package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ai.*;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.ai.entity.ConfigData;
import com.green.cloud.ai.mapper.AiProjectFileMapper;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ConfigDataService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *  服务实现类
 */
@Slf4j
@Service
public class AiProjectFileServiceImpl extends ServiceImpl<AiProjectFileMapper, AiProjectFile> implements AiProjectFileService {


    @Autowired
    private AiProjectService aiProjectService;
    @Autowired
    private ConfigDataService configDataService;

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
        baseMapper.updateById(entity);
    }

    @Override
    public List<AiProjectFileRespDTO> getListByProjectIdAndStage(Long aiProjectId, String firstBusinessTitle) {
        LambdaQueryWrapperX<AiProjectFile> wrapper = new LambdaQueryWrapperX<>();
        wrapper.eq(AiProjectFile::getAiProjectId, aiProjectId);
        wrapper.eqIfPresent(AiProjectFile::getFirstBusinessTitle, firstBusinessTitle);
        // 可以根据需要按 is_visible 过滤 / 用户移除文件类型，不删除文件，只隐藏
        wrapper.eqIfPresent(AiProjectFile::getIsVisible, true);
        wrapper.orderByDesc(AiProjectFile::getCreateTime);

        List<AiProjectFile> list = baseMapper.selectList(wrapper);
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
            throw new IllegalStateException(String.format("项目ID[%s]下的阶段[%s]已存在文件类型[%s]，请勿重复添加", aiProjectId, projectStage, fileTypeTag));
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

            // 3. 更新数据库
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
    @Override
    public void triggerFileGenerate(Long id) {
//        // 1. 校验记录是否存在
//        AiProjectFile existFile = baseMapper.selectById(id);
//        if (existFile == null) {
//            throw new ServiceException(400, "文件记录不存在");
//        }
//
//        // 2. (可选) 业务校验：检查是否允许生成
//        // 例如：必须是指定的 fileTypeTag 才能生成，或者必须是 system 角色才能触发
//        // if (!"能耗分析报告".equals(existFile.getFileTypeTag())) {
//        //     throw new ServiceException(400, "该类型的文件不支持自动生成");
//        // }
//
//        // 3. 使用 CAS 机制更新状态，防止并发重复提交
//        // 意图：只有当状态是 DRAFT 或 FAILED 时，才更新为 GENERATING
//        String taskId = "TASK-" + System.currentTimeMillis(); // 生成唯一任务ID
//        boolean updateSuccess = this.update(Wrappers.<AiProjectFile>lambdaUpdate()
//                .eq(AiProjectFile::getId, id)
//                .and(w -> w.eq(AiProjectFile::getGenerateStatus, "DRAFT")
//                        .or()
//                        .eq(AiProjectFile::getGenerateStatus, "FAILED")) // 允许失败重试
//                .set(AiProjectFile::getGenerateStatus, "GENERATING")
//                .set(AiProjectFile::getTaskId, taskId)
//                .set(AiProjectFile::setGenerateErrorMsg, "") // 清空旧错误信息
//        );
//
//        if (!updateSuccess) {
//            throw new ServiceException(400, "文件正在生成中或已完成，请勿重复提交");
//        }

        // 4. 提交异步任务 (模拟)
        // 实际项目中，这里应该发送 MQ 消息，或者提交给线程池
        // 这里为了演示，直接在当前线程启动一个新线程模拟异步
//        new Thread(() -> {
//            try {
//                log.info("[异步任务] 开始生成文件，TaskId: {}, FileId: {}", taskId, id);
//                // 模拟耗时操作 (调用 Python, 调用大模型等)
//                Thread.sleep(5000);
//
//                // === 模拟生成结果 ===
//                List<FileInfoDTO> mockResultFiles = new ArrayList<>();
//                FileInfoDTO dto = new FileInfoDTO();
//                dto.setFileName("系统生成_能耗分析报告_" + System.currentTimeMillis() + ".pdf");
//                dto.setFilePath("fd/uploads/generated/" + dto.getFileName());
//                dto.setFileSuffix("pdf");
//                mockResultFiles.add(dto);
//
//
//                // === 回调更新 ===
//                handleGenerateCallback(id, true, mockResultFiles, null);
//            } catch (Exception e) {
//                log.error("[异步任务] 生成失败", e);
//                handleGenerateCallback(id, false, null, e.getMessage());
//            }
//        }).start();
    }

    /**
     * 回调处理逻辑（修改版：只接收 taskId）
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleGenerateCallback(String taskId, boolean isSuccess, List<FileInfoDTO> fileList, String errorMsg) {
//        // 1. 根据 taskId 反查业务记录
//        AiProjectFile targetFile = baseMapper.selectOne(
//                Wrappers.<AiProjectFile>lambdaQuery()
//                        .eq(AiProjectFile::getTaskId, taskId)
//        );
//
//        if (targetFile == null) {
//            log.error("[回调异常] 根据 TaskId {} 未找到对应的文件记录，可能已被删除", taskId);
//            return; // 或者抛出异常
//        }
//
//        // 2. 校验状态（防止旧的任务回调覆盖了新任务）
//        // 只有状态是 GENERATING 的才允许更新结果
//        if (!"GENERATING".equals(targetFile.getGenerateStatus())) {
//            log.warn("[回调异常] TaskId {} 对应的文件当前状态为 {}，并非处理中，忽略回调", taskId, targetFile.getGenerateStatus());
//            return;
//        }
//
//        Long fileId = targetFile.getId();
//
//        // 3. 执行更新
//        if (isSuccess) {
//            this.update(Wrappers.<AiProjectFile>lambdaUpdate()
//                            .eq(AiProjectFile::getId, fileId)
//                            .set(AiProjectFile::getGenerateStatus, "SUCCESS")
//                            .set(AiProjectFile::getFileUrlList, fileList)
//                            .set(AiProjectFile::setGenerateErrorMsg, null)
//                            .set(AiProjectFile::getGeneratedTime, LocalDateTime.now())
//                    // 可选：回调成功后，清空 taskId，节省空间，或者保留用于审计
//                    // .set(AiProjectFile::setTaskId, null)
//            );
//            log.info("[回调成功] 文件生成成功，FileId: {}, TaskId: {}", fileId, taskId);
//        } else {
//            this.update(Wrappers.<AiProjectFile>lambdaUpdate()
//                    .eq(AiProjectFile::getId, fileId)
//                    .set(AiProjectFile::getGenerateStatus, "FAILED")
//                    .set(AiProjectFile::setGenerateErrorMsg, errorMsg)
//            );
//            log.error("[回调失败] 文件生成失败，FileId: {}, TaskId: {}, Error: {}", fileId, taskId, errorMsg);
//        }
    }

}