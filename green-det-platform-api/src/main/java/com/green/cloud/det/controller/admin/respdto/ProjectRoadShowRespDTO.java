package com.green.cloud.det.controller.admin.respdto;

import com.green.cloud.det.service.roadtask.dto.RoadThirdCallBackDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 道路 show dto 接口
 */
@Data
@Schema(description = "道路 show dto 接口")
public class ProjectRoadShowRespDTO {

    @Schema(description = "名称", required = true)
    private String roadSectionName;
    @Schema(description = "设计数据", required = true)
    private DesignData designData;
    @Schema(description = "进度数据-当前工序", required = true)
    private ProcessCurrentData processCurrentData;
    @Schema(description = "进度数据-上一步工序", required = true)
    private ProcessCurrentData processLastTimeData;

    /**
     * 设计数据
     */
    @Data
    public static class  DesignData{
        @Schema(description = "挖方量", required = true)
        private BigDecimal excavationVolume;

        @Schema(description = "填方量", required = true)
        private BigDecimal fillVolume;
    }

    /**
     * 进度数据
     */
    @Data
    public static class ProcessCurrentData{
        private List<RoadThirdCallBackDTO> callBackDTOList;

        private Integer processCode;

    }



}
