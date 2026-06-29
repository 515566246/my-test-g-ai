package com.green.cloud.ai.service.impl;

import com.green.cloud.ai.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.ai.api.dto.resp.DesignRoadRespDTO;
import com.green.cloud.ai.api.dto.resp.DesignRoadTypeRespDTO;
import com.green.cloud.ai.controller.admin.reqdto.ProjectRoadShowReq;
import com.green.cloud.ai.controller.admin.respdto.ProjectRoadShowRespDTO;
import com.green.cloud.ai.enums.road.RoadProcessEnum;
import com.green.cloud.ai.service.DesignRoadService;
import com.green.cloud.ai.service.ProjectRoadShowService;
import com.green.cloud.ai.service.roadtask.RoadScheduleTaskService;
import com.green.cloud.ai.service.roadtask.dto.RoadThirdCallBackDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class ProjectRoadShowServiceImpl implements ProjectRoadShowService {
    @Autowired
    private RoadScheduleTaskService roadScheduleTaskService;

    @Autowired
    private DesignRoadService designRoadService;

    @Override
    public ProjectRoadShowRespDTO getRoadShowDataByProjectId(ProjectRoadShowReq req) {
        ProjectRoadShowRespDTO respDTO = new ProjectRoadShowRespDTO();
        respDTO.setRoadSectionName(req.getRoadSectionName());

        //查询设计数据
        DesignRoadRespDTO designRoadByProjectId = designRoadService.getDesignRoadByProjectId(req.getProjectId());
        //当前道路的设计数据的所有工序
        List<ConstructionSequenceDTO> constructionSequence = null;
        if (Objects.nonNull(designRoadByProjectId) && !CollectionUtils.isEmpty(designRoadByProjectId.getRoadTypes())) {
            DesignRoadTypeRespDTO designRoadTypeRespDTO = designRoadByProjectId.getRoadTypes().stream()
                    .filter(roadTypeRespDTO -> Objects.equals(roadTypeRespDTO.getRoadType(), req.getRoadType()))
                    .findFirst().orElse(null);

            //封装设计数据 并获取所有工序
            if (Objects.nonNull(designRoadTypeRespDTO) && !CollectionUtils.isEmpty(designRoadTypeRespDTO.getEarthworkVolumeStr())) {
                designRoadTypeRespDTO.getEarthworkVolumeStr().forEach(earthworkVolumeItemDTO -> {
                    if (earthworkVolumeItemDTO.getName().equals(req.getRoadSectionName())) {
                        ProjectRoadShowRespDTO.DesignData designData = new ProjectRoadShowRespDTO.DesignData();
                        designData.setFillVolume(earthworkVolumeItemDTO.getFillVolume());
                        designData.setExcavationVolume(earthworkVolumeItemDTO.getExcavationVolume());
                        respDTO.setDesignData(designData);
                    }
                });
                constructionSequence = designRoadTypeRespDTO.getConstructionSequence();
            }

        }
        //查询当前工序对应的调度数据
        List<RoadThirdCallBackDTO> doneRoadScheduleTaskData = roadScheduleTaskService.getDoneRoadScheduleTaskData(req);
        ProjectRoadShowRespDTO.ProcessCurrentData processCurrentData = new ProjectRoadShowRespDTO.ProcessCurrentData();
        processCurrentData.setCallBackDTOList(doneRoadScheduleTaskData);
        processCurrentData.setProcessCode(req.getProcessCode());
        respDTO.setProcessCurrentData(processCurrentData);

        if (req.getProcessCode().equals(RoadProcessEnum.EARTHWORK.getCode())
                || req.getProcessCode().equals(RoadProcessEnum.ORIGINAL_LANDSCAPE.getCode())) {
            log.info("查询的工序没有上一工序的任务数据，查询的工序为:{}", RoadProcessEnum.getByCode(req.getProcessCode()).getCodeStr());
            return respDTO;
        }
        if (req.getPreviousProcessFlag() && !CollectionUtils.isEmpty(constructionSequence)) {
            List<ConstructionSequenceDTO> sortedList = constructionSequence.stream()
                    .sorted(Comparator.comparing(ConstructionSequenceDTO::getRoadProcessCode))
                    .toList();

            // 找到比当前工序小且差值最小的工序数据（小于当前工序中最大的那个）
            ConstructionSequenceDTO previousProcessData = sortedList.stream()
                    .filter(dto -> dto.getRoadProcessCode() < req.getProcessCode())
                    .max(Comparator.comparing(ConstructionSequenceDTO::getRoadProcessCode)).orElse(null);

            if (Objects.nonNull(previousProcessData)) {
                // 设置上一工序的代码，
                RoadProcessEnum byCode = RoadProcessEnum.getByCode(previousProcessData.getRoadProcessCode());
                log.info("查询上一个工序任务数据，上一个工序:{}", Objects.nonNull(byCode) ? byCode.getCodeStr() : "");
                req.setProcessCode(previousProcessData.getRoadProcessCode());
                // 查询上一工序对应的调度数据
                List<RoadThirdCallBackDTO> donePreviousRoadScheduleTaskData = roadScheduleTaskService.getDoneRoadScheduleTaskData(req);
                ProjectRoadShowRespDTO.ProcessCurrentData processPreviousData = new ProjectRoadShowRespDTO.ProcessCurrentData();
                processPreviousData.setCallBackDTOList(donePreviousRoadScheduleTaskData);
                processPreviousData.setProcessCode(previousProcessData.getRoadProcessCode());
                respDTO.setProcessLastTimeData(processPreviousData);
            }
        }
        return respDTO;

    }
}
