package com.green.cloud.det.service.constructiondata.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.det.entity.*;
import com.green.cloud.det.infrastructure.utils.RustfsUtil;
import com.green.cloud.det.mapper.*;
import com.green.cloud.det.service.constructiondata.ConstructionDesignDataService;
import com.green.cloud.framework.common.util.json.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 施工设计数据查询服务实现
 * <p>
 * 直接从 Mapper 查 PO（不经过 Service/DTO 转换），提取所有设计相关字段为 Map。
 * 算法接口契约未定，故采用"全量冗余"策略——能拿到的设计值全部发送，
 * 算法端按需解析，后续契约明确后再做字段裁剪。
 * </p>
 *
 * @author wuxy
 * @date 2026-06-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConstructionDesignDataServiceImpl implements ConstructionDesignDataService {

    private final RoadSectionConstructionDataMapper roadSectionMapper;
    private final DeviceConstructionDataMapper deviceMapper;
    private final HoistPlatformConstructionDataMapper hoistMapper;
    private final SubstationConstructionDataMapper substationMapper;
    private final DesignRoadTypeMapper designRoadTypeMapper;
    @Override
    public Map<String, Object> getDesignData(Integer taskType, Long projectId, String targetIdentifier) {
        if (taskType == null || projectId == null || targetIdentifier == null) {
            log.warn("查询设计数据参数不完整: taskType={}, projectId={}, targetIdentifier={}", taskType, projectId, targetIdentifier);
            return Collections.emptyMap();
        }

        try {
            switch (taskType) {
                case 1:
                    return buildRoadDesignData(projectId, targetIdentifier);
                case 2:
                    return buildTurbineDesignData(projectId, targetIdentifier);
                case 3:
                    return buildHoistDesignData(projectId, targetIdentifier);
                case 4:
                    return buildSubstationDesignData(projectId, targetIdentifier);
                default:
                    log.warn("不支持的任务类型: {}", taskType);
                    return Collections.emptyMap();
            }
        } catch (Exception e) {
            log.error("查询设计数据异常: taskType={}, projectId={}, targetIdentifier={}", taskType, projectId, targetIdentifier, e);
            return Collections.emptyMap();
        }
    }

    /**
     * 道路设计数据
     */
    private Map<String, Object> buildRoadDesignData(Long projectId, String roadSection) {
        LambdaQueryWrapper<RoadSectionConstructionDataPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoadSectionConstructionDataPO::getProjectId, projectId);
        wrapper.eq(RoadSectionConstructionDataPO::getRoadSection, roadSection);
        wrapper.last("limit 1");
        RoadSectionConstructionDataPO po = roadSectionMapper.selectOne(wrapper);

        if (po == null) {
            log.info("道路施工数据不存在: projectId={}, roadSection={}", projectId, roadSection);
            return Collections.emptyMap();
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("designRoadTypeId", po.getDesignRoadTypeId());
        DesignRoadTypeEntity designRoadTypeEntity = designRoadTypeMapper.selectById(po.getDesignRoadTypeId());
        String roadCenterLine = designRoadTypeEntity.getRoadCenterLine();
        if (StringUtils.isNotBlank(roadCenterLine)) {
            List<RoadCenterLineDTO> roadCenterLineDTOS = JsonUtil.json2list(roadCenterLine, RoadCenterLineDTO.class);
            List<RoadCenterLineDTO> list = roadCenterLineDTOS.stream()
                    .filter(roadCenterLineDTO -> roadCenterLineDTO.getName().equals(roadSection)).toList();
            data.put("roadNameCenterLine", JsonUtil.obj2json(list));
        }
        if (CollectionUtils.isNotEmpty(designRoadTypeEntity.getVerticalElevationStr())) {
            List<RoadProfileElevationImportDTO> list = designRoadTypeEntity.getVerticalElevationStr().stream()
                    .filter(verticalElevationDTO -> verticalElevationDTO.getRoadName().equals(roadSection)).toList();
            data.put("roadNameVerticalElevation", JsonUtil.obj2json(list));
        }

        data.put("constructionSequence", JsonUtil.obj2json(designRoadTypeEntity.getConstructionSequence()));
        data.put("designExcavationVolume", po.getDesignExcavationVolume());
        data.put("designFillVolume", po.getDesignFillVolume());
        data.put("designRoadWidth", po.getDesignRoadWidth());
        data.put("designRoadBaseWidth", po.getDesignRoadBaseWidth());
        return data;
    }

    /**
     * 风机基础设计数据
     */
    private Map<String, Object> buildTurbineDesignData(Long projectId, String deviceName) {
        LambdaQueryWrapper<DeviceConstructionDataPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceConstructionDataPO::getProjectId, projectId);
        wrapper.eq(DeviceConstructionDataPO::getDeviceName, deviceName);
        wrapper.last("limit 1");
        DeviceConstructionDataPO po = deviceMapper.selectOne(wrapper);

        if (po == null) {
            log.info("风机施工数据不存在: projectId={}, deviceName={}", projectId, deviceName);
            return Collections.emptyMap();
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("designTurbineTypeId", po.getDesignTurbineTypeId());
        data.put("designExcavationVolume", po.getDesignExcavationVolume());
        data.put("designFillVolume", po.getDesignFillVolume());
        return data;
    }

    /**
     * 吊装平台设计数据
     */
    private Map<String, Object> buildHoistDesignData(Long projectId, String platformName) {
        LambdaQueryWrapper<HoistPlatformConstructionDataPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HoistPlatformConstructionDataPO::getProjectId, projectId);
        wrapper.eq(HoistPlatformConstructionDataPO::getPlatformName, platformName);
        wrapper.last("limit 1");
        HoistPlatformConstructionDataPO po = hoistMapper.selectOne(wrapper);

        if (po == null) {
            log.info("吊装平台施工数据不存在: projectId={}, platformName={}", projectId, platformName);
            return Collections.emptyMap();
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("designHoistPlatformId", po.getDesignHoistPlatformId());
        data.put("designExcavationVolume", po.getDesignExcavationVolume());
        data.put("designFillVolume", po.getDesignFillVolume());
        return data;
    }

    /**
     * 升压站设计数据
     */
    private Map<String, Object> buildSubstationDesignData(Long projectId, String buildingName) {
        LambdaQueryWrapper<SubstationConstructionDataPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubstationConstructionDataPO::getProjectId, projectId);
        wrapper.eq(SubstationConstructionDataPO::getBuildingName, buildingName);
        wrapper.last("limit 1");
        SubstationConstructionDataPO po = substationMapper.selectOne(wrapper);

        if (po == null) {
            log.info("升压站施工数据不存在: projectId={}, buildingName={}", projectId, buildingName);
            return Collections.emptyMap();
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("designSubstationTypeId", po.getDesignSubstationTypeId());
        data.put("buildingMainHeight", po.getBuildingMainHeight());
        data.put("substationRelaType", po.getSubstationRelaType());
        data.put("designExcavationVolume", po.getDesignExcavationVolume());
        data.put("designFillVolume", po.getDesignFillVolume());
        return data;
    }

}
