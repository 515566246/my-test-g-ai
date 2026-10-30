package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <p>
 * AI项目地质资料文件实体（地形/测风/环保/水保等板块的文件与外部库引用）
 * 上传人即 creator；地勘/地形类文件会触发外部服务解析，走 parse_status 状态机
 * </p>
 */
@Data
@Accessors(chain = true)
@TableName("ai_project_geology_info_file")
public class AiProjectGeologyInfoFile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联AI项目ID")
    private Long aiProjectId;

    @Schema(description = "板块类别: TERRAIN-地形 WIND-测风 ENVIRONMENT-环保 WATER_CONSERVANCY-水保 VERIFICATION-核查")
    private String dataCategory;

    @Schema(description = "外部库数据ID(该文件解析后在外部库生成的数据ID), 未生成为NULL")
    private Long refLibraryId;

    @Schema(description = "外部库数据Code(该文件解析后在外部库生成的数据code), 未生成为NULL")
    private String refLibraryCode;

    @Schema(description = "文件类型标签: 地勘报告/场区地形图/测风塔/ERA5数据等")
    private String fileTypeTag;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "存储路径")
    private String filePath;

    @Schema(description = "文件后缀: pdf/dwg/txt/xlsx")
    private String fileSuffix;

    @Schema(description = "父条目ID(所属测风塔文件ID); 仅测风塔图片行使用, 普通条目为NULL")
    private Long parentId;

    @Schema(description = "解析状态: UPLOADED-待解析 PARSING-解析中 SUCCESS-解析成功 FAILED-解析失败; 非解析类为NULL")
    private String parseStatus;

    @Schema(description = "备注")
    private String notes;

    @Schema(description = "子图片列表(测风塔文件的图片, 非表字段)")
    @TableField(exist = false)
    private List<AiProjectGeologyInfoFile> imageList;
}
