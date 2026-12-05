package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "AI项目文件 - 创建/更新/分配请求 VO")
public class AiProjectFileSaveReqVO {

    @Schema(description = "文件ID（修改时必填，新增时为空）", example = "1")
    private Long id;

    // ================= 必填字段 =================

    @NotNull(message = "关联项目ID不能为空")
    @Schema(description = "关联项目ID",required = true, example = "100")
    private Long aiProjectId;

    @Schema(description = "一级业务标题",required = true, example = "一级业务标题：例如：立项材料、立项上会、可研材料、可研审查、投决材料、投决上会")
    private String firstBusinessTitle;

    @Schema(description = "二级业务标题", required = true,example = "必要支持性文件")
    private String secondaryBusinessTitle;

    @Schema(description = "文件类型标签", required = true,example = "国土意见、林业意见、可研审查、水保报告等等")
    private String fileTypeTag;

    @Schema(description = "是否必上传",required = true, example = "true")
    private Boolean isRequiredUpload;

    // ================= 非必填字段 (新增上传) =================


    @Schema(description = "上传文件信息，json集合", example = "[\n" +
            "    {\n" +
            "        \"fileName\": \"项目用地批复.pdf\",\n" +
            "        \"filePath\": \"fd/uploads/2023/08/03/land_approval.pdf\",\n" +
            "        \"fileSuffix\": \"pdf\",\n" +
            "        \"recognitionContent\": {\n" +
            "            \"approvalUnit\": \"自然资源局\",\n" +
            "            \"dispatchNo\": \"陕自然资预〔2023〕12号\",\n" +
            "            \"obtainDate\": \"1696125600000\",\n" +
            "            \"recognizeDate\": \"1696125600000\",\n" +
            "            \"remark\": \"有效期一年\"\n" +
            "        },\n" +
            "        \"fileBusinessType\": \"行政审批\"\n" +
            "    },\n" +
            "    {\n" +
            "        \"fileName\": \"红线图.dwg\",\n" +
            "        \"filePath\": \"fd/uploads/2023/08/03/redline_map.dwg\",\n" +
            "        \"fileSuffix\": \"dwg\",\n" +
            "        \"fileBusinessType\": \"设计图纸\"\n" +
            "    }\n" +
            "]\n")
    private List<FileInfoDTO> fileUrlList;

    @Schema(description = "可研报告ID,只有再支持性文件流程中生成可研传入该值", example = "1001")
    private Long reportId;

    @Schema(description = "上传人名字", example = "张三")
    private String uploaderName;

    // ================= 分配相关 (接口3) =================

    @Schema(description = "分配可上传人ID", example = "1001")
    private Long assignedUploaderId;

    @Schema(description = "分配可上传人名字", example = "李四")
    private String assignedUploaderName;

    @Schema(description = "分配上传时间", example = "2023-08-03T10:00:00")
    private LocalDateTime assignedUploadTime;

    @Schema(description = "分配可上传人公司ID", example = "10")
    private Long assignedUploaderCompanyId;

    @Schema(description = "分配可上传人公司名字", example = "陕西新能源公司")
    private String assignedUploaderCompanyName;

    // ================= 其他字段 =================

    @Schema(description = "文件识别内容（结构化数据）")
    private FileContent recognitionContent;

    @Schema(description = "备注", example = "文件清晰度一般")
    private String notes;

    @Schema(description = "项目阶段编码（如 PROJECT_INITIATION、FEASIBILITY_REVIEW、INVESTMENT_DECISION）", example = "PROJECT_INITIATION")
    private String projectStage;
}
