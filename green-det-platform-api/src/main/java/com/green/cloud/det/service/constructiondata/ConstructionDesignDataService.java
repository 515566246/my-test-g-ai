package com.green.cloud.det.service.constructiondata;

import java.util.Map;

/**
 * 施工设计数据查询服务 —— 从 ConstructionData 表中提取设计值，随调度任务分发给算法
 * <p>
 * 算法服务尚未定型，接口契约未定。本服务提供柔性框架：
 * 查询 ConstructionData PO → 提取设计相关字段为 Map → 作为 designData 随分发请求发送。
 * 算法端按需解析，后续契约明确后再细化字段选择逻辑。
 * </p>
 *
 * @author wuxy
 * @date 2026-06-04
 */
public interface ConstructionDesignDataService {

    /**
     * 根据任务类型和目标标识查询施工数据中的设计值
     *
     * @param taskType         任务类型 1道路 2风机基础 3吊装平台 4升压站
     * @param projectId        项目ID
     * @param targetIdentifier 目标标识（道路=路段名, 风机=风机编号, 吊装=平台编号, 升压站=建筑物名）
     * @return 设计值 Map（key=字段名, value=字段值），查不到返回空 Map
     */
    Map<String, Object> getDesignData(Integer taskType, Long projectId, String targetIdentifier);

}
