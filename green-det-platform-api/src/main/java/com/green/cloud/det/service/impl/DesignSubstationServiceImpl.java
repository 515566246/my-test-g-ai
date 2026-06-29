package com.green.cloud.det.service.impl;

import com.green.cloud.det.api.dto.req.DesignSubstationCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationUpdateReqDTO;
import com.green.cloud.det.api.dto.req.SubstationTypeItemDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationTypeRespDTO;
import com.green.cloud.det.convert.DesignSubstationConvert;
import com.green.cloud.det.entity.DesignSubstationMainEntity;
import com.green.cloud.det.entity.DesignSubstationTypeEntity;
import com.green.cloud.det.enums.SoilConditionEnum;
import com.green.cloud.det.enums.SubstationTypeEnum;
import com.green.cloud.det.mapper.DesignSubstationMainMapper;
import com.green.cloud.det.mapper.DesignSubstationTypeMapper;
import com.green.cloud.det.service.DesignSubstationService;
import com.green.cloud.framework.common.util.collection.CollectionUtils;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 升压站设计服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DesignSubstationServiceImpl implements DesignSubstationService {

    private final DesignSubstationMainMapper designSubstationMainMapper;
    private final DesignSubstationTypeMapper designSubstationTypeMapper;

    // ========== 升压站设计（主表+子表一起操作） ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDesignSubstation(DesignSubstationCreateReqDTO createReqDTO) {
        // 1. 校验升压站类型不重复
        validateSubstationTypes(createReqDTO.getSubstationTypes());

        // 2. 创建主表
        DesignSubstationMainEntity mainEntity = new DesignSubstationMainEntity();
        mainEntity.setProjectId(createReqDTO.getProjectId());
        mainEntity.setConstructionFiles(createReqDTO.getConstructionFiles());
        designSubstationMainMapper.insert(mainEntity);
        Long mainId = mainEntity.getId();

        // 3. 创建子表
        for (SubstationTypeItemDTO typeItem : createReqDTO.getSubstationTypes()) {
            DesignSubstationTypeEntity typeEntity = convertTypeItemToEntity(typeItem);
            typeEntity.setDesignSubstationMainId(mainId);
            designSubstationTypeMapper.insert(typeEntity);
        }

        return mainId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDesignSubstation(DesignSubstationUpdateReqDTO updateReqDTO) {
        Long mainId = updateReqDTO.getId();

        // 1. 校验主表存在
        DesignSubstationMainEntity mainEntity = designSubstationMainMapper.selectById(mainId);
        if (mainEntity == null) {
            throw new IllegalArgumentException("升压站主表不存在，id=" + mainId);
        }

        // 2. 校验升压站类型不重复
        if (updateReqDTO.getSubstationTypes() != null) {
            validateSubstationTypes(updateReqDTO.getSubstationTypes());
        }

        // 3. 更新主表
        mainEntity.setConstructionFiles(updateReqDTO.getConstructionFiles());
        designSubstationMainMapper.updateById(mainEntity);

        // 4. 更新子表：先删除所有已有子表，再重新插入
        if (updateReqDTO.getSubstationTypes() != null) {
            designSubstationTypeMapper.delete(new LambdaQueryWrapperX<DesignSubstationTypeEntity>()
                    .eq(DesignSubstationTypeEntity::getDesignSubstationMainId, mainId));
            for (SubstationTypeItemDTO typeItem : updateReqDTO.getSubstationTypes()) {
                DesignSubstationTypeEntity typeEntity = convertTypeItemToEntity(typeItem);
                typeEntity.setDesignSubstationMainId(mainId);
                designSubstationTypeMapper.insert(typeEntity);
            }
        }
    }

    @Override
    public DesignSubstationRespDTO getDesignSubstationByProjectId(Long projectId) {
        // 1. 查询主表
        DesignSubstationMainEntity mainEntity = designSubstationMainMapper.selectOne(
                new LambdaQueryWrapperX<DesignSubstationMainEntity>()
                        .eq(DesignSubstationMainEntity::getProjectId, projectId)
        );
        if (mainEntity == null) {
            return null;
        }

        // 2. 查询子表列表
        List<DesignSubstationTypeEntity> typeList = designSubstationTypeMapper.selectList(
                new LambdaQueryWrapperX<DesignSubstationTypeEntity>()
                        .eq(DesignSubstationTypeEntity::getDesignSubstationMainId, mainEntity.getId())
                        .orderByAsc(DesignSubstationTypeEntity::getSubstationRelaType)
        );

        // 3. 组装响应
        DesignSubstationRespDTO respDTO = new DesignSubstationRespDTO();
        respDTO.setId(mainEntity.getId());
        respDTO.setProjectId(mainEntity.getProjectId());
        respDTO.setConstructionFiles(mainEntity.getConstructionFiles());
        respDTO.setCreateTime(mainEntity.getCreateTime());
        respDTO.setUpdateTime(mainEntity.getUpdateTime());
        respDTO.setSubstationTypes(CollectionUtils.convertList(typeList, this::convertTypeResp));

        return respDTO;
    }

    // ========== 升压站主表 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDesignSubstationMain(DesignSubstationMainCreateReqDTO createReqDTO) {
        DesignSubstationMainEntity entity = DesignSubstationConvert.INSTANCE.convert(createReqDTO);
        designSubstationMainMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateDesignSubstationMain(DesignSubstationMainUpdateReqDTO updateReqDTO) {
        DesignSubstationMainEntity entity = DesignSubstationConvert.INSTANCE.convert(updateReqDTO);
        designSubstationMainMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDesignSubstationMain(Long id) {
        // 先删除关联的升压站类型
        designSubstationTypeMapper.delete(new LambdaQueryWrapperX<DesignSubstationTypeEntity>()
                .eq(DesignSubstationTypeEntity::getDesignSubstationMainId, id));
        designSubstationMainMapper.deleteById(id);
    }

    @Override
    public DesignSubstationMainRespDTO getDesignSubstationMain(Long id) {
        DesignSubstationMainEntity entity = designSubstationMainMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return DesignSubstationConvert.INSTANCE.convert(entity);
    }

    @Override
    public DesignSubstationMainRespDTO getDesignSubstationMainByProjectId(Long projectId) {
        DesignSubstationMainEntity entity = designSubstationMainMapper.selectOne(
                new LambdaQueryWrapperX<DesignSubstationMainEntity>()
                        .eq(DesignSubstationMainEntity::getProjectId, projectId)
        );
        if (entity == null) {
            return null;
        }
        return DesignSubstationConvert.INSTANCE.convert(entity);
    }

    // ========== 升压站类型 ==========

    @Override
    public Long createDesignSubstationType(DesignSubstationTypeCreateReqDTO createReqDTO) {
        DesignSubstationTypeEntity entity = DesignSubstationConvert.INSTANCE.convert(createReqDTO);
        designSubstationTypeMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateDesignSubstationType(DesignSubstationTypeUpdateReqDTO updateReqDTO) {
        DesignSubstationTypeEntity entity = DesignSubstationConvert.INSTANCE.convert(updateReqDTO);
        designSubstationTypeMapper.updateById(entity);
    }

    @Override
    public void deleteDesignSubstationType(Long id) {
        designSubstationTypeMapper.deleteById(id);
    }

    @Override
    public DesignSubstationTypeRespDTO getDesignSubstationType(Long id) {
        DesignSubstationTypeEntity entity = designSubstationTypeMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return convertTypeResp(entity);
    }

    @Override
    public List<DesignSubstationTypeRespDTO> getDesignSubstationTypeListByMainId(Long designSubstationMainId) {
        List<DesignSubstationTypeEntity> list = designSubstationTypeMapper.selectList(
                new LambdaQueryWrapperX<DesignSubstationTypeEntity>()
                        .eq(DesignSubstationTypeEntity::getDesignSubstationMainId, designSubstationMainId)
                        .orderByAsc(DesignSubstationTypeEntity::getSubstationRelaType)
        );
        return CollectionUtils.convertList(list, this::convertTypeResp);
    }

    private DesignSubstationTypeRespDTO convertTypeResp(DesignSubstationTypeEntity entity) {
        DesignSubstationTypeRespDTO respDTO = DesignSubstationConvert.INSTANCE.convert(entity);
        // 设置类型描述
        SubstationTypeEnum typeEnum = SubstationTypeEnum.getByCode(entity.getSubstationRelaType());
        if (typeEnum != null) {
            respDTO.setSubstationRelaTypeDesc(typeEnum.getDesc());
        }
        // 设置土石方情况描述
        SoilConditionEnum conditionEnum = SoilConditionEnum.getByCode(entity.getEarthworkCondition());
        if (conditionEnum != null) {
            respDTO.setEarthworkConditionDesc(conditionEnum.getDesc());
        }
        // 手动设置被MapStruct忽略的字段（JacksonTypeHandler已自动处理）
        respDTO.setConstructionFiles(entity.getConstructionFiles());
        respDTO.setConstructionSequence(entity.getConstructionSequence());
        respDTO.setEarthworkVolumeStr(entity.getEarthworkVolumeStr());
        respDTO.setVerticalElevationStr(entity.getVerticalElevationStr());
        return respDTO;
    }

    // ========== 私有方法 ==========

    /**
     * 校验升压站类型列表中substationRelaType不重复且为合法枚举值
     */
    private void validateSubstationTypes(List<SubstationTypeItemDTO> substationTypes) {
        if (substationTypes == null || substationTypes.isEmpty()) {
            return;
        }
        Set<Integer> typeSet = new HashSet<>();
        for (SubstationTypeItemDTO item : substationTypes) {
            if (item.getSubstationRelaType() == null) {
                throw new IllegalArgumentException("升压站类型不能为空");
            }
            SubstationTypeEnum typeEnum = SubstationTypeEnum.getByCode(item.getSubstationRelaType());
            if (typeEnum == null) {
                throw new IllegalArgumentException("非法的升压站类型：" + item.getSubstationRelaType());
            }
            if (typeSet.contains(item.getSubstationRelaType())) {
                throw new IllegalArgumentException("升压站类型不可重复，重复类型：" + typeEnum.getDesc());
            }
            typeSet.add(item.getSubstationRelaType());
        }
    }

    /**
     * 将SubstationTypeItemDTO转换为DesignSubstationTypeEntity
     */
    private DesignSubstationTypeEntity convertTypeItemToEntity(SubstationTypeItemDTO typeItem) {
        DesignSubstationTypeEntity entity = new DesignSubstationTypeEntity();
        entity.setSubstationRelaType(typeItem.getSubstationRelaType());
        entity.setBuildingMainHeight(typeItem.getBuildingMainHeight());
        entity.setBuildingMainRange(typeItem.getBuildingMainRange());
        entity.setEarthworkCondition(typeItem.getEarthworkCondition());
        entity.setRoadWidth(typeItem.getRoadWidth());
        entity.setBaseWidth(typeItem.getBaseWidth());
        entity.setRoadCenterLine(typeItem.getRoadCenterLine());
        entity.setVerticalElevationStr(typeItem.getVerticalElevationStr());
        entity.setEarthworkVolumeStr(typeItem.getEarthworkVolumeStr());
        entity.setConstructionSequence(typeItem.getConstructionSequence());
        entity.setConstructionFiles(typeItem.getConstructionFiles());
        return entity;
    }

}
