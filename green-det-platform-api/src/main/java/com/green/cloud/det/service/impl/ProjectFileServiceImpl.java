package com.green.cloud.det.service.impl;

import com.green.cloud.det.api.dto.req.ProjectFileCreateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectFileRespDTO;
import com.green.cloud.det.convert.ProjectFileConvert;
import com.green.cloud.det.entity.ProjectFileEntity;
import com.green.cloud.det.mapper.ProjectFileMapper;
import com.green.cloud.det.service.ProjectFileService;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.common.util.collection.CollectionUtils;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 项目文件服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectFileServiceImpl implements ProjectFileService {

    private final ProjectFileMapper projectFileMapper;

    @Override
    public Long createProjectFile(ProjectFileCreateReqDTO createReqDTO) {
        ProjectFileEntity entity = ProjectFileConvert.INSTANCE.convert(createReqDTO);
        projectFileMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void deleteProjectFile(Long id) {
        projectFileMapper.deleteById(id);
    }

    @Override
    public ProjectFileRespDTO getProjectFile(Long id) {
        ProjectFileEntity entity = projectFileMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return ProjectFileConvert.INSTANCE.convert(entity);
    }

    @Override
    public List<ProjectFileRespDTO> getProjectFileList(Long projectId) {
        List<ProjectFileEntity> list = projectFileMapper.selectList(
                new LambdaQueryWrapperX<ProjectFileEntity>()
                        .eq(ProjectFileEntity::getProjectId, projectId)
                        .orderByDesc(ProjectFileEntity::getCreateTime)
        );
        return ProjectFileConvert.INSTANCE.convertList(list);
    }

    @Override
    public PageResult<ProjectFileRespDTO> getProjectFilePage(com.green.cloud.framework.common.pojo.PageParam pageParam, Long projectId) {
        LambdaQueryWrapperX<ProjectFileEntity> queryWrapper = new LambdaQueryWrapperX<ProjectFileEntity>()
                .eq(ProjectFileEntity::getProjectId, projectId)
                .orderByDesc(ProjectFileEntity::getCreateTime);

        PageResult<ProjectFileEntity> pageResult = projectFileMapper.selectPage(pageParam, queryWrapper);
        return new PageResult<>(
                CollectionUtils.convertList(pageResult.getList(), ProjectFileConvert.INSTANCE::convert),
                pageResult.getTotal()
        );
    }

}
