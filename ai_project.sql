/*
 Navicat Premium Dump SQL

 Source Server         : postgre
 Source Server Type    : PostgreSQL
 Source Server Version : 90204 (90204)
 Source Host           : 172.16.14.71:5432
 Source Catalog        : wh_sx_ai
 Source Schema         : public

 Target Server Type    : PostgreSQL
 Target Server Version : 90204 (90204)
 File Encoding         : 65001

 Date: 23/07/2026 16:36:04
*/


-- ----------------------------
-- Table structure for ai_project
-- ----------------------------
DROP TABLE IF EXISTS "public"."ai_project";
CREATE TABLE "public"."ai_project" (
  "id" int8 NOT NULL DEFAULT nextval('project_id_seq'::regclass),
  "project_code" varchar(100) COLLATE "pg_catalog"."default",
  "item_type" varchar(20) COLLATE "pg_catalog"."default",
  "project_name" varchar(50) COLLATE "pg_catalog"."default",
  "province" varchar(50) COLLATE "pg_catalog"."default",
  "city" varchar(50) COLLATE "pg_catalog"."default",
  "district" varchar(50) COLLATE "pg_catalog"."default",
  "address" varchar(50) COLLATE "pg_catalog"."default",
  "current_project_capacity" numeric(10,2),
  "capital_financial_rate" numeric(5,2),
  "project_stage" varchar(50) COLLATE "pg_catalog"."default",
  "approval_status" varchar(50) COLLATE "pg_catalog"."default",
  "coordinate" text COLLATE "pg_catalog"."default",
  "wind_turbine_points" text COLLATE "pg_catalog"."default",
  "booster_station_locations" text COLLATE "pg_catalog"."default",
  "access_substation_name" varchar(100) COLLATE "pg_catalog"."default",
  "access_substation_points" text COLLATE "pg_catalog"."default",
  "send_out_type" int1 DEFAULT 1,
  "file_collection" text COLLATE "pg_catalog"."default",
  "is_assigned" int1 DEFAULT '0'::tinyint,
  "manager_id" int4,
  "manager_name" text COLLATE "pg_catalog"."default",
  "manager_company" text COLLATE "pg_catalog"."default",
  "is_reserved" int1 DEFAULT '0'::tinyint,
  "is_verified" int1 DEFAULT '0'::tinyint,
  "verification_conclusion" text COLLATE "pg_catalog"."default",
  "verification_attachments" text COLLATE "pg_catalog"."default",
  "is_established" int1 DEFAULT '0'::tinyint,
  "create_from" int1 DEFAULT '1'::tinyint,
  "is_return_project" int1 DEFAULT '0'::tinyint,
  "notes" text COLLATE "pg_catalog"."default",
  "deleted" int1 DEFAULT '0'::tinyint,
  "creator" text COLLATE "pg_catalog"."default",
  "create_time" timestamp(6) DEFAULT pg_systimestamp(),
  "updater" text COLLATE "pg_catalog"."default",
  "update_time" timestamp(6) DEFAULT pg_systimestamp(),
  "is_user_show" int1 DEFAULT 1,
  "longitude" numeric(11,7),
  "latitude" numeric(10,7),
  "province_name" varchar(50) COLLATE "pg_catalog"."default",
  "city_name" varchar(50) COLLATE "pg_catalog"."default",
  "district_name" varchar(50) COLLATE "pg_catalog"."default",
  "recommended_model" varchar(100) COLLATE "pg_catalog"."default",
  "project_reserve_time" timestamp(6),
  "project_initiation_time" timestamp(6),
  "feasibility_review_time" timestamp(6),
  "investment_decision_time" timestamp(6),
  "project_construction_time" timestamp(6),
  "project_operation_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."ai_project"."id" IS '主键ID';
COMMENT ON COLUMN "public"."ai_project"."project_code" IS '项目编号';
COMMENT ON COLUMN "public"."ai_project"."item_type" IS '项目类型（风电/光伏）';
COMMENT ON COLUMN "public"."ai_project"."project_name" IS '项目名称';
COMMENT ON COLUMN "public"."ai_project"."province" IS '省份';
COMMENT ON COLUMN "public"."ai_project"."city" IS '城市';
COMMENT ON COLUMN "public"."ai_project"."district" IS '区县';
COMMENT ON COLUMN "public"."ai_project"."address" IS '详细地址';
COMMENT ON COLUMN "public"."ai_project"."current_project_capacity" IS '规划容量MW';
COMMENT ON COLUMN "public"."ai_project"."capital_financial_rate" IS '资本金财务内部收益率%';
COMMENT ON COLUMN "public"."ai_project"."project_stage" IS '阶段';
COMMENT ON COLUMN "public"."ai_project"."approval_status" IS '审批状态';
COMMENT ON COLUMN "public"."ai_project"."coordinate" IS '场区范围JSON，示例：[{"regionCode":1,"longitude":"113.409055","latitude":"36.417212"},{"regionCode":1,"longitude":"113.542849","latitude":"36.417799"},{"regionCode":1,"longitude":"113.542320","latitude":"36.507913"},{"regionCode":1,"longitude":"113.408371","latitude":"36.507324"}]';
COMMENT ON COLUMN "public"."ai_project"."wind_turbine_points" IS '风机点位内容JSON 示例：[{"longitude":113.45254898,"latitude":36.41923635},{"longitude":113.45628262,"latitude":36.43151644},{"longitude":113.45409125,"latitude":36.42256662},{"longitude":113.45853567,"latitude":36.43751765},{"longitude":113.46044809,"latitude":36.44307608},{"longitude":113.48164424,"latitude":36.41756252},{"longitude":113.48715752,"latitude":36.42495579},{"longitude":113.48882586,"latitude":36.44820044},{"longitude":113.49667937,"latitude":36.46395545},{"longitude":113.50229859,"latitude":36.48975673},{"longitude":113.5172385,"latitude":36.49507422},{"longitude":113.53008628,"latitude":36.49377183},{"longitude":113.51582766,"latitude":36.42675139},{"longitude":113.52295965,"latitude":36.4178075},{"longitude":113.53025794,"latitude":36.41995723},{"longitude":113.51131618,"latitude":36.44547324}]';
COMMENT ON COLUMN "public"."ai_project"."booster_station_locations" IS '升压站位置JSON 示例：[{"lng":111,"lat":22,"isBest":1},{"lng":111,"lat":22,"isBest":0}]';
COMMENT ON COLUMN "public"."ai_project"."access_substation_name" IS '接入站名称';
COMMENT ON COLUMN "public"."ai_project"."access_substation_points" IS '接入站位置JSON 示例：[116.5467,33.162561]';
COMMENT ON COLUMN "public"."ai_project"."send_out_type" IS '送出工程接入方式  1架空线路 2电缆铺设';
COMMENT ON COLUMN "public"."ai_project"."file_collection" IS '文件集合JSON';
COMMENT ON COLUMN "public"."ai_project"."is_assigned" IS '是否分配负责人(0-否 1-是)';
COMMENT ON COLUMN "public"."ai_project"."manager_id" IS '负责人Id';
COMMENT ON COLUMN "public"."ai_project"."manager_name" IS '负责人';
COMMENT ON COLUMN "public"."ai_project"."manager_company" IS '负责人所属公司';
COMMENT ON COLUMN "public"."ai_project"."is_reserved" IS '是否储备(0-否 1-是)';
COMMENT ON COLUMN "public"."ai_project"."is_verified" IS '是否核查(0-否 1-是)';
COMMENT ON COLUMN "public"."ai_project"."verification_conclusion" IS '核查结论';
COMMENT ON COLUMN "public"."ai_project"."verification_attachments" IS '核查附件JSON';
COMMENT ON COLUMN "public"."ai_project"."is_established" IS '是否立项(0-否 1-是)';
COMMENT ON COLUMN "public"."ai_project"."create_from" IS '项目数据生成来源（0-智能选址 1-用户创建）';
COMMENT ON COLUMN "public"."ai_project"."is_return_project" IS '是否需要重跑项目 0-不用  1-需要重跑';
COMMENT ON COLUMN "public"."ai_project"."notes" IS '备注';
COMMENT ON COLUMN "public"."ai_project"."deleted" IS '是否删除(0-否 1-是)';
COMMENT ON COLUMN "public"."ai_project"."creator" IS '创建人';
COMMENT ON COLUMN "public"."ai_project"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."ai_project"."updater" IS '变更人';
COMMENT ON COLUMN "public"."ai_project"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."ai_project"."is_user_show" IS '用户是否可见：（1：可见/  0：不可见）';
COMMENT ON COLUMN "public"."ai_project"."longitude" IS '项目中心点经度';
COMMENT ON COLUMN "public"."ai_project"."latitude" IS '项目中心点纬度';
COMMENT ON COLUMN "public"."ai_project"."province_name" IS '省份名称';
COMMENT ON COLUMN "public"."ai_project"."city_name" IS '城市名称';
COMMENT ON COLUMN "public"."ai_project"."district_name" IS '区县名称';
COMMENT ON COLUMN "public"."ai_project"."recommended_model" IS '推荐机型';
COMMENT ON COLUMN "public"."ai_project"."project_reserve_time" IS '项目储备时间';
COMMENT ON COLUMN "public"."ai_project"."project_initiation_time" IS '项目立项时间';
COMMENT ON COLUMN "public"."ai_project"."feasibility_review_time" IS '可研审查时间';
COMMENT ON COLUMN "public"."ai_project"."investment_decision_time" IS '投资决策时间';
COMMENT ON COLUMN "public"."ai_project"."project_construction_time" IS '项目施工时间';
COMMENT ON COLUMN "public"."ai_project"."project_operation_time" IS '项目投产时间';
COMMENT ON TABLE "public"."ai_project" IS 'ai评审项目表';

-- ----------------------------
-- Table structure for api_invoke_log
-- ----------------------------
DROP TABLE IF EXISTS "public"."api_invoke_log";
CREATE TABLE "public"."api_invoke_log" (
  "id" int8 NOT NULL DEFAULT nextval('api_invoke_log_id_seq'::regclass),
  "biz_type" text COLLATE "pg_catalog"."default",
  "biz_id" text COLLATE "pg_catalog"."default",
  "biz_tag" text COLLATE "pg_catalog"."default",
  "api_code" text COLLATE "pg_catalog"."default",
  "request_url" text COLLATE "pg_catalog"."default",
  "request_method" text COLLATE "pg_catalog"."default" DEFAULT 'POST'::text,
  "request_params" text COLLATE "pg_catalog"."default",
  "invoke_mode" int1 DEFAULT '0'::tinyint,
  "invoke_status" int1 DEFAULT '0'::tinyint,
  "error_msg" text COLLATE "pg_catalog"."default",
  "retry_count" int4 DEFAULT 0,
  "callback_time" timestamp(6),
  "callback_status" int1 DEFAULT '0'::tinyint,
  "callback_content" text COLLATE "pg_catalog"."default",
  "callback_request_id" text COLLATE "pg_catalog"."default",
  "creator" text COLLATE "pg_catalog"."default",
  "create_time" timestamp(6) DEFAULT pg_systimestamp(),
  "update_time" timestamp(6) DEFAULT pg_systimestamp(),
  "deleted" int1 DEFAULT '0'::tinyint,
  "updater" text COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."api_invoke_log"."id" IS '主键ID';
COMMENT ON COLUMN "public"."api_invoke_log"."biz_type" IS '业务类型: 如  审批，首页抓取，用户权限同步等';
COMMENT ON COLUMN "public"."api_invoke_log"."biz_id" IS '业务单号: 订单号/申请单ID';
COMMENT ON COLUMN "public"."api_invoke_log"."biz_tag" IS '业务补充标识、跟项目相关使用project 业务id使用项目id';
COMMENT ON COLUMN "public"."api_invoke_log"."api_code" IS '接口编码';
COMMENT ON COLUMN "public"."api_invoke_log"."request_url" IS '请求地址';
COMMENT ON COLUMN "public"."api_invoke_log"."request_method" IS '请求方式';
COMMENT ON COLUMN "public"."api_invoke_log"."request_params" IS '请求参数(JSON)';
COMMENT ON COLUMN "public"."api_invoke_log"."invoke_mode" IS '调用模式: 0-同步, 1-异步回调';
COMMENT ON COLUMN "public"."api_invoke_log"."invoke_status" IS '最终状态: 0-处理中/进行中, 1-成功, 2-失败';
COMMENT ON COLUMN "public"."api_invoke_log"."error_msg" IS '失败原因';
COMMENT ON COLUMN "public"."api_invoke_log"."retry_count" IS '重试次数';
COMMENT ON COLUMN "public"."api_invoke_log"."callback_time" IS '最后一次回调时间';
COMMENT ON COLUMN "public"."api_invoke_log"."callback_status" IS '回调处理状态: 0-未回调, 1-成功, 2-回调失败';
COMMENT ON COLUMN "public"."api_invoke_log"."callback_content" IS '最后一次回调的原始数据(JSON)';
COMMENT ON COLUMN "public"."api_invoke_log"."callback_request_id" IS '最后一次回调的请求ID(用于幂等判断)';
COMMENT ON COLUMN "public"."api_invoke_log"."creator" IS '创建人';
COMMENT ON COLUMN "public"."api_invoke_log"."create_time" IS '发起调用时间';
COMMENT ON COLUMN "public"."api_invoke_log"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."api_invoke_log"."deleted" IS '是否删除(0-否 1-是)';
COMMENT ON COLUMN "public"."api_invoke_log"."updater" IS '变更人';
COMMENT ON TABLE "public"."api_invoke_log" IS '通用接口调用与回调日志表(合并版)';

-- ----------------------------
-- Table structure for calculation_task
-- ----------------------------
DROP TABLE IF EXISTS "public"."calculation_task";
CREATE TABLE "public"."calculation_task" (
  "id" int8 NOT NULL DEFAULT nextval('calculation_task_id_seq'::regclass),
  "task_id" text COLLATE "pg_catalog"."default" NOT NULL,
  "calculation_area_code" text COLLATE "pg_catalog"."default",
  "calculation_status" text COLLATE "pg_catalog"."default",
  "start_time" timestamp(6) DEFAULT pg_systimestamp(),
  "end_time" timestamp(6),
  "config_content" text COLLATE "pg_catalog"."default",
  "third_party_api_url" text COLLATE "pg_catalog"."default",
  "failure_reason" text COLLATE "pg_catalog"."default",
  "request_params" text COLLATE "pg_catalog"."default",
  "third_party_api_response" text COLLATE "pg_catalog"."default",
  "callback_data" text COLLATE "pg_catalog"."default",
  "callback_time" timestamp(6),
  "deleted" int1 DEFAULT '0'::tinyint,
  "creator" text COLLATE "pg_catalog"."default",
  "updater" text COLLATE "pg_catalog"."default",
  "create_time" timestamp(6) DEFAULT pg_systimestamp(),
  "update_time" timestamp(6) DEFAULT pg_systimestamp(),
  "callback_after_create_project_ids" text COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."calculation_task"."id" IS '主键ID';
COMMENT ON COLUMN "public"."calculation_task"."task_id" IS '任务编号';
COMMENT ON COLUMN "public"."calculation_task"."calculation_area_code" IS '计算区域';
COMMENT ON COLUMN "public"."calculation_task"."calculation_status" IS '计算状态';
COMMENT ON COLUMN "public"."calculation_task"."start_time" IS '发起时间';
COMMENT ON COLUMN "public"."calculation_task"."end_time" IS '计算结束时间';
COMMENT ON COLUMN "public"."calculation_task"."config_content" IS '任务调用的配置表完整内容JSON';
COMMENT ON COLUMN "public"."calculation_task"."third_party_api_url" IS '调用第三方的接口地址';
COMMENT ON COLUMN "public"."calculation_task"."failure_reason" IS '失败原因';
COMMENT ON COLUMN "public"."calculation_task"."request_params" IS '发送请求参数（JSON格式）';
COMMENT ON COLUMN "public"."calculation_task"."third_party_api_response" IS '调用接口后响应", example = "{\"code\":200,\"data\":\"TASK-20260708-002\",\"msg\":\"\"}\n';
COMMENT ON COLUMN "public"."calculation_task"."callback_data" IS '三方回调数据（JSON格式）';
COMMENT ON COLUMN "public"."calculation_task"."callback_time" IS '回调时间';
COMMENT ON COLUMN "public"."calculation_task"."deleted" IS '是否删除(0-否 1-是)';
COMMENT ON COLUMN "public"."calculation_task"."creator" IS '创建人';
COMMENT ON COLUMN "public"."calculation_task"."updater" IS '变更人';
COMMENT ON COLUMN "public"."calculation_task"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."calculation_task"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."calculation_task"."callback_after_create_project_ids" IS '回调后创建的项目id列表';
COMMENT ON TABLE "public"."calculation_task" IS '选址计算任务表';

-- ----------------------------
-- Table structure for config_data
-- ----------------------------
DROP TABLE IF EXISTS "public"."config_data";
CREATE TABLE "public"."config_data" (
  "id" int8 NOT NULL DEFAULT nextval('config_data_id_seq'::regclass),
  "parent_id" int8 DEFAULT 0::bigint,
  "biz_scenario_type" text COLLATE "pg_catalog"."default",
  "name" text COLLATE "pg_catalog"."default",
  "detail_name" text COLLATE "pg_catalog"."default",
  "sort_order" int4 DEFAULT 0,
  "notes" text COLLATE "pg_catalog"."default",
  "deleted" int1 DEFAULT '0'::tinyint,
  "creator" text COLLATE "pg_catalog"."default",
  "create_time" timestamp(6) DEFAULT pg_systimestamp(),
  "updater" text COLLATE "pg_catalog"."default",
  "update_time" timestamp(6) DEFAULT pg_systimestamp()
)
;
COMMENT ON COLUMN "public"."config_data"."id" IS '主键ID';
COMMENT ON COLUMN "public"."config_data"."parent_id" IS '父级配置项id (0为根节点)';
COMMENT ON COLUMN "public"."config_data"."biz_scenario_type" IS '业务场景类型: 用于区分不同业务线(如 project_init, project_reserve)的配置隔离';
COMMENT ON COLUMN "public"."config_data"."name" IS '显示名称';
COMMENT ON COLUMN "public"."config_data"."detail_name" IS '显示详细名称';
COMMENT ON COLUMN "public"."config_data"."sort_order" IS '排序号';
COMMENT ON COLUMN "public"."config_data"."notes" IS '备注';
COMMENT ON COLUMN "public"."config_data"."deleted" IS '是否删除(0-否 1-是)';
COMMENT ON COLUMN "public"."config_data"."creator" IS '创建人';
COMMENT ON COLUMN "public"."config_data"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."config_data"."updater" IS '变更人';
COMMENT ON COLUMN "public"."config_data"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."config_data" IS '通用配置表';

-- ----------------------------
-- Table structure for project_relation
-- ----------------------------
DROP TABLE IF EXISTS "public"."project_relation";
CREATE TABLE "public"."project_relation" (
  "id" int8 NOT NULL DEFAULT nextval('project_relation_id_seq'::regclass),
  "ai_project_id" int8 NOT NULL,
  "report_project_id" int8 NOT NULL,
  "report_project_code" varchar(255) COLLATE "pg_catalog"."default",
  "report_project_name" varchar(255) COLLATE "pg_catalog"."default",
  "report_item_type" int2 NOT NULL DEFAULT 1,
  "create_type" int2 DEFAULT 0,
  "deleted" int2 DEFAULT 0,
  "creator" varchar(64) COLLATE "pg_catalog"."default" DEFAULT NULL::character varying,
  "create_time" timestamp(6) DEFAULT pg_systimestamp(),
  "updater" varchar(64) COLLATE "pg_catalog"."default" DEFAULT NULL::character varying,
  "update_time" timestamp(6) DEFAULT pg_systimestamp()
)
;
COMMENT ON COLUMN "public"."project_relation"."id" IS '主键ID';
COMMENT ON COLUMN "public"."project_relation"."ai_project_id" IS 'AI项目主键ID';
COMMENT ON COLUMN "public"."project_relation"."report_project_id" IS '可研项目在原系统中的ID';
COMMENT ON COLUMN "public"."project_relation"."report_project_code" IS '可研项目项目编号';
COMMENT ON COLUMN "public"."project_relation"."report_project_name" IS '可研项目项目名称（冗余存储）';
COMMENT ON COLUMN "public"."project_relation"."report_item_type" IS '创建的项目类型对应reporti.item_type：1-光伏，2-风电等';
COMMENT ON COLUMN "public"."project_relation"."create_type" IS '创建源：0-系统自动创建，1-人工关联';
COMMENT ON COLUMN "public"."project_relation"."deleted" IS '逻辑删除标识：0-正常，1-已删除';
COMMENT ON COLUMN "public"."project_relation"."creator" IS '创建人';
COMMENT ON COLUMN "public"."project_relation"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."project_relation"."updater" IS '更新人';
COMMENT ON COLUMN "public"."project_relation"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."project_relation" IS '项目关联关系表：用于AI项目与外部可研项目的关联绑定';

-- ----------------------------
-- Table structure for site_selection_config
-- ----------------------------
DROP TABLE IF EXISTS "public"."site_selection_config";
CREATE TABLE "public"."site_selection_config" (
  "id" int8 NOT NULL DEFAULT nextval('site_selection_config_id_seq'::regclass),
  "year" int4,
  "capacity" numeric(10,2),
  "strategy_type" text COLLATE "pg_catalog"."default",
  "exclude_planned_wind" int1 DEFAULT '0'::tinyint,
  "exclude_assigned" int1 DEFAULT '0'::tinyint,
  "exclude_verified" int1 DEFAULT '0'::tinyint,
  "wind_speed_requirement" numeric(4,1),
  "wind_internal_rate" numeric(5,2),
  "solar_internal_rate" numeric(5,2),
  "priority_area_code" text COLLATE "pg_catalog"."default",
  "deleted" int1 DEFAULT '0'::tinyint,
  "creator" text COLLATE "pg_catalog"."default",
  "updater" text COLLATE "pg_catalog"."default",
  "create_time" timestamp(6) DEFAULT pg_systimestamp(),
  "update_time" timestamp(6) DEFAULT pg_systimestamp()
)
;
COMMENT ON COLUMN "public"."site_selection_config"."year" IS '年度';
COMMENT ON COLUMN "public"."site_selection_config"."capacity" IS '开发容量(MW)';
COMMENT ON COLUMN "public"."site_selection_config"."strategy_type" IS '策略类型';
COMMENT ON COLUMN "public"."site_selection_config"."exclude_planned_wind" IS '已规划风电项目不能规划光伏';
COMMENT ON COLUMN "public"."site_selection_config"."exclude_assigned" IS '已分配项目';
COMMENT ON COLUMN "public"."site_selection_config"."exclude_verified" IS '已核查项目';
COMMENT ON COLUMN "public"."site_selection_config"."wind_speed_requirement" IS '风电风速要求(m/s)';
COMMENT ON COLUMN "public"."site_selection_config"."wind_internal_rate" IS '风电资本金财务内部收益率(%)';
COMMENT ON COLUMN "public"."site_selection_config"."solar_internal_rate" IS '光伏资本金财务内部收益率(%)';
COMMENT ON COLUMN "public"."site_selection_config"."priority_area_code" IS '优先计算区域';
COMMENT ON COLUMN "public"."site_selection_config"."deleted" IS '是否删除(0-否 1-是)';
COMMENT ON COLUMN "public"."site_selection_config"."creator" IS '创建人';
COMMENT ON COLUMN "public"."site_selection_config"."updater" IS '变更人';
COMMENT ON COLUMN "public"."site_selection_config"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."site_selection_config"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."site_selection_config" IS '选址配置表';

-- ----------------------------
-- Triggers structure for table ai_project
-- ----------------------------
CREATE TRIGGER "trg_project_uptime" BEFORE UPDATE ON "public"."ai_project"
FOR EACH ROW
EXECUTE PROCEDURE "public"."update_timestamp"();

-- ----------------------------
-- Uniques structure for table ai_project
-- ----------------------------
ALTER TABLE "public"."ai_project" ADD CONSTRAINT "project_project_code_key" UNIQUE ("project_code");

-- ----------------------------
-- Primary Key structure for table ai_project
-- ----------------------------
ALTER TABLE "public"."ai_project" ADD CONSTRAINT "project_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table api_invoke_log
-- ----------------------------
CREATE INDEX "idx_api_invoke_log_idx_biz" ON "public"."api_invoke_log" USING btree (
  "biz_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "biz_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_api_invoke_log_idx_callback_req_id" ON "public"."api_invoke_log" USING btree (
  "callback_request_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_api_invoke_log_idx_invoke_status" ON "public"."api_invoke_log" USING btree (
  "invoke_status" "pg_catalog"."int1_ops" ASC NULLS LAST
);

-- ----------------------------
-- Triggers structure for table api_invoke_log
-- ----------------------------
CREATE TRIGGER "trg_api_invoke_log_uptime" BEFORE UPDATE ON "public"."api_invoke_log"
FOR EACH ROW
EXECUTE PROCEDURE "public"."update_timestamp"();

-- ----------------------------
-- Primary Key structure for table api_invoke_log
-- ----------------------------
ALTER TABLE "public"."api_invoke_log" ADD CONSTRAINT "api_invoke_log_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Triggers structure for table calculation_task
-- ----------------------------
CREATE TRIGGER "trg_calculation_task_uptime" BEFORE UPDATE ON "public"."calculation_task"
FOR EACH ROW
EXECUTE PROCEDURE "public"."update_timestamp"();

-- ----------------------------
-- Uniques structure for table calculation_task
-- ----------------------------
ALTER TABLE "public"."calculation_task" ADD CONSTRAINT "calculation_task_task_id_key" UNIQUE ("task_id");

-- ----------------------------
-- Primary Key structure for table calculation_task
-- ----------------------------
ALTER TABLE "public"."calculation_task" ADD CONSTRAINT "calculation_task_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table config_data
-- ----------------------------
CREATE INDEX "idx_config_data_idx_parent_id" ON "public"."config_data" USING btree (
  "parent_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE INDEX "idx_config_data_idx_type_biz" ON "public"."config_data" USING btree (
  "biz_scenario_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Triggers structure for table config_data
-- ----------------------------
CREATE TRIGGER "trg_config_data_uptime" BEFORE UPDATE ON "public"."config_data"
FOR EACH ROW
EXECUTE PROCEDURE "public"."update_timestamp"();

-- ----------------------------
-- Primary Key structure for table config_data
-- ----------------------------
ALTER TABLE "public"."config_data" ADD CONSTRAINT "config_data_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table project_relation
-- ----------------------------
CREATE INDEX "idx_ai_project_id" ON "public"."project_relation" USING btree (
  "ai_project_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE UNIQUE INDEX "uk_ai_report_relation" ON "public"."project_relation" USING btree (
  "ai_project_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "report_project_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table project_relation
-- ----------------------------
ALTER TABLE "public"."project_relation" ADD CONSTRAINT "project_relation_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Triggers structure for table site_selection_config
-- ----------------------------
CREATE TRIGGER "trg_site_selection_config_uptime" BEFORE UPDATE ON "public"."site_selection_config"
FOR EACH ROW
EXECUTE PROCEDURE "public"."update_timestamp"();

-- ----------------------------
-- Uniques structure for table site_selection_config
-- ----------------------------
ALTER TABLE "public"."site_selection_config" ADD CONSTRAINT "site_selection_config_year_key" UNIQUE ("year");

-- ----------------------------
-- Primary Key structure for table site_selection_config
-- ----------------------------
ALTER TABLE "public"."site_selection_config" ADD CONSTRAINT "site_selection_config_pkey" PRIMARY KEY ("id");
