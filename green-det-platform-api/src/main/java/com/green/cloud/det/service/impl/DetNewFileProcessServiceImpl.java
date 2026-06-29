package com.green.cloud.det.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.det.controller.admin.reqdto.DetNewFileProcessSaveReqDTO;
import com.green.cloud.det.controller.admin.respdto.DetNewFileProcessRespDTO;
import com.green.cloud.det.entity.DetNewFileProcessPO;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import com.green.cloud.det.enums.road.FileProcessStatusEnum;
import com.green.cloud.det.mapper.DetNewFileProcessMapper;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.det.service.ProjectService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.util.json.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class DetNewFileProcessServiceImpl extends ServiceImpl<DetNewFileProcessMapper, DetNewFileProcessPO>
        implements DetNewFileProcessService {

    private final ProjectService projectService;

    @Override
    public List<DetNewFileProcessPO> queryList(Long projectId, int fileType) {
        LambdaQueryWrapper<DetNewFileProcessPO> eq = new LambdaQueryWrapper<DetNewFileProcessPO>()
                .eq(DetNewFileProcessPO::getProjectId, projectId)
                .eq(DetNewFileProcessPO::getFileType, fileType);
        return list(eq);
    }

    @Override
    public List<DetNewFileProcessPO> queryPendingProcessList(Long projectId, int fileType) {
        LambdaQueryWrapper<DetNewFileProcessPO> eq = new LambdaQueryWrapper<DetNewFileProcessPO>()
                .eq(DetNewFileProcessPO::getProjectId, projectId)
                .eq(DetNewFileProcessPO::getFileType, fileType)
                .eq(DetNewFileProcessPO::getProcessStatus, FileProcessStatusEnum.PENDING_PROCESS.getCode());
        return list(eq);
    }

    @Override
    public void updateStatusByFileProcessId(Long fileProcessId, FileProcessStatusEnum fileProcessStatusEnum) {
        DetNewFileProcessPO huadianNewFileProcessPO = new DetNewFileProcessPO();
        huadianNewFileProcessPO.setProcessStatus(fileProcessStatusEnum.getCode());
        huadianNewFileProcessPO.setUpdateTime(LocalDateTime.now());
        huadianNewFileProcessPO.setId(fileProcessId);
        updateById(huadianNewFileProcessPO);
    }


    @Override
    public void saveDetNewFileProcess(DetNewFileProcessSaveReqDTO reqDTO) {
        LambdaQueryWrapper<DetNewFileProcessPO> eq = new LambdaQueryWrapper<DetNewFileProcessPO>()
                .in(DetNewFileProcessPO::getFileName, reqDTO.getFileName())
                .eq(DetNewFileProcessPO::getProjectId, reqDTO.getProjectId())
                .eq(DetNewFileProcessPO::getFileType, reqDTO.getFileType())
                .last("limit 1");
        DetNewFileProcessPO one = getOne(eq);
        if (Objects.nonNull(one)) {
            throw new ServiceException(400, "相同类型相同文件名称的文件已经存在");
        }
        DetNewFileProcessPO detNewFileProcessPO = new DetNewFileProcessPO();
        BeanUtil.copyProperties(reqDTO, detNewFileProcessPO);
        detNewFileProcessPO.setProcessStatus(FileProcessStatusEnum.PENDING_PROCESS.getCode());
        if (Objects.equals(ProjectProcessTypeEnum.ORIGIN_LAS.getCode(), reqDTO.getFileType()) || Objects.equals(ProjectProcessTypeEnum.ORIGIN_OSGB.getCode(), reqDTO.getFileType())) {
            detNewFileProcessPO.setProcessStatus(FileProcessStatusEnum.PROCESSED.getCode());
        }
        save(detNewFileProcessPO);
        ProjectProcessTypeEnum projectProcessTypeEnum = ProjectProcessTypeEnum.getByCode(reqDTO.getFileType());

        //只有 进度数据的 需要模拟创建新的设计数据关联
        if (ProjectProcessTypeEnum.PROCESS_ALL.contains(projectProcessTypeEnum)) {
            projectService.updateProjectStatusToInProcess(reqDTO.getProjectId());
        }
    }

    @Override
    public List<DetNewFileProcessRespDTO> getFileListByProjectIdAndType(Long projectId, Long type) {
        LambdaQueryWrapper<DetNewFileProcessPO> eq = new LambdaQueryWrapper<DetNewFileProcessPO>()
                .eq(DetNewFileProcessPO::getProjectId, projectId)
                .eq(DetNewFileProcessPO::getFileType, type);

        List<DetNewFileProcessPO> list = list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return BeanUtil.copyToList(list, DetNewFileProcessRespDTO.class);
    }

    @Override
    public DetNewFileProcessPO getOriginPointCloudFile(Long projectId) {
        LambdaQueryWrapper<DetNewFileProcessPO> eq = new LambdaQueryWrapper<DetNewFileProcessPO>()
                .eq(DetNewFileProcessPO::getProjectId, projectId)
                .eq(DetNewFileProcessPO::getFileType, ProjectProcessTypeEnum.ORIGIN_LAS.getCode())
                .last("limit 1");

        DetNewFileProcessPO originLasFile = getOne(eq);
        log.info("获取原始点云数据文件列表:{}", JsonUtil.obj2json(originLasFile));
        return originLasFile;
    }

    private void addNewFile(Long projectId, int fileType, List<String> fileList, ArrayList<DetNewFileProcessPO> objects) {
        fileList.forEach(filePath -> {
            DetNewFileProcessPO huadianNewFileProcessPO = new DetNewFileProcessPO();
            huadianNewFileProcessPO.setProjectId(projectId);
            huadianNewFileProcessPO.setFileType(fileType);
            huadianNewFileProcessPO.setFilePath(filePath);
            int dotIndex = filePath.indexOf(".");
            huadianNewFileProcessPO.setFileName(filePath.substring(0, dotIndex));
            huadianNewFileProcessPO.setProcessStatus(FileProcessStatusEnum.PENDING_PROCESS.getCode());
            huadianNewFileProcessPO.setCreateTime(LocalDateTime.now());
            huadianNewFileProcessPO.setUpdateTime(LocalDateTime.now());
            objects.add(huadianNewFileProcessPO);
        });
        saveBatch(objects);
    }


}
