package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.ProjectCreateReqDTO;
import com.green.cloud.det.api.dto.req.ProjectUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectRespDTO;
import com.green.cloud.det.entity.DetProjectPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 项目转换器
 */
@Mapper
public interface ProjectConvert {

    ProjectConvert INSTANCE = Mappers.getMapper(ProjectConvert.class);

    /**
     * 创建请求转实体
     */
    DetProjectPO convert(ProjectCreateReqDTO createReqDTO);

    /**
     * 更新请求转实体
     */
    DetProjectPO convert(ProjectUpdateReqDTO updateReqDTO);

    /**
     * 实体转响应
     */
    ProjectRespDTO convert(DetProjectPO entity);

    /**
     * 实体列表转响应列表
     */
    List<ProjectRespDTO> convertList(List<DetProjectPO> list);

}
