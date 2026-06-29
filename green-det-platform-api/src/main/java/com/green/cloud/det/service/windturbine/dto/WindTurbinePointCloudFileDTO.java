package com.green.cloud.det.service.windturbine.dto;

import com.green.cloud.det.enums.windturbine.WindTurbineFinishStatusEnum;
import com.green.cloud.det.enums.windturbine.WindTurbineProcessEnum;
import lombok.Data;

/**
 * 风机基础点云文件DTO
 * 文件名格式: F01-04-0-251114
 * F-风机基础, 01-风机编号, 04-工序代码, 0-完工状态, 251114-日期
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Data
public class WindTurbinePointCloudFileDTO {

    /**
     * 完整文件编号 (无扩展名)
     */
    private String fileNo;

    /**
     * 文件类型前缀 F-风机基础
     */
    private String typePrefix;

    /**
     * 风机编号
     */
    private String turbineNo;

    /**
     * 工序代码 (Integer类型以匹配其他枚举)
     */
    private Integer processCode;

    /**
     * 工序代码 (String类型，用于显示)
     */
    private String processCodeStr;

    /**
     * 工序名称
     */
    private String processName;

    /**
     * 完工状态: 0-未完工, 1-完工, 2-废弃
     */
    private Integer finishStatus;

    /**
     * 完工状态名称
     */
    private String finishStatusName;

    /**
     * 日期 (yyMMdd格式)
     */
    private String dateStr;

    /**
     * 文件扩展名
     */
    private String extension;

    /**
     * 原始文件名
     */
    private String originalFileName;

    /**
     * 远程文件路径
     */
    private String remoteFilePath;

    /**
     * 文件处理记录ID
     */
    private Long fileProcessId;

    /**
     * 排序序号 (0-基准文件, 1-当前文件)
     */
    private Integer sortNum;

    /**
     * 是否特殊工序  如当前文件的名称 _道路.las
     */
    private Boolean specialProcess = false;

    /**
     * 解析文件名
     * 格式: F01-04-0-251114
     */
    public static WindTurbinePointCloudFileDTO parse(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        WindTurbinePointCloudFileDTO dto = new WindTurbinePointCloudFileDTO();
        dto.setOriginalFileName(fileName);

        // 分离扩展名
        int dotIndex = fileName.lastIndexOf('.');
        String baseName;
        String extension = "";
        if (dotIndex > 0) {
            baseName = fileName.substring(0, dotIndex);
            extension = fileName.substring(dotIndex);
            dto.setExtension(extension);
        } else {
            baseName = fileName;
        }

        dto.setFileNo(baseName);

        // 按-分割
        String[] parts = baseName.split("-");
        if (parts.length < 4) {
            return null;
        }

        // 解析各部分
        // F01-04-0-251114
        // parts[0] = F01 (类型前缀+风机编号)
        String typePrefixWithNo = parts[0];
        if (typePrefixWithNo.length() < 3) {
            return null;
        }
        dto.setTypePrefix(typePrefixWithNo.substring(0, 1));
        dto.setTurbineNo(typePrefixWithNo.substring(1));

        // 工序代码
        String processCodeStr = parts[1];
        dto.setProcessCodeStr(processCodeStr);
        try {
            dto.setProcessCode(Integer.parseInt(processCodeStr));
        } catch (NumberFormatException e) {
            return null;
        }

        // 完工状态
        dto.setFinishStatus(Integer.parseInt(parts[2]));

        // 日期
        dto.setDateStr(parts[3]);

        // 设置工序名称
        WindTurbineProcessEnum processEnum =
            WindTurbineProcessEnum.getByCode(dto.getProcessCodeStr());
        if (processEnum != null) {
            dto.setProcessName(processEnum.getName());
        }

        // 设置完工状态名称
       WindTurbineFinishStatusEnum finishEnum =
            WindTurbineFinishStatusEnum.getByStatus(dto.getFinishStatus());
        if (finishEnum != null) {
            dto.setFinishStatusName(finishEnum.getName());
        }
        if (dto.getFinishStatus() == 1) {
            dto.setSpecialProcess(true);
        }

        return dto;
    }

    /**
     * 获取格式化日期 (yyyy-MM-dd)
     */
    public String getFormattedDate() {
        if (dateStr == null || dateStr.length() != 6) {
            return dateStr;
        }
        try {
            String year = "20" + dateStr.substring(0, 2);
            String month = dateStr.substring(2, 4);
            String day = dateStr.substring(4, 6);
            return year + "-" + month + "-" + day;
        } catch (Exception e) {
            return dateStr;
        }
    }

    /**
     * 判断是否为完工状态
     */
    public boolean isFinished() {
        return com.green.cloud.det.enums.windturbine.WindTurbineFinishStatusEnum.isFinished(this.finishStatus);
    }

    /**
     * 判断是否为未完工状态
     */
    public boolean isUnfinished() {
        return com.green.cloud.det.enums.windturbine.WindTurbineFinishStatusEnum.isUnfinished(this.finishStatus);
    }
}
