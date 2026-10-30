package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 通用接口调用与回调日志表(合并版)
 * </p>
 *
 * @author xq
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("api_invoke_log")
@Schema(name = "ApiInvokeLog", description = "接口调用日志实体")
public class ApiInvokeLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "业务类型: 如  审批，首页抓取，用户权限同步等", example = "审批")
    private String bizType;

    @Schema(description = "业务单号: 订单号/申请单ID", example = "ORD-20240101-001")
    private String bizId;

    @Schema(description = "业务补充标识、跟项目相关使用project 业务id使用项目id", example = "PRJ-20240101-001")
    private String bizTag;

    @Schema(description = "接口编码", example = "api_project_approval")
    private String apiCode;

    @Schema(description = "请求地址", example = "https://api.example.com/approve")
    private String requestUrl;

    @Schema(description = "请求方式", example = "POST")
    private String requestMethod;

    @Schema(description = "请求参数(JSON)", example = "{\"projectId\": \"PRJ-20240101-001\", \"status\": \"approved\"}")
    private String requestParams;

    @Schema(description = "调用模式: 0-同步, 1-异步回调", example = "1")
    private Byte invokeMode;

    @Schema(description = "最终状态: 0-处理中/进行中, 1-成功, 2-失败", example = "1")
    private Byte invokeStatus;

    @Schema(description = "失败原因", example = "第三方接口超时")
    private String errorMsg;

    @Schema(description = "重试次数", example = "2")
    private Integer retryCount;

    @Schema(description = "最后一次回调时间")
    private LocalDateTime callbackTime;

    @Schema(description = "回调处理状态: 0-未回调, 1-成功, 2-回调失败", example = "1")
    private Byte callbackStatus;

    @Schema(description = "最后一次回调的原始数据(JSON)", example = "{\"result\": \"success\", \"data\": {}}")
    private String callbackContent;

    @Schema(description = "最后一次回调的请求ID(用于幂等判断)", example = "req_123456")
    private String callbackRequestId;
}
