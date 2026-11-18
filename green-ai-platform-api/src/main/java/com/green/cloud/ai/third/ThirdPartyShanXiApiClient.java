package com.green.cloud.ai.third;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.req.thrid.*;
import com.green.cloud.ai.util.RemoteHttpUtil;
import com.green.cloud.framework.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 三方接口统一调用入口。
 * 所有对外部系统的 HTTP 调用、返回体解析都收敛在这里，业务类直接注入使用。
 */
@Slf4j
@Component
public class ThirdPartyShanXiApiClient {

    /** 三方通用成功码 */
    private static final String SUCCESS_CODE = "0000";

    @Resource
    private ThirdPartyProperties thirdPartyProperties;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final String TOKEN_CACHE_KEY = "third:party:login:token";
    private static final long TOKEN_CACHE_HOURS = 3L;



    /**
     * 获取三方登录 token,优先读 Redis 缓存
     */
    private String getLoginToken() {
        String cached = redisTemplate.opsForValue().get(TOKEN_CACHE_KEY);
        if (StringUtils.isNotBlank(cached)) {
            return cached;
        }
        // 未命中,登录并写缓存
        String token = login();
        redisTemplate.opsForValue().set(TOKEN_CACHE_KEY, token, TOKEN_CACHE_HOURS, TimeUnit.HOURS);
        log.info("三方 token 已写入 Redis 缓存, key={}", TOKEN_CACHE_KEY);
        return token;
    }



    /**
     * 三方登录，获取并缓存 token
     * POST，body: {account, password(MD5), captcha}
     *
     * @return token
     */
    public String login() {
        String url = thirdPartyProperties.getLogin().getUrl();
        Long userId = thirdPartyProperties.getUserId();
        JSONObject body = new JSONObject();
        body.set("account", userId);
        body.set("password", MD5.create().digestHex(userId+""));
        body.set("captcha", StringUtils.defaultString(userId+""));

        String resp = RemoteHttpUtil.doPostJson(url, body.toString());
        log.info("三方登录接口, url={}, resp={}", url, resp);

        JSONObject data = checkAndGet(resp);
        String tokenName = data.getStr("tokenName");
        String tokenValue = data.getStr("tokenValue");

        if (StringUtils.isBlank(tokenName) || StringUtils.isBlank(tokenValue)) {
            throw new ServiceException(500, "三方登录失败：未获取到 token");
        }

        String token = tokenName + "=" + tokenValue;
        log.info("三方登录成功，token={}", token);
        return token;
    }

    /**
     * 构造带三方登录 Cookie 的请求头
     */
    private Map<String, String> buildAuthHeaders() {
        String token = getLoginToken();
        String[] parts = token.split("=", 2);
        String key = parts[0];
        String value = parts.length > 1 ? parts[1] : "";

        Map<String, String> headers = new HashMap<>();
        headers.put("cookie", token);
        headers.put(key, value);
        headers.put("fromPage", "/");
        return headers;
    }




    /**
     * 校验返回码并取出 data 节点
     */
    private JSONObject checkAndGet(String resp) {
        if (StringUtils.isBlank(resp)) {
            throw new ServiceException(500, "调用三方接口失败：返回为空");
        }
        JSONObject json = JSONUtil.parseObj(resp);
        String code = json.getStr("code");
        if (!SUCCESS_CODE.equals(code)) {
            throw new ServiceException(500, "调用三方接口失败：" + json.getStr("msg"));
        }
        JSONObject data = json.getJSONObject("data");
        if (data == null) {
            throw new ServiceException(500, "三方返回数据为空");
        }
        return data;
    }

