package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 政策新闻表（外部系统同步，仅存储）
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "policy_news", autoResultMap = true)
@Schema(name = "PolicyNews", description = "政策新闻实体")
public class PolicyNews  {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "分类标签：集团/省/市…")
    private String sourceTag;

    @Schema(description = "新闻标题")
    private String title;

    @Schema(description = "原文链接")
    private String contentUrl;

    @Schema(description = "发布日期")
    private LocalDate publishDate;

    @Schema(description = "源系统ID，用于去重/更新")
    private String externalId;

    @Schema(description = "来源系统标识")
    private String sourceSystem;

    @Schema(description = "同步批次号")
    private String syncBatchNo;

    @Schema(description = "同步时间")
    private LocalDateTime syncTime;

    private LocalDateTime createTime;
    /**
     * 最后更新时间
     */
    private LocalDateTime updateTime;
}
