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
@ApiModel("通用接口调用与回调日志表(合并版)分页查询 Request VO")
public class ApiInvokeLogPageReqVO extends PageParam {

        @ApiModelProperty("主键ID")
        private Long id;

        @ApiModelProperty("业务类型: 如  审批，首页抓取，用户权限同步等")
        private String bizType;

        @ApiModelProperty("业务单号: 订单号/申请单ID")
        private String bizId;

        @ApiModelProperty("业务补充标识、跟项目相关使用project 业务id使用项目id")
        private String bizTag;

        @ApiModelProperty("接口编码")
        private String apiCode;

        @ApiModelProperty("请求地址")
        private String requestUrl;

        @ApiModelProperty("请求方式")
        private String requestMethod;

        @ApiModelProperty("请求参数(JSON)")
        private String requestParams;

        @ApiModelProperty("调用模式: 0-同步, 1-异步回调")
        private Byte invokeMode;

        @ApiModelProperty("最终状态: 0-处理中/进行中, 1-成功, 2-失败")
        private Byte invokeStatus;

        @ApiModelProperty("失败原因")
        private String errorMsg;

        @ApiModelProperty("重试次数")
        private Integer retryCount;

        @ApiModelProperty("最后一次回调时间")
        private LocalDateTime callbackTime;

        @ApiModelProperty("回调处理状态: 0-未回调, 1-成功, 2-回调失败")
        private Byte callbackStatus;

        @ApiModelProperty("最后一次回调的原始数据(JSON)")
        private String callbackContent;

        @ApiModelProperty("最后一次回调的请求ID(用于幂等判断)")
        private String callbackRequestId;

}
