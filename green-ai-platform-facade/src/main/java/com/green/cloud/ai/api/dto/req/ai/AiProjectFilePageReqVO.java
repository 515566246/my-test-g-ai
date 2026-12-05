package com.green.cloud.ai.api.dto.req.ai;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@ApiModel("分页查询 Request VO")
public class AiProjectFilePageReqVO extends PageParam {

    @ApiModelProperty("")
    private Long id;

    @ApiModelProperty("业务阶段：PRELIMINARY_SELECTION(初步遴选), PROJECT_RESERVE(项目储备), PROJECT_INITIATION(项目立项), FEASIBILITY_REVIEW(可研审查), INVESTMENT_DECISION(投资决策), PROJECT_CONSTRUCTION(项目施工), PROJECT_OPERATION(项目运营)")
    private String firstBusinessTitle;

    @ApiModelProperty("二级业务标题：例如：必要支持性文件，其他材料，to新能源公司")
    private String secondaryBusinessTitle;

    @ApiModelProperty("文件类型tag：国土意见、水保类型、林业意见、环保意见")
    private String fileTypeTag;

    @ApiModelProperty("")
    private Boolean isRequiredUpload;

    @Schema(description = "上传文件信息，json集合", example = "[{\"fileName\":\"项目用地批复.pdf\",\"filePath\":\"fd/uploads/2023/08/03/land_approval.pdf\",\"fileSuffix\":\"pdf\",\"fileBusinessType\":\"行政审批\"},{\"fileName\":\"红线图.dwg\",\"filePath\":\"fd/uploads/2023/08/03/redline_map.dwg\",\"fileSuffix\":\"dwg\",\"fileBusinessType\":\"设计图纸\"}]")
    private List<FileInfoDTO> fileUrlList;


    @ApiModelProperty("")
    private String uploaderName;

    @ApiModelProperty("分配可上传人id")
    private Long assignedUploaderId;

    @ApiModelProperty("分配可上传人名字")
    private String assignedUploaderName;

    @ApiModelProperty("分配上传时间")
    private LocalDateTime assignedUploadTime;

    @ApiModelProperty("文件识别JSON内容：对应FileContent对象(approvalUnit/批准单位, dispatchNo/发文号, obtainDate/取得日期, remark/备注)")
    private Object recognitionContent;

    @ApiModelProperty("")
    private String notes;


    @Schema(description = "项目阶段编码（如 PROJECT_INITIATION、FEASIBILITY_REVIEW、INVESTMENT_DECISION）", example = "PROJECT_INITIATION")
    private String projectStage;
    /**
     * 关联项目ID (必填)
     */
    private Long aiProjectId;

}
