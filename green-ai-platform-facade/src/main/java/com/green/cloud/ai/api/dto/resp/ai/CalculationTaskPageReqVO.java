package com.green.cloud.ai.api.dto.resp.ai;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@ApiModel("分页查询 Request VO")
public class CalculationTaskPageReqVO extends PageParam {

        @ApiModelProperty("主键ID")
        private Long id;

        @ApiModelProperty("任务编号")
        private String taskId;

        @ApiModelProperty("计算区域")
        private String calculationAreaCode;

        @ApiModelProperty("计算状态")
        private String calculationStatus;

        @ApiModelProperty("发起时间")
        private LocalDateTime startTime;

        @ApiModelProperty("计算结束时间")
        private LocalDateTime endTime;

        @ApiModelProperty("任务调用的配置表完整内容JSON")
        private Object configContent;

        @ApiModelProperty("调用第三方的接口地址")
        private String thirdPartyApiUrl;

        @ApiModelProperty("失败原因")
        private String failureReason;

        @ApiModelProperty("发送请求参数（JSON格式）")
        private Object requestParams;

    @Schema(description = "调用接口后响应", example = "{\"code\":200,\"data\":\"TASK-20260708-002\",\"msg\":\"\"}\n")
        private String thirdPartyApiResponse;

        @ApiModelProperty("三方回调数据（JSON格式）")
        private Object callbackData;

        @ApiModelProperty("回调时间")
        private LocalDateTime callbackTime;

}
