package com.green.cloud.ai.service.sxreport;

/**
 * SX 报告占位符统一常量
 * <p>
 * 命名规则：
 * <ul>
 *     <li>可研原样取的参数：保留原英文占位符</li>
 *     <li>中文名转英文的新参数：统一加 SX_ 前缀</li>
 * </ul>
 * 该接口仅声明常量，不允许被实现，不允许有其他成员。
 */
public interface SxReportKey {

    // ==================== 通用 / 保留原名 ====================

    /** 项目名称 - 来源：可研参数 ${project_name} */
    String PROJECT_NAME = "${project_name}";

    /** 项目装机容量 - 来源：可研计算所得（${projectSelectedDeviceInstallCapacity} ÷ 10） */
    String PROJECT_CAPACITY = "${projectCapacity}";

    /** 项目总投资 - 来源：前端填写；未填取可研 ${total_investment_in_project}；格式：≥1亿→"X.X亿元"（向上取整1位），否则"XXX万元" */
    String TOTAL_INVESTMENT = "${total_investment_in_project}";

    /** 场区所属县区 - 来源：可研参数 ${project_city_name}（值即市名，如"潜江市"） */
    String DISTRICT_SITE_BELONGS = "${district_site_belongs}";

    // ==================== SX_ 前缀：陕西计算所得 / 前端 / 当前用户 ====================

    /** 项目地址 - 来源：陕西计算所得；格式：省+市+县区+乡镇，多乡镇用"、"连接（例：陕西省咸阳市淳化县官庄镇、十里塬镇） */
    String SX_PROJECT_ADDRESS = "${SX_project_address}";

    /** 项目详细选址 - 来源：陕西计算所得；模板拼接 ${SX_project_address} + 用地面积 + 风机点位数量 + 固定尾串 */
    String SX_PROJECT_DETAILED_ADDRESS = "${SX_project_detailed_address}";

    /** 请示文件类型 - 来源：前端填写（多类型时循环使用） */
    String SX_REQUEST_DOC_TYPE = "${SX_request_doc_type}";

    //    项目选址类型（简写/详细）
    String SX_SITE_SELECTION_TYPE = "${SX_site_selection_type}";
    //请示文件标题
    String SX_REQUEST_DOC_CONTENT = "${SX_request_doc_content}";

    /** 对接政府部门 - 来源：前端填写 */
    String SX_DOCKING_DEPARTMENT = "${SX_docking_department}";

    /** 场区所属市 - 来源：可研获取（值同 ${district_site_belongs}） */
    String SX_BELONGING_CITY = "${district_site_belongs}";

    /** 项目所属市县区 - 来源：复用 ${SX_project_address}（立项报告用） */
    String SX_BELONGING_REGION = "${SX_belonging_region}";

    /** 并网项目年份 - 来源：前端填写 */
    String SX_GRID_YEAR = "${SX_grid_year}";

    /** 投资方 - 来源：前端填写；默认"陕西华电新能源发电有限公司" */
    String SX_INVESTOR = "${SX_investor}";

    /** 联系人名字 - 来源：当前登录用户昵称 */
    String SX_CONTACT_NAME = "${SX_contact_name}";

    /** 联系人电话 - 来源：当前登录用户手机号 */
    String SX_CONTACT_PHONE = "${SX_contact_phone}";

    /** 落款日期 - 来源：默认值（当前日期，格式 yyyy年M月d日） */
    String SX_SIGN_DATE = "${SX_sign_date}";

    /** 会议时间 - 来源：前端填写（投审会通知） */
    String SX_MEETING_TIME = "${SX_meeting_time}";

    /** 会议地点 - 来源：前端填写（投审会通知） */
    String SX_MEETING_LOCATION = "${SX_meeting_location}";

    /** 项目所属三级公司简称 - 来源：待定（返回 null） */
    String SX_THIRD_LEVEL_COMPANY = "${SX_third_level_company}";

    /** 参会人员 - 来源：前端填写（投审会通知） */
    String SX_ATTENDEES = "${SX_attendees}";

    /** 生成日期 - 来源：前端填写；默认当前日期（投审会通知） */
    String SX_GENERATE_DATE = "${SX_generate_date}";

    /** 项目建设背景 - 来源：BidReportDictEnum.YEAR_2026 模板拼接（立项报告） */
    String SX_PROJECT_BACKGROUND = "${SX_project_background}";

    /** 地垒类型 - 来源：AiProject.horstType（汉字，直接透传） */
    String SX_HORST_TYPE = "${SX_horst_type}";

    /** 地貌特征 - 来源：AiProject.landformFeature */
    String SX_LANDFORM_FEATURE = "${SX_landform_feature}";

    /** 是否涉敏 - 来源：AiProject.isSensitive（1→"是"，其他→"否"） */
        String SX_IS_SENSITIVE = "${SX_is_sensitive}";

