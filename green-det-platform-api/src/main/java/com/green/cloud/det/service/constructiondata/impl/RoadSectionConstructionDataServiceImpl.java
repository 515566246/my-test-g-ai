package com.green.cloud.det.service.constructiondata.impl;

import com.green.cloud.det.api.dto.req.MonthlyVolumeDTO;
import com.green.cloud.det.api.dto.req.RoadSectionConstructionDataCreateReqDTO;
import com.green.cloud.det.api.dto.req.RoadSectionConstructionDataUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.RoadSectionConstructionDataRespDTO;
import com.green.cloud.det.entity.RoadSectionConstructionDataPO;
import com.green.cloud.det.enums.ConstructionStatusEnum;
import com.green.cloud.det.mapper.RoadSectionConstructionDataMapper;
import com.green.cloud.det.service.constructiondata.RoadSectionConstructionDataService;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.green.cloud.framework.mybatis.core.query.QueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 道路路段施工数据服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoadSectionConstructionDataServiceImpl implements RoadSectionConstructionDataService {

    private final RoadSectionConstructionDataMapper roadSectionConstructionDataMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RoadSectionConstructionDataCreateReqDTO createReqDTO) {
        log.info("创建道路路段施工数据, req={}", JsonUtil.obj2json(createReqDTO));
        RoadSectionConstructionDataPO po = new RoadSectionConstructionDataPO();
        po.setProjectId(createReqDTO.getProjectId());
        po.setDesignRoadTypeId(createReqDTO.getDesignRoadTypeId());
        po.setRoadSection(createReqDTO.getRoadSection());
        po.setDesignExcavationVolume(createReqDTO.getDesignExcavationVolume());
        po.setDesignFillVolume(createReqDTO.getDesignFillVolume());
        po.setDesignRoadWidth(createReqDTO.getDesignRoadWidth());
        po.setDesignRoadBaseWidth(createReqDTO.getDesignRoadBaseWidth());
        po.setConstructionStatus(ConstructionStatusEnum.NOT_STARTED.getStatus());
        roadSectionConstructionDataMapper.insert(po);
        return po.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConstruction(RoadSectionConstructionDataUpdateReqDTO updateReqDTO) {
        log.info("更新道路路段施工数据, req={}", JsonUtil.obj2json(updateReqDTO));

        QueryWrapperX<RoadSectionConstructionDataPO> roadSectionConstructionDataPOQueryWrapperX = new QueryWrapperX<>();
        RoadSectionConstructionDataPO po = getPoByProjectIdAndRoadSection(updateReqDTO.getProjectId(), updateReqDTO.getRoadSection());
        if (po == null) {
            log.error("道路路段施工数据不存在, RoadSection:{},ProjectId:{}", updateReqDTO.getRoadSection(), updateReqDTO.getProjectId());
            return;
        }
        if (Objects.nonNull(updateReqDTO.getExcavationVolume())) {
            po.setTotalFillVolume(po.getTotalExcavationVolume().subtract(updateReqDTO.getExcavationVolume()));
        }
        if (Objects.nonNull(updateReqDTO.getFillVolume())) {
            po.setTotalExcavationVolume(po.getTotalFillVolume().subtract(updateReqDTO.getFillVolume()));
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

        roadSectionConstructionDataMapper.updateById(po);
    }

    @Override
    public RoadSectionConstructionDataRespDTO getByProjectIdAndRoadSection(Long projectId, String roadSection) {
        RoadSectionConstructionDataPO po = getPoByProjectIdAndRoadSection(projectId, roadSection);
        if (po == null) {
            return null;
        }
        return convertToRespDTO(po);
    }

    public RoadSectionConstructionDataPO getPoByProjectIdAndRoadSection(Long projectId, String roadSection) {
        LambdaQueryWrapperX<RoadSectionConstructionDataPO> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.eq(RoadSectionConstructionDataPO::getProjectId, projectId);
        wrapperX.eq(RoadSectionConstructionDataPO::getRoadSection, roadSection);
        wrapperX.last("limit 1");
        return roadSectionConstructionDataMapper.selectOne(wrapperX);
    }

    @Override
    public List<RoadSectionConstructionDataRespDTO> getByProjectId(Long projectId) {
        List<RoadSectionConstructionDataPO> poList = roadSectionConstructionDataMapper.selectList(
                new LambdaQueryWrapperX<RoadSectionConstructionDataPO>()
                        .eq(RoadSectionConstructionDataPO::getProjectId, projectId)
                        .orderByAsc(RoadSectionConstructionDataPO::getId)
        );

        return poList.stream()
                .map(this::convertToRespDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RoadSectionConstructionDataRespDTO> getByDesignRoadTypeId(Long designRoadTypeId) {
        List<RoadSectionConstructionDataPO> poList = roadSectionConstructionDataMapper.selectList(
                new LambdaQueryWrapperX<RoadSectionConstructionDataPO>()
                        .eq(RoadSectionConstructionDataPO::getDesignRoadTypeId, designRoadTypeId)
                        .orderByAsc(RoadSectionConstructionDataPO::getId)
        );

        return poList.stream()
                .map(this::convertToRespDTO)
                .collect(Collectors.toList());
    }



    /**
     * 转换为响应DTO
     */
    private RoadSectionConstructionDataRespDTO convertToRespDTO(RoadSectionConstructionDataPO po) {
        RoadSectionConstructionDataRespDTO respDTO = new RoadSectionConstructionDataRespDTO();
        respDTO.setId(po.getId());
        respDTO.setProjectId(po.getProjectId());
        respDTO.setDesignRoadTypeId(po.getDesignRoadTypeId());
        respDTO.setRoadSection(po.getRoadSection());
        respDTO.setDesignExcavationVolume(po.getDesignExcavationVolume());
        respDTO.setDesignFillVolume(po.getDesignFillVolume());
        respDTO.setDesignRoadWidth(po.getDesignRoadWidth());
        respDTO.setDesignRoadBaseWidth(po.getDesignRoadBaseWidth());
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
