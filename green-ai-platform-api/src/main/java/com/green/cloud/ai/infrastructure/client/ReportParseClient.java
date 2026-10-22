package com.green.cloud.ai.infrastructure.client;

import com.green.cloud.ai.api.dto.req.report.ParseSubmitReqDTO;
import com.green.cloud.ai.infrastructure.configuration.ReportParseConfig;
import com.green.cloud.framework.common.util.json.JsonUtils;
import com.green.cloud.obs.FileManageApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 三方报告解析客户端
 * 接口地址、回调地址、鉴权均从 ReportParseConfig 读取；
 * 调用失败不抛异常，返回 null，由调用方更新 parse_status = FAILED。
 */
@Slf4j
@Component
public class ReportParseClient {

    @Resource
    private RestTemplate restTemplate;
    @Resource
    private FileManageApi fileManageApi;

    @Resource
    private ReportParseConfig reportParseConfig;

    /**
     * 提交解析任务
     *
     * @param req 提交参数
     * @return 三方解析任务ID；调用失败返回 null
     */
    public String submitParse(ParseSubmitReqDTO req) {
        String url = reportParseConfig.getUrl();
        if (url == null || url.isEmpty()) {
            log.error("[三方解析] 未配置解析接口地址 report.parse.url");
            return null;
        }
        try {
            //获取完整下载路径
            String tempUrl = fileManageApi.getObjectKeyTempUrlByBucket(reportParseConfig.getBucketName(),req.getFileUrl()).getCheckedData();
            log.info("[三方解析] 临时可研下载路径 reportId={}, tempUrl={}", req.getReportId(), tempUrl);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-App-Key", reportParseConfig.getAppKey());
            headers.set("X-App-Secret", reportParseConfig.getAppSecret());
            Map<String, Object> body = new HashMap<>();
            body.put("bizId", req.getReportId());
            body.put("reportType", req.getReportType());
            body.put("fileUrl", tempUrl);
            body.put("fileName", req.getFileName());
            body.put("callbackUrl", req.getCallbackUrl());
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            log.info("[三方解析] 提交解析任务, url={}, reportId={}, reportType={}", url, req.getReportId(), req.getReportType());
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                log.error("[三方解析] 提交失败, status={}, body={}", response.getStatusCodeValue(), response.getBody());
                return null;
            }
            Map<String, Object> respMap = JsonUtils.parseObject(response.getBody(), Map.class);
            Object taskId = respMap != null ? respMap.get("taskId") : null;
            log.info("[三方解析] 提交成功, reportId={}, taskId={}", req.getReportId(), taskId);
            return taskId != null ? String.valueOf(taskId) : null;
        } catch (Exception e) {
            log.error("[三方解析] 提交异常, reportId={}", req.getReportId(), e);
            return null;
        }
    }
}
