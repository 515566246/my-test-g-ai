package com.green.cloud.ai.api.dto.resp.ai;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@ApiModel("分页查询 Request VO")
public class SiteSelectionConfigPageReqVO extends PageParam {

        @ApiModelProperty("")
        private Long id;

        @ApiModelProperty("年度")
        private Integer year;

        @ApiModelProperty("开发容量(MW)")
        private BigDecimal capacity;

        @ApiModelProperty("策略类型")
        private String strategyType;

        @ApiModelProperty("已规划风电项目不能规划光伏")
        private Byte excludePlannedWind;

        @ApiModelProperty("已分配项目")
        private Byte excludeAssigned;

        @ApiModelProperty("已核查项目")
        private Byte excludeVerified;

        @ApiModelProperty("风电风速要求(m/s)")
        private BigDecimal windSpeedRequirement;

        @ApiModelProperty("风电资本金财务内部收益率(%)")
        private BigDecimal windInternalRate;

        @ApiModelProperty("光伏资本金财务内部收益率(%)")
        private BigDecimal solarInternalRate;

        @ApiModelProperty("优先计算区域")
        private String priorityAreaCode;

}
