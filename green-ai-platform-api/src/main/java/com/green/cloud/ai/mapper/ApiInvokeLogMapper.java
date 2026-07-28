package com.green.cloud.ai.mapper;

import com.green.cloud.ai.entity.ApiInvokeLog;
import com.green.cloud.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 通用接口调用与回调日志表(合并版) Mapper 接口
 * </p>
 *
 * @author xq
 *  
 */
@Mapper
public interface ApiInvokeLogMapper extends BaseMapperX<ApiInvokeLog> {

}
