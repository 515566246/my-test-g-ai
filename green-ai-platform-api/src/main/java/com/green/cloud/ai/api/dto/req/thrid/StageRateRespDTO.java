package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;

/**
 * 阶段完成率响应 DTO (对应 data 内部字段)
 */
@Data
public class StageRateRespDTO {
    // 建设 (js)
    private Integer jsQb;
    private Integer jsQbSum;
    private Double jsQbLag;
    private Integer jsLz;
    private String jsfdzjrl;
    private String jsgfzjrl;
    private String jscxzjrl;
    private String jszhnyzjrl;
    private Double jszjrlSum;
    private Integer jszjrlLag;

    // 核准/备案 (hzba)
    private Integer hzbaQb;
    private Integer hzbaQbSum;
    private Double hzbajrlLag;
    private Integer hzbaLz;
    private String hzbafdzjrl;
    private String hzbagfzjrl;
    private String hzbacxzjrl;
    private String hzbazhnyzjrl;
    private Double hzbajrlSum;

    // 投资决策 (tzjc)
    private Integer tzjcQb;
    private Integer tzjcQbSum;
    private String tzjcfdzjrl;
    private String tzjcgfzjrl;
    private String tzjccxzjrl;
    private String tzjczhnyzjrl;
    private Double tzjcjrlSum;

    // 其他指标
    private String lsytcfhsnyxmdzjrlzb;
    private Double tzjhFinish;
    private Double tzjhPlan;
    private Double tzjhFinishRate;

    // 并网/投产 (bftr)
    private Double bftrPlan;
    private Double bftrFinish;
    private Double bftrFinishRate;

    // 专项收入 (zxsr)
    private Double zxsrPlan;
    private Double zxsrFinish;
    private Double zxsrFinishRate;
}