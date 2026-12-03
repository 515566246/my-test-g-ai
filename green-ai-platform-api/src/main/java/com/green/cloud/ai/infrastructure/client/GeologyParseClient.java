package com.green.cloud.ai.infrastructure.client;

import com.green.cloud.ai.infrastructure.configuration.GeologyParseConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Resource;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 地勘报告解析服务客户端
 * <p>
 * 接口: POST {url}/parse，请求体为 JSON：{"file":下载链接, "project_id":项目ID, "geology_id":地质数据ID}
 * 服务端下载文件并解析，2xx 视为受理成功。
 */
@Slf4j
@Component
public class GeologyParseClient {

    /** 解析为同步执行，读超时给足余量 */
    private static final int CONNECT_TIMEOUT = 5000;
    private static final int READ_TIMEOUT = 300000;

    private final RestTemplate restTemplate;

    @Resource
    private GeologyParseConfig geologyParseConfig;

    public GeologyParseClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT);
        factory.setReadTimeout(READ_TIMEOUT);
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * 提交地勘报告解析
     *
     * @param fileUrl   文件的 HTTP/HTTPS 下载链接
     * @param projectId 业务系统项目ID，可为空
     * @param geologyId 业务系统地质数据ID
     * @return true 表示服务受理成功
     */
    public boolean submitParse(String fileUrl, Long projectId, Long geologyId) {
        String baseUrl = geologyParseConfig.getUrl();
        if (baseUrl == null || baseUrl.isEmpty()) {
            log.error("[地勘解析] 未配置解析服务地址 geology.parse.url");
            return false;
        }
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/parse")
                .toUriString();
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("file", fileUrl);
            body.put("project_id", projectId);
            body.put("geology_id", geologyId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            log.info("[地勘解析] 提交解析任务, url={}, body={}", url, body);
            ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(body, headers), String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("[地勘解析] 提交失败, status={}, body={}", response.getStatusCodeValue(), response.getBody());
                return false;
            }
            log.info("[地勘解析] 提交成功, geologyId={}, resp={}", geologyId, response.getBody());
            return true;
        } catch (Exception e) {
            log.error("[地勘解析] 提交异常, geologyId={}", geologyId, e);
            return false;
        }
    }
}
