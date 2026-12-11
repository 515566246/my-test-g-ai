package com.green.cloud.ai.service.postReport;

import com.green.cloud.ai.entity.PostReviewDeviceScadaData;
import com.green.cloud.ai.service.postReport.support.PowerCurve;
import com.green.cloud.ai.service.postReport.vo.*;

import java.util.List;

public interface PostReportProcessService {

    List<PostReviewDeviceScadaData> step1LoadScadaData(Long postReviewId);

    List<PostReviewDeviceScadaData> step2TruncateAndClean(Long postReviewId);

    /**
     * 第三步：根据机型编号获取功率曲线。
     *
     * @param postReviewId 后评价ID
     * @return 机型功率曲线，风速升序
     */
    PowerCurve step3LoadDeviceCurve(Long postReviewId);

    /**
     * 第六步：逐行计算理论功率、修正风速、修正功率。
     * <p>当前未实现第五步，修正系数默认为 1（平风年），修正风速等于原始风速。
     *
     * @param postReviewId 后评价ID
     * @return 计算后的行，按风机分组
     */
    List<PostReportScadaCalcRow> step6CalculateColumns(Long postReviewId);

    /**
     * 第七步：统计每台风机的年平均风速、保证发电量、折算发电量、K%。
     *
     * @param postReviewId 后评价ID
     * @return 每台风机一条
     */
    List<PostReportDeviceStat> step7CalculateGenerationStat(Long postReviewId);

    /**
     * 第八步：生成功率曲线表格（区间编号 / 轮毂风速 / 理论功率 / 实测功率 / 数据个数）。
     *
     * @param postReviewId 后评价ID
     * @return 每台风机 n+1 行
     */
    List<PostReportCurveRow> step8BuildCurveTable(Long postReviewId);

    PostReportMesoscaleFile step4GenerateMesoscaleFile(Long postReviewId);

    /**
     * 第五步：分析中尺度文件。
     * <p>对每台风机：
     * 1. 下载中尺度文件 → 截取近20年 → 计算20年平均风速 (A)
     * 2. 获取该风机 SCADA 数据的起止时间 → 截取该时间段同期的中尺度数据 → 计算同期平均风速 (B)
     * 3. 计算风速修正系数 = A / B
     * 4. 判定风年（B > A 为大风年，B < A 为小风年）
     */
    List<PostReportMesoscaleAnalysis> step5AnalyzeMesoscale(Long postReviewId);

    PostReportExecuteResultVO executeAll(Long postReviewId);

    /**
     * 全流程异步执行，立即返回 processNo。
     * <p>前端拿到 processNo 后通过 {@link #queryStatus(Long)} 轮询。
     * <p>若该后评价已有处理中记录，抛 409 拒绝重复提交。
     *
     * @param postReviewId 后评价ID
     * @return processNo
     */
    String executeAllAsync(Long postReviewId);

    /**
     * 查询执行状态：聚合过程表里该后评价下所有记录的状态。
     *
     * @param postReviewId 后评价ID
     * @return 状态摘要
     */
    PostReportExecuteResultVO queryStatus(Long postReviewId);

    List<PostReportCurveChartVO> step9BuildCurveChart(Long postReviewId);

    List<PostReportDeviceImageVO> step10BuildPowerThrustChart(Long postReviewId);
}