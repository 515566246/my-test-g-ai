package com.green.cloud.ai;

import java.math.BigDecimal;

/**
 * 陕西项目集成固定参数配置
 *
 * 字段含义参考 green-product 中的 EditProjectWindReqDTO 和 ProjectDetailSaveReqDTO
 */
public class ShanxiProjectConstant {

    // ==================== 项目基本固定参数 ====================

    /** 项目类型：1-风电可研 (对应 ProjectTypeEnum.WIND_POWER_PROJECT.code) */
    public static final Integer ITEM_TYPE = 1;

    /** 运行方式：3-自动布机 (对应 PowerRunWayEnum 枚举值，需确认) */
    public static final Integer POWER_RUN_WAY = 3;

    /** 轮毂类型：1-指定 (0-倾向, 1-指定) */
    public static final Integer HUB_TYPE = 1;

    /** 默认轮毂高度：140米 */
    public static final Integer PREFER_HUB_HEIGHT = 140;

    // ==================== 储能配置（默认不配置） ====================

    /** 储能系统：3-不配置 (1-自建, 2-租借, 3-不配置) */
    public static final Integer ENERGY_STORAGE = 3;

    /** 储能容量占比（%），不配置时填0 */
    public static final Integer CAPACITY_PROPORTION = 0;

    /** 储能时长（小时），不配置时填0 */
    public static final Integer STORAGE_HOURS = 0;

    /** 储能租赁单价（万元/MWh/年），不配置时填0 */
    public static final Integer RENTAL_UNIT_PRICE = 0;

    // ==================== 其他固定值 ====================

    /** 地质报告类型：1-本场区 (1-本场区, 2-临近场区) */
    public static final Integer GEOLOGICAL_REPORT_TYPE = 1;

    /** 电缆铺设方式：0-未配置 (0-未配置, 1-电缆铺设, 2-架空线路) */
    public static final Integer CABLE_LAYING_METHOD = 0;

    /** 覆冰厚度：999-未配置 (单位mm) */
    public static final Integer ICE_THICKNESS = 999;

    /** 污秽等级：0-未配置 (0-未配置, 1-轻污, 2-中污, 3-重污) */
    public static final Integer DIRTY_LEVEL = 0;

    /** 征地类型：0-未配置 (0-未配置, 1-永久征地, 2-长期租地) */
    public static final Integer LAND_ACQUISITION_TYPE = 0;

    // ==================== 默认公司ID ====================
    /** 默认公司ID（需在系统中存在，用于项目归属） */
    public static final Long DEFAULT_COMPANY_ID = 48L;

    // ==================== 第三步：固定经济参数（参考测试数据） ====================
    // 这些值均可根据业务需要调整
    public static final BigDecimal WIND_TURBINE_UNIT_PRICE = BigDecimal.valueOf(1300);      // 风机单价（元/kW）
    public static final BigDecimal TOWER_BARREL_UNIT_PRICE = BigDecimal.valueOf(8500);     // 塔筒单价（元/t）
    public static final BigDecimal MAIN_TRANSFORMER_UNIT_PRICE = BigDecimal.valueOf(50000); // 主变单价（元/MVA）
    public static final BigDecimal BOX_TRANSFORMER_UNIT_PRICE = BigDecimal.valueOf(95);     // 箱变单价（元/kVA）
    public static final BigDecimal SVG_UNIT_PRICE = BigDecimal.valueOf(70000);              // SVG单价（元/Mvar）
    public static final BigDecimal SEND_OUT_TOTAL_PRICE = BigDecimal.ZERO;                  // 送出工程总费用（万元），将由系统自动计算
    public static final Double FUNDING_RATIO = 20.0;                                        // 项目资金比例（%）
    public static final Double LONG_LOAN_RATE = 3.5;                                        // 长期贷款利率（%）
    public static final Double SHORT_LOAN_RATE = 3.0;                                       // 短期贷款利率（%）
    public static final Double BASIC_CONTINGENCY_RATE = 2.0;                                // 基本预备费费率（%）
    public static final BigDecimal PRE_CONSTRUCTION_FEE = BigDecimal.valueOf(500);          // 工程前期费（万元）
    public static final Double WAGES = 100000.0;                                            // 人工工资（元/人/年）
    public static final Double DEVICE_WARRANTY = 5.0;                                       // 风机质保期（年）
    public static final Double WARRANTY_IN_MATERIAL = 10.0;                                 // 材料费（质保期内）（元/kW）
    public static final Double WARRANTY_OUT_MATERIAL = 15.0;                                // 材料费（质保期外）（元/kW）
    public static final Double OTHER_FEE = 30.0;                                            // 其他费（元/kW）
    public static final Double SAFE_RATE = 0.25;                                            // 保险费率（%）
    public static final Double WARRANTY_IN_FIX = 20.0;                                      // 修理费（质保期内）（元/kW）
    public static final Double WARRANTY_OUT_FIX = 30.0;                                     // 修理费（质保期外）（元/kW）
    public static final Double DEPRECIATION_PERIOD = 20.0;                                  // 折旧年限（年）
    public static final Double DEPRECIATION_RESIDUAL = 5.0;                                 // 折旧残值（%）
    public static final Double LAND_ACQUISITION_FEE = 246790.0;                             // 永久征地费（元/亩）
    public static final Double LAND_COMPENSATION = 213440.0;                                // 永久征地补偿费（元/亩）
    public static final BigDecimal LONG_LAND_ACQUISITION_FEE = BigDecimal.valueOf(113390);  // 长期租地费（元/亩/年）
    public static final BigDecimal TEMP_LAND_RENTAL_FEE = BigDecimal.valueOf(6670);         // 临时用地租用费（元/亩）
    public static final BigDecimal LAND_USE_TAX = BigDecimal.valueOf(10000);                // 土地使用税（元/亩）
    public static final BigDecimal LAND_RECLAMATION_FEE = BigDecimal.valueOf(150000);       // 土地复垦费（元/亩）
    public static final BigDecimal YOUNG_CROP_COMPENSATION_FEE = BigDecimal.valueOf(30000); // 青苗补偿费（元/亩）
    public static final BigDecimal FOREST_LAND_COMPENSATION_FEE = BigDecimal.valueOf(13340); // 林地林木补偿（元/亩）
    public static final BigDecimal FARMLAND_OCCUPIED_TAX = BigDecimal.valueOf(10000);       // 耕地占用税（元/亩）
    public static final Double FEED_IN_TARIFF = 0.354;                                      // 上网电价（元/kWh）
    public static final Double POWER_RATIONING_RATIO = 0.0;                                 // 限电比例（%）
}