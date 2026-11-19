package com.green.cloud.ai.api.dto.resp.ai;

import com.green.cloud.ai.api.dto.req.ai.FileContent;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI项目文件识别查询返回 DTO
 */
@Data
@Schema(description = "AI项目文件识别返回对象")
public class AiProjectFileRespDTO {

    @Schema(description = "文件ID", example = "1")
    private Long id;

    @Schema(description = "一级业务标题", example = "一级业务标题：例如：立项材料、立项上会、可研材料、可研审查、投决材料、投决上会")
    private String firstBusinessTitle;

    @Schema(description = "二级业务标题", example = "必要支持性文件")
    private String secondaryBusinessTitle;

    @Schema(description = "文件类型标签", example = "国土意见")
    private String fileTypeTag;

    @Schema(description = "是否必上传", example = "true")
    private byte isRequiredUpload;

    @Schema(description = "上传文件信息，json集合", example = "[{\"fileName\":\"项目用地批复.pdf\",\"filePath\":\"fd/uploads/2023/08/03/land_approval.pdf\",\"fileSuffix\":\"pdf\",\"fileBusinessType\":\"行政审批\"},{\"fileName\":\"红线图.dwg\",\"filePath\":\"fd/uploads/2023/08/03/redline_map.dwg\",\"fileSuffix\":\"dwg\",\"fileBusinessType\":\"设计图纸\"}]")
    private List<FileInfoDTO> fileUrlList;


    @Schema(description = "上传人名字", example = "张三")
    private String uploaderName;

    @Schema(description = "分配可上传人ID", example = "1001")
    private Long assignedUploaderId;

    @Schema(description = "分配可上传人名字", example = "李四")
    private String assignedUploaderName;

    @Schema(description = "分配上传时间", example = "2023-08-03T10:00:00")
    private LocalDateTime assignedUploadTime;

    @Schema(description = "是否已通知 (0:未通知, 1:已通知)", example = "0")
    private Integer isNotified;

    @Schema(description = "通知时间 (系统计算的触发通知时间点)")
    private LocalDateTime notificationTime;

    @Schema(description = "通知状态 (0:待通知, 1:成功, 2:失败)", example = "0")
    private Integer notificationStatus;

    @Schema(description = "文件识别内容（结构化数据）")
    private FileContent recognitionContent;

    @Schema(description = "备注", example = "文件清晰度一般")
    private String notes;

    @Schema(description = "创建时间", example = "2023-08-03T10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2023-08-03T10:00:00")
    private LocalDateTime updateTime;

    @Schema(description = "关联报告ID，对应可研 report.id")
    private Long reportId;
}

