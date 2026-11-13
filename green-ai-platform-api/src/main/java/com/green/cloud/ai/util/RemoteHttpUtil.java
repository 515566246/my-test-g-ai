package com.green.cloud.ai.util;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * 通用 HTTP 远程调用工具类，供调用三方接口使用
 *
 * @author system
 */
@Slf4j
public class RemoteHttpUtil {

    private static final int DEFAULT_CONNECT_TIMEOUT = 5000;
    private static final int DEFAULT_READ_TIMEOUT = 10000;

    private static final RestTemplate REST_TEMPLATE = createRestTemplate(DEFAULT_CONNECT_TIMEOUT, DEFAULT_READ_TIMEOUT);

    private RemoteHttpUtil() {
    }

    /**
     * 创建自定义超时的 RestTemplate
     */
    private static RestTemplate createRestTemplate(int connectTimeout, int readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        return new RestTemplate(factory);
    }

    /**
     * 获取指定超时配置的 RestTemplate 实例
     *
     * @param connectTimeout 连接超时（毫秒）
     * @param readTimeout    读取超时（毫秒）
     * @return RestTemplate 实例
     */
    public static RestTemplate getRestTemplate(int connectTimeout, int readTimeout) {
        return createRestTemplate(connectTimeout, readTimeout);
    }

    // ======================== GET 请求 ========================

    /**
     * 发送 GET 请求
     *
     * @param url 请求地址
     * @return 响应体字符串
     */
    public static String doGet(String url) {
        return doGet(url, null, null);
    }

    /**
     * 发送 GET 请求（带查询参数）
     *
     * @param url    请求地址
     * @param params 查询参数
     * @return 响应体字符串
     */
    public static String doGet(String url, Map<String, Object> params) {
        return doGet(url, params, null);
    }

    /**
     * 发送 GET 请求（带查询参数和请求头）
     *
     * @param url     请求地址
     * @param params  查询参数
     * @param headers 请求头
     * @return 响应体字符串
     */
    public static String doGet(String url, Map<String, Object> params, Map<String, String> headers) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
            if (params != null && !params.isEmpty()) {
                params.forEach(builder::queryParam);
            }
            String requestUrl = builder.toUriString();

            HttpHeaders httpHeaders = buildHeaders(headers);
            HttpEntity<Void> entity = new HttpEntity<>(httpHeaders);

            long startTime = System.currentTimeMillis();
            ResponseEntity<String> response = REST_TEMPLATE.exchange(requestUrl, HttpMethod.GET, entity, String.class);
            long cost = System.currentTimeMillis() - startTime;

