-- 后评价项目资金投入对比（解析项目资金投入对比表模板生成）
-- 唯一性由程序按 post_review_id + item_no + investment_source 保证
CREATE TABLE IF NOT EXISTS post_review_investment_comparison (
    id                  BIGSERIAL PRIMARY KEY,
    post_review_id      BIGINT       NOT NULL,
    item_no             VARCHAR(32),
    investment_source   VARCHAR(128),
    planned_first_year  NUMERIC(16,4),
    planned_second_year NUMERIC(16,4),
    planned_subtotal    NUMERIC(16,4),
    actual_first_year   NUMERIC(16,4),
    actual_second_year  NUMERIC(16,4),
    actual_subtotal     NUMERIC(16,4),
    difference_reason   TEXT,
    deleted             SMALLINT     DEFAULT 0,
    creator             VARCHAR(64),
    create_time         TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater             VARCHAR(64),
    update_time         TIMESTAMP(6) DEFAULT pg_systimestamp()
);

CREATE INDEX IF NOT EXISTS idx_post_review_investment ON post_review_investment_comparison (post_review_id, item_no);
COMMENT ON TABLE post_review_investment_comparison IS '后评价项目资金投入对比';
COMMENT ON COLUMN post_review_investment_comparison.post_review_id IS '关联后评价ID';
COMMENT ON COLUMN post_review_investment_comparison.item_no IS '序号';
COMMENT ON COLUMN post_review_investment_comparison.investment_source IS '投资来源';
