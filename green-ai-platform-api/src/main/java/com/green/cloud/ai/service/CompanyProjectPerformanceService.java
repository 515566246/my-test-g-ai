package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.ProjectPerformanceAddReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectPerformanceUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.ProjectPerformancePageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectPerformanceVO;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * <p>
 * 企业项目业绩表 服务接口
 * </p>
 *
 * @author glei
 */
public interface CompanyProjectPerformanceService {

    /**
     * 新增项目业绩
     *
     * @param addReqDTO 新增请求DTO
     * @return 主键ID
     */
    Long saveProjectPerformance(ProjectPerformanceAddReqDTO addReqDTO);

    /**
     * 更新项目业绩
     *
     * @param updateReqDTO 更新请求DTO
     * @return 是否成功
     */
    Boolean updateProjectPerformanceById(ProjectPerformanceUpdateReqDTO updateReqDTO);

    /**
     * 根据ID删除项目业绩
     *
     * @param id 主键ID
     * @return 是否成功
     */
    Boolean deleteById(Long id);

    /**
     * 根据企业ID删除项目业绩
     *
     * @param companyId 企业ID
     * @return 是否成功
     */
    Boolean deleteByCompanyId(Long companyId);

    /**
     * 根据ID获取项目业绩详情
     *
     * @param id 主键ID
     * @return 项目业绩VO
     */
    ProjectPerformanceVO getProjectPerformanceById(Long id);

    /**
     * 根据企业ID获取项目业绩列表
     *
     * @param companyId 企业ID
     * @return 项目业绩列表
     */
    List<ProjectPerformanceVO> getListByCompanyId(Long companyId);

    /**
     * 分页查询项目业绩
     *
     * @param pageReqVO 分页查询请求
     * @return 分页结果
     */
    PageResult<ProjectPerformanceVO> getProjectPerformancePage(ProjectPerformancePageReqVO pageReqVO);
}