            String body = response.getBody();
            log.info("GET请求成功: url={}, cost={}ms, status={}", requestUrl, cost, response.getStatusCodeValue());
            log.debug("GET请求响应: {}", body);
            return body;
        } catch (Exception e) {
            log.error("GET请求失败: url={}, error={}", url, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 发送 GET 请求并反序列化为指定类型
     *
     * @param url      请求地址
     * @param params   查询参数
     * @param headers  请求头
     * @param respType 响应类型
     * @return 反序列化后的对象
     */
    public static <T> T doGet(String url, Map<String, Object> params, Map<String, String> headers, Class<T> respType) {
        String body = doGet(url, params, headers);
        if (body == null) {
            return null;
        }
        try {
            return JSONUtil.toBean(body, respType);
        } catch (Exception e) {
            log.error("GET响应反序列化失败: url={}, respType={}, body={}, error={}", url, respType.getName(), body, e.getMessage(), e);
            return null;
        }
    }

    // ======================== POST JSON 请求 ========================

    /**
     * 发送 POST JSON 请求
     *
     * @param url 请求地址
     * @param json 请求体JSON字符串
     * @return 响应体字符串
     */
    public static String doPostJson(String url, String json) {
        return doPostJson(url, json, null);
    }

    /**
     * 发送 POST JSON 请求（带请求头）
     *
     * @param url     请求地址
     * @param json    请求体JSON字符串
     * @param headers 请求头
     * @return 响应体字符串
     */
    public static String doPostJson(String url, String json, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = buildHeaders(headers);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(json, httpHeaders);

            long startTime = System.currentTimeMillis();
            ResponseEntity<String> response = REST_TEMPLATE.postForEntity(url, entity, String.class);
            long cost = System.currentTimeMillis() - startTime;

            String body = response.getBody();
            log.info("POST JSON请求成功: url={}, cost={}ms, status={}", url, cost, response.getStatusCodeValue());
            log.debug("POST JSON请求参数: {}, 响应: {}", json, body);
            return body;
        } catch (Exception e) {
            log.error("POST JSON请求失败: url={}, body={}, error={}", url, json, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 发送 POST JSON 请求（对象自动序列化为JSON）
     *
     * @param url      请求地址
     * @param requestBody 请求体对象
     * @param headers  请求头
     * @return 响应体字符串
     */
    public static String doPostJson(String url, Object requestBody, Map<String, String> headers) {
        String json = (requestBody instanceof String) ? (String) requestBody : JSONUtil.toJsonStr(requestBody);
        return doPostJson(url, json, headers);
    }

    /**
     * 发送 POST JSON 请求并反序列化为指定类型
     *
     * @param url      请求地址
     * @param json     请求体JSON字符串
     * @param headers  请求头
     * @param respType 响应类型
     * @return 反序列化后的对象
     */
    public static <T> T doPostJson(String url, String json, Map<String, String> headers, Class<T> respType) {
        String body = doPostJson(url, json, headers);
        if (body == null) {
            return null;
        }
        try {
            return JSONUtil.toBean(body, respType);
        } catch (Exception e) {
            log.error("POST JSON响应反序列化失败: url={}, respType={}, body={}, error={}", url, respType.getName(), body, e.getMessage(), e);
            return null;
        }
    }

    // ======================== POST Form 请求 ========================

    /**
     * 发送 POST 表单请求
     *
     * @param url    请求地址
     * @param params 表单参数
     * @param headers 请求头
     * @return 响应体字符串
     */
    public static String doPostForm(String url, Map<String, String> params, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = buildHeaders(headers);
            httpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            if (params != null) {
                params.forEach(formData::add);
            }
            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, httpHeaders);

            long startTime = System.currentTimeMillis();
            ResponseEntity<String> response = REST_TEMPLATE.postForEntity(url, entity, String.class);
            long cost = System.currentTimeMillis() - startTime;

            String body = response.getBody();
            log.info("POST Form请求成功: url={}, cost={}ms, status={}", url, cost, response.getStatusCodeValue());
            log.debug("POST Form响应: {}", body);
            return body;
        } catch (Exception e) {
            log.error("POST Form请求失败: url={}, params={}, error={}", url, params, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 发送 POST 表单请求并反序列化为指定类型
     *
     * @param url      请求地址
     * @param params   表单参数
     * @param headers  请求头
     * @param respType 响应类型
     * @return 反序列化后的对象
     */
    public static <T> T doPostForm(String url, Map<String, String> params, Map<String, String> headers, Class<T> respType) {
        String body = doPostForm(url, params, headers);
        if (body == null) {
            return null;
        }
        try {
            return JSONUtil.toBean(body, respType);
        } catch (Exception e) {
            log.error("POST Form响应反序列化失败: url={}, respType={}, body={}, error={}", url, respType.getName(), body, e.getMessage(), e);
            return null;
        }
    }

    // ======================== PUT 请求 ========================

    /**
     * 发送 PUT JSON 请求
     *
     * @param url     请求地址
     * @param json    请求体JSON字符串
     * @param headers 请求头
     * @return 响应体字符串
     */
    public static String doPutJson(String url, String json, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = buildHeaders(headers);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(json, httpHeaders);

            long startTime = System.currentTimeMillis();
            ResponseEntity<String> response = REST_TEMPLATE.exchange(url, HttpMethod.PUT, entity, String.class);
            long cost = System.currentTimeMillis() - startTime;

            String body = response.getBody();
            log.info("PUT请求成功: url={}, cost={}ms, status={}", url, cost, response.getStatusCodeValue());
            log.debug("PUT请求参数: {}, 响应: {}", json, body);
            return body;
        } catch (Exception e) {
            log.error("PUT请求失败: url={}, body={}, error={}", url, json, e.getMessage(), e);
            return null;
        }
    }

    // ======================== DELETE 请求 ========================

    /**
     * 发送 DELETE 请求
     *
     * @param url     请求地址
     * @param headers 请求头
     * @return 响应体字符串
     */
    public static String doDelete(String url, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = buildHeaders(headers);
            HttpEntity<Void> entity = new HttpEntity<>(httpHeaders);

            long startTime = System.currentTimeMillis();
            ResponseEntity<String> response = REST_TEMPLATE.exchange(url, HttpMethod.DELETE, entity, String.class);
            long cost = System.currentTimeMillis() - startTime;

            String body = response.getBody();
            log.info("DELETE请求成功: url={}, cost={}ms, status={}", url, cost, response.getStatusCodeValue());
            return body;
        } catch (Exception e) {
            log.error("DELETE请求失败: url={}, error={}", url, e.getMessage(), e);
            return null;
        }
    }

    // ======================== 通用请求 ========================

    /**
     * 通用 HTTP 请求方法
     *
     * @param url     请求地址
     * @param method  请求方法 (GET/POST/PUT/DELETE)
     * @param body    请求体（GET/DELETE时可为null）
     * @param headers 请求头
     * @return 响应体字符串
     */
    public static String execute(String url, HttpMethod method, String body, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = buildHeaders(headers);
            HttpEntity<String> entity = new HttpEntity<>(body, httpHeaders);

            long startTime = System.currentTimeMillis();
            ResponseEntity<String> response = REST_TEMPLATE.exchange(url, method, entity, String.class);
            long cost = System.currentTimeMillis() - startTime;

            String responseBody = response.getBody();
            log.info("HTTP {} 请求成功: url={}, cost={}ms, status={}", method, url, cost, response.getStatusCodeValue());
            log.debug("HTTP {} 响应: {}", method, responseBody);
            return responseBody;
        } catch (Exception e) {
            log.error("HTTP {} 请求失败: url={}, error={}", method, url, e.getMessage(), e);
            return null;
        }
    }

    // ======================== 私有方法 ========================

    private static HttpHeaders buildHeaders(Map<String, String> headers) {
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null && !headers.isEmpty()) {
            headers.forEach(httpHeaders::set);
        }
        return httpHeaders;
    }

    public static void main(String[] args) {

        // ========== 1. 最简单：GET 请求，无参数无 header ==========
        String result1 = RemoteHttpUtil.doGet("https://api.example.com/status");

        // ========== 2. GET 请求 + 查询参数 ==========
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("size", 20);
        params.put("keyword", "北京");
        String result2 = RemoteHttpUtil.doGet("https://api.example.com/list", params);

        // ========== 3. GET 请求 + 查询参数 + Headers ==========
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer eyJhbGciOiJIUzI1NiJ9.xxx");
        headers.put("X-Request-Id", "uuid-123456");

        String result3 = RemoteHttpUtil.doGet("https://api.example.com/list", params, headers);

        // ========== 4. POST JSON 请求（传 JSON 字符串） ==========
        Map<String, String> jsonHeaders = new HashMap<>();
        jsonHeaders.put("Authorization", "Bearer your-token");
        jsonHeaders.put("Content-Type", "application/json");

        String jsonBody = "{\"name\":\"张三\",\"age\":25}";
        String result4 = RemoteHttpUtil.doPostJson("https://api.example.com/create", jsonBody, jsonHeaders);

        // ========== 5. POST JSON 请求（传对象，自动序列化） ==========
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("companyName", "绿云科技");
        requestBody.put("creditCode", "91110000MA001");

        String result5 = RemoteHttpUtil.doPostJson("https://api.example.com/company", requestBody, jsonHeaders);

        // ========== 6. POST 并反序列化为指定类型 ==========
        MyApiResponse resp = RemoteHttpUtil.doPostJson(
                "https://api.example.com/query",
                jsonBody,
                jsonHeaders,
                MyApiResponse.class   // 自动将返回 JSON 转为对象
        );

        // ========== 7. POST 表单请求 ==========
        Map<String, String> formParams = new HashMap<>();
        formParams.put("username", "admin");
        formParams.put("password", "123456");

        Map<String, String> formHeaders = new HashMap<>();
        formHeaders.put("X-App-Key", "your-app-key");

        String result7 = RemoteHttpUtil.doPostForm("https://api.example.com/login", formParams, formHeaders);

        // ========== 8. PUT 请求 ==========
        String result8 = RemoteHttpUtil.doPutJson("https://api.example.com/update/1", jsonBody, jsonHeaders);

        // ========== 9. DELETE 请求 ==========
        Map<String, String> delHeaders = new HashMap<>();
        delHeaders.put("Authorization", "Bearer your-token");
        String result9 = RemoteHttpUtil.doDelete("https://api.example.com/delete/1", delHeaders);

        // ========== 10. 通用方法：灵活指定 HTTP Method ==========
        String result10 = RemoteHttpUtil.execute(
                "https://api.example.com/any",
                HttpMethod.POST,
                jsonBody,
                jsonHeaders
        );
    }


    // 示例响应对象
    static class MyApiResponse {
        private Integer code;
        private String msg;
        private Object data;
        // getter/setter 省略，实际用 @Data
    }

}