    /**
     * 兼容不同外层包装解析三方返回的字符串数据
     */
    private String parseStringData(String resp) {
        if (resp == null || resp.trim().isEmpty()) {
            return null;
        }

        // 1. 如果是纯字符串，直接返回（兼容有些极简接口）
        if (!JSONUtil.isTypeJSONObject(resp) && !JSONUtil.isTypeJSONArray(resp)) {
            return resp.replace("\"", ""); // 去掉可能存在的多余引号
        }

        try {
            // 2. 如果是 JSON 对象
            if (JSONUtil.isTypeJSONObject(resp)) {
                JSONObject json = JSONUtil.parseObj(resp);

                // 校验业务状态（兼容 success / code）
                Boolean success = json.getBool("success");
                String code = json.getStr("code");

                // 只要配置了 success=false 或者 code 不是成功标识，就认为失败
                if (success != null && !success) {
                    log.warn("三方接口返回失败: code={}, msg={}", code, json.getStr("msg"));
                    return null;
                }
                if (code != null && !"0000".equals(code) && !"0".equals(code) && !"200".equals(code)) {
                    log.warn("三方接口返回失败: code={}, msg={}", code, json.getStr("msg"));
                    return null;
                }

                // 提取 data 字段
                return json.getStr("data");
            }

            // 3. 如果是 JSON 数组
            if (JSONUtil.isTypeJSONArray(resp)) {
                JSONArray array = JSONUtil.parseArray(resp);
                if (!array.isEmpty()) {
                    // 尝试获取第一项的 data 或直接取值
                    Object first = array.get(0);
                    if (first instanceof JSONObject) {
                        return ((JSONObject) first).getStr("data");
                    }
                    return first.toString();
                }
            }
        } catch (Exception e) {
            log.error("解析三方返回数据异常: resp={}", resp, e);
        }

        return null;
    }

    /**
     * 获取最大编号
     */
    public String getMaxCode() {
        MaxCodeQueryDTO dto = new MaxCodeQueryDTO();
        String currentPrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM-"));
        dto.setEigenList(Arrays.asList(currentPrefix, ""));
        dto.setFieldName("bianhao");
        dto.setTbId("1998673793094635521");

        String json = JSONUtil.toJsonStr(dto);

        Map<String, String> headers = buildAuthHeaders();
        String url = thirdPartyProperties.getDept().getMaxCodeUrl();
        String resp = RemoteHttpUtil.doPutJson(url,json,headers);
        log.info("调用获取最大编号接口, url={}, resp={}", url, resp);
        if (StringUtils.isBlank(resp)) {
            throw new ServiceException(500, "获取最大编号失败：接口返回为空");
        }
        return parseStringData(resp);
    }

    public Integer getPowerPictureList(PowerPictureQueryDTO powerDTO) {
        Map<String, String> headers = buildAuthHeaders();
        String url = thirdPartyProperties.getUser().getTotalUrlOne();
        String resp = RemoteHttpUtil.doPostJson(url, JSONUtil.toJsonStr(powerDTO), headers);
        log.info("调用三方totalOne列表接口, url={}, resp={}", url, resp);
        if (StringUtils.isBlank(resp)) {
            throw new ServiceException(500, "获取三方部门失败：接口返回为空");
        }
        JSONObject jsonObject = JSONUtil.parseObj(resp);
        String code = jsonObject.getStr("code");
        if (!"0000".equals(code)) {
            throw new ServiceException(500, "获取三方部门失败：" + jsonObject.getStr("msg"));
        }

        JSONObject data = jsonObject.getJSONObject("data");
        if (data == null) {
            return 0;
        }
        Integer total = data.getInt("total");
        log.info("三方totalOne列表接口 total={}", total);

        return total;
    }


    public Integer getPowerWorkFlowList(PowerWorkFlowQueryDTO powerDTO) {
        Map<String, String> headers = buildAuthHeaders();
        String url = thirdPartyProperties.getUser().getTotalUrlTwo();
        String resp = RemoteHttpUtil.doPutJson(url, JSONUtil.toJsonStr(powerDTO), headers);
        log.info("调用三方totalTwo列表接口, url={}, resp={}", url, resp);
        if (StringUtils.isBlank(resp)) {
            throw new ServiceException(500, "获取三方部门失败：接口返回为空");
        }
        JSONObject jsonObject = JSONUtil.parseObj(resp);

        // 业务成功判断：code == "0000" 且 success == true（两者都校验更稳）
        String code = jsonObject.getStr("code");
        Boolean success = jsonObject.getBool("success");
        if (!"0000".equals(code) || Boolean.FALSE.equals(success)) {
            throw new ServiceException(500, "获取三方部门失败：" + jsonObject.getStr("msg"));
        }

        JSONObject data = jsonObject.getJSONObject("data");
        if (data == null) {
            return 0;
        }
        Integer total = data.getInt("total");
        log.info("三方totalTwo列表接口 total={}", total);
        return total;
    }


