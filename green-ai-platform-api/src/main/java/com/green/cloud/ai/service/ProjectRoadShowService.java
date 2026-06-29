package com.green.cloud.ai.service;

import com.green.cloud.ai.controller.admin.reqdto.ProjectRoadShowReq;
import com.green.cloud.ai.controller.admin.respdto.ProjectRoadShowRespDTO;

public interface ProjectRoadShowService  {

    ProjectRoadShowRespDTO getRoadShowDataByProjectId(ProjectRoadShowReq req);
}
