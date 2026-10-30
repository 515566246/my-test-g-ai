package com.green.cloud.ai.service.generate.handler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.entity.AiFileGenerateTask;
import com.green.cloud.ai.service.generate.AiFileGenerateHandler;
import com.green.cloud.ai.service.generate.AiFileGenerateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ★★★ Handler 开发模板（全团队以此为准） ★★★
 * 接入真实类型时：复制本类 → 改类名 → 替换 GENERATE_TYPE 为行表 fileTypeTag 文案
 * → 填充 doGenerate 真实逻辑。本示范类在真实类型接入后应删除或修改 GENERATE_TYPE，
 *   避免通用接口误触发拿到示范产物。
 */
@Slf4j
@Component
public class DemoGenerateHandler implements AiFileGenerateHandler {

    /** 路由键 = 行表 fileTypeTag 文案，逐字一致（含空格标点）；此处为示范占位值 */
    private static final String GENERATE_TYPE = "DEMO示例-复制本类后替换";
//
//    @Resource
//    private AiProjectService aiProjectService;

    @Override
    public String supportGenerateType() {
        return GENERATE_TYPE;
    }

    /**
     * 需要触发方额外传入参数时才覆写：把 doGenerate 需要的东西塞进 params JSON
     * 默认不覆写时，params 快照已含 aiProjectId/firstBusinessTitle/secondaryBusinessTitle/fileTypeTag/notes
     */
     @Override
     public void fillTaskParams(AiFileGenerateTask task) {
         JSONObject params = StrUtil.isBlank(task.getParams())
                 ? new JSONObject() : JSONUtil.parseObj(task.getParams());
         params.set("customParam", "xxx");
         task.setParams(params.toString());
     }
    @Override
    public AiFileGenerateResult doGenerate(AiFileGenerateTask task) {
        List<FileInfoDTO> fileList = new ArrayList<>();
        Map<String, Object> parsedData = new HashMap<>();
        if (task != null && StrUtil.isNotBlank(task.getParams())) {
            try {
                Map<String, Object> params = JSONUtil.parseObj(task.getParams());
                if("$Jjjg。eq".equals(params.get("customParam"))){

                }
                parsedData.putAll(params);
            } catch (Exception e) {
                log.warn("[DemoGenerateHandler] 解析 task.params 失败, taskNo={}", task.getTaskNo(), e);
            }
        }
        return AiFileGenerateResult.builder()
                .fileList(fileList)
                .parsedData(parsedData)
                .build();
    }
}
