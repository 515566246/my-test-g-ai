-- 后评价财务评价基础数据（解析财务评价基础数据表生成）
-- A-D固定列，E列起为动态年份/预测值列，统一存 year_data_json
-- 说明列按表头名定位并存入 remark 字段
-- 唯一性由程序按 post_review_id + item_no + item_name 保证
CREATE TABLE IF NOT EXISTS post_review_financial_evaluation_base_data (
    id              BIGSERIAL PRIMARY KEY,
    post_review_id  BIGINT       NOT NULL,
    item_no         VARCHAR(32),
    item_name       VARCHAR(128),
    unit            VARCHAR(64),
    decision_value  NUMERIC(16,4),
    remark          TEXT,
    year_data_json  TEXT,
    deleted         SMALLINT     DEFAULT 0,
    creator         VARCHAR(64),
    create_time     TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater         VARCHAR(64),
    update_time     TIMESTAMP(6) DEFAULT pg_systimestamp()
);

CREATE INDEX IF NOT EXISTS idx_post_review_financial_base ON post_review_financial_evaluation_base_data (post_review_id, item_no);
COMMENT ON TABLE post_review_financial_evaluation_base_data IS '后评价财务评价基础数据';
COMMENT ON COLUMN post_review_financial_evaluation_base_data.post_review_id IS '关联后评价ID';
COMMENT ON COLUMN post_review_financial_evaluation_base_data.year_data_json IS '动态年份/预测值数据JSON';
