package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

@Accessors(chain = true)
@Data
@Schema(description = "接入站位置")
public  class AccessSubstationPointDTO implements Serializable {
    private BigDecimal lng;
    private BigDecimal lat;
}