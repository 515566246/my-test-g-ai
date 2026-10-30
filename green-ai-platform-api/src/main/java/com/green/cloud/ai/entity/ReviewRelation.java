package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * <p>
 * 智能评审报告关联表
 * </p>
 *
 * @author glei
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "review_relation", autoResultMap = true)
@Schema(name = "ReviewRelation", description = "智能评审报告关联实体")
public class ReviewRelation extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键id，自增")
    private Long id;

    @Schema(description = "陕西项目id")
    private Long aiProjectId;

    @Schema(description = "原报告id")
    private Long originalProjectId;

    @Schema(description = "智能评审项目id")
    private Long reviewProjectId;

    @Schema(description = "省编码")
    private String provinceCode;

    @Schema(description = "市编码")
    private String cityCode;

    @Schema(description = "区县编码")
    private String districtCode;
}