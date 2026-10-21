package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 风机点位 DTO
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(description = "风机点位")
public class WindTurbinePointDTO implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "是否备选 0:否 1:是")
    private Integer isReserve;

    @Schema(description = "是否可用：1-可用（默认），0-不可用", example = "1")
    private Integer isAvailable = 1;

    @Schema(description = "备注说明", example = "该点位因地形/限制因素不可用")
    private String remark;
}
