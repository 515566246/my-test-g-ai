package com.green.cloud.det.api.dto.resp;

import com.green.cloud.det.enums.FileBusinessTypeEnum;
import com.green.cloud.det.enums.ProjectStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

/**
 * 项目查询选项响应DTO
 */
@Data
@Schema(description = "项目查询选项响应")
public class ProjectQueryOptionsRespDTO {

    @Schema(description = "项目状态列表")
    private List<ProjectStatusOption> statusList;

    @Schema(description = "文件类型枚举")
    private List<FileBusinessTypeEnumOption> fileBusinessTypeEnumOptions;

    @Schema(description = "负责人列表")
    private List<ManagerOption> managerList;

    /**
     * 项目状态选项
     */
    @Data
    @Schema(description = "项目状态选项")
    public static class ProjectStatusOption {

        @Schema(description = "状态编码")
        private String code;

        @Schema(description = "状态描述")
        private String desc;

    }

    /**
     * 负责人选项
     */
    @Data
    @Schema(description = "负责人选项")
    public static class ManagerOption {

        @Schema(description = "负责人ID")
        private Long managerId;

        @Schema(description = "负责人姓名")
        private String managerName;

    }

    @Data
    @Schema(description = "文件枚举选项")
    public static class FileBusinessTypeEnumOption {

        @Schema(description = "编码")
        private String code;

        @Schema(description = "描述")
        private String desc;

    }

    /**
     * 从ProjectStatusEnum构建状态列表
     */
    public void setStatusListFromEnum() {
        List<ProjectStatusOption> statusOptions = Arrays.stream(ProjectStatusEnum.values())
                .map(statusEnum -> {
                    ProjectStatusOption option = new ProjectStatusOption();
                    option.setCode(statusEnum.getCode());
                    option.setDesc(statusEnum.getDesc());
                    return option;
                })
                .toList();
        this.statusList = statusOptions;
    }

    public void setFileBusinessTypeEnumList() {
        List<FileBusinessTypeEnumOption> fileBusinessTypeEnumOptionList = Arrays.stream(FileBusinessTypeEnum.values())
                .map(statusEnum -> {
                    FileBusinessTypeEnumOption option = new FileBusinessTypeEnumOption();
                    option.setCode(statusEnum.getCode());
                    option.setDesc(statusEnum.getDesc());
                    return option;
                })
                .toList();
        this.fileBusinessTypeEnumOptions = fileBusinessTypeEnumOptionList;
    }

}