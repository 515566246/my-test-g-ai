package com.green.cloud.ai.service.sxreport;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.ai.enums.ProjectStageFileEnum;
import com.green.cloud.ai.mapper.AiProjectFileMapper;
import com.green.cloud.framework.security.core.dto.AdminUserRespDTO;
import com.green.cloud.framework.security.core.util.SecurityFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * SX 报告用户上下文 Builder
 * <p>
 * 提供：
 * <ul>
 *     <li>当前登录用户昵称/手机号 → 填充到参数 Map</li>
 *     <li>当前日期（中文格式 yyyy年M月d日）</li>
 *     <li>会议纪要时间查询（用于"具体意见"和"附件目录"）</li>
 * </ul>
 */
@Slf4j
@Component
public class SxUserContextBuilder {

    /** 中文日期格式：yyyy年M月d日（如 2026年3月30日） */
    private static final DateTimeFormatter CN_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy年M月d日");

    /** 会议纪要的文件类型标签（ai_project_file.file_type_tag） */
    private static final String FILE_TYPE_TAG_MEETING_MINUTES = "会议纪要";

    @Resource
    private AiProjectFileMapper aiProjectFileMapper;

    /**
     * 将当前用户信息填充到目标 Map
     * <ul>
     *     <li>${SX_contact_name} - 当前用户昵称</li>
     *     <li>${SX_contact_phone} - 当前用户手机号</li>
     * </ul>
     *
     * @param target 目标 Map（会被修改）
     */
    public void fillContact(Map<String, Object> target) {
        AdminUserRespDTO user = currentUser();
        if (user == null) {
            log.warn("[SX-用户上下文] 未获取到登录用户，联系人信息置空");
            target.put(SxReportKey.SX_CONTACT_NAME, null);
            target.put(SxReportKey.SX_CONTACT_PHONE, null);
            return;
        }
        target.put(SxReportKey.SX_CONTACT_NAME, user.getNickname());
        target.put(SxReportKey.SX_CONTACT_PHONE, user.getMobile());
    }

    /**
     * 当前日期（中文格式）
     *
     * @return 例如 2026年3月30日
     */
    public String todayCn() {
        return LocalDate.now().format(CN_DATE_FORMATTER);
    }

    /**
     * 将 LocalDate 格式化为 yyyy年M月d日
     *
     * @param date 日期
     * @return 中文日期字符串；date 为 null 时返回 null
     */
    public String formatCn(LocalDate date) {
        return date == null ? null : date.format(CN_DATE_FORMATTER);
    }

    /**
     * 查询会议纪要时间
     * <p>
     * 数据源：ai_project_file
     * 过滤条件：
     * <ul>
     *     <li>ai_project_id = 入参</li>
     *     <li>file_type_tag = '会议纪要'</li>
     *     <li>first_business_title = PROJECT_INITIATION_MEETING_MATERIALS（立项上会材料）</li>
     * </ul>
     * 取值逻辑：recognition_content.obtainDate → 为空取 update_time → 都为空返回 null
     * <p>
     * 返回格式：yyyy年M月d日；查不到记录时返回 null
     *
     * @param aiProjectId AI 项目 ID
     * @return 会议纪要时间（中文格式），查不到返回 null
     */
    public String queryMeetingMinutesDate(Long aiProjectId) {
        if (aiProjectId == null) {
            return null;
        }
        AiProjectFile file = aiProjectFileMapper.selectOne(Wrappers.lambdaQuery(AiProjectFile.class)
                .eq(AiProjectFile::getAiProjectId, aiProjectId)
                .eq(AiProjectFile::getFileTypeTag, FILE_TYPE_TAG_MEETING_MINUTES)
                .eq(AiProjectFile::getFirstBusinessTitle,
                        ProjectStageFileEnum.PROJECT_INITIATION_MEETING_MATERIALS.getCode())
                .orderByDesc(AiProjectFile::getUpdateTime)
                .last("LIMIT 1"));
        if (file == null) {
            log.warn("[SX-用户上下文] 未查询到会议纪要记录, aiProjectId={}", aiProjectId);
            return null;
        }
        LocalDateTime time = null;
        if (file.getRecognitionContent() != null) {
            time = file.getRecognitionContent().getObtainDate();
        }
        if (time == null) {
            time = file.getUpdateTime();
        }
        if (time == null) {
            log.warn("[SX-用户上下文] 会议纪要记录时间字段为空, fileId={}", file.getId());
            return null;
        }
        return time.format(CN_DATE_FORMATTER);
    }

    /**
     * 获取当前登录用户
     *
     * @return 用户信息；未登录或异常时返回 null
     */
    private AdminUserRespDTO currentUser() {
        try {
            return SecurityFrameworkUtils.getLoginUser().getAdminUser();
        } catch (Exception e) {
            log.warn("[SX-用户上下文] 获取登录用户失败", e);
            return null;
        }
    }
}