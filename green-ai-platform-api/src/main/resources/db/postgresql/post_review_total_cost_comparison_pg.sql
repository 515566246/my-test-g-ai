-- 后评价项目总成本费用对比（解析财务报表生成）
-- A-D 固定列，E 列起为动态年份列，统一存 year_data_json
-- 唯一性由程序按 post_review_id + item_no + item_name 保证
CREATE TABLE IF NOT EXISTS post_review_total_cost_comparison (
    id              BIGSERIAL PRIMARY KEY,
    post_review_id  BIGINT       NOT NULL,
    item_no         VARCHAR(32),
    item_name       VARCHAR(128),
    unit            VARCHAR(64),
    decision_value  NUMERIC(16,4),
    year_data_json  TEXT,
    deleted         SMALLINT     DEFAULT 0,
    creator         VARCHAR(64),
    create_time     TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater         VARCHAR(64),
    update_time     TIMESTAMP(6) DEFAULT pg_systimestamp()
);

CREATE INDEX IF NOT EXISTS idx_post_review_total_cost ON post_review_total_cost_comparison (post_review_id, item_no);
COMMENT ON TABLE post_review_total_cost_comparison IS '后评价项目总成本费用对比';
COMMENT ON COLUMN post_review_total_cost_comparison.post_review_id IS '关联后评价ID';
COMMENT ON COLUMN post_review_total_cost_comparison.year_data_json IS '动态年份数据JSON';
