新增首页聚合接口 GET /api/homepage?targetYear=2026&newsSize=5，一次性返回看板六个卡片数据。新建 HomePageController + HomePageService(Impl) + HomePageVO。

1. 项目概况（来自 ai_project）：totalProjectCount 总项目数、totalCapacityMw 规划容量合计(MW)；byTypeList 按 itemType（FD风电/GF光伏）统计项目数与容量合计；byStageList 按 projectStage 统计项目数（初选/储备/立项/可研审查/投资决策/建设/投产）。用 AiProjectMapper selectList 后内存分组统计（量级可控）。

2. 年度目标（annual_target）：取 targetYear（默认当前年）全部记录，按 targetType(1开发 2投产) 汇总 ensureTargetMw/completedMw/完成率，输出 List&lt;AnnualTargetVO 风格分组&gt;。

3. 进度预警（schedule_warning）：同年数据按 warningStage(1储备 2立项 3可研审查 4投资决策) 汇总 planMw/completedMw/lagMw。

4. 投资概况（annual_investment）：同年按 investCategory(1建设投资 2乡村振兴) 分组，组内含 item 明细（itemName/plan/completed/rate）及小计。

5. 战略规划（strategy_plan_target/structure）：取最新规划期全国级(city_code='0')指标列表（含完成率）+ 完成结构列表（火电/风电/光伏，含子项户用光伏），复用 StrategyPlanSyncServiceImpl 已有查询逻辑（服务内注入调用或直接查 mapper）。

6. 政策新闻（policy_news）：取最新 newsSize 条（默认5，按 publish_date 倒序），复用 news page 查询逻辑。

全部字段无数据时返回空集合/0，不抛错；@PermitAll。