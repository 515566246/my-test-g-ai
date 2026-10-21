package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 升压站位置 DTO
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(description = "升压站位置")
public class BoosterStationLocationDTO implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "经度")
    private BigDecimal lng;

    @Schema(description = "纬度")
    private BigDecimal lat;

    @Schema(description = "是否最佳位置(0-否 1-是)")
    private Integer isBest;

    @Schema(description = "是否可用：1-可用（默认），0-不可用", example = "1")
    private Integer isAvailable = 1;

    @Schema(description = "备注说明", example = "该点位占用基本农田不可用")
    private String remark;
}
