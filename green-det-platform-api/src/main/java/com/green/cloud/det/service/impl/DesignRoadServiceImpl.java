package com.green.cloud.det.service.impl;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.green.cloud.det.api.dto.req.*;
import com.green.cloud.det.api.dto.resp.DesignRoadMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadTypeRespDTO;
import com.green.cloud.det.api.dto.resp.EarthworkVolumeItemDTO;
import com.green.cloud.det.convert.DesignRoadConvert;
import com.green.cloud.det.entity.DesignRoadMainEntity;
import com.green.cloud.det.entity.DesignRoadTypeEntity;
import com.green.cloud.det.enums.RoadTypeEnum;
import com.green.cloud.det.mapper.DesignRoadMainMapper;
import com.green.cloud.det.mapper.DesignRoadTypeMapper;
import com.green.cloud.det.service.DesignRoadService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.util.collection.CollectionUtils;
import com.green.cloud.framework.common.util.json.JsonUtil;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 道路设计服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DesignRoadServiceImpl implements DesignRoadService {

    private final DesignRoadMainMapper designRoadMainMapper;
    private final DesignRoadTypeMapper designRoadTypeMapper;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9]+$");

    // ========== 道路设计（主表+子表一起操作） ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDesignRoad(DesignRoadCreateReqDTO createReqDTO) {
        // 1. 校验道路类型不重复
        validateRoadTypes(createReqDTO.getRoadTypes());

        // 2. 创建主表
        DesignRoadMainEntity mainEntity = new DesignRoadMainEntity();
        mainEntity.setProjectId(createReqDTO.getProjectId());
        mainEntity.setConstructionFiles(createReqDTO.getConstructionFiles());
        designRoadMainMapper.insert(mainEntity);
        Long mainId = mainEntity.getId();

        // 3. 创建子表
        for (RoadTypeItemDTO typeItem : createReqDTO.getRoadTypes()) {
            DesignRoadTypeEntity typeEntity = convertTypeItemToEntity(typeItem);
            typeEntity.setDesignRoadMainId(mainId);
            designRoadTypeMapper.insert(typeEntity);
        }

        return mainId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDesignRoad(DesignRoadUpdateReqDTO updateReqDTO) {
        Long mainId = updateReqDTO.getId();

        // 1. 校验主表存在
        DesignRoadMainEntity mainEntity = designRoadMainMapper.selectById(mainId);
        if (mainEntity == null) {
            throw new IllegalArgumentException("道路主表不存在，id=" + mainId);
        }

        // 2. 校验道路类型不重复
        if (updateReqDTO.getRoadTypes() != null) {
            validateRoadTypes(updateReqDTO.getRoadTypes());
        }

        // 3. 更新主表
        mainEntity.setConstructionFiles(updateReqDTO.getConstructionFiles());
        designRoadMainMapper.updateById(mainEntity);

        // 4. 更新子表：先删除所有已有子表，再重新插入
        if (updateReqDTO.getRoadTypes() != null) {
            designRoadTypeMapper.delete(new LambdaQueryWrapperX<DesignRoadTypeEntity>()
                    .eq(DesignRoadTypeEntity::getDesignRoadMainId, mainId));
            for (RoadTypeItemDTO typeItem : updateReqDTO.getRoadTypes()) {
                DesignRoadTypeEntity typeEntity = convertTypeItemToEntity(typeItem);
                typeEntity.setDesignRoadMainId(mainId);
                designRoadTypeMapper.insert(typeEntity);
            }
        }
    }

    @Override
    public DesignRoadRespDTO getDesignRoadByProjectId(Long projectId) {
        // 1. 查询主表
        DesignRoadMainEntity mainEntity = designRoadMainMapper.selectOne(
                new LambdaQueryWrapperX<DesignRoadMainEntity>()
                        .eq(DesignRoadMainEntity::getProjectId, projectId)
        );
        if (mainEntity == null) {
            return null;
        }

        // 2. 查询子表列表
        List<DesignRoadTypeEntity> typeList = designRoadTypeMapper.selectList(
                new LambdaQueryWrapperX<DesignRoadTypeEntity>()
                        .eq(DesignRoadTypeEntity::getDesignRoadMainId, mainEntity.getId())
                        .orderByAsc(DesignRoadTypeEntity::getRoadType)
        );

        // 3. 组装响应
        DesignRoadRespDTO respDTO = new DesignRoadRespDTO();
        respDTO.setId(mainEntity.getId());
        respDTO.setProjectId(mainEntity.getProjectId());
        respDTO.setConstructionFiles(mainEntity.getConstructionFiles());
        respDTO.setCreateTime(mainEntity.getCreateTime());
        respDTO.setUpdateTime(mainEntity.getUpdateTime());
        respDTO.setRoadTypes(CollectionUtils.convertList(typeList, this::convertTypeResp));

        return respDTO;
    }

    @Override
    public List<EarthworkVolumeItemDTO> uploadEarthworkXls(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            List<EarthworkVolumeItemDTO> resultList = new ArrayList<>();
            Map<String, EarthworkVolumeItemDTO> nameMap = new LinkedHashMap<>();

            ExcelReaderBuilder readerBuilder = EasyExcel.read(inputStream, new AnalysisEventListener<Map<Integer, String>>() {
                @Override
                public void invoke(Map<Integer, String> data, AnalysisContext context) {
                    // 读取行数据：第0列=名称，第1列=挖方量，第2列=填方量
                    String name = data.get(0);
                    String excavationStr = data.get(1);
                    String fillStr = data.get(2);

                    // 校验名称：字母+数字，不可重复
                    if (name == null || name.trim().isEmpty()) {
                        throw new ServiceException(400, "名称不能为空");
                    }
                    name = name.trim();
                    if (!NAME_PATTERN.matcher(name).matches()) {
                        throw new ServiceException(400, "名称只能包含字母和数字，当前值：" + name);
                    }
                    if (nameMap.containsKey(name)) {
                        throw new ServiceException(400, "名称不可重复，重复名称：" + name);
                    }

                    // 校验挖方量
                    if (excavationStr == null || excavationStr.trim().isEmpty()) {
                        throw new ServiceException(400, "挖方量不能为空，名称：" + name);
                    }
                    BigDecimal excavationVolume;
                    try {
                        excavationVolume = new BigDecimal(excavationStr.trim());
                    } catch (NumberFormatException e) {
                        throw new ServiceException(400, "挖方量必须为小数，当前值：" + excavationStr);
                    }

                    // 校验填方量
                    if (fillStr == null || fillStr.trim().isEmpty()) {
                        throw new ServiceException(400, "填方量不能为空，名称：" + name);
                    }
                    BigDecimal fillVolume;
                    try {
                        fillVolume = new BigDecimal(fillStr.trim());
                    } catch (NumberFormatException e) {
                        throw new ServiceException(400, "填方量必须为小数，当前值：" + fillStr);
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
            });

            // 跳过表头
            readerBuilder.sheet().headRowNumber(1).doRead();

            if (resultList.isEmpty()) {
                throw new ServiceException(400, "上传的xls文件中没有有效数据");
            }

            return resultList;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("解析土石方量xls文件失败", e);
            throw new ServiceException(400, "解析土石方量xls文件失败：" + e.getMessage());
        }
    }

    @Override
    public List<RoadProfileElevationImportDTO> importRoadProfileElevation(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            ExcelReader reader = ExcelUtil.getReader(inputStream);

            // 设置表头映射
            reader.addHeaderAlias("道路名称", "roadName");
            reader.addHeaderAlias("桩号", "stakeNumber");
            reader.addHeaderAlias("X", "xCoordinate");
            reader.addHeaderAlias("Y", "yCoordinate");
            reader.addHeaderAlias("设计高程(m)", "designElevation");

            // 读取所有行数据
            List<Map<String, Object>> rows = reader.readAll();

            if (rows == null || rows.isEmpty()) {
                throw new ServiceException(400, "上传的Excel文件中没有有效数据");
            }

            List<RoadProfileElevationImportDTO> resultList = new ArrayList<>();

            for (int i = 0; i < rows.size(); i++) {
                Map<String, Object> row = rows.get(i);
                int rowNum = i + 2; // Excel行号（从第2行开始，第1行是表头）

                RoadProfileElevationImportDTO dto = new RoadProfileElevationImportDTO();

                // 获取并校验道路名称
                Object roadNameObj = row.get("roadName");
                if (roadNameObj == null || roadNameObj.toString().trim().isEmpty()) {
                    throw new ServiceException(400, "第" + rowNum + "行：道路名称不能为空");
                }
                dto.setRoadName(roadNameObj.toString().trim());

                // 获取桩号（非必填）
                Object stakeNumberObj = row.get("stakeNumber");
                if (stakeNumberObj != null) {
                    dto.setStakeNumber(stakeNumberObj.toString().trim());
                }

                // 获取并校验X坐标
                Object xCoordObj = row.get("xCoordinate");
                if (xCoordObj == null || xCoordObj.toString().trim().isEmpty()) {
                    throw new ServiceException(400, "第" + rowNum + "行：X坐标不能为空");
                }
                String xCoord = xCoordObj.toString().trim();
                if (!isValidXCoordinate(xCoord)) {
                    throw new ServiceException(400, "第" + rowNum + "行：X坐标格式错误，应为8位整数(含度带号)如38501606.934，或经纬度十进制如107.2602");
                }
                dto.setXCoordinate(new BigDecimal(xCoord));

                // 获取并校验Y坐标
                Object yCoordObj = row.get("yCoordinate");
                if (yCoordObj == null || yCoordObj.toString().trim().isEmpty()) {
                    throw new ServiceException(400, "第" + rowNum + "行：Y坐标不能为空");
                }
                String yCoord = yCoordObj.toString().trim();
                if (!isValidYCoordinate(yCoord)) {
                    throw new ServiceException(400, "第" + rowNum + "行：Y坐标格式错误，应为7位整数如4161551.239，或经纬度十进制如34.5678");
                }
                dto.setYCoordinate(new BigDecimal(yCoord));

                // 获取并校验设计高程
                Object elevationObj = row.get("designElevation");
                if (elevationObj == null || elevationObj.toString().trim().isEmpty()) {
                    throw new ServiceException(400, "第" + rowNum + "行：设计高程不能为空");
                }
                String elevation = elevationObj.toString().trim();
                if (!isValidNumber(elevation)) {
                    throw new ServiceException(400, "第" + rowNum + "行：设计高程格式错误，应为数字");
                }
                dto.setDesignElevation(new BigDecimal(elevation));

                resultList.add(dto);
            }

            reader.close();
            return resultList;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("导入道路纵断高程Excel文件失败", e);
            throw new ServiceException(400, "导入Excel文件失败：" + e.getMessage());
        }
    }

    // ========== 道路主表（内部复用） ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDesignRoadMain(DesignRoadMainCreateReqDTO createReqDTO) {
        DesignRoadMainEntity entity = DesignRoadConvert.INSTANCE.convert(createReqDTO);
        designRoadMainMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateDesignRoadMain(DesignRoadMainUpdateReqDTO updateReqDTO) {
        DesignRoadMainEntity entity = DesignRoadConvert.INSTANCE.convert(updateReqDTO);
        designRoadMainMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDesignRoadMain(Long id) {
        // 先删除关联的道路类型
        designRoadTypeMapper.delete(new LambdaQueryWrapperX<DesignRoadTypeEntity>()
                .eq(DesignRoadTypeEntity::getDesignRoadMainId, id));
        designRoadMainMapper.deleteById(id);
    }

    @Override
    public DesignRoadMainRespDTO getDesignRoadMain(Long id) {
        DesignRoadMainEntity entity = designRoadMainMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return DesignRoadConvert.INSTANCE.convert(entity);
    }

    @Override
    public DesignRoadMainRespDTO getDesignRoadMainByProjectId(Long projectId) {
        DesignRoadMainEntity entity = designRoadMainMapper.selectOne(
                new LambdaQueryWrapperX<DesignRoadMainEntity>()
                        .eq(DesignRoadMainEntity::getProjectId, projectId)
        );
        if (entity == null) {
            return null;
        }
        return DesignRoadConvert.INSTANCE.convert(entity);
    }

    // ========== 道路类型（内部复用） ==========

    @Override
    public Long createDesignRoadType(DesignRoadTypeCreateReqDTO createReqDTO) {
        DesignRoadTypeEntity entity = DesignRoadConvert.INSTANCE.convert(createReqDTO);
        designRoadTypeMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateDesignRoadType(DesignRoadTypeUpdateReqDTO updateReqDTO) {
        DesignRoadTypeEntity entity = DesignRoadConvert.INSTANCE.convert(updateReqDTO);
        designRoadTypeMapper.updateById(entity);
    }

    @Override
    public void deleteDesignRoadType(Long id) {
        designRoadTypeMapper.deleteById(id);
    }

    @Override
    public DesignRoadTypeRespDTO getDesignRoadType(Long id) {
        DesignRoadTypeEntity entity = designRoadTypeMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return convertTypeResp(entity);
    }

    @Override
    public List<DesignRoadTypeRespDTO> getDesignRoadTypeListByMainId(Long designRoadMainId) {
        List<DesignRoadTypeEntity> list = designRoadTypeMapper.selectList(
                new LambdaQueryWrapperX<DesignRoadTypeEntity>()
                        .eq(DesignRoadTypeEntity::getDesignRoadMainId, designRoadMainId)
                        .orderByAsc(DesignRoadTypeEntity::getRoadType)
        );
        return CollectionUtils.convertList(list, this::convertTypeResp);
    }

    @Override
    public Map<String, String> getDesignRoadByProjectIdAndRoadName(Long roadTypeId, String roadName) {
        DesignRoadTypeEntity roadTypeEntities = designRoadTypeMapper.selectById(roadTypeId);
        HashMap<String, String> result = new HashMap<>();
        List<ConstructionSequenceDTO> constructionSequence = roadTypeEntities.getConstructionSequence();
        result.put("constructionSequence", JsonUtil.obj2json(constructionSequence));
        List<RoadProfileElevationImportDTO> verticalElevationStr = roadTypeEntities.getVerticalElevationStr();
        if (!org.springframework.util.CollectionUtils.isEmpty(verticalElevationStr)) {
            List<RoadProfileElevationImportDTO> verticalElevationByName = verticalElevationStr.stream()
                    .filter(roadProfileElevationImportDTO -> roadProfileElevationImportDTO.getRoadName().equals(roadName)).toList();
            result.put("verticalElevationByName", JsonUtil.obj2json(verticalElevationByName));
        }

        List<com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO> earthworkVolumeStr = roadTypeEntities.getEarthworkVolumeStr();
        if (!org.springframework.util.CollectionUtils.isEmpty(earthworkVolumeStr)) {
            List<com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO> earthworkVolumeByName = earthworkVolumeStr.stream()
                    .filter(earthworkVolumeItemDTO -> earthworkVolumeItemDTO.getName().equals(roadName)).toList();
            result.put("earthworkVolumeByName", JsonUtil.obj2json(earthworkVolumeByName));
        }

        return result;
    }

    // ========== 私有方法 ==========

    /**
     * 校验道路类型列表中roadType不重复且为合法枚举值
     */
    private void validateRoadTypes(List<RoadTypeItemDTO> roadTypes) {
        if (roadTypes == null || roadTypes.isEmpty()) {
            return;
        }
        Set<Integer> roadTypeSet = new HashSet<>();
        for (RoadTypeItemDTO item : roadTypes) {
            if (item.getRoadType() == null) {
                throw new ServiceException(400, "道路类型不能为空");
            }
            RoadTypeEnum roadTypeEnum = RoadTypeEnum.getByCode(item.getRoadType());
            if (roadTypeEnum == null) {
                throw new ServiceException(400, "非法的道路类型：" + item.getRoadType());
            }
            if (roadTypeSet.contains(item.getRoadType())) {
                throw new ServiceException(400, "道路类型不可重复，重复类型：" + roadTypeEnum.getDesc());
            }
            roadTypeSet.add(item.getRoadType());
        }
    }

    /**
     * 将RoadTypeItemDTO转换为DesignRoadTypeEntity
     */
    private DesignRoadTypeEntity convertTypeItemToEntity(RoadTypeItemDTO typeItem) {
        DesignRoadTypeEntity entity = new DesignRoadTypeEntity();
        entity.setRoadType(typeItem.getRoadType());
        entity.setRoadWidth(typeItem.getRoadWidth());
        entity.setBaseWidth(typeItem.getBaseWidth());
        entity.setRoadLength(typeItem.getRoadLength());
        entity.setRoadCenterLine(typeItem.getRoadCenterLine());
        entity.setVerticalElevationStr(typeItem.getVerticalElevationStr());
        entity.setEarthworkVolumeStr(typeItem.getEarthworkVolumeStr());
        entity.setMaintenanceRoadWidth(typeItem.getMaintenanceRoadWidth());
        entity.setRoadFiles(typeItem.getRoadFiles());
        entity.setConstructionSequence(typeItem.getConstructionSequence());
        return entity;
    }

    /**
     * 转换TypeEntity为RespDTO并填充枚举描述
     */
    private DesignRoadTypeRespDTO convertTypeResp(DesignRoadTypeEntity entity) {
        DesignRoadTypeRespDTO respDTO = DesignRoadConvert.INSTANCE.convert(entity);
        // 设置道路类型描述
        RoadTypeEnum roadTypeEnum = RoadTypeEnum.getByCode(entity.getRoadType());
        if (roadTypeEnum != null) {
            respDTO.setRoadTypeDesc(roadTypeEnum.getDesc());
        }
        // 手动设置被MapStruct忽略的字段（JacksonTypeHandler已自动处理）
        respDTO.setRoadFiles(entity.getRoadFiles());
        respDTO.setConstructionSequence(entity.getConstructionSequence());
        respDTO.setEarthworkVolumeStr(entity.getEarthworkVolumeStr());
        if (!org.springframework.util.CollectionUtils.isEmpty(entity.getEarthworkVolumeStr())) {
            List<String> roadNames = new ArrayList<>();
            entity.getEarthworkVolumeStr().forEach(item -> {
                roadNames.add(item.getName());
            });
            respDTO.setRoadNameList(roadNames);
        }
        return respDTO;
    }

    /**
     * 校验X坐标格式
     * 格式1：8位整数+小数（含度带号），如：38501606.934
     * 格式2：经纬度十进制，1-3位整数+小数，如：107.2602
     */
    private boolean isValidXCoordinate(String xCoord) {
        // 8位整数+小数（投影坐标）
        Pattern pattern1 = Pattern.compile("^\\d{8}\\.\\d+$");
        // 1-3位整数+小数（经纬度）
        Pattern pattern2 = Pattern.compile("^\\d{1,3}\\.\\d+$");
        return pattern1.matcher(xCoord).matches() || pattern2.matcher(xCoord).matches();
    }

    /**
     * 校验Y坐标格式
     * 格式1：7位整数+小数（投影坐标），如：4161551.239
     * 格式2：经纬度十进制，1-3位整数+小数，如：34.5678
     */
    private boolean isValidYCoordinate(String yCoord) {
        // 7位整数+小数（投影坐标）
        Pattern pattern1 = Pattern.compile("^\\d{7}\\.\\d+$");
        // 1-3位整数+小数（经纬度）
        Pattern pattern2 = Pattern.compile("^\\d{1,3}\\.\\d+$");
        return pattern1.matcher(yCoord).matches() || pattern2.matcher(yCoord).matches();
    }

    /**
     * 校验是否为有效数字
     */
    private boolean isValidNumber(String value) {
        Pattern pattern = Pattern.compile("^\\d+(\\.\\d+)?$");
        return pattern.matcher(value).matches();
    }

}
