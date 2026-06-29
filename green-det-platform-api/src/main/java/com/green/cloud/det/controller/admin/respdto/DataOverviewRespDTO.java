package com.green.cloud.det.controller.admin.respdto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 数据总览响应 DTO
 * <p>
 * 入参: projectId
 * 包含6个区域数据:
 * 1. 挖填方统计（柱状图）
 * 2. 项目施工情况（表格）
 * 3. 项目施工进度（折线图）
 * 4. 道路对比分析
 * 5. 风机基础及吊装平台对比分析
 * 6. 升压站对比分析
 */
@Data
@Schema(description = "数据总览响应")
public class DataOverviewRespDTO {

    @Schema(description = "挖填方统计（左上柱状图）")
    private EarthworkStats earthworkStats;

    @Schema(description = "项目施工情况（中上表格）")
    private ConstructionOverview constructionOverview;

    @Schema(description = "项目施工进度（右上折线图）")
    private ProgressTrend progressTrend;

    @Schema(description = "道路对比分析（左下）")
    private RoadComparison roadComparison;

    @Schema(description = "风机基础及吊装平台对比分析（中下）")
    private TurbineHoistComparison turbineHoistComparison;

    @Schema(description = "升压站对比分析（右下）")
    private SubstationComparison substationComparison;

    // ==================== 1. 挖填方统计 ====================

    @Data
    @Schema(description = "挖填方统计")
    public static class EarthworkStats {

        @Schema(description = "总填方量(m³)")
        private BigDecimal totalFillVolume;

        @Schema(description = "总挖方量(m³)")
        private BigDecimal totalExcavationVolume;

        @Schema(description = "月度挖填方数据（柱状图用）")
        private List<MonthlyEarthworkItem> monthlyData;
    }

    @Data
    @Schema(description = "月度挖填方数据项")
    public static class MonthlyEarthworkItem {

        @Schema(description = "月份(格式: 2026-01)")
        private String yearMonth;

        @Schema(description = "道路-填方量(m³)")
        private BigDecimal roadFill;

        @Schema(description = "道路-挖方量(m³)")
        private BigDecimal roadExcavation;

        @Schema(description = "风机+吊装-填方量(m³)")
        private BigDecimal turbineHoistFill;

        @Schema(description = "风机+吊装-挖方量(m³)")
        private BigDecimal turbineHoistExcavation;

        @Schema(description = "升压站-填方量(m³)")
        private BigDecimal substationFill;

        @Schema(description = "升压站-挖方量(m³)")
        private BigDecimal substationExcavation;
    }

    // ==================== 2. 项目施工情况 ====================

    @Data
    @Schema(description = "项目施工情况")
    public static class ConstructionOverview {

        @Schema(description = "道路施工情况")
        private DomainConstructionStatus road;

        @Schema(description = "风机施工情况")
        private DomainConstructionStatus turbine;

        @Schema(description = "吊装平台施工情况")
        private DomainConstructionStatus hoistPlatform;

        @Schema(description = "升压站施工情况")
        private DomainConstructionStatus substation;
    }

    @Data
    @Schema(description = "单个品类的施工情况")
    public static class DomainConstructionStatus {

        @Schema(description = "总数量/总长度（道路为长度km，其他为数量）")
        private BigDecimal totalValue;

        @Schema(description = "单位描述")
        private String unitDesc;

        @Schema(description = "已完工数量/长度")
        private BigDecimal completedValue;

        @Schema(description = "施工中数量")
        private Integer inProgressCount;

        @Schema(description = "待启动数量")
        private Integer notStartedCount;

        @Schema(description = "整体进度(%)")
        private BigDecimal progressPercent;
    }

    // ==================== 3. 项目施工进度（折线图） ====================

    @Data
    @Schema(description = "项目施工进度趋势")
    public static class ProgressTrend {

        @Schema(description = "月度累计完工进度数据")
        private List<MonthlyProgressItem> monthlyData;
    }

    @Data
    @Schema(description = "月度施工进度项")
    public static class MonthlyProgressItem {

        @Schema(description = "月份(格式: 2026-01)")
        private String yearMonth;

        @Schema(description = "道路完工进度(%)")
        private BigDecimal roadProgress;

        @Schema(description = "风机基础完工进度(%)")
        private BigDecimal turbineProgress;

        @Schema(description = "吊装平台完工进度(%)")
        private BigDecimal hoistProgress;

        @Schema(description = "升压站完工进度(%)")
        private BigDecimal substationProgress;
    }

    // ==================== 4. 道路对比分析 ====================

    @Data
    @Schema(description = "道路对比分析")
    public static class RoadComparison {

