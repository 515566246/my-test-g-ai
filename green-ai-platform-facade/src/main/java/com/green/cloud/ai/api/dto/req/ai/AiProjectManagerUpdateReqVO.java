package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "AiProjectManagerUpdateReqVO", description = "更新项目负责人请求 VO")
public class AiProjectManagerUpdateReqVO {

    @Schema(description = "项目ID", required = true, example = "1")
    private Long id;

    @Schema(description = "负责人Id (如果为空则视为取消分配)", example = "1001")
    private Integer managerId;

    @Schema(description = "负责人名称", example = "张三")
    private String managerName;

    @Schema(description = "负责人所属公司ID", example = "123")
    private String managerCompanyId;

    @Schema(description = "负责人所属公司", example = "XX能源有限公司")
    private String managerCompany;

    @Schema(description = "分配负责人备注", example = "备注信息")
    private String managerNote;
}
