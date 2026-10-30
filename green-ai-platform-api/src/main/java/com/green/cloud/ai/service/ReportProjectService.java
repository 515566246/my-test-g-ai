package com.green.cloud.ai.service;

import com.green.cloud.ai.entity.ReportProjectPO;

public interface ReportProjectService {


    ReportProjectPO getById(Long projectId);

//    void updateById(ReportProjectPO byId);

    void updatePowerRunWayById(Long projectId, Integer powerRunWay);

    void updateProjectStatusById(Long projectId, Integer projectStatus);
}
