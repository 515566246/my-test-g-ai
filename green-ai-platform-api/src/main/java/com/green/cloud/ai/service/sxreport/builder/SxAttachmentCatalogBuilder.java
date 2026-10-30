package com.green.cloud.ai.service.sxreport.builder;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.mapper.AiProjectReportMapper;
import com.green.cloud.ai.service.sxreport.SxUserContextBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 立项附件目录 Builder
 * <p>
 * 按顺序生成附件目录（全局连续编号）：
 * <ol>
 *     <li>立项申请报告（report_type = PROJECT_INITIATION）</li>
 *     <li>竞配结果文件（report_type = COMPETITIVE_ALLOCATION）</li>
 *     <li>项目报告（report_type = FEASIBILITY_STUDY）</li>
 *     <li>党委会纪要（按 toNode 分支）</li>
 * </ol>
 * <p>
 * 命名规则：项目名 + 报告类型后缀。
 * <p>
 * 党委会纪要分支：
 * <ul>
 *     <li>to新能源公司 → 整行不显示</li>
 *     <li>to陕西公司 → "新能源公司{会议纪要时间}总经理办公会纪要"</li>
 *     <li>to集团 → "陕西公司{会议纪要时间}党委会纪要"</li>
 * </ul>
 */
@Slf4j
@Component
public class SxAttachmentCatalogBuilder {

    /** 报告类型后缀映射（report_type → 中文后缀） */
    private static final Map<String, String> TYPE_SUFFIX_MAP = new HashMap<>(4);

    static {
        TYPE_SUFFIX_MAP.put("PROJECT_INITIATION", "前期立项申请报告");
        TYPE_SUFFIX_MAP.put("COMPETITIVE_ALLOCATION", "竞配结果文件");
        TYPE_SUFFIX_MAP.put("FEASIBILITY_STUDY", "项目建议书");
    }

    /** 流程节点：to新能源公司（附件不显示党委会纪要） */
    private static final String NODE_TO_XIN_ENERGY = "to新能源公司";
    /** 流程节点：to陕西公司（附件显示"新能源公司...总经理办公会纪要"） */
    private static final String NODE_TO_SX = "to陕西公司";
    /** 流程节点：to集团（附件显示"陕西公司...党委会纪要"） */
    private static final String NODE_TO_GROUP = "to集团";

    @Resource
    private AiProjectReportMapper aiProjectReportMapper;
    @Resource
    private SxUserContextBuilder userContextBuilder;

    /**
     * 构建附件目录列表（每条含"序号.名称"格式）
     *
     * @param aiProjectId AI 项目 ID
     * @param toNode      流程节点（to新能源公司 / to陕西公司 / to集团）
     * @param projectName 项目名称
     * @return 附件目录列表；无附件时返回空列表
     */
    public List<String> build(Long aiProjectId, String toNode, String projectName) {
        List<String> result = new ArrayList<>();
        int[] idx = {1};

        // 1. 立项申请报告
        appendByType(aiProjectId, "PROJECT_INITIATION", projectName, result, idx);
        // 2. 竞配结果文件
        appendByType(aiProjectId, "COMPETITIVE_ALLOCATION", projectName, result, idx);
        // 3. 项目报告（可研）
        appendByType(aiProjectId, "FEASIBILITY_STUDY", projectName, result, idx);

        // 4. 党委会纪要（按 toNode 分支）
        if (!NODE_TO_XIN_ENERGY.equals(toNode)) {
            String meetingTime = userContextBuilder.queryMeetingMinutesDate(aiProjectId);
            String timePart = (meetingTime == null) ? "" : meetingTime;
            String prefix;
            if (NODE_TO_SX.equals(toNode)) {
                prefix = "新能源公司" + timePart + "总经理办公会纪要";
            } else if (NODE_TO_GROUP.equals(toNode)) {
                prefix = "陕西公司" + timePart + "党委会纪要";
            } else {
                prefix = "";
            }
            if (!prefix.isEmpty()) {
                result.add(idx[0]++ + "." + prefix);
            }
        }
        return result;
    }

    /**
     * 按报告类型追加附件条目（同类多条按创建时间倒序）
     *
     * @param aiProjectId AI 项目 ID
     * @param reportType  报告类型
     * @param projectName 项目名称
     * @param result      结果列表
     * @param idx         当前序号（数组包裹以便修改）
     */
    private void appendByType(Long aiProjectId, String reportType, String projectName,
                              List<String> result, int[] idx) {
        List<AiProjectReport> list = aiProjectReportMapper.selectList(
                Wrappers.lambdaQuery(AiProjectReport.class)
                        .eq(AiProjectReport::getAiProjectId, aiProjectId)
                        .eq(AiProjectReport::getReportType, reportType)
                        .orderByDesc(AiProjectReport::getCreateTime));
        if (list == null || list.isEmpty()) {
            return;
        }
        String suffix = TYPE_SUFFIX_MAP.get(reportType);
        for (AiProjectReport r : list) {
            String name = (projectName == null) ? "" : projectName;
            if (suffix != null) {
                name = name + suffix;
            }
            result.add(idx[0]++ + "." + name);
        }
    }
}