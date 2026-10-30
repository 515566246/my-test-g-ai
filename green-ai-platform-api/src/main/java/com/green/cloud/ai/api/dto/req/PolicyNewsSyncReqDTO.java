package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 政策新闻同步请求DTO（增量 upsert）
 */
@Data
@Schema(name = "PolicyNewsSyncReqDTO", description = "政策新闻同步请求")
public class PolicyNewsSyncReqDTO {

    @Schema(description = "来源系统标识")
    @NotBlank(message = "来源系统标识不能为空")
    private String sourceSystem;

    @Schema(description = "同步批次号")
    private String syncBatchNo;

    @Schema(description = "同步时间，为空取当前时间")
    private LocalDateTime syncTime;

    @Schema(description = "新闻列表")
    @NotEmpty(message = "新闻列表不能为空")
    @Valid
    private List<NewsItem> newsList;

    @Data
    @Schema(name = "PolicyNewsSyncReqDTO.NewsItem", description = "新闻项")
    public static class NewsItem {

        @Schema(description = "源系统ID，用于去重/更新")
        @NotBlank(message = "源系统ID不能为空")
        private String externalId;

        @Schema(description = "分类标签：集团/省/市…")
        private String sourceTag;

        @Schema(description = "新闻标题")
        @NotBlank(message = "新闻标题不能为空")
        private String title;

        @Schema(description = "原文链接")
        private String contentUrl;

        @Schema(description = "发布日期")
        private LocalDate publishDate;
    }
}
