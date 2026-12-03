package com.green.cloud.ai.domain.rpc;

import cn.hutool.json.JSONUtil;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.python.chart.api.ChartApi;
import com.green.cloud.python.chart.api.dto.req.*;
import com.green.cloud.python.chart.api.dto.resp.ChartRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author han
 * @date 2025-02-08 18:18
 */
@Slf4j
@Component
public class ChartRpcDomain {

    @Autowired
    private ChartApi chartApi;

    /**
     * 画玫瑰图
     */
    public ChartRespDTO drawRoseChart(RoseChartReqDTO reqDTO) {
        return chartApi.drawRoseChart(reqDTO).getCheckedData();
    }

    /**
     * 画曲线图
     */
    public ChartRespDTO drawCurveChart(CurveChartReqDTO reqDTO) {
        return chartApi.drawCurveChart(reqDTO).getCheckedData();
    }

    /**
     * 画直方图
     */
    public ChartRespDTO drawHistogramChart(HistogramChartReqDTO reqDTO) {
        return chartApi.drawHistogramChart(reqDTO).getCheckedData();
    }

    /**
     * 画风切变图
     */
    public ChartRespDTO drawWindShearChart(WindShearChartReqDTO reqDTO) {
        return chartApi.drawWindShearChart(reqDTO).getCheckedData();
    }

    /**
     * 画weibull分布图
     */
    public ChartRespDTO drawWeibullChart(WeibullChartReqDTO reqDTO) {
        return chartApi.drawWeibullChart(reqDTO).getCheckedData();
    }

    /**
     * 画湍流强度图
     */
    public ChartRespDTO drawTurbulenceChart(TurbulenceChartReqDTO reqDTO) {
        return chartApi.drawTurbulenceChart(reqDTO).getCheckedData();
    }

    /**
     * 画散点图
     */
    public ChartRespDTO drawScatterChart(ScatterChartReqDTO reqDTO) {
        return chartApi.drawScatterChart(reqDTO).getCheckedData();
    }

    /**
     * 画机组功率曲线图
     */
    public ChartRespDTO drawPowerCurveChart(PowerCurveChartReqDTO reqDTO) {
        return chartApi.drawPowerCurveChart(reqDTO).getCheckedData();
    }

    /**
     * 画风资源图谱
     */
    public ChartRespDTO drawWindResourceMap(WindResourceMapReqDTO reqDTO) {
        CommonResult<ChartRespDTO> resp = chartApi.drawWindResourceMap(reqDTO);
        log.info("[py-风资源图谱]reqDTO={}", JSONUtil.toJsonStr(reqDTO));
        return resp.getCheckedData();
    }
}
