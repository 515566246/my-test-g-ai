package com.green.cloud.ai.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.ai.infrastructure.constant.DataSourceConstant;
import com.green.cloud.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;


@Mapper
@DS(DataSourceConstant.DS_GREEN)
public interface ReportProjectMapper extends BaseMapperX<ReportProjectPO> {

}