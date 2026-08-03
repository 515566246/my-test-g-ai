package com.green.cloud.ai.controller.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(name = "CalculationTaskCreateReqDTO", description = "创建计算任务请求DTO")
public class CalculationTaskCreateReqDTO implements Serializable {


    @Schema(description = "计算区域编码", example = "610800", required = true)
    private String calculationAreaCode;

}
