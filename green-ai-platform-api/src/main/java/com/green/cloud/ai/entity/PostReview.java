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
 * 后评价
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review")
@Schema(name = "PostReview", description = "后评价实体")
public class PostReview extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "实际风机数量")
    private Integer actualFanNum;

    @Schema(description = "0 未计算 1 计算中 2计算完成 3计算失败 ")
    private Integer status;

    @Schema(description = "风机code")
    private String deviceCode;

    @Schema(description = "总装机容量")
    private BigDecimal buildCapacity;

    @Schema(description = "机组k值")
    private BigDecimal deviceGroupK;

    @Schema(description = "风机容量")
    private BigDecimal deviceCapacity;

    @Schema(description = "remark")
    private String remark;
}
