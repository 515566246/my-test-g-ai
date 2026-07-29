package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 文件信息 DTO
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(description = "文件信息")
public class FileInfoDTO implements java.io.Serializable {
    @Schema(description = "文件名称", example = "03 新建道路中心线.kml", required = true)
    private String fileName;

    @Schema(description = "文件路径", example = "fd/user/yunnanadmin/20260612/2065323176415027200.03 新建道路中心线.kml", required = true)
    private String filePath;

    @Schema(description = "文件后缀", example = "kml", required = true)
    private String fileSuffix;

    @Schema(description = "文件业务类型", example = "厂区坐标、风机点位", required = true)
    private String fileBusinessType;

    @Schema(description = "文件业务类型大类", example = "例如储备阶段的必要文件、其他材料，没有大类可为空")
    private String fileBusinessTypeBig;
}
