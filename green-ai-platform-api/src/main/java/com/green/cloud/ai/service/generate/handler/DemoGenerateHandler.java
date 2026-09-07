package com.green.cloud.ai.service.generate.handler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.req.ai.FileInfoDTO;
import com.green.cloud.ai.entity.AiFileGenerateTask;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.generate.AiFileGenerateHandler;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * ★★★ Handler 开发模板（全团队以此为准） ★★★
 * 接入真实类型时：复制本类 → 改类名 → 替换 GENERATE_TYPE 为行表 fileTypeTag 文案
 * → 填充 doGenerate 真实逻辑。本示范类在真实类型接入后应删除或修改 GENERATE_TYPE，
 *   避免通用接口误触发拿到示范产物。
 */
@Component
public class DemoGenerateHandler implements AiFileGenerateHandler {

    /** 路由键 = 行表 fileTypeTag 文案，逐字一致（含空格标点）；此处为示范占位值 */
    private static final String GENERATE_TYPE = "DEMO示例-复制本类后替换";

    @Resource
    private AiProjectService aiProjectService;

    @Override
    public String supportGenerateType() {
        return GENERATE_TYPE;
    }

    /**
     * 需要触发方额外传入参数时才覆写：把 doGenerate 需要的东西塞进 params JSON
     * 默认不覆写时，params 快照已含 aiProjectId/firstBusinessTitle/secondaryBusinessTitle/fileTypeTag/notes
     */
    // @Override
    // public void fillTaskParams(AiFileGenerateTask task) {
    //     JSONObject params = StrUtil.isBlank(task.getParams())
    //             ? new JSONObject() : JSONUtil.parseObj(task.getParams());
    //     params.set("customParam", "xxx");
    //     task.setParams(params.toString());
    // }

    @Override
    public List<FileInfoDTO> doGenerate(AiFileGenerateTask task) {
        // ===== 1. 取参 =====
        JSONObject params = StrUtil.isBlank(task.getParams())
                ? new JSONObject() : JSONUtil.parseObj(task.getParams());
        Long aiProjectId = task.getAiProjectId();
        AiProject project = aiProjectId == null ? null : aiProjectService.getAiProject(aiProjectId);

        // ===== 2. 生成文件内容（模板渲染 / 数据组装 / 调AI接口...）=====
        // ★ 铁律：禁止操作行表(ai_project_file)与任务表(ai_file_generate_task)
        //   不注入这两个表的 Service 写方法；生成失败直接抛异常，框架统一转 FAILED

        // ===== 3. 上传到对象存储(OBS/S3)，得到 filePath =====
        // String filePath = yourStorageService.upload(...);

        // ===== 4. 组装产物 =====
        // fileId 必须用 task.getTaskNo()（删除/替换统一按它定位）
        // 字段名是 filePath（不是 fileUrl）；fileBusinessType 可选
        FileInfoDTO file = new FileInfoDTO();
        file.setFileId(task.getTaskNo());
        file.setFileName((project == null ? "示范项目" : project.getProjectName()) + "-示范文件.docx");
        file.setFilePath("ai-generated/" + task.getTaskNo() + "/demo.docx");
        file.setFileSuffix("docx");
        // file.setFileBusinessType("立项上会");

        List<FileInfoDTO> result = new ArrayList<>();
        result.add(file);
        // ★ 必须返回非空列表：返回空会被判定为生成失败（"生成完成但未返回任何文件"）
        return result;
    }
}
