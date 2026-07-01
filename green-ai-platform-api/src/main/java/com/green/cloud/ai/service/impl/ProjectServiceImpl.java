package com.green.cloud.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.green.cloud.ai.api.dto.HuadianProject;
import com.green.cloud.ai.api.dto.req.ProjectCreateReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectPageReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectQueryOptionsReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.ProjectFileRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectQueryOptionsRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectRespDTO;
import com.green.cloud.ai.convert.ProjectConvert;
import com.green.cloud.ai.convert.ProjectFileConvert;
import com.green.cloud.ai.entity.DetProjectPO;
import com.green.cloud.ai.entity.ProjectFileEntity;
import com.green.cloud.ai.enums.ProjectStatusEnum;
import com.green.cloud.ai.mapper.ProjectFileMapper;
import com.green.cloud.ai.mapper.ProjectMapper;
import com.green.cloud.ai.service.ProjectService;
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

        }
}
