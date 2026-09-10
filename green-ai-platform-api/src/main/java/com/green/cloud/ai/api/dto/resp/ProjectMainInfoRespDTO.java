package com.green.cloud.ai.api.dto.resp;

import com.green.cloud.sx.dto.SxProjectResultDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "项目主要信息 Resp DTO")
@Data
public class ProjectMainInfoRespDTO implements Serializable {

    @Schema(description = "AI项目ID")
    private Long aiProjectId;

    @Schema(description = "项目关联ID")
    private Long relationId;

    @Schema(description = "可研项目ID")
    private Long reportProjectId;

    @Schema(description = "可研项目编号")
    private String reportProjectCode;

    @Schema(description = "可研项目名称")
    private String reportProjectName;

    @Schema(description = "可研报告参数结果")
    private SxProjectResultDTO reportParamResult;

    @Schema(description = "是否定稿（1-已定稿）")
    private Integer isSelected;

    @Schema(description = "项目阶段时间列表")
    private List<StageTimeVO> stageTimeList;

    @Schema(description = "项目阶段时间 VO")
    @Data
    public static class StageTimeVO implements Serializable {

        @Schema(description = "阶段code")
        private String stageCode;

        @Schema(description = "阶段名称")
        private String stageName;

        @Schema(description = "阶段时间")
        private LocalDateTime stageTime;
    }
}
