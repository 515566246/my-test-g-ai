package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.ai.api.dto.req.ai.FileContent;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * AI项目文件识别数据实体
 * </p>
 *
 * @author xq
 */
@Data
@Accessors(chain = true)
@TableName(value = "ai_project_file",autoResultMap = true)
public class AiProjectFile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联项目ID (必填)
     */
    private Long aiProjectId;

    /**
     * 是否页面可见 (默认可见: true)
     */
    private Boolean isVisible;

    /**
     * 一级业务标题：例如：立项材料、立项上会、可研材料、可研审查、投决材料、投决上会、勘探信息
     */
    private String firstBusinessTitle;

    /**
     * 二级业务标题
     */
    private String secondaryBusinessTitle;

    /**
     * 文件类型标签
     */
    private String fileTypeTag;

    /**
     * 是否必上传
     */
    private Boolean isRequiredUpload;

    @Schema(description = "上传文件信息，json集合", example = "[{\"fileName\":\"项目用地批复.pdf\",\"filePath\":\"fd/uploads/2023/08/03/land_approval.pdf\",\"fileSuffix\":\"pdf\",\"fileBusinessType\":\"行政审批\"},{\"fileName\":\"红线图.dwg\",\"filePath\":\"fd/uploads/2023/08/03/redline_map.dwg\",\"fileSuffix\":\"dwg\",\"fileBusinessType\":\"设计图纸\"}]")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<FileInfoDTO> fileUrlList;


    /**
     * 上传人名字
     */
    private String uploaderName;

    /**
     * 分配可上传人ID
     */
    private Long assignedUploaderId;

    /**
     * 分配可上传人名字
     */
    private String assignedUploaderName;

    /**
     * 分配上传时间
     */
    private LocalDateTime assignedUploadTime;

    /**
     * 分配可上传人公司ID
     */
    private Long assignedUploaderCompanyId;

    /**
     * 分配可上传人公司名字
     */
    private String assignedUploaderCompanyName;

    /**
     * 文件识别内容
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private FileContent recognitionContent;

    /**
     * 备注
     */
    private String notes;

    // ================= 新增通知相关字段 =================

    @Schema(description = "是否已通知 (0:未通知, 1:已通知)", example = "0")
    private Integer isNotified;

    @Schema(description = "通知时间 (系统计算的触发通知时间点)")
    private LocalDateTime notificationTime;

    @Schema(description = "通知状态 (0:待通知, 1:成功, 2:失败)", example = "0")
    private Integer notificationStatus;

    @Schema(description = "生成状态:DRAFT-未生成 GENERATING-生成中 SUCCESS-成功 FAILED-失败;NULL表示上传类型")
    private String generateStatus;

    @Schema(description = "最近一次生成任务编号(=生成文件fileId)")
    private String taskId;

    @Schema(description = "生成失败原因")
    private String generateErrorMsg;

    @Schema(description = "生成完成时间")
    private LocalDateTime generatedTime;

    @Schema(description = "关联报告ID，对应可研 report.id")
    private Long reportId;

    @Schema(description = "项目阶段编码（如 PROJECT_INITIATION、FEASIBILITY_REVIEW、INVESTMENT_DECISION）", example = "PROJECT_INITIATION")
    private String projectStage;
}
