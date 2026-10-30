-- ============================================================
-- 战略规划数据表（合并指标+完成结构，外部系统同步，增量 upsert）
-- data_type: 1指标（总装机确保/登高目标、期间新增指标等）
--            2完成结构（分能源类型：1火电 2风电 3光伏，子项如户用光伏）
-- 指标的 completed_value=完成值；结构的 completed_value=实际完成
-- 区划字段保留但暂固定全国/集团级：city_code = '0'
-- 唯一键 plan_period+city_code+data_type+item_code，同步 upsert 只存最新值
-- 已在测试库 wh_sx_ai(public) 执行；本脚本同时删除旧的
-- strategy_plan_target / strategy_plan_structure 两张表
-- ============================================================
CREATE TABLE IF NOT EXISTS strategy_plan_data (
    id               BIGSERIAL PRIMARY KEY,
    plan_period      VARCHAR(16)   NOT NULL,
    data_type        SMALLINT      NOT NULL,
    city_code        VARCHAR(32)   NOT NULL DEFAULT '0',
    city_name        VARCHAR(64)   DEFAULT '全国',
    city_level       SMALLINT      NOT NULL DEFAULT 0,
    parent_city_code VARCHAR(32)   NOT NULL DEFAULT '0',
    item_code        VARCHAR(64)   NOT NULL,
    item_name        VARCHAR(128)  NOT NULL,
    unit             VARCHAR(16),
    target_value     NUMERIC(16,2),
    completed_value  NUMERIC(16,2),
    sub_item_name    VARCHAR(64),
    sub_item_value   NUMERIC(16,2),
    remark           VARCHAR(255),
    source_system    VARCHAR(64)   NOT NULL,
    sync_batch_no    VARCHAR(64),
    sync_time        TIMESTAMP,
    create_time      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_strategy_plan_data ON strategy_plan_data (plan_period, city_code, data_type, item_code);
COMMENT ON TABLE strategy_plan_data IS '战略规划数据表（指标+完成结构，同步）';
COMMENT ON COLUMN strategy_plan_data.plan_period IS '规划期，如「十五五」';
COMMENT ON COLUMN strategy_plan_data.data_type IS '数据类型: 1指标 2完成结构';
COMMENT ON COLUMN strategy_plan_data.item_code IS '条目编码：指标编码（TOTAL_ENSURE_TARGET等）或能源类型（1火电 2风电 3光伏）';
COMMENT ON COLUMN strategy_plan_data.item_name IS '条目名称：指标名称或能源类型名称';
COMMENT ON COLUMN strategy_plan_data.target_value IS '目标值';
COMMENT ON COLUMN strategy_plan_data.completed_value IS '完成值（指标）/实际完成（结构）';
COMMENT ON COLUMN strategy_plan_data.sub_item_name IS '子项名称（如户用光伏），结构类型专用';
COMMENT ON COLUMN strategy_plan_data.sub_item_value IS '子项数值，结构类型专用';

-- 替换原两张表（如无数据可直接删除）
DROP TABLE IF EXISTS strategy_plan_target;
DROP TABLE IF EXISTS strategy_plan_structure;
