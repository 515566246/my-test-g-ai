package com.green.cloud.det.service.constructiondata.impl;

import com.green.cloud.det.api.dto.req.MonthlyVolumeDTO;
import com.green.cloud.det.api.dto.req.SubstationConstructionDataCreateReqDTO;
import com.green.cloud.det.api.dto.req.SubstationConstructionDataUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.SubstationConstructionDataRespDTO;
import com.green.cloud.det.entity.SubstationConstructionDataPO;
import com.green.cloud.det.enums.ConstructionStatusEnum;
import com.green.cloud.det.mapper.SubstationConstructionDataMapper;
import com.green.cloud.det.service.constructiondata.SubstationConstructionDataService;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 升压站施工数据服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubstationConstructionDataServiceImpl implements SubstationConstructionDataService {

    private final SubstationConstructionDataMapper substationConstructionDataMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(SubstationConstructionDataCreateReqDTO createReqDTO) {
        log.info("创建升压站施工数据, req={}", JsonUtil.obj2json(createReqDTO));
        SubstationConstructionDataPO po = new SubstationConstructionDataPO();
        po.setProjectId(createReqDTO.getProjectId());
        po.setDesignSubstationTypeId(createReqDTO.getDesignSubstationTypeId());
        po.setBuildingName(createReqDTO.getBuildingName());
        po.setSubstationRelaType(createReqDTO.getSubstationRelaType());
        po.setBuildingMainHeight(createReqDTO.getBuildingMainHeight());
        po.setDesignExcavationVolume(createReqDTO.getDesignExcavationVolume());
        po.setDesignFillVolume(createReqDTO.getDesignFillVolume());
        po.setConstructionStatus(ConstructionStatusEnum.NOT_STARTED.getStatus());
        substationConstructionDataMapper.insert(po);
        return po.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConstruction(SubstationConstructionDataUpdateReqDTO updateReqDTO) {
        log.info("更新升压站施工数据, req={}", JsonUtil.obj2json(updateReqDTO));

        SubstationConstructionDataPO po = getPoByProjectIdAndBuildingName(updateReqDTO.getProjectId(), updateReqDTO.getBuildingName());
        if (po == null) {
            log.error("升压站施工数据不存在, buildingName:{}, projectId:{}", updateReqDTO.getBuildingName(), updateReqDTO.getProjectId());
            return;
        }

        // 获取或初始化月度进度列表
        List<MonthlyVolumeDTO> monthlyList = po.getMonthlyProgressList();
        if (monthlyList == null) {
            monthlyList = new ArrayList<>();
        }

        // 构建月度数据
        MonthlyVolumeDTO monthlyData = new MonthlyVolumeDTO();
        monthlyData.setYearMonth(updateReqDTO.getYearMonth());
        monthlyData.setTotalFillVolume(updateReqDTO.getFillVolume());
        monthlyData.setTotalExcavationVolume(updateReqDTO.getExcavationVolume());

        // 检查是否已存在该月份的记录，存在则更新
        boolean monthExists = false;
        for (int i = 0; i < monthlyList.size(); i++) {
            if (Objects.equals(monthlyList.get(i).getYearMonth(), updateReqDTO.getYearMonth())) {
                monthlyList.set(i, monthlyData);
                monthExists = true;
                break;
            }
        }
        if (!monthExists) {
            monthlyList.add(monthlyData);
        }

        // 按月份排序
        monthlyList.sort((a, b) -> a.getYearMonth().compareTo(b.getYearMonth()));
        po.setMonthlyProgressList(monthlyList);

        // 更新累计值
        if (!monthlyList.isEmpty()) {
            MonthlyVolumeDTO latest = monthlyList.get(monthlyList.size() - 1);
            po.setTotalFillVolume(latest.getTotalFillVolume());
            po.setTotalExcavationVolume(latest.getTotalExcavationVolume());
        }

        // 自动更新施工状态
        if (monthlyList.size() == 1) {
            if (Objects.equals(po.getConstructionStatus(), ConstructionStatusEnum.NOT_STARTED.getStatus())) {
                po.setConstructionStatus(ConstructionStatusEnum.IN_PROGRESS.getStatus());
            }
            po.setStartConstructionTime(po.getStartConstructionTime());
        }

        substationConstructionDataMapper.updateById(po);
    }



    public SubstationConstructionDataPO getPoByProjectIdAndBuildingName(Long projectId, String buildingName) {
        LambdaQueryWrapperX<SubstationConstructionDataPO> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.eq(SubstationConstructionDataPO::getProjectId, projectId);
        wrapperX.eq(SubstationConstructionDataPO::getBuildingName, buildingName);
        wrapperX.last("limit 1");
        return substationConstructionDataMapper.selectOne(wrapperX);
    }

    private SubstationConstructionDataRespDTO convertToRespDTO(SubstationConstructionDataPO po) {
        SubstationConstructionDataRespDTO respDTO = new SubstationConstructionDataRespDTO();
        respDTO.setId(po.getId());
        respDTO.setProjectId(po.getProjectId());
        respDTO.setDesignSubstationTypeId(po.getDesignSubstationTypeId());
        respDTO.setBuildingName(po.getBuildingName());
        respDTO.setSubstationRelaType(po.getSubstationRelaType());
        respDTO.setBuildingMainHeight(po.getBuildingMainHeight());
        respDTO.setDesignExcavationVolume(po.getDesignExcavationVolume());
        respDTO.setDesignFillVolume(po.getDesignFillVolume());
        respDTO.setConstructionStatus(po.getConstructionStatus());
        respDTO.setStartConstructionTime(po.getStartConstructionTime());
        respDTO.setFinishConstructionTime(po.getFinishConstructionTime());
        respDTO.setTotalFillVolume(po.getTotalFillVolume());
        respDTO.setTotalExcavationVolume(po.getTotalExcavationVolume());
        respDTO.setMonthlyProgressList(po.getMonthlyProgressList());
        respDTO.setCreateTime(po.getCreateTime());
        respDTO.setUpdateTime(po.getUpdateTime());

        if (po.getConstructionStatus() != null) {
            ConstructionStatusEnum statusEnum = ConstructionStatusEnum.getByStatus(po.getConstructionStatus());
            if (statusEnum != null) {
                respDTO.setConstructionStatusDesc(statusEnum.getDesc());
            }
        }

        return respDTO;
    }

}
