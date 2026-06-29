package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 吊装平台施工数据创建请求DTO
 */
@Data
@Schema(description = "吊装平台施工数据创建请求")
public class HoistPlatformConstructionDataCreateReqDTO {

    @NotNull(message = "项目ID不能为空")
    @Schema(description = "项目id", required = true)
    private Long projectId;

    @NotNull(message = "吊装平台设计数据ID不能为空")
    @Schema(description = "设计数据-吊装平台表ID", required = true)
    private Long designHoistPlatformId;

    @NotBlank(message = "吊装平台名称不能为空")
    @Schema(description = "吊装平台名称", required = true)
    private String platformName;

    @Schema(description = "设计挖方量")
    private BigDecimal designExcavationVolume;

    @Schema(description = "设计填方量")
    private BigDecimal designFillVolume;

}
