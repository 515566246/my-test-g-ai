package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 后评价风机Scada风速发电量数据
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_device_scada_data")
@Schema(name = "PostReviewDeviceScadaData", description = "后评价风机Scada风速发电量数据实体")
public class PostReviewDeviceScadaData extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联 post_review_device ID")
    private Long postReviewDeviceId;

    @Schema(description = "CSV中的风机编号，如 002#")
    private String deviceCode;

    @Schema(description = "风机类型，如 MySE4.0MW")
    private String deviceType;

    @Schema(description = "时间")
    private LocalDateTime dataTime;

    @Schema(description = "平均风速")
    private BigDecimal avgWindSpeed;

    @Schema(description = "平均电网有功功率")
    private BigDecimal avgGridActivePower;
}
