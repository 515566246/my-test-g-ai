package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.api.dto.req.report.*;
import com.green.cloud.ai.api.dto.resp.report.*;
import com.green.cloud.ai.entity.AiFileGenerateTask;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;
import java.util.Map;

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

    Long uploadReport(UploadReportReqDTO reqVO);

    /**
     * 三方解析结果回调处理（幂等，仅 parse_status=PARSING 时处理）
     *
     * @param reqVO 回调请求
     */
    void handleParseCallback(ParseCallbackReqDTO reqVO);

    CommonReportParamVO getCommonParams(CommonParamReqVO reqVO);

    /**
     * 参数源候选列表
     * 条件：report_type = 可研报告 且 status = COMPLETED
     *
     * @param aiProjectId AI项目ID
     * @return 候选列表
     */
    List<ParamSourceCandidateVO> listParamSourceCandidates(Long aiProjectId);

    GenerateFormSchemaVO getGenerateFormSchema(String reportType);

    /**
     * 触发报告生成
     * 校验类型支持生成 -> 按需校验公共参数源 -> 定位/创建 ai_project_file
     * -> upsert 报告记录(GENERATING) -> 创建 ai_file_generate_task
     *
     * @param reqVO 生成请求
     * @return 生成任务编号 taskNo
     */
    String generateReport(GenerateReportReqVO reqVO);

    /**
     * 生成任务回写时联动 upsert 报告库（幂等，按 ai_project_file_id + report_type 定位）
     * 供 AiFileGenerateTaskServiceImpl.writeBack 与 AiProjectFileServiceImpl.handleGenerateCallback 调用
     *
     * @param task      生成任务
     * @param isSuccess 是否成功
     * @param fileList  结果文件列表（成功时）
     * @param errorMsg  错误信息（失败时）
     */
    void upsertFromProjectRelation(ProjectRelation relation,
                                   ReportProjectPO reportProject,
                                   boolean calculationCompleted);

    /**
     * 定稿同步：以 project_relation 定稿结果为准，同步 ai_project_report.is_selected
     * 同一 ai_project_id 下同类型报告互斥定稿
     *
     * @param relation 已定稿的关联记录
     */
    void syncReportSelectionFromRelation(ProjectRelation relation);

    /**
     * 查询项目下已定稿的可研报告（is_selected=true）
     *
     * @param aiProjectId AI项目ID
     * @return 定稿可研报告，不存在返回 null
     */
    AiProjectReport getFinalizedFeasibilityReport(Long aiProjectId);

    void upsertFromGenerateTask(AiFileGenerateTask task, boolean isSuccess,
                                List<FileInfoDTO> fileList,
                                Map<String, Object> parsedData, String errorMsg);

    void reprocessParams(Long id);

    Map<String, Object> getAdjustedParams(Long reportId);

    /**
     * 编辑报告小参数（仅上传解析场景），编辑后自动触发重新组合
     */
    void editSmallParams(Long reportId, Map<String, Object> editedKv);

    List<AiProjectReport> listFeasibilityAndProposalReports(Long aiProjectId);

    void confirmParse(Long id);

    ReportPageItemVO listByReportProjectId(Long reportProjectId, Long aiProjectId);
}
