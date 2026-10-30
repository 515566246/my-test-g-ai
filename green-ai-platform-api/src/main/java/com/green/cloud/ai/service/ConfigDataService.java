package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.req.ai.ConfigDataDto;
import com.green.cloud.ai.api.dto.req.configdata.BatchAddConfigDataReqDTO;
import com.green.cloud.ai.api.dto.req.configdata.BatchAddResult;
import com.green.cloud.ai.api.dto.resp.ai.ConfigDataPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.ConfigDataRespDTO;
import com.green.cloud.ai.entity.ConfigData;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 通用配置表 服务接口
 */
public interface ConfigDataService extends IService<ConfigData> {

    Long createConfigData(ConfigData entity);

    void updateConfigData(ConfigData entity);

    void deleteConfigData(Long id);

    ConfigData getConfigData(Long id);

    PageResult<ConfigDataRespDTO> getConfigDataPage(ConfigDataPageReqVO pageQuery);

    List<ConfigData> listConfigData(ConfigDataDto configDataId);

    BatchAddResult batchCreateConfigData(BatchAddConfigDataReqDTO reqDTO);
}