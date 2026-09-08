package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 添加地质资料条目请求（文件 / 外部库引用）
 */
@Data
public class GeologyInfoFileAddReqDTO {

    @ApiModelProperty(value = "关联AI项目ID", required = true)
    @NotNull(message = "aiProjectId不能为空")
    private Long aiProjectId;

    @ApiModelProperty(value = "板块类别: TERRAIN/WIND/ENVIRONMENT/WATER_CONSERVANCY/VERIFICATION", required = true)
    @NotBlank(message = "dataCategory不能为空")
    private String dataCategory;

    @ApiModelProperty("文件类型标签: 地勘报告/场区地形图/测风塔/ERA5数据等")
    private String fileTypeTag;

    @ApiModelProperty("文件名")
    private String fileName;

    @ApiModelProperty("存储路径")
    private String filePath;

    @ApiModelProperty("文件后缀: pdf/dwg/txt/xlsx")
    private String fileSuffix;

    @ApiModelProperty("是否需要解析(地勘/地形类文件为true, 上传后置UPLOADED)")
    private Boolean needParse;

    @ApiModelProperty("备注")
    private String notes;

    @ApiModelProperty("测风塔图片列表(仅上传测风塔文件时使用, 一塔可对应一张或多张图片)")
    private List<GeologyTowerImageDTO> imageList;
}
