package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFileBatchSetReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFilePageReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFileSaveReqVO;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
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


    /**
     * 生成任务回调（由 AiFileGenerateTaskService.writeBack 调用，impl 中已有实现）
     * 按 taskId 维护行表：成功 -> 写入生成文件列表 + SUCCESS + generatedTime；失败 -> FAILED + 失败原因
     *
     * @param taskId 生成任务编号（即生成文件的 fileId）
     */
    void handleGenerateCallback(String taskId, boolean isSuccess, List<FileInfoDTO> fileList, String errorMsg);

    /**
     * 触发生成（幂等）
     * 规则：generateStatus=GENERATING 拒绝重复触发；NULL(未生成)/DRAFT/FAILED/SUCCESS 允许（SUCCESS 重触发=替换生成）
     * 流程：创建 PENDING 任务 -> CAS 行置 GENERATING+taskId（并发败者取消任务并报错）-> 立即异步抢占执行（调度器 30s 兜底）
     *
     * @param id 行表 ID
     * @return 任务编号 taskNo（即生成文件的 fileId，前端可用于删除/替换定位）
     */
    String startGenerate(Long id);

    List<AiProjectFileRespDTO> getListByProjectIdAndStage(Long aiProjectId, String projectStage, String firstBusinessTitle);
}