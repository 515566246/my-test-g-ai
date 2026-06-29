package com.green.cloud.det.service;

import com.green.cloud.det.controller.admin.reqdto.ProjectRoadShowReq;
import com.green.cloud.det.controller.admin.respdto.ProjectRoadShowRespDTO;

public interface ProjectRoadShowService  {

    ProjectRoadShowRespDTO getRoadShowDataByProjectId(ProjectRoadShowReq req);
}
