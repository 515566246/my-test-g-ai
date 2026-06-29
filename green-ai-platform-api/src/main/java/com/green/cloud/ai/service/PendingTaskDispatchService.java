package com.green.cloud.ai.service;

import com.green.cloud.ai.enums.ProjectProcessTypeEnum;

public interface PendingTaskDispatchService {
    public void dispatchTasksByType(ProjectProcessTypeEnum type);
}
