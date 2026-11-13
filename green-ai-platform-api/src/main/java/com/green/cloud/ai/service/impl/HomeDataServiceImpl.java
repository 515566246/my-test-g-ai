package com.green.cloud.ai.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.green.cloud.ai.api.dto.req.thrid.*;
import com.green.cloud.ai.entity.HomeData;
import com.green.cloud.ai.infrastructure.constant.HomeDataTypeConstants;
import com.green.cloud.ai.mapper.HomeDataMapper;
import com.green.cloud.ai.service.HomeDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/11/12
 * @Description:
 */
@Service
@Slf4j
public class HomeDataServiceImpl implements HomeDataService {

    @Autowired
    private HomeDataMapper homeDataMapper;


    /**
     * 查询所有首页聚合数据，并根据类型解析为对应的对象
     *
     * @return Map<数据类型, 解析后的对象>
     */
    @Override
    public Map<String, Object> getAllDataGrouped() {
        // 1. 一次性查询表中所有数据
        List<HomeData> list = homeDataMapper.selectList(new LambdaQueryWrapper<>());

        Map<String, Object> resultMap = new HashMap<>(16);

        // 2. 遍历并按照类型进行反序列化
        for (HomeData item : list) {
            String type = item.getDataType();
            String jsonData = item.getData();

            if (jsonData == null || jsonData.isEmpty()) {
                continue;
            }

            try {
                // 3. 根据不同的类型，将 JSON 字符串转换为对应的实体类
                switch (type) {
                    case HomeDataTypeConstants.INVESTMENT_PLAN:
                        resultMap.put(type, JSONUtil.toBean(jsonData, InvestmentPlanRespDTO.class));
                        break;
                    case HomeDataTypeConstants.STAGE_RATE:
                        resultMap.put(type, JSONUtil.toBean(jsonData, StageRateRespDTO.class));
                        break;
                    case HomeDataTypeConstants.NEWS_POLICY:
                        // 新闻政策之前我们封装的是 PageRespDTO<NewsPolicyRecordDTO>
                        resultMap.put(type, JSONUtil.toBean(jsonData,
                                new cn.hutool.core.lang.TypeReference<PageRespDTO<NewsPolicyRecordDTO>>() {},
                                false));
                        break;
                    case HomeDataTypeConstants.INDICATOR_INFO:
                        // 指标信息
                         resultMap.put(type, JSONUtil.toBean(jsonData, BiConfigInfoRespDTO.class));
                        break;
                    default:
                        // 未知类型，直接放原始 JSON 字符串或 JSON 对象
                        resultMap.put(type, JSONUtil.parseObj(jsonData));
                        break;
                }
            } catch (Exception e) {
                log.error("解析首页数据类型[{}]异常，保留原始JSON", type, e);
                // 如果解析失败，兜底返回原始 JSON 字符串，防止整个接口报错
                resultMap.put(type, jsonData);
            }
        }

        return resultMap;
    }




    /**
     * 同步数据（根据类型全覆盖）
     * 如果 dataType 对应的记录已存在，则覆盖更新 data 字段
     * 如果不存在，则新增记录
     *
     * @param dataType 数据类型
     * @param dataObj  业务数据对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncData(String dataType, Object dataObj) {
        if (dataObj == null) {
            log.warn("同步数据为空, 忽略更新, dataType={}", dataType);
            return;
        }

        // 1. 将对象序列化为 JSON 字符串
        String jsonData = JSONUtil.toJsonStr(dataObj);

        // 2. 查询是否已存在
        HomeData existingData = homeDataMapper.selectOne(
                new LambdaQueryWrapper<HomeData>()
                        .eq(HomeData::getDataType, dataType)
                        .last("LIMIT 1")
        );

        if (existingData != null) {
            // 3.1 存在，执行更新
            existingData.setData(jsonData);
            existingData.setUpdateTime(LocalDateTime.now());
            homeDataMapper.updateById(existingData);
            log.info("更新首页聚合数据成功, dataType={}", dataType);
        } else {
            // 3.2 不存在，执行新增
            HomeData newData = new HomeData();
            newData.setDataType(dataType);
            newData.setData(jsonData);
            newData.setUpdateTime(LocalDateTime.now());
            homeDataMapper.insert(newData);
            log.info("新增首页聚合数据成功, dataType={}", dataType);
        }
    }
}
