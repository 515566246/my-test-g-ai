package com.green.cloud.ai.service.postReport;

import com.green.cloud.ai.entity.PostReportDeviceProcessData;
import com.green.cloud.ai.service.postReport.vo.*;

import java.util.List;

/**
 * 后评价功率曲线图生成服务。
 * <p>基于 {@code curve_table_json} 生成两张图：理论功率曲线、理论+实测对比曲线。
 */
public interface PostReportCurveImageService {

    /**
     * 为单台风机生成两张图并上传 OSS。
     *
     * @param postReviewId 后评价ID
     * @param record       过程数据记录（需包含 curveTableJson）
     * @return 图表 objectKey 结果；curveTableJson 为空时返回 null
     */
    PostReportCurveChartVO generateForDevice(Long postReviewId, PostReportDeviceProcessData record);

    List<PostReportCurveChartVO> generateForRows(Long postReviewId, List<PostReportCurveRow> rows);

    List<PostReportDeviceImageVO> buildGenerationBarCharts(Long postReviewId);

    List<PostReportDeviceImageVO> buildPowerThrustCharts(Long postReviewId);

    String buildPowerThrustChartFromData(Long postReviewId, PowerThrustChartPreviewReq req);

    String buildGenerationBarFromData(Long postReviewId, GenerationBarPreviewReq req);
}