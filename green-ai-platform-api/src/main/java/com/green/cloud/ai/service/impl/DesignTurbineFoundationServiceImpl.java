package com.green.cloud.ai.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.green.cloud.ai.api.dto.req.*;
import com.green.cloud.ai.api.dto.resp.DesignTurbineFoundationRespDTO;
import com.green.cloud.ai.api.dto.resp.DesignTurbineFoundationTypeRespDTO;
import com.green.cloud.ai.api.dto.resp.EarthworkVolumeItemDTO;
import com.green.cloud.ai.entity.DesignTurbineFoundationTypeEntity;
import com.green.cloud.ai.enums.SoilConditionEnum;
import com.green.cloud.ai.mapper.DesignTurbineFoundationTypeMapper;
import com.green.cloud.ai.service.DesignTurbineFoundationService;
import com.green.cloud.framework.common.util.collection.CollectionUtils;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 风机基础设计服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DesignTurbineFoundationServiceImpl implements DesignTurbineFoundationService {

    private final DesignTurbineFoundationTypeMapper designTurbineFoundationTypeMapper;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9]+$");

    // ========== 组合接口 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDesignTurbineFoundation(DesignTurbineFoundationCreateReqDTO createReqDTO) {
        // 1. 创建所有方案
        Long projectId = createReqDTO.getProjectId();
        List<TurbineFoundationItemDTO> types = createReqDTO.getTurbineFoundationTypes();

        if (types == null || types.isEmpty()) {
            throw new IllegalArgumentException("风机基础方案不能为空");
        }

        for (TurbineFoundationItemDTO item : types) {
            validateItem(item);
            DesignTurbineFoundationTypeEntity entity = convertItemToEntity(item, projectId);
            designTurbineFoundationTypeMapper.insert(entity);
        }

        return projectId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDesignTurbineFoundation(DesignTurbineFoundationUpdateReqDTO updateReqDTO) {
        // 判断是单个更新还是批量更新
        if (updateReqDTO.getTurbineFoundationTypes() != null && !updateReqDTO.getTurbineFoundationTypes().isEmpty()) {
            // 批量更新：先删除该项目所有方案，再重新插入
            Long projectId = null;
            for (TurbineFoundationItemDTO item : updateReqDTO.getTurbineFoundationTypes()) {
                if (projectId == null && item.getProjectId() != null) {
                    projectId = item.getProjectId();
                    break;
                }
            }
            if (projectId == null) {
                throw new IllegalArgumentException("项目ID不能为空");
            }

            // 删除该项目所有方案
            designTurbineFoundationTypeMapper.delete(new LambdaQueryWrapperX<DesignTurbineFoundationTypeEntity>()
                    .eq(DesignTurbineFoundationTypeEntity::getProjectId, projectId));

            // 重新插入
            for (TurbineFoundationItemDTO item : updateReqDTO.getTurbineFoundationTypes()) {
                validateItem(item);
                DesignTurbineFoundationTypeEntity entity = convertItemToEntity(item, projectId);
                designTurbineFoundationTypeMapper.insert(entity);
            }
        } else {
            // 单个更新：根据ID更新
            if (updateReqDTO.getId() == null) {
                throw new IllegalArgumentException("更新时ID不能为空");
            }
            DesignTurbineFoundationTypeEntity entity = designTurbineFoundationTypeMapper.selectById(updateReqDTO.getId());
            if (entity == null) {
                throw new IllegalArgumentException("风机基础方案不存在，id=" + updateReqDTO.getId());
            }

            // 更新字段
            if (updateReqDTO.getSchemeName() != null) {
                entity.setSchemeName(updateReqDTO.getSchemeName());
            }
            if (updateReqDTO.getSchemeOrder() != null) {
                entity.setSchemeOrder(updateReqDTO.getSchemeOrder());
            }
            if (updateReqDTO.getKeyData() != null) {
                entity.setKeyData(updateReqDTO.getKeyData());
            }
            if (updateReqDTO.getEarthworkVolumeStr() != null) {
                entity.setEarthworkVolumeStr(updateReqDTO.getEarthworkVolumeStr());
            }
            if (updateReqDTO.getSoilCondition() != null) {
                entity.setSoilCondition(updateReqDTO.getSoilCondition());
            }
            if (updateReqDTO.getTurbineFiles() != null) {
                entity.setTurbineFiles(updateReqDTO.getTurbineFiles());
            }
            if (updateReqDTO.getConstructionSequence() != null) {
                entity.setConstructionSequence(updateReqDTO.getConstructionSequence());
            }
            designTurbineFoundationTypeMapper.updateById(entity);
        }
    }

    @Override
    public DesignTurbineFoundationRespDTO getDesignTurbineFoundationByProjectId(Long projectId) {
        // 查询所有方案，按schemeOrder排序
        List<DesignTurbineFoundationTypeEntity> list = designTurbineFoundationTypeMapper.selectList(
                new LambdaQueryWrapperX<DesignTurbineFoundationTypeEntity>()
                        .eq(DesignTurbineFoundationTypeEntity::getProjectId, projectId)
                        .orderByAsc(DesignTurbineFoundationTypeEntity::getSchemeOrder)
        );

        if (list == null || list.isEmpty()) {
            return null;
        }

        // 组装响应
        DesignTurbineFoundationRespDTO respDTO = new DesignTurbineFoundationRespDTO();
        respDTO.setProjectId(projectId);
        respDTO.setTurbineFoundationTypes(CollectionUtils.convertList(list, this::convertResp));

        return respDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDesignTurbineFoundationType(Long id) {
        designTurbineFoundationTypeMapper.deleteById(id);
    }

    // ========== XLS解析 ==========

    @Override
    public KeyDataDTO uploadKeyDataXls(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            KeyDataDTO keyDataDTO = new KeyDataDTO();
            PitInfoDTO pitInfoDTO = new PitInfoDTO();
            List<ReinforcementCageDTO> reinforcementCageList = new ArrayList<>();

            // Sheet 0: 基坑信息（键值对格式）
            EasyExcel.read(inputStream, new AnalysisEventListener<Map<Integer, String>>() {
                @Override
                public void invoke(Map<Integer, String> data, AnalysisContext context) {
                    int rowIndex = context.readRowHolder().getRowIndex();
                    // 跳过表头
                    if (rowIndex == 0) {
                        return;
                    }

                    Integer col0 = getIntKey(data, 0);
                    String val0 = getStrVal(data, col0);
                    Integer col1 = getIntKey(data, 1);
                    String val1 = getStrVal(data, col1);

                    if (val0 == null) {
                        return;
                    }

                    // 基坑信息部分
                    if (val0.contains("基坑半径")) {
                        pitInfoDTO.setPitRadius(parseDecimal(data.get(col1)));
                    } else if (val0.contains("基坑深度")) {
                        pitInfoDTO.setPitDepth(parseDecimal(data.get(col1)));
                    } else if (val0.contains("垫层混凝土厚度")) {
                        pitInfoDTO.setCushionThickness(parseDecimal(data.get(col1)));
                    }
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    // 解析完成
                }
            }).sheet(0).doRead();

            // Sheet 1: 钢筋笼信息（多条表格格式）
            // 重新获取InputStream（EasyExcel会关闭流，所以需要重新获取）
            try (InputStream inputStream2 = file.getInputStream()) {
                EasyExcel.read(inputStream2, new AnalysisEventListener<Map<Integer, String>>() {
                    @Override
                    public void invoke(Map<Integer, String> data, AnalysisContext context) {
                        int rowIndex = context.readRowHolder().getRowIndex();
                        // 跳过表头
                        if (rowIndex <5) {
                            return;
                        }

                        ReinforcementCageDTO cageDTO = new ReinforcementCageDTO();

                        // 按列解析：0=钢筋笼信息, 1=钢筋直径, 2=起始角度, 3=相隔角度, 4=相隔间距, 5=单根长度, 6=总根数, 7=总圈数
                        cageDTO.setName(getStrVal(data, getIntKey(data, 0)));
                        cageDTO.setBarDiameter(parseDecimal(data.get(getIntKey(data, 1))));
                        cageDTO.setStartAngle(parseDecimal(data.get(getIntKey(data, 2))));
                        cageDTO.setSpacingAngle(parseDecimal(data.get(getIntKey(data, 3))));
                        cageDTO.setSpacingDistance(parseDecimal(data.get(getIntKey(data, 4))));
                        cageDTO.setSingleBarLength(parseDecimal(data.get(getIntKey(data, 5))));
                        cageDTO.setTotalBarCount(parseDecimal(data.get(getIntKey(data, 6))));
                        cageDTO.setTotalCircles(parseDecimal(data.get(getIntKey(data, 7))));

                        reinforcementCageList.add(cageDTO);
                    }

                    @Override
                    public void doAfterAllAnalysed(AnalysisContext context) {
                        // 解析完成
                    }
                }).sheet(0).doRead();
            }

            keyDataDTO.setPitInfo(pitInfoDTO);
            keyDataDTO.setReinforcementCageList(reinforcementCageList);

            // 校验必填字段
            validateKeyData(keyDataDTO);

            return keyDataDTO;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("解析关键数据xls文件失败", e);
            throw new IllegalArgumentException("解析xls文件失败：" + e.getMessage());
        }
    }

    @Override
    public List<EarthworkVolumeItemDTO> uploadEarthworkXls(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            List<EarthworkVolumeItemDTO> resultList = new ArrayList<>();
            Map<String, EarthworkVolumeItemDTO> nameMap = new LinkedHashMap<>();

            EasyExcel.read(inputStream, new AnalysisEventListener<Map<Integer, String>>() {
                @Override
                public void invoke(Map<Integer, String> data, AnalysisContext context) {
                    // 读取行数据：第0列=名称，第1列=挖方量，第2列=填方量
                    String name = data.get(0);
                    String excavationStr = data.get(1);
                    String fillStr = data.get(2);

                    // 校验名称：字母+数字，不可重复
                    if (name == null || name.trim().isEmpty()) {
                        throw new IllegalArgumentException("名称不能为空");
                    }
                    name = name.trim();
                    if (!NAME_PATTERN.matcher(name).matches()) {
                        throw new IllegalArgumentException("名称只能包含字母和数字，当前值：" + name);
                    }
                    if (nameMap.containsKey(name)) {
                        throw new IllegalArgumentException("名称不可重复，重复名称：" + name);
                    }

                    // 校验挖方量
                    if (excavationStr == null || excavationStr.trim().isEmpty()) {
                        throw new IllegalArgumentException("挖方量不能为空，名称：" + name);
                    }
                    BigDecimal excavationVolume;
                    try {
                        excavationVolume = new BigDecimal(excavationStr.trim());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("挖方量必须为小数，当前值：" + excavationStr);
                    }

                    // 校验填方量
                    if (fillStr == null || fillStr.trim().isEmpty()) {
                        throw new IllegalArgumentException("填方量不能为空，名称：" + name);
                    }
                    BigDecimal fillVolume;
                    try {
                        fillVolume = new BigDecimal(fillStr.trim());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("填方量必须为小数，当前值：" + fillStr);
                    }

                    EarthworkVolumeItemDTO item = new EarthworkVolumeItemDTO();
                    item.setName(name);
                    item.setExcavationVolume(excavationVolume);
                    item.setFillVolume(fillVolume);
                    nameMap.put(name, item);
                    resultList.add(item);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    // 解析完成
                }
            }).sheet().headRowNumber(1).doRead();

            if (resultList.isEmpty()) {
                throw new IllegalArgumentException("上传的xls文件中没有有效数据");
            }

            return resultList;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("解析土石方量xls文件失败", e);
            throw new IllegalArgumentException("解析xls文件失败：" + e.getMessage());
        }
    }

    // ========== 私有方法 ==========

    private void validateItem(TurbineFoundationItemDTO item) {
        if (item.getSchemeName() == null || item.getSchemeName().trim().isEmpty()) {
            throw new IllegalArgumentException("方案名称不能为空");
        }
        if (item.getSchemeOrder() == null) {
            throw new IllegalArgumentException("方案排序序号不能为空");
        }
    }

    private void validateKeyData(KeyDataDTO keyData) {
        if (keyData.getPitInfo() == null) {
            throw new IllegalArgumentException("基坑信息不能为空");
        }
        if (keyData.getPitInfo().getPitRadius() == null) {
            throw new IllegalArgumentException("基坑半径不能为空");
        }
        if (keyData.getPitInfo().getPitDepth() == null) {
            throw new IllegalArgumentException("基坑深度不能为空");
        }
        if (keyData.getPitInfo().getCushionThickness() == null) {
            throw new IllegalArgumentException("垫层混凝土厚度不能为空");
        }
        if (keyData.getReinforcementCageList() == null || keyData.getReinforcementCageList().isEmpty()) {
            throw new IllegalArgumentException("钢筋笼信息不能为空");
        }
        for (int i = 0; i < keyData.getReinforcementCageList().size(); i++) {
            ReinforcementCageDTO cage = keyData.getReinforcementCageList().get(i);
            if (cage.getBarDiameter() == null) {
                throw new IllegalArgumentException("第" + (i + 1) + "条钢筋笼信息的钢筋直径不能为空");
            }
            if (cage.getTotalCircles() == null) {
                throw new IllegalArgumentException("第" + (i + 1) + "条钢筋笼信息的总圈数不能为空");
            }
        }
    }

    private DesignTurbineFoundationTypeRespDTO convertResp(DesignTurbineFoundationTypeEntity entity) {
        DesignTurbineFoundationTypeRespDTO respDTO = new DesignTurbineFoundationTypeRespDTO();
        respDTO.setId(entity.getId());
        respDTO.setProjectId(entity.getProjectId());
        respDTO.setSchemeName(entity.getSchemeName());
        respDTO.setSchemeOrder(entity.getSchemeOrder());
        // keyData: JSON字符串 -> KeyDataDTO对象
        if (entity.getKeyData() != null ) {
            try {
                respDTO.setKeyData(entity.getKeyData() );
            } catch (Exception e) {
                log.warn("反序列化keyData失败, id={}", entity.getId(), e);
                respDTO.setKeyData(null);
            }
        }
        respDTO.setEarthworkVolumeStr(entity.getEarthworkVolumeStr());
        respDTO.setSoilCondition(entity.getSoilCondition());
        respDTO.setTurbineFiles(entity.getTurbineFiles());
        respDTO.setConstructionSequence(entity.getConstructionSequence());
        respDTO.setCreateTime(entity.getCreateTime());
        respDTO.setUpdateTime(entity.getUpdateTime());

        // 设置土石方情况描述
        if (entity.getSoilCondition() != null) {
            SoilConditionEnum soilConditionEnum = SoilConditionEnum.getByCode(Integer.valueOf(entity.getSoilCondition()));
            if (soilConditionEnum != null) {
                respDTO.setSoilConditionDesc(soilConditionEnum.getDesc());
            }
        }

        return respDTO;
    }

    private DesignTurbineFoundationTypeEntity convertItemToEntity(TurbineFoundationItemDTO item, Long projectId) {
        DesignTurbineFoundationTypeEntity entity = new DesignTurbineFoundationTypeEntity();
        entity.setProjectId(projectId);
        entity.setSchemeName(item.getSchemeName());
        entity.setSchemeOrder(item.getSchemeOrder());
        entity.setKeyData(item.getKeyData());
        entity.setEarthworkVolumeStr(item.getEarthworkVolumeStr());
        entity.setSoilCondition(item.getSoilCondition());
        entity.setTurbineFiles(item.getTurbineFiles());
        entity.setConstructionSequence(item.getConstructionSequence());
        return entity;
    }

    private Integer getIntKey(Map<Integer, String> data, int index) {
        for (Integer key : data.keySet()) {
            if (key == index) {
                return key;
            }
        }
        return null;
    }

    private String getStrVal(Map<Integer, String> data, Integer key) {
        if (key == null) {
            return null;
        }
        String val = data.get(key);
        return val != null ? val.trim() : null;
    }

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
