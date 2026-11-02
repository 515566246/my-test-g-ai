package com.green.cloud.sx.dto;

import com.green.cloud.tripartite.dto.CollectorLineRoutingDiagram35KVDTO;
import com.green.cloud.tripartite.dto.RoadMapResultDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 陕西 AI 项目 道路 + 线路 数据返回对象
 *
 * @author xq
 */
@Data
@ApiModel("陕西 AI 项目道路线路数据")
public class SxRoadLineDataDTO {

    @ApiModelProperty("道路数据（道路走向、长度、geo文件等）")
    private RoadMapResultDTO.RoadMap roadMap;

    @ApiModelProperty("35kV 集电线路数据（含线路走向、回路、geo文件等）")
    private CollectorLineRoutingDiagram35KVDTO.Line35Kv line35Kv;
}