package com.green.cloud.ai.service.postReport.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 第四步中尺度文件生成结果（每台风机一条）。
 * <p>只做内存传递与日志留痕，暂不落表。
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReportMesoscaleFile {

    private Long postReviewId;
    private String deviceCode;
    /** 请求点位数量 */
    private Integer reqPointCount;
    /** 请求风机点位 */
    private Double reqLongitude;
    private Double reqLatitude;
    /** 返回的中尺度点位 */
    private Double mesoLongitude;
    private Double mesoLatitude;
    private String objectKey;
    private String publicObjectKey;
    private Integer type;
    private String reqPointsJson;
}