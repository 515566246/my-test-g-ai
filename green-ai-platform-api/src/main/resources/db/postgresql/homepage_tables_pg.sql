-- ============================================================
-- 首页看板相关表（PostgreSQL / GaussDB 版，测试库 wh_sx_ai）
-- annual_target 年度目标 / schedule_warning 进度预警 / annual_investment 投资概况
-- strategy_plan_target + strategy_plan_structure 战略规划指标与结构（同步）
-- policy_news 政策新闻（同步）
-- ============================================================

-- 1. 年度目标表
CREATE TABLE IF NOT EXISTS annual_target (
    id               BIGSERIAL PRIMARY KEY,
    city_code        VARCHAR(32)   NOT NULL,
    city_name        VARCHAR(64)   NOT NULL,
    city_level       SMALLINT      NOT NULL,
    parent_city_code VARCHAR(32)   NOT NULL DEFAULT '0',
    target_year      INT           NOT NULL,
    target_type      SMALLINT      NOT NULL,
    ensure_target_mw NUMERIC(12,4),
    completed_mw     NUMERIC(12,4) NOT NULL DEFAULT 0,
    create_time      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_annual_target_region_year_type ON annual_target (city_code, target_year, target_type);
CREATE INDEX IF NOT EXISTS idx_annual_target_parent ON annual_target (parent_city_code);
CREATE INDEX IF NOT EXISTS idx_annual_target_year_type ON annual_target (target_year, target_type);
COMMENT ON TABLE annual_target IS '年度目标表（按行政区划）';
COMMENT ON COLUMN annual_target.city_code IS '行政区划代码';
COMMENT ON COLUMN annual_target.city_name IS '行政区划名称';
COMMENT ON COLUMN annual_target.city_level IS '区划级别: 0全国 1省 2市 3县';
COMMENT ON COLUMN annual_target.parent_city_code IS '父级区划代码（全国/省级默认0）';
COMMENT ON COLUMN annual_target.target_year IS '年度（如2026）';
COMMENT ON COLUMN annual_target.target_type IS '类型: 1开发 2投产';
COMMENT ON COLUMN annual_target.ensure_target_mw IS '确保目标（MW）';
COMMENT ON COLUMN annual_target.completed_mw IS '已完成（MW）';

-- 2. 进度预警表
CREATE TABLE IF NOT EXISTS schedule_warning (
    id               BIGSERIAL PRIMARY KEY,
    city_code        VARCHAR(32)   NOT NULL,
    city_name        VARCHAR(64)   NOT NULL,
    city_level       SMALLINT      NOT NULL,
    parent_city_code VARCHAR(32)   NOT NULL DEFAULT '0',
    target_year      INT           NOT NULL,
    warning_stage    SMALLINT      NOT NULL,
    plan_mw          NUMERIC(12,4),
    completed_mw     NUMERIC(12,4) NOT NULL DEFAULT 0,
    lag_mw           NUMERIC(12,4),
    create_time      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_schedule_warning_region_year_stage ON schedule_warning (city_code, target_year, warning_stage);
CREATE INDEX IF NOT EXISTS idx_schedule_warning_parent ON schedule_warning (parent_city_code);
CREATE INDEX IF NOT EXISTS idx_schedule_warning_year_stage ON schedule_warning (target_year, warning_stage);
COMMENT ON TABLE schedule_warning IS '进度预警表（按行政区划/前期阶段）';
COMMENT ON COLUMN schedule_warning.warning_stage IS '进度预警阶段: 1储备 2立项 3可研审查 4投资决策';
COMMENT ON COLUMN schedule_warning.plan_mw IS '计划（MW）';
COMMENT ON COLUMN schedule_warning.completed_mw IS '完成（MW）';
COMMENT ON COLUMN schedule_warning.lag_mw IS '滞后（MW），可为空';

-- 3. 投资概况表
CREATE TABLE IF NOT EXISTS annual_investment (
    id               BIGSERIAL PRIMARY KEY,
    city_code        VARCHAR(32)   NOT NULL,
    city_name        VARCHAR(64)   NOT NULL,
    city_level       SMALLINT      NOT NULL,
    parent_city_code VARCHAR(32)   NOT NULL DEFAULT '0',
    target_year      INT           NOT NULL,
    invest_category  SMALLINT      NOT NULL,
    item_name        VARCHAR(128)  NOT NULL,
    plan_amount      NUMERIC(16,2),
    completed_amount NUMERIC(16,2) NOT NULL DEFAULT 0,
    create_time      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_annual_investment_region_year_cat_item ON annual_investment (city_code, target_year, invest_category, item_name);
CREATE INDEX IF NOT EXISTS idx_annual_investment_parent ON annual_investment (parent_city_code);
CREATE INDEX IF NOT EXISTS idx_annual_investment_year_category ON annual_investment (target_year, invest_category);
COMMENT ON TABLE annual_investment IS '投资概况表（按行政区划/投资类别）';
COMMENT ON COLUMN annual_investment.invest_category IS '投资类别: 1建设投资 2乡村振兴';
COMMENT ON COLUMN annual_investment.item_name IS '项目名称（年计划口径/风电项目/帮扶项目等）';
COMMENT ON COLUMN annual_investment.plan_amount IS '本年计划（万元）';
COMMENT ON COLUMN annual_investment.completed_amount IS '本年完成（万元）';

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



-- 6. 政策新闻表（同步）
CREATE TABLE IF NOT EXISTS policy_news (
    id            BIGSERIAL PRIMARY KEY,
    source_tag    VARCHAR(32),
    title         VARCHAR(512)  NOT NULL,
    content_url   VARCHAR(1024),
    publish_date  DATE,
    external_id   VARCHAR(64)   NOT NULL,
    source_system VARCHAR(64)   NOT NULL,
    sync_batch_no VARCHAR(64),
    sync_time     TIMESTAMP,
    create_time   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_policy_news_source_external ON policy_news (source_system, external_id);
CREATE INDEX IF NOT EXISTS idx_policy_news_publish_date ON policy_news (publish_date);
CREATE INDEX IF NOT EXISTS idx_policy_news_source_tag ON policy_news (source_tag);
COMMENT ON TABLE policy_news IS '政策新闻表（同步）';