    /** 接入距离描述 - 来源：陕西计算所得（新建：站-接入站直线距离×1.3；改建：风机到站最近距离；保留2位小数） */
    String SX_ACCESS_DISTANCE_DESC = "${SX_access_distance_desc}";

    /** 升压站描述 - 来源：陕西计算所得（新建/改扩建分支，拼接电压、主变台数、容量） */
    String SX_BOOSTER_STATION_DESC = "${SX_booster_station_desc}";

    /** 道路描述 - 来源：陕西计算所得（新建场内/扩建/新建进站三段，长度为0不显示） */
    String SX_ROAD_DESC = "${SX_road_desc}";

    /** 公司意见 - 来源：前端填写（to新能源公司→"项目公司意见"，to陕西公司→"新能源公司意见"） */
    String SX_COMPANY_OPINION = "${SX_company_opinion}";

    /** 具体意见 - 来源：后端拼接（to新能源公司固定文案；to陕西公司含会议纪要时间） */
    String SX_SPECIFIC_OPINION = "${SX_specific_opinion}";

    /** 前期工作安排 - 来源：前端填写（3个时间拼装） */
    String SX_EARLY_WORK_PLAN = "${SX_early_work_plan}";

    /** 取得竞配指标年份 - 来源：BidReportDictEnum.YEAR_2026.getYear() */
    String SX_COMPETITIVE_YEAR = "${SX_competitive_year}";

    /** 取得竞配指标日期 - 来源：BidReportDictEnum.YEAR_2026.getPublishTime() */
    String SX_COMPETITIVE_DATE = "${SX_competitive_date}";

    /** 主要价格 - 来源：待定（返回 null） */
    String SX_MAIN_PRICE = "${SX_main_price}";

    /** 投资情况 - 来源：待定（返回 null） */
    String SX_INVESTMENT_SITUATION = "${SX_investment_situation}";

    /** 经济评价 - 来源：可研 ${equity_after_tax_internal_rate}（≥6.5→满足，<6.5→不满足） */
    String SX_ECONOMIC_EVALUATION = "${SX_economic_evaluation}";

    /** 主要财务指标汇总表 - 来源：待定（返回 null） */
    String SX_FINANCIAL_TABLE = "${SX_financial_table}";

    /** 前期费用计划 - 来源：前端填写（拟申请前期费 + 本年预计发生前期费拼装） */
    String SX_EARLY_COST_PLAN = "${SX_early_cost_plan}";

    /** 立项附件目录 - 来源：陕西计算所得（按顺序：立项申请报告→竞配结果文件→项目报告→党委会纪要；全局连续编号） */
    String SX_ATTACHMENT_CATALOG = "${SX_attachment_catalog}";

    // ==================== 可研原样参数（立项报告专用） ====================

    /** 场区海拔高度 - 来源：可研 ${project_field_elevation_range} */
    String FIELD_ELEVATION_RANGE = "${project_field_elevation_range}";

    /** 选定风机组总台数 - 来源：可研 ${total_turbine_count} */
    String TOTAL_TURBINE_COUNT = "${total_turbine_count}";

    /** 选定风机组单机容量 - 来源：可研 ${rated_power} */
    String RATED_POWER = "${rated_power}";

    /** 装机容量 - 来源：可研 ${projectSelectedDeviceInstallCapacity} */
    String INSTALL_CAPACITY = "${projectSelectedDeviceInstallCapacity}";

    /** 场区距所属县区直线距离 - 来源：可研 ${district_site_distance} */
    String DISTRICT_SITE_DISTANCE = "${district_site_distance}";

    /** 选定风机组轮毂高度 - 来源：可研 ${hub_height} */
    String HUB_HEIGHT = "${hub_height}";

    /** 测风塔座数 - 来源：可研计算所得（默认1；否则统计 ${wind_tower_number} 数量） */
    String WIND_TOWER_SEAT_NUMBER = "${windTowerSeatNumber}";

    /** 年上网电量 - 来源：可研 ${projectSelectedDeviceYearPower} */
    String YEAR_POWER = "${projectSelectedDeviceYearPower}";

    /** 等效满负荷小时数 - 来源：可研 ${projectSelectedDeviceFullLoadHours} */
    String FULL_LOAD_HOURS = "${projectSelectedDeviceFullLoadHours}";

    /** 测风塔轮毂高度处平均风速 - 来源：可研 ${hubHeightRevisedAvgWindSpeedDesc} */
    String AVG_WIND_SPEED = "${hubHeightRevisedAvgWindSpeedDesc}";

    /** 测风塔轮毂高度处平均风功率 - 来源：可研 ${hubHeightRevisedAvgWindPowerDesc} */
    String AVG_WIND_POWER = "${hubHeightRevisedAvgWindPowerDesc}";
}