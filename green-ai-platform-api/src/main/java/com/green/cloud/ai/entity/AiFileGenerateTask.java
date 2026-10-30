
package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目文件生成任务（一行 = 一次生成，历史全留痕）
 */
@TableName("ai_file_generate_task")
@Schema(description = "项目文件生成任务")
@Data
@EqualsAndHashCode(callSuper = true)
public class AiFileGenerateTask extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "任务编号（全局唯一，同时作为生成文件的 fileId）")
    private String taskNo;

    @Schema(description = "生成类型（路由键，与 Handler 的 supportGenerateType 一致）")
    private String generateType;

    @Schema(description = "项目ID")
    private Long aiProjectId;

    @Schema(description = "关联的类型行ID；为空表示非绑定型任务，结果只留任务表")
    private Long projectFileId;

    @Schema(description = "任务状态:PENDING-待执行 GENERATING-生成中 SUCCESS-成功 FAILED-失败")
    private String status;

    @Schema(description = "触发参数快照(JSON)")
    private String params;

    @Schema(description = "生成结果文件列表(JSON)，元素结构 {fileId,fileName,fileUrl,fileSuffix}")
    private String resultFileList;

    @Schema(description = "失败原因")
    private String errorMsg;

    @Schema(description = "执行次数统计（重试=新建任务，此字段仅做统计）")
    private Integer retryCount;
}
