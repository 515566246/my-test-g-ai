package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.ai.api.dto.req.ai.AiProjectCreateReqVO;
import com.green.cloud.ai.controller.dto.CalculationTaskRequestDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 计算任务表
 * </p>
 *
 * @author xq
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "calculation_task",autoResultMap = true)
@Schema(name = "CalculationTask", description = "计算任务实体")
public class CalculationTask extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "任务编号", example = "TASK-20240101-001")
    private String taskId;

    @Schema(description = "计算区域", example = "陕西省榆林市的编码")
    private String calculationAreaCode;

    @Schema(description = "计算状态", example = "CalculationTaskEnum")
    private String calculationStatus;

    @Schema(description = "发起时间")
    private LocalDateTime startTime;

    @Schema(description = "计算结束时间")
    private LocalDateTime endTime;

    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "任务调用的配置表完整内容JSON", example = "{\"year\": 2026, \"capacity\": 2000.00}")
    private SiteSelectionConfig configContent;

    @Schema(description = "调用第三方的接口地址", example = "https://api.thirdparty.com/calculate")
    private String thirdPartyApiUrl;

    @Schema(description = "失败原因", example = "参数错误")
    private String failureReason;

    @Schema(description = "发送请求参数（JSON格式）", example = "{\"area\": \"陕西省榆林市\", \"config\": {}}")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private CalculationTaskRequestDTO requestParams;

    @Schema(description = "调用接口后响应", example = "{\"code\":200,\"data\":\"TASK-20260708-002\",\"msg\":\"\"}\n")
    private String thirdPartyApiResponse;

    @Schema(description = "三方回调数据（JSON格式）", example = "{\"result\": \"success\", \"data\": {}}")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<AiProjectCreateReqVO> callbackData;

    @Schema(description = "回调时间")
    private LocalDateTime callbackTime;

    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "回调后创建的项目id列表")
    private List<Long> callbackAfterCreateProjectIds;
}
