package com.green.cloud.ai.service.constructiondata;

import com.green.cloud.ai.api.dto.req.SubstationConstructionDataCreateReqDTO;
import com.green.cloud.ai.api.dto.req.SubstationConstructionDataUpdateReqDTO;

/**
 * 升压站施工数据服务接口
 */
public interface SubstationConstructionDataService {

    /**
     * 创建升压站施工数据
     *
     * @param createReqDTO 创建请求
     * @return 主键ID
     */
    Long create(SubstationConstructionDataCreateReqDTO createReqDTO);

    /**
     * 更新升压站施工数据（累加工程量）
     *
     * @param updateReqDTO 更新请求
     */
    void updateConstruction(SubstationConstructionDataUpdateReqDTO updateReqDTO);



}
