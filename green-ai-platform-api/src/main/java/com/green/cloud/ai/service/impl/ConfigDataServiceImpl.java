package com.green.cloud.ai.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.api.dto.req.ai.ConfigDataDto;
import com.green.cloud.ai.api.dto.req.configdata.BatchAddConfigDataReqDTO;
import com.green.cloud.ai.api.dto.req.configdata.BatchAddResult;
import com.green.cloud.ai.api.dto.req.configdata.StageItemDTO;
import com.green.cloud.ai.api.dto.req.configdata.TypeItemDTO;
import com.green.cloud.ai.api.dto.resp.ai.ConfigDataPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.ConfigDataRespDTO;
import com.green.cloud.ai.entity.ConfigData;
import com.green.cloud.ai.mapper.ConfigDataMapper;
import com.green.cloud.ai.service.ConfigDataService;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用配置表 服务实现类
 */
@Slf4j
@Service
public class ConfigDataServiceImpl extends ServiceImpl<ConfigDataMapper, ConfigData> implements ConfigDataService {


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConfigData(ConfigData entity) {
        // TODO 可在此处补充业务校验（例如唯一性检查）
        baseMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateConfigData(ConfigData entity) {
        baseMapper.updateById(entity);
    }

    @Override
    public void deleteConfigData(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public ConfigData getConfigData(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public PageResult<ConfigDataRespDTO> getConfigDataPage(ConfigDataPageReqVO pageQuery) {
        LambdaQueryWrapperX<ConfigData> queryWrapper = new LambdaQueryWrapperX<>();
        // 动态查询条件...


        queryWrapper.eqIfPresent(ConfigData::getId, pageQuery.getId());
        queryWrapper.eqIfPresent(ConfigData::getParentId, pageQuery.getParentId());
        queryWrapper.eqIfPresent(ConfigData::getBizScenarioType, pageQuery.getBizScenarioType());
        queryWrapper.eqIfPresent(ConfigData::getName, pageQuery.getName());
        queryWrapper.eqIfPresent(ConfigData::getDetailName, pageQuery.getDetailName());
        queryWrapper.eqIfPresent(ConfigData::getSortOrder, pageQuery.getSortOrder());
        queryWrapper.eqIfPresent(ConfigData::getNotes, pageQuery.getNotes());


        PageResult<ConfigData> selectPageResult = baseMapper.selectPage(pageQuery, queryWrapper);


        PageResult<ConfigDataRespDTO> pageResult = new PageResult<>();
        pageResult.setList(BeanUtil.copyToList(selectPageResult.getList(), ConfigDataRespDTO.class));
        pageResult.setTotal(selectPageResult.getTotal());
        pageResult.setPageNo(selectPageResult.getPageNo());
        pageResult.setPageSize(selectPageResult.getPageSize());
        return pageResult;
    }

    @Override
    public List<ConfigData> listConfigData(ConfigDataDto pageQuery) {
        LambdaQueryWrapperX<ConfigData> queryWrapper = new LambdaQueryWrapperX<>();
        queryWrapper.eqIfPresent(ConfigData::getId, pageQuery.getId());
        queryWrapper.eqIfPresent(ConfigData::getParentId, pageQuery.getParentId());
        queryWrapper.eqIfPresent(ConfigData::getBizScenarioType, pageQuery.getBizScenarioType());
        queryWrapper.likeIfPresent(ConfigData::getName, pageQuery.getName());
        queryWrapper.likeIfPresent(ConfigData::getDetailName, pageQuery.getDetailName());

        return baseMapper.selectList(queryWrapper);

    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchAddResult batchCreateConfigData(BatchAddConfigDataReqDTO reqDTO) {
        BatchAddResult result = new BatchAddResult();
        List<BatchAddResult.ValidationError> errors = new ArrayList<>();
        int successCount = 0;

        // 遍历所有选中的适用阶段
        for (StageItemDTO stage : reqDTO.getStageList()) {
            Long parentId = stage.getId(); // 获取阶段ID，这将作为新类型的parentId
            String stageName = stage.getName(); // 获取阶段名称用于错误提示

            // 遍历所有要添加的类型
            for (TypeItemDTO type : reqDTO.getTypeList()) {
                String typeName = type.getName();

                // 校验逻辑：查询 config_data 表，根据 parentId (阶段ID) 和 name (类型名称) 查询
                ConfigDataDto checkQuery = new ConfigDataDto();
                checkQuery.setParentId(parentId);
                checkQuery.setName(typeName);

                List<ConfigData> existingRecords = this.listConfigData(checkQuery);
                if (!existingRecords.isEmpty()) {
                    // 存在重复，添加错误信息
                    BatchAddResult.ValidationError error = new BatchAddResult.ValidationError();
                    error.setStageName(stageName);
                    error.setTypeName(typeName);
                    error.setMessage("该阶段下该类型名称已存在");
                    errors.add(error);
                } else {
                    // 不存在，执行新增
                    ConfigData newRecord = new ConfigData();
                    newRecord.setParentId(parentId); // 关联到选中的阶段
                    newRecord.setName(typeName);
                    newRecord.setDetailName(type.getDetailName());
                    newRecord.setSortOrder(type.getSortOrder());
                    newRecord.setNotes(reqDTO.getNotes());

                    baseMapper.insert(newRecord);
                    successCount++;
                }
            }
        }

        result.setSuccess(errors.isEmpty());
        result.setSuccessCount(successCount);
        result.setErrors(errors);

        return result;
    }

}