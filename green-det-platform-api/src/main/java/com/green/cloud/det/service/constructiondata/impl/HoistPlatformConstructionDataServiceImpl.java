package com.green.cloud.det.service.constructiondata.impl;

import com.green.cloud.det.api.dto.req.HoistPlatformConstructionDataCreateReqDTO;
import com.green.cloud.det.api.dto.req.HoistPlatformConstructionDataUpdateReqDTO;
import com.green.cloud.det.api.dto.req.MonthlyVolumeDTO;
import com.green.cloud.det.api.dto.resp.HoistPlatformConstructionDataRespDTO;
import com.green.cloud.det.entity.HoistPlatformConstructionDataPO;
import com.green.cloud.det.enums.ConstructionStatusEnum;
import com.green.cloud.det.mapper.HoistPlatformConstructionDataMapper;
import com.green.cloud.det.service.constructiondata.HoistPlatformConstructionDataService;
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
 * 吊装平台施工数据服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HoistPlatformConstructionDataServiceImpl implements HoistPlatformConstructionDataService {

    private final HoistPlatformConstructionDataMapper hoistPlatformConstructionDataMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(HoistPlatformConstructionDataCreateReqDTO createReqDTO) {
        log.info("创建吊装平台施工数据, req={}", JsonUtil.obj2json(createReqDTO));
        HoistPlatformConstructionDataPO po = new HoistPlatformConstructionDataPO();
        po.setProjectId(createReqDTO.getProjectId());
        po.setDesignHoistPlatformId(createReqDTO.getDesignHoistPlatformId());
        po.setPlatformName(createReqDTO.getPlatformName());
        po.setDesignExcavationVolume(createReqDTO.getDesignExcavationVolume());
        po.setDesignFillVolume(createReqDTO.getDesignFillVolume());
        po.setConstructionStatus(ConstructionStatusEnum.NOT_STARTED.getStatus());
        hoistPlatformConstructionDataMapper.insert(po);
        return po.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConstruction(HoistPlatformConstructionDataUpdateReqDTO updateReqDTO) {
        log.info("更新吊装平台施工数据, req={}", JsonUtil.obj2json(updateReqDTO));

        HoistPlatformConstructionDataPO po = getPoByProjectIdAndPlatformName(updateReqDTO.getProjectId(), updateReqDTO.getPlatformName());
        if (po == null) {
            log.error("吊装平台施工数据不存在, platformName:{}, projectId:{}", updateReqDTO.getPlatformName(), updateReqDTO.getProjectId());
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

        hoistPlatformConstructionDataMapper.updateById(po);
    }

    @Override
    public HoistPlatformConstructionDataRespDTO getByProjectIdAndPlatformName(Long projectId, String platformName) {
        HoistPlatformConstructionDataPO po = getPoByProjectIdAndPlatformName(projectId, platformName);
        if (po == null) {
            return null;
        }
        return convertToRespDTO(po);
    }

    @Override
    public List<HoistPlatformConstructionDataRespDTO> getByProjectId(Long projectId) {
        List<HoistPlatformConstructionDataPO> poList = hoistPlatformConstructionDataMapper.selectList(
                new LambdaQueryWrapperX<HoistPlatformConstructionDataPO>()
                        .eq(HoistPlatformConstructionDataPO::getProjectId, projectId)
                        .orderByAsc(HoistPlatformConstructionDataPO::getId)
        );
        return poList.stream()
                .map(this::convertToRespDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<HoistPlatformConstructionDataRespDTO> getByDesignHoistPlatformId(Long designHoistPlatformId) {
        List<HoistPlatformConstructionDataPO> poList = hoistPlatformConstructionDataMapper.selectList(
                new LambdaQueryWrapperX<HoistPlatformConstructionDataPO>()
                        .eq(HoistPlatformConstructionDataPO::getDesignHoistPlatformId, designHoistPlatformId)
                        .orderByAsc(HoistPlatformConstructionDataPO::getId)
        );
        return poList.stream()
                .map(this::convertToRespDTO)
                .collect(Collectors.toList());
    }

    public HoistPlatformConstructionDataPO getPoByProjectIdAndPlatformName(Long projectId, String platformName) {
        LambdaQueryWrapperX<HoistPlatformConstructionDataPO> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.eq(HoistPlatformConstructionDataPO::getProjectId, projectId);
        wrapperX.eq(HoistPlatformConstructionDataPO::getPlatformName, platformName);
        wrapperX.last("limit 1");
        return hoistPlatformConstructionDataMapper.selectOne(wrapperX);
    }

    private HoistPlatformConstructionDataRespDTO convertToRespDTO(HoistPlatformConstructionDataPO po) {
        HoistPlatformConstructionDataRespDTO respDTO = new HoistPlatformConstructionDataRespDTO();
        respDTO.setId(po.getId());
        respDTO.setProjectId(po.getProjectId());
        respDTO.setDesignHoistPlatformId(po.getDesignHoistPlatformId());
        respDTO.setPlatformName(po.getPlatformName());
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