    /**
     * 获取投资计划数据
     *
     * @param type         路径参数 (示例中为 2 汇总  1明细)
     * @param targetYear 查询参数 (示例中为 2026)
     * @return 解析后的对象
     */
    public InvestmentPlanRespDTO getInvestmentPlan(Integer type, String targetYear) {
        // 1. 拼接 URL (包含路径参数)
        String url = "http://172.17.17.155:10207" + "/LSPrePlan/getInvestmentPlan/" + type;

        // 2. 构建 Query 参数
        Map<String, Object> params = new HashMap<>();
        if(targetYear != null){
            params.put("targetYear", targetYear);
        }

        // 3. 构建 Headers
        Map<String, String> headers = buildAuthHeaders();

        log.info("调用获取投资计划接口, url={}, params={}", url, params);

        // 4. 发起 GET 请求，并直接反序列化为指定的 DTO 类型
        InvestmentPlanRespDTO respDTO = RemoteHttpUtil.doGet(
                url,
                params,
                headers,
                InvestmentPlanRespDTO.class
        );

        if (respDTO == null) {
            throw new RuntimeException("获取投资计划失败：接口返回为空或解析异常");
        }

        return respDTO;
    }


    /**
     * 获取阶段完成率
     *
     * @param targetYear 目标年份 (例如: 2026)
     * @return 阶段完成率业务数据
     */
    public StageRateRespDTO getStageRate(String targetYear) {
        // 1. 拼接 URL (无路径参数)
        String url = "http://172.17.17.155:10207" + "/LSPrePlan/getStageRate";

        // 2. 构建 Query 参数
        Map<String, Object> params = new HashMap<>();
        if (StringUtils.isNotBlank(targetYear)) {
            params.put("targetYear", targetYear);
        }

        // 3. 构建 Headers
        Map<String, String> headers = buildAuthHeaders();

        log.info("调用获取阶段完成率接口, url={}, params={}", url, params);

        // 4. 发起 GET 请求，先获取完整响应的字符串
        String respStr = RemoteHttpUtil.doGet(url, params, headers);

        if (StringUtils.isBlank(respStr)) {
            throw new RuntimeException("获取阶段完成率失败：接口返回为空");
        }

        // 5. 解析外层包装 (code, msg, data)
        try {
            JSONObject jsonObject = JSONUtil.parseObj(respStr);
            String code = jsonObject.getStr("code");

            // 判断是否成功 (根据返回示例 code 为 "0000")
            if (!"0000".equals(code)) {
                String msg = jsonObject.getStr("msg");
                throw new RuntimeException("获取阶段完成率失败：" + msg);
            }

            // 获取 data 节点并转换为业务 DTO
            JSONObject dataObj = jsonObject.getJSONObject("data");
            if (dataObj == null) {
                return null;
            }
            return JSONUtil.toBean(dataObj, StageRateRespDTO.class);

        } catch (Exception e) {
            log.error("解析阶段完成率响应异常, resp={}", respStr, e);
            throw new RuntimeException("解析阶段完成率响应异常", e);
        }
    }



    /**
     * 获取 BI 配置固定信息
     *
     * @return 配置业务数据
     */
    public BiConfigInfoRespDTO getBiConfigInfo() {

        // 1. 构建固定的请求体 JSON 字符串
        String requestJson = "{\n" +
                "    \"biRequests\": [\n" +
                "        {\n" +
                "            \"biCode\": \"prePlan\",\n" +
                "            \"funces\": [\n" +
                "                {\n" +
                "                    \"funcCode\": \"capacityCount\",\n" +
                "                    \"params\": {}\n" +
                "                }\n" +
                "            ]\n" +
                "        },\n" +
                "        {\n" +
                "            \"biCode\": \"projectBuild\",\n" +
                "            \"funces\": [\n" +
                "                {\n" +
                "                    \"funcCode\": \"ytcrlxxcx\"\n" +
                "                }\n" +
                "            ]\n" +
                "        },\n" +
                "        {\n" +
                "            \"biCode\": \"prePlan\",\n" +
                "            \"funces\": [\n" +
                "                {\n" +
                "                    \"funcCode\": \"sswzb\"\n" +
                "                }\n" +
                "            ]\n" +
                "        }\n" +
                "    ]\n" +
                "}";

        // 2. 构建 Headers (注意你的 URL 是 https，如果对应环境证书过期或为自签证书，可能需要忽略 SSL)
        Map<String, String> headers = buildAuthHeaders();
        String  configUrl= "https://172.17.17.155:85/api/effort-power-picture/bi_config/getInfo";
        log.info("调用获取BI配置信息接口, url={}, body={}", configUrl, requestJson);

        // 3. 发起 POST JSON 请求
        String respStr = RemoteHttpUtil.doPostJson(configUrl, requestJson, headers);

        if (StringUtils.isBlank(respStr)) {
            throw new RuntimeException("获取BI配置信息失败：接口返回为空");
        }

        // 4. 解析外层包装
        try {
            JSONObject jsonObject = JSONUtil.parseObj(respStr);
            String code = jsonObject.getStr("code");

            if (!"0000".equals(code)) {
                String msg = jsonObject.getStr("msg");
                throw new RuntimeException("获取BI配置信息失败：" + msg);
            }

            JSONObject dataObj = jsonObject.getJSONObject("data");
            if (dataObj == null) {
                return null;
            }

            // 将 data 转为 DTO (利用 @JsonProperty 处理下划线字段)
            return JSONUtil.toBean(dataObj, BiConfigInfoRespDTO.class);

        } catch (Exception e) {
            log.error("解析BI配置信息响应异常, resp={}", respStr, e);
            throw new RuntimeException("解析BI配置信息响应异常", e);
        }
    }



