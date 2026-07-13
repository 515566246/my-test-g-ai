package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.resp.ai.SiteSelectionConfigPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.SiteSelectionConfigRespDTO;
import com.green.cloud.ai.entity.SiteSelectionConfig;
import com.green.cloud.ai.mapper.SiteSelectionConfigMapper;
import com.green.cloud.ai.service.SiteSelectionConfigService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *  服务实现类
 */
@Slf4j
@Service
public class SiteSelectionConfigServiceImpl extends ServiceImpl<SiteSelectionConfigMapper, SiteSelectionConfig> implements SiteSelectionConfigService {


        @Override
        @Transactional(rollbackFor = Exception.class)
        public Long createSiteSelectionConfig(SiteSelectionConfig entity) {
            // TODO 可在此处补充业务校验（例如唯一性检查）
            baseMapper.insert(entity);
            return entity.getId();
        }

        @Override
        public void updateSiteSelectionConfig(SiteSelectionConfig entity) {
            baseMapper.updateById(entity);
        }

        @Override
        public void deleteSiteSelectionConfig(Long id) {
            baseMapper.deleteById(id);
        }

        @Override
        public SiteSelectionConfig getSiteSelectionConfig(Long id) {
            return baseMapper.selectById(id);
        }

    @Override
    public SiteSelectionConfig getLastSiteSelectionConfig() {
        LambdaQueryWrapperX<SiteSelectionConfig> queryWrapper = new LambdaQueryWrapperX<>();
        queryWrapper.orderByDesc(SiteSelectionConfig::getCreateTime);
        List<SiteSelectionConfig> siteSelectionConfigs = baseMapper.selectList(queryWrapper);
        if (CollUtil.isNotEmpty(siteSelectionConfigs)) {
            return siteSelectionConfigs.get(0);
        }
        throw new ServiceException(400,"未查询到SiteSelectionConfig");
    }

    @Override
        public PageResult<SiteSelectionConfigRespDTO> getSiteSelectionConfigPage(SiteSelectionConfigPageReqVO pageQuery) {
            LambdaQueryWrapperX<SiteSelectionConfig> queryWrapper = new LambdaQueryWrapperX<>();
            // 动态查询条件...


            queryWrapper.eqIfPresent(SiteSelectionConfig::getId, pageQuery.getId());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getYear, pageQuery.getYear());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getCapacity, pageQuery.getCapacity());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getStrategyType, pageQuery.getStrategyType());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getExcludePlannedWind, pageQuery.getExcludePlannedWind());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getExcludeAssigned, pageQuery.getExcludeAssigned());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getExcludeVerified, pageQuery.getExcludeVerified());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getWindSpeedRequirement, pageQuery.getWindSpeedRequirement());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getWindInternalRate, pageQuery.getWindInternalRate());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getSolarInternalRate, pageQuery.getSolarInternalRate());
            queryWrapper.eqIfPresent(SiteSelectionConfig::getPriorityAreaCode, pageQuery.getPriorityAreaCode());


            PageResult<SiteSelectionConfig> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);


            PageResult<SiteSelectionConfigRespDTO> pageResult = new PageResult<>();
            pageResult.setList(BeanUtil.copyToList(selectPageResult.getList(), SiteSelectionConfigRespDTO.class));
            pageResult.setTotal(selectPageResult.getTotal());
            pageResult.setPageNo(selectPageResult.getPageNo());
            pageResult.setPageSize(selectPageResult.getPageSize());
            return pageResult;
        }

}