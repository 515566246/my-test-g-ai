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

/**
 * 后评价风机设备（Scada风机坐标对应表解析结果）
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_device")
@Schema(name = "PostReviewDevice", description = "后评价风机设备实体")
public class PostReviewDevice extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联后评价ID")
    private Long postReviewId;

    @Schema(description = "风机编号，如 #1")
    private String deviceCode;

    @Schema(description = "经度/X，保留模板原始文本以兼容度分秒、带号坐标")
    private String longitude;

    @Schema(description = "纬度/Y，保留模板原始文本")
    private String latitude;

    @Schema(description = "轮毂高度(m)")
    private BigDecimal hubHeight;
}
