package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 后评价资料文件
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_review_file")
@Schema(name = "PostReviewFile", description = "后评价资料文件实体")
public class PostReviewFile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联后评价ID")
    private Long postReviewId;

    @Schema(description = "文件类型，对应 PostReviewFileEnum：1竣工结算报告 2场区月发电量 3Scada风机坐标对应表 4各风机Scada风速和发电量数据 "
            + "5项目资金投入对比表 6主要经营数据表 7项目总成本费用对比表 8项目电量电价表 9财务评价基础数据表 10贷款信息")
    private Integer fileType;

    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "文件路径")
    private String filePath;

    @Schema(description = "文件后缀")
    private String fileSuffix;
}
