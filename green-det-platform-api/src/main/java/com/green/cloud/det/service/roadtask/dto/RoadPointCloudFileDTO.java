package com.green.cloud.det.service.roadtask.dto;

import com.green.cloud.det.enums.road.RoadProcessEnum;
import com.green.cloud.framework.common.util.json.JsonUtil;
import lombok.Data;

import java.util.List;

import static com.green.cloud.det.enums.road.RoadProcessEnum.getByCodeStr;


/**
 * 道路点云文件DTO
 * 解析道路施工编号：X010000000500040251114、G010000000700040251114
 *
 * @author wuxy
 * @date 2026-03-18
 */
@Data
public class RoadPointCloudFileDTO {

    /**
     * 文件名（完整文件名）
     */
    private String fileName;

    /**
     * 路段名称（如：X01表示新建路段01，G01表示改建路段01 ）
     */
    private String roadName;

    /**
     * 起始桩号（5位数字）
     */
    private String startPile;

    /**
     * 结束桩号（5位数字）
     */
    private String endPile;

    /**
     * 施工工序代码
     * 00 原始地貌
     * 01 土石方
     * 02 垫层
     * 03 基层
     * 04 面层
     * 05 换填
     * 06 挡墙
     * 07 边沟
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
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 日期（6位数字：YYMMDD）
     */
    private String date;

    /**
     * 远程文件完整路径
     */
    private String remoteFilePath;


    /**
     * 是否特殊工序  如当前文件的名称 _道路.las
     */
    private Boolean specialProcess = false;

    private Integer sortNum;

    private Long fileProcessId;

    /**
     * 具体的文件 url 文件管理系统url
     */
    private List<String> fileUrlPath;

    /**
     * 解析文件名到DTO
     *
     * @param fileName 文件名（如：X010000000500040251114.las）
     * @return RoadPointCloudFileDTO
     */
    public static RoadPointCloudFileDTO parse(String fileName) {
        RoadPointCloudFileDTO dto = new RoadPointCloudFileDTO();
        dto.setFileName(fileName);

        // 去除扩展名
        String nameWithoutExt = fileName;
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            nameWithoutExt = fileName.substring(0, dotIndex);
        }

        if (nameWithoutExt.length() < 21) {
            throw new IllegalArgumentException("文件名格式错误，长度不足: " + fileName);
        }

        // 解析路段名称（前3位）
        String roadName = nameWithoutExt.substring(0, 3);
        dto.setRoadName(roadName);

        // 解析起始桩号（第4-8位，5位）
        String startPile = nameWithoutExt.substring(3, 8);
        dto.setStartPile(startPile);

        // 解析结束桩号（第9-13位，5位）
        String endPile = nameWithoutExt.substring(8, 13);
        dto.setEndPile(endPile);

        // 解析施工工序（第14-15位，2位）
        String processCodeStr = nameWithoutExt.substring(13, 15);
        Integer processCode = Integer.parseInt(processCodeStr);
        RoadProcessEnum byCodeStr = getByCodeStr(processCodeStr);
        dto.setProcessCode(byCodeStr.getCode());
        dto.setProcessName(byCodeStr.getName());

        // 解析完工状态（第16位，1位）
        String statusStr = nameWithoutExt.substring(15, 16);
        Integer status = Integer.parseInt(statusStr);
        dto.setStatus(status);
        dto.setStatusDesc(getStatusDesc(status));


        // 解析日期（第17-22位，6位）
        String date = nameWithoutExt.substring(16, 22);
        dto.setDate(date);
        if (status == 1 && nameWithoutExt.length() > 22) {
            dto.setSpecialProcess(true);
        }
        return dto;
    }


    public static void main(String[] args) {
        RoadPointCloudFileDTO parse = RoadPointCloudFileDTO.parse("X010000000100011260127_路面.shp");
        String s = JsonUtil.obj2json(parse);
        System.out.println(s);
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
}
