package com.green.cloud.det.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.green.cloud.det.api.dto.HuadianProject;
import com.green.cloud.det.api.dto.req.*;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.resp.*;
import com.green.cloud.det.convert.ProjectConvert;
import com.green.cloud.det.convert.ProjectFileConvert;
import com.green.cloud.det.entity.DetProjectPO;
import com.green.cloud.det.entity.ProjectFileEntity;
import com.green.cloud.det.enums.ProjectStatusEnum;
import com.green.cloud.det.mapper.ProjectFileMapper;
import com.green.cloud.det.mapper.ProjectMapper;
import com.green.cloud.det.service.*;
import com.green.cloud.det.service.constructiondata.DeviceConstructionDataService;
import com.green.cloud.det.service.constructiondata.HoistPlatformConstructionDataService;
import com.green.cloud.det.service.constructiondata.RoadSectionConstructionDataService;
import com.green.cloud.det.service.constructiondata.SubstationConstructionDataService;
import com.green.cloud.det.service.roadtask.impl.RoadScheduleTaskGenerationService;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 项目服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectMapper projectMapper;
    @Autowired
    private ProjectFileMapper projectFileMapper;
    @Autowired
    private DesignRoadService designRoadService;
    @Autowired
    private DesignSubstationService designSubstationService;
    @Autowired
    private DesignHoistPlatformService designHoistPlatformService;
    @Autowired
    private DesignTurbineFoundationService designTurbineFoundationService;
    @Autowired
    private RoadScheduleTaskGenerationService roadScheduleTaskGenerationService;
    @Autowired
    private RoadSectionConstructionDataService roadSectionConstructionDataService;
    @Autowired
    private DeviceConstructionDataService deviceConstructionDataService;
    @Autowired
    private SubstationConstructionDataService substationConstructionDataService;
    @Autowired
    private HoistPlatformConstructionDataService hoistPlatformConstructionDataService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProject(ProjectCreateReqDTO createReqDTO) {
        DetProjectPO entity = ProjectConvert.INSTANCE.convert(createReqDTO);
        String projectName = entity.getProjectName();
        LambdaQueryWrapperX<DetProjectPO> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.eq(DetProjectPO::getProjectName, projectName);
        List<DetProjectPO> detProjectPOS = projectMapper.selectList(wrapperX);
        if (CollUtil.isNotEmpty(detProjectPOS)) {
            throw new IllegalArgumentException("项目名称不能重复:" + projectName);
        }
        entity.setStatus(createReqDTO.getStatus());
        // 设置初始状态
        if (StringUtils.isEmpty(entity.getStatus())) {
            entity.setStatus(ProjectStatusEnum.PENDING.getCode());
        }
        // 设置当前状态开始日期为当前时间
        if (entity.getStatusStartDate() == null) {
            entity.setStatusStartDate(LocalDate.now());
        }
        // 生成项目编号
        entity.setProjectCode(generateProjectCode());
        //项目跟路径 /data/user/huadian/%s
        entity.setProjectLocalPath(String.format("/data/user/huadian/%s", projectName));
        projectMapper.insert(entity);

        // 保存项目文件
        if (createReqDTO.getFiles() != null && !createReqDTO.getFiles().isEmpty()) {
            List<ProjectFileEntity> fileEntities = createReqDTO.getFiles().stream()
                    .map(fileDTO -> {
                        ProjectFileEntity fileEntity = new ProjectFileEntity();
                        fileEntity.setProjectId(entity.getId());
                        fileEntity.setFilePath(fileDTO.getFilePath());
                        fileEntity.setFileSuffix(fileDTO.getFileSuffix());
                        fileEntity.setFileName(fileDTO.getFileName());
                        fileEntity.setFileType(fileDTO.getFileType());
                        return fileEntity;
                    })
                    .collect(Collectors.toList());

            // 批量插入文件记录
            fileEntities.forEach(projectFileMapper::insert);
        }
        return entity.getId();
    }

    @Override
    public void updateProject(ProjectUpdateReqDTO updateReqDTO) {
        DetProjectPO entity = ProjectConvert.INSTANCE.convert(updateReqDTO);
        projectMapper.updateById(entity);
    }

    @Override
    public void deleteProject(Long id) {
        projectMapper.deleteById(id);
    }

    @Override
    public ProjectQueryOptionsRespDTO getProjectQueryOptions(ProjectQueryOptionsReqDTO reqDTO) {
        ProjectQueryOptionsRespDTO respDTO = new ProjectQueryOptionsRespDTO();

        // 设置项目状态列表
        if (Boolean.TRUE.equals(reqDTO.getNeedStatusList())) {
            respDTO.setStatusListFromEnum();
        }
        // 设置项目文件类型列表
        if (Boolean.TRUE.equals(reqDTO.getNeedFileBusinessTypeEnumList())) {
            respDTO.setFileBusinessTypeEnumList();
        }

        // 设置负责人列表
        if (Boolean.TRUE.equals(reqDTO.getNeedManagerList())) {
            List<ProjectQueryOptionsRespDTO.ManagerOption> managerOptions = getManagerOptionsFromDB();
            respDTO.setManagerList(managerOptions);
        }

        return respDTO;
    }

    /**
     * 从数据库查询负责人列表
     */
    private List<ProjectQueryOptionsRespDTO.ManagerOption> getManagerOptionsFromDB() {
        // 查询所有不重复的项目负责人
        List<Map<String, Object>> managerMaps = projectMapper.selectMaps(new LambdaQueryWrapperX<DetProjectPO>()
                .select(DetProjectPO::getManagerId, DetProjectPO::getManagerName)
                .isNotNull(DetProjectPO::getManagerId)
                .groupBy(DetProjectPO::getManagerId, DetProjectPO::getManagerName)
                .orderByAsc(DetProjectPO::getManagerName));

        if (CollUtil.isEmpty(managerMaps)) {
            return Collections.emptyList();
        }

        return managerMaps.stream()
                .map(managerMap -> {
                    ProjectQueryOptionsRespDTO.ManagerOption option = new ProjectQueryOptionsRespDTO.ManagerOption();
                    option.setManagerId(((Long) managerMap.get("manager_id")).longValue());
                    option.setManagerName((String) managerMap.get("manager_name"));
                    return option;
                })
                .collect(Collectors.toList());
    }

    @Override
    public ProjectRespDTO getProject(Long id) {
        DetProjectPO entity = projectMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        ProjectRespDTO respDTO = convertResp(entity);

        // 获取项目文件列表
        List<ProjectFileEntity> fileEntities = projectFileMapper.selectList(
                new LambdaQueryWrapperX<ProjectFileEntity>()
                        .eq(ProjectFileEntity::getProjectId, id)
                        .orderByDesc(ProjectFileEntity::getCreateTime)
        );
        List<ProjectFileRespDTO> fileList = ProjectFileConvert.INSTANCE.convertList(fileEntities);
        respDTO.setFileList(fileList);
        return respDTO;
    }

    @Override
    public PageResult<ProjectRespDTO> getProjectPage(ProjectPageReqDTO pageReqDTO) {
        LambdaQueryWrapperX<DetProjectPO> queryWrapper = new LambdaQueryWrapperX<DetProjectPO>()
                .likeIfPresent(DetProjectPO::getProjectName, pageReqDTO.getProjectName())
                .eqIfPresent(DetProjectPO::getProvince, pageReqDTO.getProvince())
                .eqIfPresent(DetProjectPO::getCity, pageReqDTO.getCity())
                .eqIfPresent(DetProjectPO::getDistrict, pageReqDTO.getDistrict())
                .eqIfPresent(DetProjectPO::getStatus, pageReqDTO.getStatus())
                .eqIfPresent(DetProjectPO::getManagerId, pageReqDTO.getManagerId())
                .likeIfPresent(DetProjectPO::getManagerName, pageReqDTO.getManagerName())
                .geIfPresent(DetProjectPO::getCreateTime, pageReqDTO.getCreateTimeStart())
                .leIfPresent(DetProjectPO::getCreateTime, pageReqDTO.getCreateTimeEnd())
                .orderByDesc(DetProjectPO::getCreateTime);

        PageResult<DetProjectPO> pageResult = projectMapper.selectPage(pageReqDTO, queryWrapper);

        // 转换为自定义的响应格式
        List<ProjectRespDTO> customRespList = pageResult.getList().stream()
                .map(this::convertToCustomResp)
                .collect(Collectors.toList());

        return new PageResult<>(customRespList, pageResult.getTotal());
    }

    /**
     * 转换为自定义的项目响应格式
     */
    private ProjectRespDTO convertToCustomResp(DetProjectPO entity) {
        ProjectRespDTO respDTO = ProjectConvert.INSTANCE.convert(entity);

        // 设置状态描述
        ProjectStatusEnum statusEnum = ProjectStatusEnum.getByCode(entity.getStatus());
        if (statusEnum != null) {
            respDTO.setStatusDesc(statusEnum.getDesc());
        }

        // 设置格式化后的位置信息（省份、市、区县拼接）
        String location = buildLocationString(entity.getProvince(), entity.getCity(), entity.getDistrict());
        respDTO.setLocation(location);

        // 设置格式化后的施工周期
        String constructionPeriod = buildConstructionPeriod(entity.getStartDate(), entity.getEndDate());
        respDTO.setConstructionPeriod(constructionPeriod);

        // 设置格式化后的创建日期
        String formattedCreateTime = formatCreateTime(entity.getCreateTime());
        respDTO.setFormattedCreateTime(formattedCreateTime);

        return respDTO;
    }

    /**
     * 构建位置字符串
     */
    private String buildLocationString(String province, String city, String district) {
        StringBuilder location = new StringBuilder();
        if (StringUtils.hasText(province)) {
            location.append(province);
        }
        if (StringUtils.hasText(city)) {
            if (location.length() > 0) location.append("、");
            location.append(city);
        }
        if (StringUtils.hasText(district)) {
            if (location.length() > 0) location.append("、");
            location.append(district);
        }
        return location.toString();
    }

    /**
     * 构建施工周期字符串
     */
    private String buildConstructionPeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return "";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        return startDate.format(formatter) + "-" + endDate.format(formatter);
    }

    /**
     * 格式化创建时间
     */
    private String formatCreateTime(LocalDateTime createTime) {
        if (createTime == null) {
            return "";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
        return createTime.format(formatter);
    }

    private ProjectRespDTO convertResp(DetProjectPO entity) {
        ProjectRespDTO respDTO = ProjectConvert.INSTANCE.convert(entity);
        // 设置状态描述
        ProjectStatusEnum statusEnum = ProjectStatusEnum.getByCode(entity.getStatus());
        if (statusEnum != null) {
            respDTO.setStatusDesc(statusEnum.getDesc());
        }
        return respDTO;
    }

    /**
     * 生成项目编号
     */
    private String generateProjectCode() {
        return "PRJ" + System.currentTimeMillis();
    }

    @Override
    public List<HuadianProject> selectProcessStatusProjects() {
        LambdaQueryWrapperX<DetProjectPO> queryWrapper = new LambdaQueryWrapperX<DetProjectPO>()
                .in(DetProjectPO::getStatus, List.of(ProjectStatusEnum.IN_PROGRESS.getCode(),
                        ProjectStatusEnum.SUSPENDED.getCode(), ProjectStatusEnum.PENDING.getCode()));

        List<DetProjectPO> detProjectPOS = projectMapper.selectList(queryWrapper);
        if (org.springframework.util.CollectionUtils.isEmpty(detProjectPOS)) {
            return Collections.emptyList();
        }

        return detProjectPOS.stream().map(detProjectPO -> {
            return new HuadianProject(detProjectPO.getId()
                    , detProjectPO.getProjectName(), detProjectPO.getProjectName());
        }).toList();
    }


    @Override
    public void updateProjectStatusToInProcess(Long projectId) {
        log.info("第一次扫描到项目的文件后，处理对应项目的 init 施工进度数据 并更改项目状态到施工中");
        DetProjectPO detProjectPO = projectMapper.selectById(projectId);
        if (!Objects.equals(detProjectPO.getStatus(), ProjectStatusEnum.PENDING.getCode())) {
            return;
        }
        if (Objects.equals(detProjectPO.getStatus(), ProjectStatusEnum.IN_PROGRESS.getCode())) {
            log.info("项目状态已是施工中，无需创建新的施工数据");
            return;
        }
        detProjectPO.setStatus(ProjectStatusEnum.IN_PROGRESS.getCode());
        projectMapper.updateById(detProjectPO);

        //初始化  det_road_section_construction_data
        DesignRoadRespDTO designRoadByProjectId = designRoadService.getDesignRoadByProjectId(projectId);
        if (Objects.nonNull(designRoadByProjectId)) {
            List<DesignRoadTypeRespDTO> roadTypes = designRoadByProjectId.getRoadTypes();
            roadTypes.forEach(designRoadTypeRespDTO -> {
                List<EarthworkVolumeItemDTO> earthworkVolumeStr = designRoadTypeRespDTO.getEarthworkVolumeStr();
                earthworkVolumeStr.forEach(earthworkVolumeItem -> {
                    RoadSectionConstructionDataCreateReqDTO roadSectionConstructionDataCreateReqDTO = new RoadSectionConstructionDataCreateReqDTO();
                    roadSectionConstructionDataCreateReqDTO.setRoadSection(earthworkVolumeItem.getName());
                    roadSectionConstructionDataCreateReqDTO.setDesignFillVolume(earthworkVolumeItem.getFillVolume());
                    roadSectionConstructionDataCreateReqDTO.setDesignExcavationVolume(earthworkVolumeItem.getExcavationVolume());
                    roadSectionConstructionDataCreateReqDTO.setDesignRoadWidth(designRoadTypeRespDTO.getRoadWidth());
                    roadSectionConstructionDataCreateReqDTO.setDesignRoadBaseWidth(designRoadTypeRespDTO.getBaseWidth());
                    roadSectionConstructionDataCreateReqDTO.setProjectId(projectId);
                    roadSectionConstructionDataCreateReqDTO.setDesignRoadTypeId(designRoadTypeRespDTO.getId());
                    // save det_road_section_construction_data
                    roadSectionConstructionDataService.create(roadSectionConstructionDataCreateReqDTO);
                });
            });
        }
        //
        DesignSubstationRespDTO designSubstation = designSubstationService.getDesignSubstationByProjectId(projectId);
        if (Objects.nonNull(designSubstation)) {
            List<DesignSubstationTypeRespDTO> substationTypes = designSubstation.getSubstationTypes();
            substationTypes.forEach(designSubstationTypeRespDTO -> {
                List<EarthworkVolumeItemDTO> earthworkVolumeStr = designSubstationTypeRespDTO.getEarthworkVolumeStr();
                earthworkVolumeStr.forEach(earthworkVolumeItemDTO -> {
                    //创建一条 指定升压站建筑物的 施工数据
                    SubstationConstructionDataCreateReqDTO createReqDTO = new SubstationConstructionDataCreateReqDTO();
                    createReqDTO.setProjectId(projectId);
                    createReqDTO.setDesignSubstationTypeId(designSubstationTypeRespDTO.getId());
                    createReqDTO.setBuildingName(earthworkVolumeItemDTO.getName());
                    createReqDTO.setSubstationRelaType(designSubstationTypeRespDTO.getSubstationRelaType());
                    createReqDTO.setBuildingMainHeight(designSubstationTypeRespDTO.getBuildingMainHeight());
                    createReqDTO.setDesignExcavationVolume(earthworkVolumeItemDTO.getExcavationVolume());
                    createReqDTO.setDesignFillVolume(earthworkVolumeItemDTO.getFillVolume());
                    substationConstructionDataService.create(createReqDTO);
                });
            });
        }

        List<DesignHoistPlatformRespDTO> designHoistPlatformListByProjectId = designHoistPlatformService.getDesignHoistPlatformListByProjectId(projectId);
        if (!CollectionUtil.isEmpty(designHoistPlatformListByProjectId)) {
            designHoistPlatformListByProjectId.forEach(designHoistPlatformRespDTO -> {
                List<EarthworkVolumeItemDTO> earthworkVolumeStr = designHoistPlatformRespDTO.getEarthworkVolumeStr();
                earthworkVolumeStr.forEach(earthworkVolumeItemDTO -> {
                    //创建一条 指定吊装平台的 施工数据
                    HoistPlatformConstructionDataCreateReqDTO createReqDTO = new HoistPlatformConstructionDataCreateReqDTO();
                    createReqDTO.setProjectId(projectId);
                    createReqDTO.setDesignHoistPlatformId(designHoistPlatformRespDTO.getId());
                    createReqDTO.setPlatformName(earthworkVolumeItemDTO.getName());
                    createReqDTO.setDesignExcavationVolume(earthworkVolumeItemDTO.getExcavationVolume());
                    createReqDTO.setDesignFillVolume(earthworkVolumeItemDTO.getFillVolume());
                    hoistPlatformConstructionDataService.create(createReqDTO);
                });
            });
        }


        DesignTurbineFoundationRespDTO designTurbineFoundation = designTurbineFoundationService.getDesignTurbineFoundationByProjectId(projectId);
        if (Objects.nonNull(designTurbineFoundation)) {
            List<DesignTurbineFoundationTypeRespDTO> turbineFoundationTypes = designTurbineFoundation.getTurbineFoundationTypes();
            //多种风机施工方案
            turbineFoundationTypes.forEach(designTurbineFoundationTypeRespDTO -> {
                //每种风机施工方案的施工工序
                List<ConstructionSequenceDTO> constructionSequence = designTurbineFoundationTypeRespDTO.getConstructionSequence();
                List<EarthworkVolumeItemDTO> earthworkVolumeStr = designTurbineFoundationTypeRespDTO.getEarthworkVolumeStr();
                earthworkVolumeStr.forEach(earthworkVolumeItemDTO -> {
                    String name = earthworkVolumeItemDTO.getName();//风机名称
                    //创建一条 指定风机的 施工数据
                    DeviceConstructionDataCreateReqDTO createReqDTO = new DeviceConstructionDataCreateReqDTO();
                    createReqDTO.setProjectId(projectId);
                    createReqDTO.setDesignTurbineTypeId(designTurbineFoundationTypeRespDTO.getId());
                    createReqDTO.setDeviceName(name);
                    createReqDTO.setDesignExcavationVolume(earthworkVolumeItemDTO.getExcavationVolume());
                    createReqDTO.setDesignFillVolume(earthworkVolumeItemDTO.getFillVolume());
                    deviceConstructionDataService.create(createReqDTO);
                });
            });
        }
        //初始化 对应的 其他类型数据  TODO
        log.info("第一次扫描到项目的文件后，处理对应项目的 init 施工进度数据 并更改项目状态到施工中 is done");
    }
}
