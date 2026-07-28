package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ai.ApiInvokeLogPageReqVO;
import com.green.cloud.ai.api.dto.req.ai.ApiInvokeLogRespDTO;
import com.green.cloud.ai.entity.ApiInvokeLog;
import com.green.cloud.ai.mapper.ApiInvokeLogMapper;
import com.green.cloud.ai.service.ApiInvokeLogService;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 通用接口调用与回调日志表(合并版) 服务实现类
 */
@Slf4j
@Service
public class ApiInvokeLogServiceImpl extends ServiceImpl<ApiInvokeLogMapper, ApiInvokeLog> implements ApiInvokeLogService {


        @Override
        @Transactional(rollbackFor = Exception.class)
        public Long createApiInvokeLog(ApiInvokeLog entity) {
            // TODO 可在此处补充业务校验（例如唯一性检查）
            baseMapper.insert(entity);
            return entity.getId();
        }

        @Override
        public void updateApiInvokeLog(ApiInvokeLog entity) {
            baseMapper.updateById(entity);
        }

        @Override
        public void deleteApiInvokeLog(Long id) {
            baseMapper.deleteById(id);
        }

        @Override
        public ApiInvokeLog getApiInvokeLog(Long id) {
            return baseMapper.selectById(id);
        }

        @Override
        public PageResult<ApiInvokeLogRespDTO> getApiInvokeLogPage(ApiInvokeLogPageReqVO pageQuery) {
            LambdaQueryWrapperX<ApiInvokeLog> queryWrapper = new LambdaQueryWrapperX<>();
            // 动态查询条件...


            queryWrapper.eqIfPresent(ApiInvokeLog::getId, pageQuery.getId());
            queryWrapper.eqIfPresent(ApiInvokeLog::getBizType, pageQuery.getBizType());
            queryWrapper.eqIfPresent(ApiInvokeLog::getBizId, pageQuery.getBizId());
            queryWrapper.eqIfPresent(ApiInvokeLog::getBizTag, pageQuery.getBizTag());
            queryWrapper.eqIfPresent(ApiInvokeLog::getApiCode, pageQuery.getApiCode());
            queryWrapper.eqIfPresent(ApiInvokeLog::getRequestUrl, pageQuery.getRequestUrl());
            queryWrapper.eqIfPresent(ApiInvokeLog::getRequestMethod, pageQuery.getRequestMethod());
            queryWrapper.eqIfPresent(ApiInvokeLog::getRequestParams, pageQuery.getRequestParams());
            queryWrapper.eqIfPresent(ApiInvokeLog::getInvokeMode, pageQuery.getInvokeMode());
            queryWrapper.eqIfPresent(ApiInvokeLog::getInvokeStatus, pageQuery.getInvokeStatus());
            queryWrapper.eqIfPresent(ApiInvokeLog::getErrorMsg, pageQuery.getErrorMsg());
            queryWrapper.eqIfPresent(ApiInvokeLog::getRetryCount, pageQuery.getRetryCount());
            queryWrapper.eqIfPresent(ApiInvokeLog::getCallbackTime, pageQuery.getCallbackTime());
            queryWrapper.eqIfPresent(ApiInvokeLog::getCallbackStatus, pageQuery.getCallbackStatus());
            queryWrapper.eqIfPresent(ApiInvokeLog::getCallbackContent, pageQuery.getCallbackContent());
            queryWrapper.eqIfPresent(ApiInvokeLog::getCallbackRequestId, pageQuery.getCallbackRequestId());


            PageResult<ApiInvokeLog> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);


            PageResult<ApiInvokeLogRespDTO> pageResult = new PageResult<>();
            pageResult.setList(BeanUtil.copyToList(selectPageResult.getList(), ApiInvokeLogRespDTO.class));
            pageResult.setTotal(selectPageResult.getTotal());
            pageResult.setPageNo(selectPageResult.getPageNo());
            pageResult.setPageSize(selectPageResult.getPageSize());
            return pageResult;
        }

}