package com.green.cloud.ai.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.ai.infrastructure.constant.DataSourceConstant;
import com.green.cloud.ai.mapper.ReportProjectMapper;
import com.green.cloud.ai.service.ReportProjectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@DS(DataSourceConstant.DS_GREEN)
public class ReportProjectServiceImpl implements ReportProjectService {

    @Autowired
    private ReportProjectMapper reportProjectMapper;


    @Override
    public ReportProjectPO getById(Long projectId) {
        return reportProjectMapper.selectById(projectId);
    }


//    @Override //不建议使用
//    public void updateById(ReportProjectPO byId) {
//        reportProjectMapper.updateById(byId);
//    }

    @Override
    public void updatePowerRunWayById(Long projectId, Integer powerRunWay) {
        log.info("updatePowerRunWayById projectId:{}, powerRunWay:{}", projectId, powerRunWay);
        // 仅更新 power_run_way 字段，不影响其他字段
        reportProjectMapper.update(null,
                new LambdaUpdateWrapper<ReportProjectPO>()
                        .eq(ReportProjectPO::getId, projectId)
                        .set(ReportProjectPO::getPowerRunWay, powerRunWay)
        );
    }



    @Override
    public void updateProjectStatusById(Long projectId, Integer projectStatus) {
        log.info("updateProjectStatusById projectId:{}, projectStatus:{}", projectId, projectStatus);
        reportProjectMapper.update(null,
                Wrappers.lambdaUpdate(ReportProjectPO.class)
                        .eq(ReportProjectPO::getId, projectId)
                        .set(ReportProjectPO::getProjectStatus, projectStatus));
    }
}
