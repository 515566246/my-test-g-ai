package com.green.cloud.det.service;

import com.green.cloud.det.enums.ProjectProcessTypeEnum;

public interface PendingTaskDispatchService {
    public void dispatchTasksByType(ProjectProcessTypeEnum type);
}
