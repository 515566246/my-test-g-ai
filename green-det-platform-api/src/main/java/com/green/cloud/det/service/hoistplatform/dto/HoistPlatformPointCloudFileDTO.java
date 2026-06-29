package com.green.cloud.det.service.hoistplatform.dto;

import com.green.cloud.det.enums.hoistplatform.HoistPlatformFinishStatusEnum;
import com.green.cloud.det.enums.hoistplatform.HoistPlatformProcessEnum;
import lombok.Data;

/**
 * 吊装平台点云文件DTO
 * 解析吊装平台施工编号：P01-04-0-251114
 * <p>
 * 文件名格式说明：
 * - P01：P表示吊装平台，01表示风机编号
 * - 04：施工工序代码（00原始地貌 01土石方 02挡墙）
 * - 0：当前工序的施工完工状态（0未完工，1完工）
 * - 251114：日期（25年11月14日）
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Data
public class HoistPlatformPointCloudFileDTO {

    /**
     * 文件名（完整文件名）
     */
    private String fileName;

    /**
     * 吊装平台编号（如：P01）
     */
    private String platformCode;

    /**
     * 风机编号（如：01）
     */
    private String turbineNo;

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
     * 格式：P01040251114
     *
     * @param fileName 文件名（如：P01-04-0-251114.las）
     * @return HoistPlatformPointCloudFileDTO
     */
    public static HoistPlatformPointCloudFileDTO parse(String fileName) {
        HoistPlatformPointCloudFileDTO dto = new HoistPlatformPointCloudFileDTO();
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


        // 解析吊装平台编号（第1部分，如P01）
        String platformCode = nameWithoutExt.substring(0, 3);
        dto.setPlatformCode(platformCode);

        // 解析风机编号（吊装平台编号的第2-3位，如01）
        dto.setTurbineNo(platformCode.substring(1, 3));

        // 解析施工工序代码（第2部分，如04）
        String processCodeStr = nameWithoutExt.substring(3, 5);
        Integer processCode = Integer.parseInt(processCodeStr);
        dto.setProcessCode(processCode);
        HoistPlatformProcessEnum processEnum = HoistPlatformProcessEnum.getByCode(processCode);
        dto.setProcessName(processEnum != null ? processEnum.getName() : "未知工序");

        // 解析完工状态（第3部分，如0）
        String statusStr = nameWithoutExt.substring(5, 6);
        Integer status = Integer.parseInt(statusStr);
        dto.setFinishStatus(status);
        HoistPlatformFinishStatusEnum statusEnum = HoistPlatformFinishStatusEnum.getByCode(status);
        dto.setFinishStatusDesc(statusEnum != null ? statusEnum.getDesc() : "未知状态");
        if (status == 1) {
            dto.setSpecialProcess(true);
        }
        // 解析日期（第4部分，如251114）
        String date = nameWithoutExt.substring(6, 12);
        dto.setDate(date);

        return dto;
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
        HoistPlatformPointCloudFileDTO parse = HoistPlatformPointCloudFileDTO.parse("P01020251114.las");
        System.out.println("platformCode: " + parse.getPlatformCode());
        System.out.println("turbineNo: " + parse.getTurbineNo());
        System.out.println("processCode: " + parse.getProcessCode());
        System.out.println("processName: " + parse.getProcessName());
        System.out.println("finishStatus: " + parse.getFinishStatus());
        System.out.println("date: " + parse.getDate());
        System.out.println("formattedDate: " + parse.getFormattedDate());
    }
}
