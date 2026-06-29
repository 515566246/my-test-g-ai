package com.green.cloud.det.service;

import com.green.cloud.det.api.dto.req.DesignHoistPlatformCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignHoistPlatformRespDTO;
import java.util.List;

/**
 * 吊装平台服务接口
 */
public interface DesignHoistPlatformService {

    /**
     * 创建吊装平台
     *
     * @param createReqDTO 创建请求
     * @return ID
     */
    Long createDesignHoistPlatform(DesignHoistPlatformCreateReqDTO createReqDTO);

    /**
     * 更新吊装平台
     *
     * @param updateReqDTO 更新请求
     */
    void updateDesignHoistPlatform(DesignHoistPlatformUpdateReqDTO updateReqDTO);

    /**
     * 删除吊装平台
     *
     * @param id ID
     */
    void deleteDesignHoistPlatform(Long id);

    /**
     * 获取吊装平台
     *
     * @param id ID
     * @return 吊装平台信息
     */
    DesignHoistPlatformRespDTO getDesignHoistPlatform(Long id);

    /**
     * 获取项目吊装平台列表
     *
     * @param projectId 项目ID
     * @return 吊装平台列表
     */
    List<DesignHoistPlatformRespDTO> getDesignHoistPlatformListByProjectId(Long projectId);

}
