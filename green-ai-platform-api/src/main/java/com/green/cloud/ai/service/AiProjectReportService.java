package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.report.ReportGenerateDetailUpdateReqVO;
import com.green.cloud.ai.api.dto.req.report.ReportPageReqVO;
import com.green.cloud.ai.api.dto.req.report.ReportUploadDetailUpdateReqVO;
import com.green.cloud.ai.api.dto.resp.report.ReportDetailVO;
import com.green.cloud.ai.api.dto.resp.report.ReportPageItemVO;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.framework.common.pojo.PageResult;

/**
 * AI项目报告 Service
 * 基础 CRUD、统一分页、统一详情、编辑保存（不含解析/生成/公共参数逻辑）
 */
public interface AiProjectReportService {

    /**
     * 新增报告
     *
     * @param entity 报告实体
     * @return 报告ID
     */
    Long createReport(AiProjectReport entity);

    /**
     * 更新报告
     *
     * @param entity 报告实体
     */
    void updateReport(AiProjectReport entity);

    /**
     * 删除报告
     *
     * @param id 报告ID
     */
    void deleteReport(Long id);

    /**
     * 查询报告
     *
     * @param id 报告ID
     * @return 报告实体
     */
    AiProjectReport getReport(Long id);

    /**
     * 报告统一分页
     *
     * @param reqVO 分页请求
     * @return 分页结果
     */
    PageResult<ReportPageItemVO> pageReport(ReportPageReqVO reqVO);

    /**
     * 报告统一详情，按 sourceType 返回对应 detail
     *
     * @param id 报告ID
     * @return 详情 VO
     */
    ReportDetailVO getReportDetail(Long id);

    /**
     * 编辑保存生成详情
     *
     * @param reqVO 保存请求
     */
    void updateGenerateDetail(ReportGenerateDetailUpdateReqVO reqVO);

    /**
     * 编辑保存上传解析详情
     *
     * @param reqVO 保存请求
     */
    void updateUploadDetail(ReportUploadDetailUpdateReqVO reqVO);

    /**
     * 定稿（仅可研报告有意义，同项目同类型互斥定稿）
     *
     * @param id 报告ID
     */
    void finalizeReport(Long id);

    /**
     * 终止计算（仅 ReportTypeMeta.canTerminate=true 的报告类型）
     *
     * @param id 报告ID
     */
    void terminateCalculation(Long id);
}
