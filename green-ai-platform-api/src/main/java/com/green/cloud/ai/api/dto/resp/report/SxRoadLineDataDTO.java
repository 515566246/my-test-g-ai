package com.green.cloud.ai.api.dto.resp.report;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.green.cloud.sx.dto.GeoFile;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.yaml.snakeyaml.constructor.Construct;

import java.util.List;

/**
 * 陕西 AI 项目 道路 + 线路 数据返回对象
 *
 * @author xq
 */
@Data
@ApiModel("陕西 AI 项目道路线路数据")
public class SxRoadLineDataDTO {

    @ApiModelProperty("道路数据（道路走向、长度、geo文件等）")
    private RoadMap roadMap;

    @ApiModelProperty("35kV 集电线路数据（含线路走向、回路、geo文件等）")
    private CollectorLineRoutingDiagram line35Kv;

    public static class RoadMap {
        @ApiModelProperty("压缩文件路径")
        @JsonProperty("ZipPath")
        private String ZipPath;
        @ApiModelProperty("场内扩建")
        @JsonProperty("CNKJ")
        private Construct CNKJ;
        @ApiModelProperty("场内新建")
        @JsonProperty("CNXJ")
        private Construct CNXJ;
        @ApiModelProperty("进站新建")
        @JsonProperty("JZXJ")
        private Construct JZXJ;
    }

    @Data
    public static class Line35Kv {
        @ApiModelProperty("cad和图片")
        private FileData filePath;
        @ApiModelProperty("线路信息")
        private CollectorLineRoutingDiagram line;
        @ApiModelProperty("相关量表数据释义")
        private TableQuantizationInfo gcl;
        @ApiModelProperty("箱变数据")
        private List<BoxTransformer> boxTransformers;
        @ApiModelProperty("道路施工信息道路信息（可选，传入 road_construction 时返回）")
        private RoadBuildDTO road;
        @ApiModelProperty("cad和图片")
        private List<DrawFileData> drawings;
        @ApiModelProperty("geo文件列表kml等")
        private List<GeoFile> geoFiles;
    }

    @Data
    public static class ConstructionDTO {
        private String ZipPath; // 压缩包下载地址
        @JsonProperty("CNKJ")
        private RoadConstructionItemDTO CNKJ; // 场内扩建
        @JsonProperty("CNXJ")
        private RoadConstructionItemDTO CNXJ; // 场内新建（示例，可为null）
        @JsonProperty("JZXJ")
        private RoadConstructionItemDTO JZXJ;// 进场新建（示例，可为null）
        @JsonProperty("DZPT")
        private RoadConstructionItemDTO DZPT; // 进站平台（示例，可为null）
    }

    @Data
    public static class RoadBuildDTO {
        /**
         * 道路施工信息（原始数据回传）
         */
        private ConstructionDTO construction;

        /**
         * 道路占地统计汇总
         */
        private RoadStatisticsDTO statistics;
    }

    @Data
    public static class RoadConstructionItemDTO {
        private String roadtype;   // 道路类型
        private Double roadlength; // 道路长度（km）
        private Double culvert; // 涵洞，单位 道
    }

    @Data
    public static class RoadStatisticsDTO {
        private List<RoadStatisticItemDTO> items; // 各道路统计明细
        private Double totallength;               // 合计长度（m）
        private Double totalcurvearea;             // 合计曲线加宽面积（m²）
        private Double totalbayarea;              // 合计错车道面积（m²）
        private Double totaltemparea;             // 合计临时占地面积（m²）
        private Double totallongarea;             // 合计长期占地面积（m²）
        private Double totalpermarea;             // 合计永久征地面积（m²）
        private Double totalroadarea;             // 合计道路占地面积（m²）
    }

    @Data
    public static class RoadStatisticItemDTO {
        private String roadname;      // 道路名称
        private String nature;         // 建设性质
        private Double length;         // 长度（m）
        private Double curvearea;      // 曲线加宽面积（m²）
        private Double bayarea;        // 错车道面积（m²）
        private Double temparea;       // 临时占地面积（m²）
        private Double longarea;       // 长期占地面积（m²）
        private Double permarea;       // 永久征地面积（m²）
        private Double roadarea;       // 道路占地面积（m²）
        private String remark;         // 备注
    }

    @Data
    public static class FileData {
        @JsonProperty("PDFPath")
        private String PDFPath;
        @JsonProperty("CADPath")
        private String CADPath;
        @JsonProperty("JPGPath")
        private String JPGPath;
    }

    @Data
    public static class DrawFileData {
        @JsonProperty("name")
        private String name;
        private FileData filePath;
    }


    @Data
    public static class TableQuantizationInfo {
        @ApiModelProperty("电缆")
        @JsonProperty("dlcl")
        private Dl dlcl;
        //铁塔型号
        @ApiModelProperty("铁塔型号")
        @JsonProperty("ttxh")
        private TTXH ttxh;
        //导、地线材料量
        @ApiModelProperty("导、地线材料量")
        @JsonProperty("ddxcl")
        private List<Materials> ddxcl;
        //绝缘子、主要金具及其它材料
        @JsonProperty("jyzcl")
        private JYZCL jyzcl;
        //OPGW光缆部分材料
        @JsonProperty("glcl")
        private GLCL glcl;
        //结构部分材料
        @JsonProperty("jgbfcl")
        private MaterialVOS jgbfcl;
    }

