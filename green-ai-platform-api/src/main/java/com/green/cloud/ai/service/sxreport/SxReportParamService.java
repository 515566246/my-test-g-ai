package com.green.cloud.ai.service.sxreport;

import com.green.cloud.ai.api.dto.req.report.SxInitiationReportParamReqVO;
import com.green.cloud.ai.api.dto.req.report.SxMeetingNoticeParamReqVO;
import com.green.cloud.ai.api.dto.req.report.SxRequestDocumentParamReqVO;
import com.green.cloud.ai.api.dto.resp.report.SxReportParamsRespVO;

import java.util.List;

/**
 * SX 报告参数组装服务
 * <p>
 * 三种报告类型的参数组装入口：
 * <ul>
 *     <li>请示文件：多类型，返回 List</li>
 *     <li>投审会通知：单类型，返回单对象</li>
 *     <li>立项申请报告：单类型，返回单对象</li>
 * </ul>
 */
public interface SxReportParamService {

    /**
     * 组装请示文件报告参数（支持多类型，每个类型一份）
     *
     * @param req 请示文件请求
     * @return 每个类型一个变体，公共参数复用，仅 ${SX_request_doc_type} 不同
     */
    List<SxReportParamsRespVO> buildRequestDocumentParams(SxRequestDocumentParamReqVO req);

    /**
     * 组装投审会通知参数
     *
     * @param req 投审会通知请求
     * @return 参数 Map
     */
    SxReportParamsRespVO buildMeetingNoticeParams(SxMeetingNoticeParamReqVO req);

    /**
     * 组装立项申请报告参数
     *
     * @param req 立项申请报告请求
     * @return 参数 Map
     */
    SxReportParamsRespVO buildInitiationReportParams(SxInitiationReportParamReqVO req);
}