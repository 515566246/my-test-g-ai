package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.AnnualInvestmentAddReqDTO;
import com.green.cloud.ai.api.dto.req.AnnualInvestmentPageReqVO;
import com.green.cloud.ai.api.dto.req.AnnualInvestmentUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.AnnualInvestmentVO;
import com.green.cloud.ai.api.dto.resp.RegionInvestmentStatisticsVO;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 * 投资概况表 服务接口
 */
public interface AnnualInvestmentService {

    /**
     * 新增投资概况
     *
     * @param addReqDTO 新增请求DTO
     * @return 主键ID
     */
    Long saveAnnualInvestment(AnnualInvestmentAddReqDTO addReqDTO);

    /**
     * 根据ID更新投资概况
     *
     * @param updateReqDTO 更新请求DTO
     * @return 是否成功
     */
    Boolean updateAnnualInvestmentById(AnnualInvestmentUpdateReqDTO updateReqDTO);

    /**
     * 根据ID删除投资概况
     *
     * @param id 主键ID
     * @return 是否成功
     */
    Boolean deleteById(Long id);

    /**
     * 根据ID获取投资概况详情
     *
     * @param id 主键ID
     * @return 投资概况VO
     */
    AnnualInvestmentVO getAnnualInvestmentById(Long id);

    /**
     * 分页查询投资概况
     *
     * @param pageReqVO 查询请求
     * @return 分页结果
     */
    PageResult<AnnualInvestmentVO> getAnnualInvestmentPage(AnnualInvestmentPageReqVO pageReqVO);

    /**
     * 根据行政区划代码统计当前层级及以下所有数据
     * 按 parent_city_code 逐层向下递归收集所有下级区划（含自身），
     * 汇总 plan_amount / completed_amount，并返回直接下级明细。
     *
     * @param cityCode       行政区划代码
     * @param targetYear     年度（为空时不按年度过滤，返回按年度+类别分组汇总）
     * @param investCategory 投资类别: 1建设投资 2乡村振兴（为空时不按类别过滤）
     * @return 统计结果
     */
    RegionInvestmentStatisticsVO getStatisticsBelowCityCode(String cityCode, Integer targetYear, Integer investCategory);
}
