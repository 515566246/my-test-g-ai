package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFileBatchSetReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFilePageReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFileSaveReqVO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.framework.common.pojo.PageResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *  服务接口
 */

public interface AiProjectFileService extends IService<AiProjectFile>{

        Long createAiProjectFile(AiProjectFile entity);

        void updateAiProjectFile(AiProjectFile entity);

        void deleteAiProjectFile(Long id);

        AiProjectFile getAiProjectFile(Long id);

        PageResult<AiProjectFileRespDTO> getAiProjectFilePage(AiProjectFilePageReqVO pageQuery);

    @Transactional(rollbackFor = Exception.class)
    Long createAiProjectFile(AiProjectFileSaveReqVO createReqVO);

    void updateAiProjectFile(AiProjectFileSaveReqVO updateReqVO);

    List<AiProjectFileRespDTO> getListByProjectIdAndStage(Long aiProjectId, String projectStage);

    /**
     * 批量新增项目文件
     */
    @Transactional(rollbackFor = Exception.class)
    List<Long> createAiProjectFileBatch(List<AiProjectFileSaveReqVO> createReqList);

    /**
     * 批量修改项目文件
     */
    @Transactional(rollbackFor = Exception.class)
    void updateAiProjectFileBatch(List<AiProjectFileSaveReqVO> updateReqList);

    @Transactional(rollbackFor = Exception.class)
    void batchSetTaskAndNotification(AiProjectFileBatchSetReqVO reqVO);

    @Transactional(rollbackFor = Exception.class)
    boolean processNotification(AiProjectFile file);

    List<AiProjectFileRespDTO> initByConfigDataParentId(Long aiProjectId, String firstBusinessTitle, String secondaryBusinessTitle, Long configDataParentId);

    void triggerFileGenerate(Long id);
}