    @Data
    public static class MaterialVOS {
        @JsonProperty("materials")
        private List<Materials> materials;
        //基础钢材（地脚螺栓）
        private String jdls;
        //护坡挡土墙（浆砌石块
        private String dtq;
        //排水沟（浆砌石块）
        private String psg;
        //挖方
        private String excavate;
        //回填
        private String backfill;
    }

    @Data
    public static class JGBFCL {
        private List<Materials> materials;
        //基础钢材（地脚螺栓）
        private String jdls;
        //护坡挡土墙（浆砌石块
        private String dtq;
        //排水沟（浆砌石块）
        private String psg;
        //挖方
        private String excavate;
        //回填
        private String backfill;
    }

    @Data
    public static class GLCL {
        private List<Materials> materials;
        //耐张金具串
        private String nzjjc;
        //悬垂金具串
        private String xcjjc;
        //塔用引下线夹
        private String tyyxxj;
        //防振锤
        private String fzc;
        //余缆架(角钢卡具)
        private String ylj;
        //光缆接头盒(角钢卡具)
        private String gljth;
        //OPGW专用工具
        @JsonProperty("OPGW")
        private String OPGW;
        //镀锌钢管D50
        private String dxggD50;
    }


    @Data
    public static class TTXH {
        private List<Materials> materials;
        //总量
        private String all;
        //单回路总量
        private String ttSingCount;
        //双回路总量
        private String ttDoubleCount;
    }

    /**
     * //绝缘子、主要金具及其它材料
     */
    @Data
    public static class JYZCL {
        private List<Materials> materials;
        //标识牌
        private String bsp;
        //安全指示牌
        private String aqzsp;
        //相序牌
        private String xxp;
        //跌落式熔断器
        private String dlsrdq;
    }

    @Data
    public static class Dl {
        //电缆沟回填土
        private String dlbackfill;
        //电缆沟挖方
        private String dlexcavate;
        //细砂
        private String xs;
        //混凝土盖砖
        private String hntgz;
        //电缆分接箱
        private String dlfjx;
        //电缆防火堵料
        private String dlfhdl;
        //电缆防火涂料
        private String dlfhtl;
        //35kV电缆实验
        private String dlsy35;
        //电缆沟铺沙盖板长度
        private String dlgpsgblength;

        private List<Materials> materials;
    }

    @Data
    public static class Materials {
        //中文名称
        private String name;
        //型号
        private String model;
        //数量
        private String num;
        //单位
        private String unit;
    }

    @Data
    public static class FileAndImageCad {
        private String cadFilePath;

        private String imageFilePath;
    }


    @Data
    public static class CollectorLineRoutingDiagram {
        @ApiModelProperty("线路总长度km")
        private String linelength;
        @ApiModelProperty("单回总长度")
        private String onelinelength;
        @ApiModelProperty("双回总长度")
        private String twolinelength;
        @ApiModelProperty("回路数（即风机分组数）")
        private String loop;
        @ApiModelProperty("回路实体")
        private List<Loop> loops;
    }

    @Data
    public static class Loop {
        @ApiModelProperty("线路名称")
        private String loopname;
        @ApiModelProperty("总长度km")
        private String looplength;
        @ApiModelProperty("电缆架空km")
        private String cablepoleline;
        @ApiModelProperty("电缆铺设km")
        private String layline;
        @ApiModelProperty("风机台数")
        private String fan;
        @ApiModelProperty("风机编号")
        private List<String> fanidarr;
        @ApiModelProperty("架空线路路径点集合")
        private List<Point> cablepoletower;
        @ApiModelProperty("铺设线路路径点集合")
        private List<Point> laytower;
        @ApiModelProperty("防冰信息集合")
        private List<N> icemessage;
        @ApiModelProperty("钢塔信息")
        private List<Tower> towers;

    }

    @Data
    public static class N {
        @ApiModelProperty("设计冰厚")
        private String icedesign;
        @ApiModelProperty("回路")
        private String loop;
        @ApiModelProperty("经度")
        private String lon;
        @ApiModelProperty("经度")
        private String lat;
    }

    @Data
    public static class Point {
        @ApiModelProperty("经度")
        private Double lon;
        @ApiModelProperty("纬度")
        private Double lat;
    }

    @Data
    public static class BoxTransformer {
        private String boxId;
        private String turbineId;
        private Point coord;
        private Double angleDeg;
        private Double offsetM;
    }


    @Data
    public static class Tower {
        private String id;
        private Point point;
        private String towertype;
        private String towermodel;
        private Double angledeg;
        @ApiModelProperty("设计转角度数区间")
        private String designangledeg;
        @ApiModelProperty("占地面积")
        private Double floorarea;
        @ApiModelProperty("水平档距")
        private Double horizontalspan;
        @ApiModelProperty("垂直档距")
        private Double verticalspan;
        @ApiModelProperty("特殊说明")
        private String specialnote;
        @ApiModelProperty("临时道路长度(m)")
        private Double temproadlength;
    }

}