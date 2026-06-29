package com.green.cloud.det.service.substation.dto;

import com.green.cloud.det.enums.substation.SubstationFinishStatusEnum;
import com.green.cloud.det.enums.substation.SubstationProcessEnum;
import lombok.Data;

/**
 * 升压站点云文件DTO
 * 解析升压站施工编号：S01-04-0-251114
 * <p>
 * 文件名格式说明：
 * - S01：升压站单个建筑物/构筑物类型（S01-SXX）
 * - 04：施工工序代码（00-11）
 * - 0：当前工序的施工完工状态（0未完工，1完工）
 * - 251114：日期（25年11月14日）
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Data
public class SubstationPointCloudFileDTO {

    /**
     * 文件名（完整文件名）
     */
    private String fileName;

    /**
     * 建筑物编号（如：S01）
     */
    private String buildingCode;

    /**
     * 施工工序代码
     */
    private Integer processCode;

    /**
     * 施工工序名称
     */
    private String processName;

    /**
     * 完工状态
     * 0 未完工
     * 1 完工
     * 2 废弃
     */
    private Integer finishStatus;

    /**
     * 完工状态描述
     */
    private String finishStatusDesc;

    /**
     * 日期（6位数字：YYMMDD）
     */
    private String date;

    /**
     * 远程文件完整路径
     */
    private String remoteFilePath;

    /**
     * 文件处理ID
     */
    private Long fileProcessId;

    /**
     * 排序编号（0-起始文件，1-结束文件）
     */
    private Integer sortNum;
    /**
     * 是否特殊工序  如当前文件的名称 _道路.las
     */
    private Boolean specialProcess = false;
    /**
     * 解析文件名到DTO
     * 格式：S01040251114
     *
     * @param fileName 文件名（如：S01-04-0-251114.las）
     * @return SubstationPointCloudFileDTO
     */
    public static SubstationPointCloudFileDTO parse(String fileName) {
        SubstationPointCloudFileDTO dto = new SubstationPointCloudFileDTO();
        dto.setFileName(fileName);

        // 去除扩展名
        String nameWithoutExt = fileName;
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            nameWithoutExt = fileName.substring(0, dotIndex);
        }
        if (nameWithoutExt.length() < 12) {
            throw new IllegalArgumentException("文件名格式错误，长度不足: " + fileName);
        }
        // 解析建筑物编号（第1部分，如S01）
        String buildingCode = nameWithoutExt.substring(0, 3);
        dto.setBuildingCode(buildingCode);

        // 解析施工工序代码（第2部分，如04）
        String processCodeStr = nameWithoutExt.substring(3, 5);
        Integer processCode = Integer.parseInt(processCodeStr);
        dto.setProcessCode(processCode);
        SubstationProcessEnum processEnum = SubstationProcessEnum.getByCode(processCode);
        dto.setProcessName(processEnum != null ? processEnum.getName() : "未知工序");

        // 解析完工状态（第3部分，如0）
        String statusStr = nameWithoutExt.substring(5, 6);
        Integer status = Integer.parseInt(statusStr);
        dto.setFinishStatus(status);
        SubstationFinishStatusEnum statusEnum = SubstationFinishStatusEnum.getByCode(status);
        dto.setFinishStatusDesc(statusEnum != null ? statusEnum.getDesc() : "未知状态");

        // 解析日期（第4部分，如251114）
        String date = nameWithoutExt.substring(6, 12);
        dto.setDate(date);
        if (status == 1) {
            dto.setSpecialProcess(true);
        }
        return dto;
    }

    /**
     * 获取状态描述
     */
    private static String getStatusDesc(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "未完工";
            case 1:
                return "完工";
            case 2:
                return "废弃";
            default:
                return "未知状态";
        }
    }

    /**
     * 格式化日期为标准格式（YYMMDD -> 20YY-MM-DD）
     */
    public String getFormattedDate() {
        if (date == null || date.length() != 6) {
            return "";
        }
        return "20" + date.substring(0, 2) + "-" + date.substring(2, 4) + "-" + date.substring(4, 6);
    }

    public static void main(String[] args) {
        SubstationPointCloudFileDTO parse = SubstationPointCloudFileDTO.parse("S01040251114.las");
        System.out.println("buildingCode: " + parse.getBuildingCode());
        System.out.println("processCode: " + parse.getProcessCode());
        System.out.println("processName: " + parse.getProcessName());
        System.out.println("finishStatus: " + parse.getFinishStatus());
        System.out.println("date: " + parse.getDate());
        System.out.println("formattedDate: " + parse.getFormattedDate());
    }
}
