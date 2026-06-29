package com.green.cloud.det.service.constructiondata;

import com.green.cloud.det.api.dto.req.HoistPlatformConstructionDataCreateReqDTO;
import com.green.cloud.det.api.dto.req.HoistPlatformConstructionDataUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.HoistPlatformConstructionDataRespDTO;

import java.util.List;

/**
 * 吊装平台施工数据服务接口
 */
public interface HoistPlatformConstructionDataService {

    /**
     * 创建吊装平台施工数据
     *
     * @param createReqDTO 创建请求
     * @return 主键ID
     */
    Long create(HoistPlatformConstructionDataCreateReqDTO createReqDTO);

    /**
     * 更新吊装平台施工数据（累加工程量）
     *
     * @param updateReqDTO 更新请求
     */
    void updateConstruction(HoistPlatformConstructionDataUpdateReqDTO updateReqDTO);

    /**
     * 根据项目ID和平台名称获取吊装平台施工数据
     *
     * @param projectId    项目ID
     * @param platformName 平台名称
     * @return 施工数据
     */
    HoistPlatformConstructionDataRespDTO getByProjectIdAndPlatformName(Long projectId, String platformName);

    /**
     * 根据项目ID获取吊装平台施工数据列表
     *
     * @param projectId 项目ID
     * @return 施工数据列表
     */
    List<HoistPlatformConstructionDataRespDTO> getByProjectId(Long projectId);

    /**
     * 根据吊装平台设计数据ID获取吊装平台施工数据列表
     *
     * @param designHoistPlatformId 吊装平台设计数据ID
     * @return 施工数据列表
     */
    List<HoistPlatformConstructionDataRespDTO> getByDesignHoistPlatformId(Long designHoistPlatformId);

}
