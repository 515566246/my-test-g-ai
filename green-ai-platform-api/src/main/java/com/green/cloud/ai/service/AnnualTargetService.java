package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.AnnualTargetAddReqDTO;
import com.green.cloud.ai.api.dto.req.AnnualTargetPageReqVO;
import com.green.cloud.ai.api.dto.req.AnnualTargetUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.AnnualTargetVO;
import com.green.cloud.ai.api.dto.resp.RegionTargetStatisticsVO;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 * 年度目标表 服务接口
 */
public interface AnnualTargetService {

    /**
     * 新增年度目标
     *
     * @param addReqDTO 新增请求DTO
     * @return 主键ID
     */
    Long saveAnnualTarget(AnnualTargetAddReqDTO addReqDTO);

    /**
     * 根据ID更新年度目标
     *
     * @param updateReqDTO 更新请求DTO
     * @return 是否成功
     */
    Boolean updateAnnualTargetById(AnnualTargetUpdateReqDTO updateReqDTO);

    /**
     * 根据ID删除年度目标
     *
     * @param id 主键ID
     * @return 是否成功
     */
    Boolean deleteById(Long id);

    /**
     * 根据ID获取年度目标详情
     *
     * @param id 主键ID
     * @return 年度目标VO
     */
    AnnualTargetVO getAnnualTargetById(Long id);

    /**
     * 分页查询年度目标
     *
     * @param pageReqVO 查询请求
     * @return 分页结果
     */
    PageResult<AnnualTargetVO> getAnnualTargetPage(AnnualTargetPageReqVO pageReqVO);

    /**
     * 根据行政区划代码统计当前层级及以下所有数据
     * 按 parent_city_code 逐层向下递归收集所有下级区划（含自身），
     * 汇总 ensureTargetMw / completed_mw，并返回直接下级明细。
     *
     * @param cityCode   行政区划代码
     * @param targetYear 年度（为空时不按年度过滤，返回按年度+类型分组汇总）
     * @param targetType 类型: 1开发 2投产（为空时不按类型过滤）
     * @return 统计结果
     */
    RegionTargetStatisticsVO getStatisticsBelowCityCode(String cityCode, Integer targetYear, Integer targetType);
}
