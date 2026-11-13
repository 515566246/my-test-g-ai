package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 前端创建工作任务入参 DTO
 */
@Data
public class TaskCreateReqDTO {

    //更新时使用
    private String id;
    
    // 基础信息
    @NotBlank(message = "任务牵头部门不能为空")
    private String huiyizhuchidanwei; // 任务牵头部门
    @NotBlank(message = "任务来源不能为空")
    private String renwulaiyuan;      // 任务来源
    @NotBlank(message = "任务名称不能为空")
    private String renwumingcheng;    // 任务名称
    @NotBlank(message = "任务内容不能为空")
    private String renwuneirong;      // 任务内容
    @NotBlank(message = "发起时间不能为空")
    private String faqishijian;       // 发起时间 (yyyy-MM-dd HH:mm:ss)
    @NotBlank(message = "要求反馈时间不能为空")
    private String yaoqiufankuishijian;

    // 指派部门信息
    @NotBlank(message = "落实单位不能为空")
    private String luoshidanwei;      // 落实单位 (截图示例为下拉框)
    @NotBlank(message = "落实部门不能为空")
    private String luoshibumen;       // 落实部门
    @NotBlank(message = "部门主任不能为空")
    private String bumenzhuren;       // 部门主任
    
    // 延期申请 (图示例为 是/否 单选框)
    private String shenqingyanqi;     // 0: 否, 1: 是

    // 落实情况 (图中的子表，若前端直接传数组)
    private List<LuoshiQingkuang> luoshiqingkuang;

    @Data
    public static class LuoshiQingkuang {
        private String tempId;
    }

    private String preChooseWay;

    @NotBlank(message = "编号不能为空")
    private String bianhao;
}