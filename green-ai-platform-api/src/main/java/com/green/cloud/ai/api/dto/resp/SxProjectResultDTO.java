package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 山西可研项目计算结果DTO（/rpc-api/report/sx/project/{projectId}/result 返回 data 结构）
 */
@Data
@Schema(description = "陕西主要信息项目参数结果表")
public class SxProjectResultDTO implements Serializable {

    @Schema(description = "项目地址（对应 ${project_township_areas}）")
    private String projectAddress;

    @Schema(description = "建设投资（万元）（对应 ${total_investment_in_project}）")
    private String totalInvestment;

    @Schema(description = "装机容量（MW）（对应 ${actual_capacity}）")
    private String actualCapacity;

    @Schema(description = "风机台数（从 project_device 表获取）")
    private String turbineCount;

    @Schema(description = "单机容量（MW）（对应 ${rated_power}）")
    private String ratedPower;

    @Schema(description = "叶轮直径（m）（对应 ${wheel_diameter}）")
    private String rotorDiameter;

    @Schema(description = "轮毂高度（m）（对应 ${hub_height}）")
    private String hubHeight;

    @Schema(description = "年均上网电量（万kWh）（对应 ${projectSelectedDeviceYearPower}）")
    private String annualEnergy;

    @Schema(description = "年均上网小时数（h）（对应 ${projectSelectedDeviceFullLoadHours}）")
    private String annualHours;

    @Schema(description = "资本金财务内部收益率（%）（对应 ${equity_after_tax_internal_rate}）")
    private String equityIRR;

    @Schema(description = "升压站电压等级（kV）（对应 ${proposed_connected_rated_voltage_substation}）")
    private String substationVoltage;

    @Schema(description = "升压站坐标（中心点+拐点，从 project 表组合）")
    private String substationCoord;

    @Schema(description = "主变容量（对应 ${main_transformer_parameters}）")
    private String mainTransformerParam;

    @Schema(description = "接入站名称（对应 ${access_substation_info}）")
    private String accessStation;

    @Schema(description = "集电线路电压等级（对应 ${box_transformer_voltage}）")
    private String collectorVoltage;

    @Schema(description = "线路敷设方式（对应 ${method_laying_collector_lines}）")
    private String lineLayingMethod;

    @Schema(description = "线路总长度（对应 ${collector_line_length_description}）")
    private String lineTotalLength;

    @Schema(description = "线路回路数及回路描述（对应 ${circuits_collector_box_loops_desc}）")
    private String lineLoopDesc;

    @Schema(description = "新建道路信息（对应 ${new_road_information}）")
    private String newRoadInfo;

    @Schema(description = "扩建道路信息（对应 ${expand_road_information}）")
    private String expandRoadInfo;

    @Schema(description = "新建进站道路信息（对应 ${entry_road_information}）")
    private String entryRoadInfo;

    @Schema(description = "风机信息（风电场发电量表 JSON，对应 ${projectWindPowerFarmPowerTableData}）")
    private String projectWindPowerFarmPowerTableData;

    @Schema(description = "地理文件kml等等相关文件")
    private List<GeoFile> geoFiles;
}