    /**
     * 分页查询新闻政策文件
     *
     * @param queryDTO 前端传入的分页参数
     * @return 分页结果
     */
    public PageRespDTO<NewsPolicyRecordDTO> pageNewsPolicies(PageQueryDTO queryDTO) {
        String url = "http://172.17.17.155:8000/api/platform-lc-engine/lc_data/page/1833068354899144705";

        // 1. 构建第三方需要的完整请求体 JSON
        String requestJson = buildRequestJson(queryDTO);

        // 2. 构建 Headers
        Map<String, String> headers = buildAuthHeaders();

        log.info("调用新闻政策文件分页查询接口, url={}, body={}", url, requestJson);

        // 3. 发起 PUT 请求
        String respStr = RemoteHttpUtil.doPutJson(url, requestJson, headers);

        if (StringUtils.isBlank(respStr)) {
            throw new RuntimeException("分页查询新闻政策文件失败：接口返回为空");
        }

        // 4. 解析外层包装 (code, msg, data)
        try {
            JSONObject jsonObject = JSONUtil.parseObj(respStr);
            String code = jsonObject.getStr("code");

            if (!"0000".equals(code)) {
                String msg = jsonObject.getStr("msg");
                throw new RuntimeException("分页查询新闻政策文件失败：" + msg);
            }

            JSONObject dataObj = jsonObject.getJSONObject("data");
            if (dataObj == null) {
                return new PageRespDTO<>(); // 返回空分页对象
            }

            // ================= 核心推荐修改部分 =================
            // 使用 Hutool 的 TypeReference 完美解决泛型嵌套反序列化的问题
            PageRespDTO<NewsPolicyRecordDTO> pageResp = JSONUtil.toBean(
                    dataObj,
                    new TypeReference<PageRespDTO<NewsPolicyRecordDTO>>() {},
                    false
            );

            // 为了防止 Hutool 在部分版本下内部泛型依然被解析为 JSONObject，
            // 额外做一层保险：手动提取 records 数组并转为 List<实体>
            JSONArray recordsArray = dataObj.getJSONArray("records");
            if (recordsArray != null) {
                pageResp.setRecords(recordsArray.toList(NewsPolicyRecordDTO.class));
            }
            return pageResp;
            // ====================================================

        } catch (Exception e) {
            log.error("解析新闻政策文件分页响应异常, resp={}", respStr, e);
            throw new RuntimeException("解析新闻政策文件分页响应异常", e);
        }
    }

    /**
     * 构建第三方的请求 JSON 字符串
     */
    private String buildRequestJson(PageQueryDTO queryDTO) {
        JSONObject requestObj = new JSONObject();
        requestObj.set("current", queryDTO.getCurrent() != null ? queryDTO.getCurrent() : 1);
        requestObj.set("size", queryDTO.getSize() != null ? queryDTO.getSize() : 10);
        requestObj.set("orderItems", new JSONArray());

        // 构建固定的 should 过滤条件
        JSONObject condition = new JSONObject();
        condition.set("condition", "like");
        condition.set("key", "wenjianleixing");
        condition.set("value", "1");

        JSONArray innerArray = new JSONArray();
        innerArray.add(condition);

        JSONArray shouldArray = new JSONArray();
        shouldArray.add(innerArray);

        requestObj.set("should", shouldArray);

        return requestObj.toString();
    }



