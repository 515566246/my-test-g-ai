package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ai.ApiInvokeLogPageReqVO;
import com.green.cloud.ai.api.dto.req.ai.ApiInvokeLogRespDTO;
import com.green.cloud.ai.entity.ApiInvokeLog;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 * 通用接口调用与回调日志表(合并版) 服务接口
 */
public interface ApiInvokeLogService extends IService<ApiInvokeLog>{

        Long createApiInvokeLog(ApiInvokeLog entity);

        void updateApiInvokeLog(ApiInvokeLog entity);

        void deleteApiInvokeLog(Long id);

        ApiInvokeLog getApiInvokeLog(Long id);

        PageResult<ApiInvokeLogRespDTO> getApiInvokeLogPage(ApiInvokeLogPageReqVO pageQuery);
}