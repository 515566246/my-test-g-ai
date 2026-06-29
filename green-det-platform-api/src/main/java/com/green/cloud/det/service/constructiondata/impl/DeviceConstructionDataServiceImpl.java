package com.green.cloud.det.service.constructiondata.impl;

import com.green.cloud.det.api.dto.req.DeviceConstructionDataCreateReqDTO;
import com.green.cloud.det.api.dto.req.DeviceConstructionDataUpdateReqDTO;
import com.green.cloud.det.api.dto.req.MonthlyVolumeDTO;
import com.green.cloud.det.api.dto.resp.DeviceConstructionDataRespDTO;
import com.green.cloud.det.entity.DeviceConstructionDataPO;
import com.green.cloud.det.enums.ConstructionStatusEnum;
import com.green.cloud.det.mapper.DeviceConstructionDataMapper;
import com.green.cloud.det.service.constructiondata.DeviceConstructionDataService;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceConstructionDataServiceImpl implements DeviceConstructionDataService {

    private final DeviceConstructionDataMapper deviceConstructionDataMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DeviceConstructionDataCreateReqDTO createReqDTO) {
        log.info("创建风机施工数据, req={}", JsonUtil.obj2json(createReqDTO));
        DeviceConstructionDataPO po = new DeviceConstructionDataPO();
        po.setProjectId(createReqDTO.getProjectId());
        po.setDesignTurbineTypeId(createReqDTO.getDesignTurbineTypeId());
        po.setDeviceName(createReqDTO.getDeviceName());
        po.setDesignExcavationVolume(createReqDTO.getDesignExcavationVolume());
        po.setDesignFillVolume(createReqDTO.getDesignFillVolume());
        po.setConstructionStatus(ConstructionStatusEnum.NOT_STARTED.getStatus());
        deviceConstructionDataMapper.insert(po);
        return po.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConstruction(DeviceConstructionDataUpdateReqDTO updateReqDTO) {
        log.info("更新风机施工数据, req={}", JsonUtil.obj2json(updateReqDTO));

        DeviceConstructionDataPO po = getPoByProjectIdAndDeviceName(updateReqDTO.getProjectId(), updateReqDTO.getDeviceName());
        if (po == null) {
            log.error("风机施工数据不存在, deviceName:{}, projectId:{}", updateReqDTO.getDeviceName(), updateReqDTO.getProjectId());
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
        // 不存在则添加
        if (!monthExists) {
            monthlyList.add(monthlyData);
        }

        // 按月份排序
        monthlyList.sort((a, b) -> a.getYearMonth().compareTo(b.getYearMonth()));

        // 设置月度进度列表
        po.setMonthlyProgressList(monthlyList);

        // 更新累计值（取最新月份的累计值）
        if (!monthlyList.isEmpty()) {
            MonthlyVolumeDTO latest = monthlyList.get(monthlyList.size() - 1);
            po.setTotalFillVolume(latest.getTotalFillVolume());
            po.setTotalExcavationVolume(latest.getTotalExcavationVolume());
        }

        // 自动更新施工状态
        if (monthlyList.size() == 1) {
            // 首次上报，自动改为施工中
            if (Objects.equals(po.getConstructionStatus(), ConstructionStatusEnum.NOT_STARTED.getStatus())) {
                po.setConstructionStatus(ConstructionStatusEnum.IN_PROGRESS.getStatus());
            }
            po.setStartConstructionTime(po.getStartConstructionTime());
        }

        deviceConstructionDataMapper.updateById(po);
    }


    public DeviceConstructionDataPO getPoByProjectIdAndDeviceName(Long projectId, String deviceName) {
        LambdaQueryWrapperX<DeviceConstructionDataPO> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.eq(DeviceConstructionDataPO::getProjectId, projectId);
        wrapperX.eq(DeviceConstructionDataPO::getDeviceName, deviceName);
        wrapperX.last("limit 1");
        return deviceConstructionDataMapper.selectOne(wrapperX);
    }

    /**
     * 转换为响应DTO
     */
    private DeviceConstructionDataRespDTO convertToRespDTO(DeviceConstructionDataPO po) {
        DeviceConstructionDataRespDTO respDTO = new DeviceConstructionDataRespDTO();
        respDTO.setId(po.getId());
        respDTO.setProjectId(po.getProjectId());
        respDTO.setDesignTurbineTypeId(po.getDesignTurbineTypeId());
        respDTO.setDeviceName(po.getDeviceName());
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

        // 设置状态描述
        if (po.getConstructionStatus() != null) {
            ConstructionStatusEnum statusEnum = ConstructionStatusEnum.getByStatus(po.getConstructionStatus());
            if (statusEnum != null) {
                respDTO.setConstructionStatusDesc(statusEnum.getDesc());
            }
        }

        return respDTO;
    }

}

