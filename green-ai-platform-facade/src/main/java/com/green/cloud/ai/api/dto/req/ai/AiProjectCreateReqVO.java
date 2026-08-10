package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 智能选址创建-AI项目-创建请求 VO
 */
@Data
@Schema(name = "AiProjectCreateReqVO", description = "智能选址创建-AI项目-创建请求 VO")
public class AiProjectCreateReqVO {

    @Schema(description = "项目类型（风电/光伏）", example = "FD/GF")
    private String itemType;

    @Schema(description = "项目名称", example = "XX风电场项目")
    private String projectName;

    @Schema(description = "省份", example = "110")
    private String province;

    @Schema(description = "城市", example = "120")
    private String city;

    @Schema(description = "区县", example = "130")
    private String district;

    @Schema(description = "省份", example = "陕西省")
    private String provinceName;

    @Schema(description = "城市", example = "榆林市")
    private String cityName;

    @Schema(description = "区县", example = "榆阳区")
    private String districtName;

    @Schema(description = "详细地址", example = "榆林市榆阳区XX路XX号")
    private String address;

    @Schema(description = "规划容量MW", example = "200.00")
    private BigDecimal currentProjectCapacity;

    @Schema(description = "资本金财务内部收益率%", example = "6.5")
    private BigDecimal capitalFinancialRate;

    @Schema(description = "推荐机型", example = "WTG5000-156")
    private String recommendedModel;

    @Schema(description = "项目中心点经度", example = "113.4090550")
    private BigDecimal longitude;

    @Schema(description = "项目中心点纬度", example = "36.4172120")
    private BigDecimal latitude;

    @Schema(description = "场区范围JSON")
    private List<RegionPointDTO> coordinate;

    @Schema(description = "风机点位内容JSON")
    private List<WindTurbinePointDTO> windTurbinePoints;

    @Schema(description = "升压站位置JSON")
    private List<BoosterStationLocationDTO> boosterStationLocations;

    @Schema(description = "接入站名称", example = "XX变电站")
    private String accessSubstationName;
    @Schema(description = "接入站位置JSON")
    private List<AccessSubstationPointDTO> accessSubstationPoints;

    @Schema(description = "送出工程接入方式", example = "1架空线路 2电缆铺设")
    private Integer sendOutType;

    @Schema(description = "文件集合JSON")
    private List<FileInfoDTO> fileCollection;

    @Schema(description = "备注", example = "项目备注信息")
    private String notes;
}
