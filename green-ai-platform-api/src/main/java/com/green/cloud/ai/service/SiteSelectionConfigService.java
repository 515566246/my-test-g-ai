package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.api.dto.resp.ai.SiteSelectionConfigPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.SiteSelectionConfigRespDTO;
import com.green.cloud.ai.entity.SiteSelectionConfig;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 *  服务接口
 */
public interface SiteSelectionConfigService extends IService<SiteSelectionConfig> {

    Long createSiteSelectionConfig(SiteSelectionConfig entity);

    void updateSiteSelectionConfig(SiteSelectionConfig entity);

    void deleteSiteSelectionConfig(Long id);

    SiteSelectionConfig getSiteSelectionConfig(Long id);

    SiteSelectionConfig getLastSiteSelectionConfig();

    PageResult<SiteSelectionConfigRespDTO> getSiteSelectionConfigPage(SiteSelectionConfigPageReqVO pageQuery);
}