    /**
     * 获取新闻政策文件详情
     *
     * @param id 记录ID (倒数第一个路径参数)
     * @return 详情数据
     */
    public NewsPolicyRecordDTO getNewsPolicyDetail(String id) {
        if (StringUtils.isBlank(id)) {
            throw new RuntimeException("查询新闻政策详情失败：ID不能为空");
        }

        String url = "http://172.17.17.155:8000/api/platform-lc-engine/lc_data/detail/1833068354899144705/"+ id;
        Map<String, String> headers = buildAuthHeaders();
        log.info("调用新闻政策详情接口, url={}", url);
        String respStr = RemoteHttpUtil.doGet(url, null, headers);
        if (StringUtils.isBlank(respStr)) {
            throw new RuntimeException("查询新闻政策详情失败：接口返回为空");
        }
        try {
            JSONObject jsonObject = JSONUtil.parseObj(respStr);
            String code = jsonObject.getStr("code");

            if (!"0000".equals(code)) {
                String msg = jsonObject.getStr("msg");
                throw new RuntimeException("查询新闻政策详情失败：" + msg);
            }

            JSONObject dataObj = jsonObject.getJSONObject("data");
            if (dataObj == null) {
                return null;
            }

            // 5. 将 data 节点转换为业务 DTO
            return JSONUtil.toBean(dataObj, NewsPolicyRecordDTO.class);

        } catch (Exception e) {
            log.error("解析新闻政策详情响应异常, resp={}", respStr, e);
            throw new RuntimeException("解析新闻政策详情响应异常", e);
        }
    }


    /**
     * 创建工作任务
     *
     * @param reqDTO 前端提交的表单数据
     * @return 创建成功后的数据 ID
     */
    public String createTask(TaskCreateReqDTO reqDTO) {
        String url = "http://172.17.17.155:8000/api/platform-lc-engine/lc_data/add/1833068354899144705";

        // 1. 构建第三方需要的完整 JSON 对象
        JSONObject requestObj = new JSONObject();

        // --- 1.1 固定参数组装 ---
        requestObj.set("shujulaiyuan", "1");
        requestObj.set("startProcess", 1);
        requestObj.set("modelKey", "gongzuorenwudan_progress");
        requestObj.set("recover2reject", 0);

        // 流程变量
        JSONObject processVariables = new JSONObject();
        processVariables.set("isSendMsg", 0);
        processVariables.set("pre_choose_way", reqDTO.getPreChooseWay());
        requestObj.set("processVariables", processVariables);

        // --- 1.2 动态参数组装 (前端传入) ---
        requestObj.set("huiyizhuchidanwei", reqDTO.getHuiyizhuchidanwei());
        requestObj.set("renwulaiyuan", reqDTO.getRenwulaiyuan());
        requestObj.set("renwumingcheng", reqDTO.getRenwumingcheng());
        requestObj.set("renwuneirong", reqDTO.getRenwuneirong());
        requestObj.set("faqishijian", reqDTO.getFaqishijian());
        requestObj.set("yaoqiufankuishijian", reqDTO.getYaoqiufankuishijian());
        requestObj.set("luoshidanwei", reqDTO.getLuoshidanwei());
        requestObj.set("luoshibumen", reqDTO.getLuoshibumen());
        requestObj.set("bumenzhuren", reqDTO.getBumenzhuren());
        requestObj.set("shenqingyanqi", reqDTO.getShenqingyanqi());

        // 落实情况数组 (如果前端传了)
        if (reqDTO.getLuoshiqingkuang() != null && !reqDTO.getLuoshiqingkuang().isEmpty()) {
            requestObj.set("luoshiqingkuang", reqDTO.getLuoshiqingkuang());
        } else {
            // 如果没有传，给个空数组或者按照第三方示例给个默认结构
            requestObj.set("luoshiqingkuang", new cn.hutool.json.JSONArray());
        }

        requestObj.set("bianhao", reqDTO.getBianhao());

        String requestJson = requestObj.toString();
        Map<String, String> headers = buildAuthHeaders();

        log.info("调用创建工作任务接口, url={}, body={}", url, requestJson);

        // 2. 发起 POST JSON 请求
        String respStr = RemoteHttpUtil.doPostJson(url, requestJson, headers);

        if (StringUtils.isBlank(respStr)) {
            throw new RuntimeException("创建工作任务失败：接口返回为空");
        }

        // 3. 解析外层包装
        try {
            JSONObject jsonObject = JSONUtil.parseObj(respStr);
            String code = jsonObject.getStr("code");

            if (!"0000".equals(code)) {
                String msg = jsonObject.getStr("msg");
                throw new RuntimeException("创建工作任务失败：" + msg);
            }

            // 注意：这里的 data 直接就是返回的 ID 字符串
            return jsonObject.getStr("data");

        } catch (Exception e) {
            log.error("解析创建工作任务响应异常, resp={}", respStr, e);
            throw new RuntimeException("解析创建工作任务响应异常", e);
        }
    }


