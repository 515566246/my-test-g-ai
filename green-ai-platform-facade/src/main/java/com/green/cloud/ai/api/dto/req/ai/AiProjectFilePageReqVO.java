package com.green.cloud.ai.api.dto.req.ai;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@ApiModel("分页查询 Request VO")
public class AiProjectFilePageReqVO extends PageParam {

        @ApiModelProperty("")
        private Long id;

        @ApiModelProperty("业务阶段：PRELIMINARY_SELECTION(初步遴选), PROJECT_RESERVE(项目储备), PROJECT_INITIATION(项目立项), FEASIBILITY_REVIEW(可研审查), INVESTMENT_DECISION(投资决策), PROJECT_CONSTRUCTION(项目施工), PROJECT_OPERATION(项目运营)")
        private String projectStage;

        @ApiModelProperty("二级业务标题：例如：必要支持性文件，其他材料，to新能源公司")
        private String secondaryBusinessTitle;

        @ApiModelProperty("文件类型tag：国土意见、水保类型、林业意见、环保意见")
        private String fileTypeTag;

        @ApiModelProperty("")
        private Boolean isRequiredUpload;

        @ApiModelProperty("")
        private String uploadFileName;

        @ApiModelProperty("")
        private String fileUrl;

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

}
