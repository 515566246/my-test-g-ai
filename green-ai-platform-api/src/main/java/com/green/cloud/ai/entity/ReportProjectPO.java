package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 风电项目表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("project")
@ApiModel(value = "ProjectPO对象", description = "风电项目表")
public class ReportProjectPO extends BaseEntity {

    @ApiModelProperty(value = "自增id")
    @TableId("id")
    private Long id;

    @ApiModelProperty(value = "项目名称")
    @TableField("project_name")
    private String projectName;

    @ApiModelProperty(value = "项目编号")
    @TableField("project_code")
    private String projectCode;

    @ApiModelProperty(value = "父项目id")
    @TableField("parent_id")
    private Long parentId;

    @ApiModelProperty(value = "用户id")
    @TableField("user_id")
    private Long userId;

    /**
     * 通知手机号
     */
    private String notifyPhone;

    /**
     * 项目终止原因
     */
    private String reason;

    @ApiModelProperty(value = "项目状态")
    @TableField("project_status")
    private Integer projectStatus;

    @ApiModelProperty(value = "储能系统 1自建 2租借 3不配置")
    @TableField("energy_storage")
    private Integer energyStorage;

    @ApiModelProperty(value = "储电小时 1 小时 2小时")
    @TableField("storage_hours")
    private Integer storageHours;

    private Integer isSvg;

    @ApiModelProperty(value = "容量百分比")
    @TableField("capacity_proportion")
    private Integer capacityProportion;

    @ApiModelProperty(value = "配置方式 1自建 2租借")
    @TableField("collocation_method")
    private Integer collocationMethod;

    @ApiModelProperty(value = "租借单价 当配置方式 为租借的时候存在数据")
    @TableField("rental_unit_price")
    private Integer rentalUnitPrice;

    @ApiModelProperty(value = "所包含的所有衍生项目数量")
    @TableField("sun_num")
    private Integer sunNum;

    @ApiModelProperty(value = "主项目为0 衍生项目的排序")
    @TableField("project_sort")
    private Integer projectSort;

    @ApiModelProperty(value = "拐点坐标集合多个区域数据  [\"lat,lng;lat,lng\",\"lat,lng\"]")
    @TableField("coordinate")
    private String coordinate;

    @ApiModelProperty(value = "厂区面积")
    @TableField("region_area")
    private BigDecimal regionArea;
    /**
     * 项目拐点坐标度带
     */
    @TableField("degree3_epsg")
    private String degree3EPSG;

    // 默认半径，只输入中心点时，根据本期容量设置默认值(x<=50MW：5000m  50<x<=100MW：10000m 100<x<=200：15000m)
    private BigDecimal radius;

    @ApiModelProperty(value = "项目总规划装机容量")
    @TableField("total_project_capacity")
    private BigDecimal totalProjectCapacity;

    @ApiModelProperty(value = "本期项目装机容量")
    @TableField("current_project_capacity")
    private BigDecimal currentProjectCapacity;

    @ApiModelProperty(value = "地区地形类型 1 山地 2丘陵3 平原 4 其他 ")
    @TableField("terrain_type")
    private Integer terrainType;

    /**
     * 风机点位
     */
    private String devicePoints;

    @ApiModelProperty(value = "其他 类型下的地形名称")
    @TableField("other_terran_name")
    private String otherTerranName;

    @ApiModelProperty(value = "倾向的风机;分隔(品牌,功率,来源[1-平台 2-用户]) | hh | 2025-04-11")
    @TableField("prefer_device_codes")
    private String preferDeviceCodes;

    /**
     * 轮毂高度类型(0-倾向 1-指定) | yxq | 2025-03-10
     */
    private Integer hubType;

    /**
     * 轮毂高度类型对应的高度(m)
     */
    private Integer preferHubHeight;

    /**
     * 系统初选轮毂高度(m)
     */
    private Integer systemHubHeight;

    @ApiModelProperty(value = "倾向升压站点位,[{\"lat\":\"123\",\"lng\":\"456\",\"isBest\":true},{\"lat\":\"123\",\"lng\":\"456\",\"isBest\":false}]")
    @TableField("booster_station_locations")
    private String boosterStationLocations;

    @ApiModelProperty(value = "是否存在项目地形图片 1 存在 0 不存在")
    @TableField("is_terrain_image")
    private Integer isTerrainImage;

    @ApiModelProperty(value = "是否存在测风塔图片 1 存在 0 不存在")
    @TableField("is_anemometer_image")
    private Integer isAnemometerImage;

    @ApiModelProperty(value = "是否包含气象站图片 1 存在 0 不存在")
    @TableField("is_weather_station_image")
    private Integer isWeatherStationImage;

    @ApiModelProperty(value = "拟接入变电站额定电压 1:110Kv 2 220Kv")
    @TableField("substation_rated_voltage")
    private Integer substationRatedVoltage;