    /**
     * 更新工作任务
     *
     * @param reqDTO 前端提交的表单数据
     */
    public void updateTask(TaskCreateReqDTO reqDTO) {
        String id = reqDTO.getId();
        if (StringUtils.isBlank(id)) {
            throw new RuntimeException("更新工作任务失败：ID不能为空");
        }
        // 1. 拼接 URL (包含固定的模型ID和动态的任务ID)
        String url = "http://172.17.17.155:8000/api/platform-lc-engine/lc_data/update/1833068354899144705/" + id;

        // 2. 构建第三方需要的完整 JSON 对象
        JSONObject requestObj = new JSONObject();

        // --- 2.1 固定参数组装 (注意：更新时 shujulaiyuan 示例为 "0") ---
        requestObj.set("shujulaiyuan", "1");
        requestObj.set("startProcess", 1);
        requestObj.set("modelKey", "gongzuorenwudan_progress");
        requestObj.set("recover2reject", 0);

        // 流程变量
        JSONObject processVariables = new JSONObject();
        processVariables.set("isSendMsg", 0);
        processVariables.set("pre_choose_way", "1");
        requestObj.set("processVariables", processVariables);

        // --- 2.2 动态参数组装 (前端传入 + 必传的 ID) ---
        requestObj.set("id", id); // 注意：Body 里也要带上 id
        requestObj.set("huiyizhuchidanwei", reqDTO.getHuiyizhuchidanwei());
        requestObj.set("renwulaiyuan", reqDTO.getRenwulaiyuan());
        requestObj.set("renwumingcheng", reqDTO.getRenwumingcheng());
        requestObj.set("renwuneirong", reqDTO.getRenwuneirong());
        requestObj.set("faqishijian", reqDTO.getFaqishijian());
        requestObj.set("yaoqiufankuishijian", reqDTO.getYaoqiufankuishijian());
        requestObj.set("luoshidanwei", reqDTO.getLuoshidanwei());
        requestObj.set("luoshibumen", reqDTO.getLuoshibumen());
        requestObj.set("bumenzhuren", reqDTO.getBumenzhuren());
        requestObj.set("shenqingyanqi",  reqDTO.getShenqingyanqi());
        requestObj.set("bianhao", reqDTO.getBianhao()); // 更新时通常有编号

        // 落实情况数组
        if (reqDTO.getLuoshiqingkuang() != null && !reqDTO.getLuoshiqingkuang().isEmpty()) {
            requestObj.set("luoshiqingkuang", reqDTO.getLuoshiqingkuang());
        }

        String requestJson = requestObj.toString();
        Map<String, String> headers = buildAuthHeaders();

        log.info("调用更新工作任务接口, url={}, body={}", url, requestJson);

        // 3. 发起 PUT JSON 请求
        String respStr = RemoteHttpUtil.doPutJson(url, requestJson, headers);

        if (StringUtils.isBlank(respStr)) {
            throw new RuntimeException("更新工作任务失败：接口返回为空");
        }

        // 4. 解析外层包装，判断是否成功
        try {
            JSONObject jsonObject = JSONUtil.parseObj(respStr);
            String code = jsonObject.getStr("code");

            // 如果业务失败，抛出异常
            if (!"0000".equals(code)) {
                String msg = jsonObject.getStr("msg");
                throw new RuntimeException("更新工作任务失败：" + msg);
            }

            // 更新操作通常不需要返回具体数据，只判断成功即可

        } catch (Exception e) {
            log.error("解析更新工作任务响应异常, resp={}", respStr, e);
            throw new RuntimeException("解析更新工作任务响应异常", e);
        }
    }

}