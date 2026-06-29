package com.green.cloud.det.service;

import com.green.cloud.det.controller.admin.respdto.DataOverviewRespDTO;

/**
 * 数据总览服务接口
 */
public interface DataOverviewService {

    /**
     * 按项目ID获取数据总览
     *
     * @param projectId 项目ID
     * @return 数据总览
     */
    DataOverviewRespDTO getOverview(Long projectId);
}
