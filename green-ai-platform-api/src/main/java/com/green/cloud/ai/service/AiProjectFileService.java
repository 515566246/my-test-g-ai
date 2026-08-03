package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFilePageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 *  服务接口
 */
public interface AiProjectFileService extends IService<AiProjectFile>{

        Long createAiProjectFile(AiProjectFile entity);

        void updateAiProjectFile(AiProjectFile entity);

        void deleteAiProjectFile(Long id);

        AiProjectFile getAiProjectFile(Long id);

        PageResult<AiProjectFileRespDTO> getAiProjectFilePage(AiProjectFilePageReqVO pageQuery);
}