    @ApiModelProperty(value = "是否存在测风塔数据 1 存在 0 不存在")
    @TableField("is_anemometer_tower_data")
    private Integer isAnemometerTowerData;

    /**
     * 测风塔经纬度坐标
     */
    private String cftPointList;

    @ApiModelProperty(value = "测风塔数量")
    @TableField("anemometer_tower_num")
    private Integer anemometerTowerNum;

    @ApiModelProperty(value = "是否存在地址勘查报告 1 存在 0 不存在")
    @TableField("is_geological_survey_report")
    private Integer isGeologicalSurveyReport;

    @ApiModelProperty(value = "地址勘查报告是否是本场区 1 存在 0 不存在")
    @TableField("geological_report_type")
    private Integer geologicalReportType;

    @ApiModelProperty(value = "是否存在地形图 1 存在 0 不存在")
    @TableField("is_topographic_map")
    private Integer isTopographicMap;

    @ApiModelProperty(value = "是否存在接入系统报告1 存在 0 不存在")
    @TableField("is_system_report")
    private Integer isSystemReport;

    @ApiModelProperty(value = "是否存在气象站数据 1 存在 0 不存在")
    @TableField("is_weather_station_data")
    private Integer isWeatherStationData;

    @ApiModelProperty(value = "是否存在环评报告 1 存在 0 不存在")
    @TableField("is_eia_report")
    private Integer isEiaReport;

    @ApiModelProperty(value = "是否存在水保报告 1 存在 0 不存在")
    @TableField("is_water_conservation_report")
    private Integer isWaterConservationReport;

    @ApiModelProperty(value = "拟接入变电站名称 ")
    @TableField("access_substation_name")
    private String accessSubstationName;

    @ApiModelProperty(value = "拟接入变电站经纬度 ")
    @TableField("access_substation_points")
    private String accessSubstationPoints;

    @ApiModelProperty(value = "内部收益率税前 ")
    @TableField("internal_rate_return_before_tax")
    private Double internalRateReturnBeforeTax;

    @ApiModelProperty(value = "内部收益率税后 ")
    @TableField("internal_rate_return_after_tax")
    private Double internalRateReturnAfterTax;

    /**
     * 报告结果
     */
    @Deprecated
    private String reportObjectKey;

    /**
     * PDF报告结果
     */
    @Deprecated
    private String pdfReportObjectKey;

    /**
     * 报告生成完成时间
     */
    @Deprecated
    private LocalDateTime reportFinishTime;

    @ApiModelProperty(value = "项目运行标识 1 新建 2 调整 3 优化")
    @TableField("run_type")
    private Integer runType;

    @ApiModelProperty(value = "基于某一项目id 发起的一键优化")
    @TableField("optimize_base_id")
    private Long optimizeBaseId;

    @ApiModelProperty(value = "项目调整的级别")
    @TableField("adjust_level")
    private Integer adjustLevel;

    @ApiModelProperty(value = "电缆铺设方式 0 无 1架空2直埋 CableMethodEnum 枚举")
    @TableField("cable_laying_method")
    private Integer cableLayingMethod;

    @ApiModelProperty(value = "覆冰厚度  单位厘米  IceThicknessEnum 枚举")
    @TableField("ice_thickness")
    private Integer iceThickness;

    @ApiModelProperty(value = "电网污秽等级 DirtyLevelEnum")
    @TableField("dirty_level")
    private Integer dirtyLevel;

    /**
     * 项目类型(1-一键风电可研 …)
     */
    private Integer itemType;

    /**
     * 规划装机容量方式(1-指定容量 2-最大限度规划)
     */
    private Integer capacityMode;

    /**
     * 备选风机台数
     */
    private Integer spareDeviceNum;


    @ApiModelProperty(value = "征地类型  1为长期征地，0为永久征地")
    @TableField("land_acquisition_type")
    private Integer landAcquisitionType;

    @ApiModelProperty(value = "风机点位面数据")
    @TableField("device_points_plane")
    private String devicePointsPlane;

    @ApiModelProperty(value = "用户上传升压站区域点位")
    @TableField("user_booster_station_area_point")
    private String userBoosterStationAreaPoint;

    @ApiModelProperty(value = "最终升压站区域点位")
    @TableField("final_booster_station_area_point")
    private String finalBoosterStationAreaPoint;

    @ApiModelProperty(value = "第二步骤 是否存在中尺度文件  1 存在 0 不存在")
    private Integer isMesoscaleFile;

    @ApiModelProperty("第二步骤 中尺度经纬度坐标")
    private String mesoscalePoint;
    /**
     * 发电量计算方式(1-wt 2-hehai) | hh |2025-03-24
     */
    private Integer powerRunWay;

    @ApiModelProperty(value = "每层的风速  [{\"height\":10,\"speed\":3.2},{\"height\":20,\"speed\":4.5}] ")
    private String eachHeightSpeed;
}
