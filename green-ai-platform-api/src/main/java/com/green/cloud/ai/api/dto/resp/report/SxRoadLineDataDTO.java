package com.green.cloud.ai.api.dto.resp.report;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.green.cloud.sx.dto.GeoFile;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 陕西 AI 项目 道路 + 线路 数据返回对象
 * <p>
 * RoadMap 的 CNKJ/CNXJ/JZXJ 用 Object 承接，原样透传 report 侧返回的 JSON 结构，
 * 避免跨模块字段类型不完全一致时导致 Feign 反序列化失败。
 * 整类开启 ignoreUnknown，report 侧新增字段也不会再报错。
 *
 * @author xq
 */
@Data
@ApiModel("陕西 AI 项目道路线路数据")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SxRoadLineDataDTO {

    @ApiModelProperty("道路数据（道路走向、长度、geo文件等）")
    private RoadMap roadMap;

    @ApiModelProperty("35kV 集电线路数据（含线路走向、回路、geo文件等）")
    private CollectorLineRoutingDiagram line35Kv;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RoadMap {
        @ApiModelProperty("压缩文件路径")
        @JsonProperty("ZipPath")
        private String ZipPath;

        @ApiModelProperty("场内扩建")
        @JsonProperty("CNKJ")
        private Object CNKJ;

        @ApiModelProperty("场内新建")
        @JsonProperty("CNXJ")
        private Object CNXJ;

        @ApiModelProperty("进站新建")
        @JsonProperty("JZXJ")
        private Object JZXJ;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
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
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ConstructionDTO {
        private String ZipPath;
        @JsonProperty("CNKJ")
        private RoadConstructionItemDTO CNKJ;
        @JsonProperty("CNXJ")
        private RoadConstructionItemDTO CNXJ;
        @JsonProperty("JZXJ")
        private RoadConstructionItemDTO JZXJ;
        @JsonProperty("DZPT")
        private RoadConstructionItemDTO DZPT;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RoadBuildDTO {
        private ConstructionDTO construction;
        private RoadStatisticsDTO statistics;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RoadConstructionItemDTO {
        private String roadtype;
        private Double roadlength;
        private Double culvert;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RoadStatisticsDTO {
        private List<RoadStatisticItemDTO> items;
        private Double totallength;
        private Double totalcurvearea;
        private Double totalbayarea;
        private Double totaltemparea;
        private Double totallongarea;
        private Double totalpermarea;
        private Double totalroadarea;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RoadStatisticItemDTO {
        private String roadname;
        private String nature;
        private Double length;
        private Double curvearea;
        private Double bayarea;
        private Double temparea;
        private Double longarea;
        private Double permarea;
        private Double roadarea;
        private String remark;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FileData {
        @JsonProperty("PDFPath")
        private String PDFPath;
        @JsonProperty("CADPath")
        private String CADPath;
        @JsonProperty("JPGPath")
        private String JPGPath;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DrawFileData {
        @JsonProperty("name")
        private String name;
        private FileData filePath;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TableQuantizationInfo {
        @ApiModelProperty("电缆")
        @JsonProperty("dlcl")
        private Dl dlcl;
        @ApiModelProperty("铁塔型号")
        @JsonProperty("ttxh")
        private TTXH ttxh;
        @ApiModelProperty("导、地线材料量")
        @JsonProperty("ddxcl")
        private List<Materials> ddxcl;
        @JsonProperty("jyzcl")
        private JYZCL jyzcl;
        @JsonProperty("glcl")
        private GLCL glcl;
        @JsonProperty("jgbfcl")
        private MaterialVOS jgbfcl;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MaterialVOS {
        @JsonProperty("materials")
        private List<Materials> materials;
        private String jdls;
        private String dtq;
        private String psg;
        private String excavate;
        private String backfill;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class JGBFCL {
        private List<Materials> materials;
        private String jdls;
        private String dtq;
        private String psg;
        private String excavate;
        private String backfill;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GLCL {
        private List<Materials> materials;
        private String nzjjc;
        private String xcjjc;
        private String tyyxxj;
        private String fzc;
        private String ylj;
        private String gljth;
        @JsonProperty("OPGW")
        private String OPGW;
        private String dxggD50;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TTXH {
        private List<Materials> materials;
        private String all;
        private String ttSingCount;
        private String ttDoubleCount;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class JYZCL {
        private List<Materials> materials;
        private String bsp;
        private String aqzsp;
        private String xxp;
        private String dlsrdq;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Dl {
        private String dlbackfill;
        private String dlexcavate;
        private String xs;
        private String hntgz;
        private String dlfjx;
        private String dlfhdl;
        private String dlfhtl;
        private String dlsy35;
        private String dlgpsgblength;
        private List<Materials> materials;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Materials {
        private String name;
        private String model;
        private String num;
        private String unit;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FileAndImageCad {
        private String cadFilePath;
        private String imageFilePath;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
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
        @ApiModelProperty("地图GeoJson")
        private MapGeoJson mapGeoJson;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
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
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class N {
        @ApiModelProperty("设计冰厚")
        private String icedesign;
        @ApiModelProperty("回路")
        private String loop;
        @ApiModelProperty("经度")
        private String lon;
        @ApiModelProperty("纬度")
        private String lat;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Point {
        @ApiModelProperty("经度")
        private Double lon;
        @ApiModelProperty("纬度")
        private Double lat;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BoxTransformer {
        private String boxId;
        private String turbineId;
        private Point coord;
        private Double angleDeg;
        private Double offsetM;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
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
    @Data
    public static class MapGeoJson {
        private String type;
        private List<MapGeoJsonFeature> features;
    }

    @Data
    public static class MapGeoJsonFeature {
        private String type;
        private MapGeoJsonGeometry geometry;
        private MapGeoJsonProperties properties;
    }

    @Data
    public static class MapGeoJsonGeometry {
        private String type;
        private List<List<Double>> coordinates;
    }

    @Data
    public static class MapGeoJsonProperties {
        private String name;
        private String type;
        private String loopname;

        @JsonProperty("length_m")
        private Double lengthM;

        @JsonProperty("edge_index")
        private Integer edgeIndex;
    }
}