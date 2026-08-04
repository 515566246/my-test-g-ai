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
     * 关联项目ID (必填)
     */
    private Long aiProjectId;

    /**
     * 是否页面可见 (默认可见: true)
     */
    private Boolean isVisible;

    /**
     * 业务阶段
     */
    private String projectStage;

    /**
     * 二级业务标题
     */
    private String secondaryBusinessTitle;

    /**
     * 文件类型标签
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
     * 文件地址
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
     * 分配可上传人公司ID
     */
    private Long assignedUploaderCompanyId;

    /**
     * 分配可上传人公司名字
     */
    private String assignedUploaderCompanyName;

    /**
     * 文件识别内容
     */
    private FileContent recognitionContent;

    /**
     * 备注
     */
    private String notes;
}
