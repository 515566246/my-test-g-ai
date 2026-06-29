package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 风机施工数据创建请求DTO
 */
@Data
@Schema(description = "风机施工数据创建请求")
public class DeviceConstructionDataCreateReqDTO {

    @NotNull(message = "项目ID不能为空")
    @Schema(description = "项目id", required = true)
    private Long projectId;

    @NotNull(message = "风机基础方案ID不能为空")
    @Schema(description = "设计数据-风机基础方案表ID", required = true)
    private Long designTurbineTypeId;

    @NotBlank(message = "风机名称不能为空")
    @Schema(description = "风机名称", required = true)
    private String deviceName;

    @Schema(description = "设计挖方量")
    private BigDecimal designExcavationVolume;

    @Schema(description = "设计填方量")
    private BigDecimal designFillVolume;

}
