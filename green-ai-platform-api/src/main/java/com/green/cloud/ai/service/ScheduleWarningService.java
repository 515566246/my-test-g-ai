package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.ScheduleWarningAddReqDTO;
import com.green.cloud.ai.api.dto.req.ScheduleWarningPageReqVO;
import com.green.cloud.ai.api.dto.req.ScheduleWarningUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.RegionScheduleWarningStatisticsVO;
import com.green.cloud.ai.api.dto.resp.ScheduleWarningVO;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 * 进度预警表 服务接口
 */
public interface ScheduleWarningService {

    /**
     * 新增进度预警
     *
     * @param addReqDTO 新增请求DTO
     * @return 主键ID
     */
    Long saveScheduleWarning(ScheduleWarningAddReqDTO addReqDTO);

    /**
     * 根据ID更新进度预警
     *
     * @param updateReqDTO 更新请求DTO
     * @return 是否成功
     */
    Boolean updateScheduleWarningById(ScheduleWarningUpdateReqDTO updateReqDTO);

    /**
     * 根据ID删除进度预警
     *
     * @param id 主键ID
     * @return 是否成功
     */
    Boolean deleteById(Long id);

    /**
     * 根据ID获取进度预警详情
     *
     * @param id 主键ID
     * @return 进度预警VO
     */
    ScheduleWarningVO getScheduleWarningById(Long id);

    /**
     * 分页查询进度预警
     *
     * @param pageReqVO 查询请求
     * @return 分页结果
     */
    PageResult<ScheduleWarningVO> getScheduleWarningPage(ScheduleWarningPageReqVO pageReqVO);

    /**
     * 根据行政区划代码统计当前层级及以下所有数据
     * 按 parent_city_code 逐层向下递归收集所有下级区划（含自身），
     * 汇总 plan_mw / completed_mw / lag_mw，并返回直接下级明细。
     *
     * @param cityCode     行政区划代码
     * @param targetYear   年度（为空时不按年度过滤，返回按年度+阶段分组汇总）
     * @param warningStage 进度预警阶段: 1储备 2立项 3可研审查 4投资决策（为空时不按阶段过滤）
     * @return 统计结果
     */
    RegionScheduleWarningStatisticsVO getStatisticsBelowCityCode(String cityCode, Integer targetYear, Integer warningStage);
}
