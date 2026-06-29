package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 施工工序配置DTO
 */
@Data
@Schema(description = "施工工序配置")
public class ConstructionSequenceDTO {

    @Schema(description = "工序名称", required = true)
    @NotBlank(message = "工序名称不能为空")
    private String step;
    @NotBlank(message = "工序code  见枚举RoadProcessEnum ")
    private Integer roadProcessCode;

    @Schema(description = "厚度(mm)")
    private BigDecimal thickness;

}
