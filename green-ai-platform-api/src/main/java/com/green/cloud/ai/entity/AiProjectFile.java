package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.ai.api.dto.req.ai.FileContent;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * AI项目文件识别数据实体
 * </p>
 *
 * @author xq
 * @since 2026-08-03
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("ai_project_file")
public class AiProjectFile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 业务阶段 projectStageEnum
     * 枚举值：PRELIMINARY_SELECTION(初步遴选), PROJECT_RESERVE(项目储备), PROJECT_INITIATION(项目立项),
     * FEASIBILITY_REVIEW(可研审查), INVESTMENT_DECISION(投资决策), PROJECT_CONSTRUCTION(项目施工), PROJECT_OPERATION(项目运营)
     */
    private String projectStage;

    /**
     * 二级业务标题
     * 例如：必要支持性文件，其他材料，to新能源公司，to陕西公司
     */
    private String secondaryBusinessTitle;

    /**
     * 文件类型标签
     * 例如：国土意见、水保类型、林业意见、环保意见
     */
    private String fileTypeTag;

    /**
     * 是否必上传
     */
    private Boolean isRequiredUpload;

    /**
     * 上传文件名称
     */
    private String uploadFileName;

    /**
     * 文件地址（URL/路径）
     */
    private String fileUrl;

    /**
     * 上传人名字
     */
    private String uploaderName;

    /**
     * 分配可上传人ID
     */
    private Long assignedUploaderId;

    /**
     * 分配可上传人名字
     */
    private String assignedUploaderName;

    /**
     * 分配上传时间
     */
    private LocalDateTime assignedUploadTime;

    /**
     * 文件识别内容
     * 存储JSON数据，对应对象结构：批准单位、发文号、取得日期、备注等
     */
    private FileContent recognitionContent;

    /**
     * 备注
     */
    private String notes;
}
