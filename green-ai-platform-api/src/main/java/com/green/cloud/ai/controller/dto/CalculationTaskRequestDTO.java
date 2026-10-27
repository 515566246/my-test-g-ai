package com.green.cloud.ai.controller.dto;


import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.SiteSelectionConfig;
import com.green.cloud.ai.infrastructure.enums.WindSpeedDeviceEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "计算任务请求DTO")
public class CalculationTaskRequestDTO {

    @Schema(description = "选址配置整体信息", required = true)
    private SiteSelectionConfig configContent;

    @Schema(description = "任务ID", example = "TASK-20240101-001", required = true)
    private String taskId;

    @Schema(description = "避让项目列表", required = true)
    private List<AiProject> aiProjects;

    @Schema(description = "计算区域编码", example = "陕西省榆林市的编码", required = true)
    private String calculationAreaCode;

//    @Schema(description = "回调接口路径", required = true)
//    private String callbackUrl;

    @Schema(description = "全部可选风机机型配置列表(枚举包含 deviceCode/minWindSpeed/maxWindSpeed/singleCapacity)，提交给三方用于选址计算",
            example = "[{\"deviceCode\":\"Fe00texz\",\"minWindSpeed\":0.1,\"maxWindSpeed\":4.8,\"singleCapacity\":5}]", required = false)
    private List<WindSpeedDeviceEnum> devices;
}
