package com.green.cloud.ai.controller.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PostReviewSaveOrUpDateDTO {
    @ApiModelProperty("ai项目id")
    private Long aiProjectId;

    @ApiModelProperty("wh项目id")
    private Long whProjectId;
    @ApiModelProperty("后评价id")
    private Long postReviewId;

    @ApiModelProperty("实际风机数量")
    private Integer actualFanNum;

    @ApiModelProperty("1 计算中 2计算完成 3计算失败 ")
    private Integer status;

    @ApiModelProperty("风机code")
    private String deviceCode;

    @ApiModelProperty("总装机容量")
    private BigDecimal buildCapacity;

    @ApiModelProperty("机组k值")
    private BigDecimal deviceGroupK;

    @ApiModelProperty("风机容量")
    private BigDecimal deviceCapacity;

    @ApiModelProperty("风机容量")
    private List<PostFile> postFileList;

    @Data
    public static class PostFile {

        private String filePath;

        private String fileSuffix;
        @ApiModelProperty("类型 PostReviewFileEnum ")
        private Integer fileType;

        private String fileName;
        @ApiModelProperty("0 新增 1 更新 默认 0")
        private Integer saveOrUpdateFlag = 0;
    }


}
