package com.green.cloud.det.service.constructiondata;

import com.green.cloud.det.api.dto.req.RoadSectionConstructionDataCreateReqDTO;
import com.green.cloud.det.api.dto.req.RoadSectionConstructionDataUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.RoadSectionConstructionDataRespDTO;

import java.util.List;

/**
 * 道路路段施工数据服务接口
 */
public interface RoadSectionConstructionDataService {

    /**
     * 创建道路路段施工数据
     *
     * @param createReqDTO 创建请求
     * @return 主键ID
     */
    Long create(RoadSectionConstructionDataCreateReqDTO createReqDTO);

    /**
     * 更新道路路段施工数据
     *
     * @param updateReqDTO 更新请求
     */
    void updateConstruction(RoadSectionConstructionDataUpdateReqDTO updateReqDTO);


    /**
     * 根据ID获取道路路段施工数据
     *
     * @param projectId  项目 id
     * @param roadSection  路段名称
     * @return 施工数据
     */
    RoadSectionConstructionDataRespDTO getByProjectIdAndRoadSection(Long projectId,String roadSection);

    /**
     * 根据项目ID获取道路路段施工数据列表
     *
     * @param projectId 项目ID
     * @return 施工数据列表
     */
    List<RoadSectionConstructionDataRespDTO> getByProjectId(Long projectId);

    /**
     * 根据道路类型ID获取道路路段施工数据列表
     *
     * @param designRoadTypeId 道路类型ID
     * @return 施工数据列表
     */
    List<RoadSectionConstructionDataRespDTO> getByDesignRoadTypeId(Long designRoadTypeId);


}
