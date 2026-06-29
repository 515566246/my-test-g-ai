package com.green.cloud.ai.service.constructiondata;

import com.green.cloud.ai.api.dto.req.DeviceConstructionDataCreateReqDTO;
import com.green.cloud.ai.api.dto.req.DeviceConstructionDataUpdateReqDTO;

/**
 * 风机施工数据服务接口
 */
public interface DeviceConstructionDataService {

    /**
     * 创建风机施工数据
     *
     * @param createReqDTO 创建请求
     * @return 主键ID
     */
    Long create(DeviceConstructionDataCreateReqDTO createReqDTO);

    /**
     * 更新风机施工数据（累加工程量）
     *
     * @param updateReqDTO 更新请求
     */
    void updateConstruction(DeviceConstructionDataUpdateReqDTO updateReqDTO);


}