        @Schema(description = "总路段数")
        private Integer totalSections;

        @Schema(description = "已完工路段数")
        private Integer completedSections;

        @Schema(description = "土石方对比")
        private EarthworkComparison earthwork;

        // TODO 后续算法完善后补充
        @Schema(description = "长度对比 - TODO")
        private RoadLengthComparison lengthComparison;

        @Schema(description = "宽度检测 - TODO")
        private RoadWidthComparison widthComparison;

        @Schema(description = "纵断面高程 - TODO")
        private RoadElevationComparison elevationComparison;

        @Schema(description = "路面横坡 - TODO")
        private RoadCrossSlopeComparison crossSlopeComparison;
    }

    @Data
    @Schema(description = "土石方对比（道路/风机/吊装/升压站通用）")
    public static class EarthworkComparison {

        @Schema(description = "实际开挖总量(m³)")
        private BigDecimal actualExcavation;

        @Schema(description = "设计开挖总量(m³)")
        private BigDecimal designExcavation;

        @Schema(description = "挖方偏差率(%)，负数表示实际挖少了")
        private BigDecimal excavationDeviationRate;

        @Schema(description = "实际回填总量(m³)")
        private BigDecimal actualFill;

        @Schema(description = "设计回填总量(m³)")
        private BigDecimal designFill;

        @Schema(description = "填方偏差率(%)")
        private BigDecimal fillDeviationRate;
    }

    @Data
    @Schema(description = "道路长度对比 - TODO 算法完善后实现")
    public static class RoadLengthComparison {

        @Schema(description = "是否已有数据")
        private Boolean available = false;
    }

    @Data
    @Schema(description = "道路宽度检测 - TODO 算法完善后实现")
    public static class RoadWidthComparison {

        @Schema(description = "是否已有数据")
        private Boolean available = false;
    }

    @Data
    @Schema(description = "道路纵断面高程检测 - TODO 算法完善后实现")
    public static class RoadElevationComparison {

        @Schema(description = "是否已有数据")
        private Boolean available = false;
    }

    @Data
    @Schema(description = "道路路面横坡检测 - TODO 算法完善后实现")
    public static class RoadCrossSlopeComparison {

        @Schema(description = "是否已有数据")
        private Boolean available = false;
    }

    // ==================== 5. 风机基础及吊装平台对比分析 ====================

    @Data
    @Schema(description = "风机基础及吊装平台对比分析")
    public static class TurbineHoistComparison {

        @Schema(description = "风机总数量")
        private Integer totalTurbines;

        @Schema(description = "已完工风机基础数量")
        private Integer completedTurbineBases;

        @Schema(description = "已完工吊装平台数量")
        private Integer completedPlatforms;

        @Schema(description = "吊装平台土石方对比")
        private EarthworkComparison hoistPlatformEarthwork;

        @Schema(description = "风机基础土石方对比")
        private EarthworkComparison turbineEarthwork;

        // TODO 后续算法完善后补充
        @Schema(description = "风机基础尺寸检测 - TODO")
        private TurbineDimensionComparison dimensionComparison;

        @Schema(description = "风机基础垂直度检测 - TODO")
        private TurbineVerticalityComparison verticalityComparison;
    }

    @Data
    @Schema(description = "风机基础尺寸检测 - TODO")
    public static class TurbineDimensionComparison {

        @Schema(description = "是否已有数据")
        private Boolean available = false;
    }

    @Data
    @Schema(description = "风机基础垂直度检测 - TODO")
    public static class TurbineVerticalityComparison {

        @Schema(description = "是否已有数据")
        private Boolean available = false;
    }

    // ==================== 6. 升压站对比分析 ====================

    @Data
    @Schema(description = "升压站对比分析")
    public static class SubstationComparison {

        @Schema(description = "升压站总建筑物/构筑物数量")
        private Integer totalBuildings;

        @Schema(description = "已完工建筑物/构筑物数量")
        private Integer completedBuildings;

        @Schema(description = "升压站土石方对比")
        private EarthworkComparison earthwork;

        // TODO 后续算法完善后补充
        @Schema(description = "各类建筑明细对比 - TODO")
        private List<SubstationBuildingDetail> buildingDetails;
    }

    @Data
    @Schema(description = "升压站建筑物明细 - TODO")
    public static class SubstationBuildingDetail {

        @Schema(description = "建筑物名称")
        private String buildingName;

        @Schema(description = "建筑物类型(1综合楼/2生产楼/3附属用房/4站内道路/5废弃)")
        private Integer buildingType;

        @Schema(description = "是否已有数据")
        private Boolean available = false;
    }
}
