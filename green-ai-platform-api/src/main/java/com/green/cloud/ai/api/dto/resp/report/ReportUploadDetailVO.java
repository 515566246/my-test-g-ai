package com.green.cloud.ai.api.dto.resp.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 报告上传解析详情 VO
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportUploadDetailVO {

    private String parseResultJson;

    private Object parsedDataJson;

    private List<CommonReportParamVO.ParamItemVO> paramList;

    private String parseStatus;

    private LocalDateTime parseTime;

    private String parseErrorMsg;

    private String fileUrl;

    private String fileName;

    private String remark;
}
