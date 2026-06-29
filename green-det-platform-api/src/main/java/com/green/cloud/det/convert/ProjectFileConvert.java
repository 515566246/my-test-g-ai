package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.ProjectFileCreateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectFileRespDTO;
import com.green.cloud.det.entity.ProjectFileEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 项目文件转换器
 */
@Mapper
public interface ProjectFileConvert {

    ProjectFileConvert INSTANCE = Mappers.getMapper(ProjectFileConvert.class);

    /**
     * 创建请求转实体
     */
    ProjectFileEntity convert(ProjectFileCreateReqDTO createReqDTO);

    /**
     * 实体转响应
     */
    ProjectFileRespDTO convert(ProjectFileEntity entity);

    /**
     * 实体列表转响应列表
     */
    List<ProjectFileRespDTO> convertList(List<ProjectFileEntity> list);

}
