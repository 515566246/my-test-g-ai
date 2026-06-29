package com.green.cloud.det.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.det.controller.admin.reqdto.DetNewFileProcessSaveReqDTO;
import com.green.cloud.det.controller.admin.respdto.DetNewFileProcessRespDTO;
import com.green.cloud.det.entity.DetNewFileProcessPO;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;

import java.util.List;

public interface DetNewFileProcessService extends IService<DetNewFileProcessPO> {
    List<DetNewFileProcessPO> queryList(Long projectId, int fileType);


    List<DetNewFileProcessPO> queryPendingProcessList(Long projectId, int fileType);

    void updateStatusByFileProcessId(Long fileProcessId, FileProcessStatusEnum fileProcessStatusEnum);

    void saveDetNewFileProcess(DetNewFileProcessSaveReqDTO reqDTO);

    List<DetNewFileProcessRespDTO> getFileListByProjectIdAndType(Long projectId, Long type);

    DetNewFileProcessPO  getOriginPointCloudFile(Long projectId);
}
