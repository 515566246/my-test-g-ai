-- 后评价项目电量电价（解析市场部电量电价表生成）
-- A/B固定列，C列起每个年份占3列（电量/电价/电费），动态分组存 period_data_json
-- 备注列会随年份数量后移，按表头名定位
-- 唯一性由程序按 post_review_id + item_no + item_name 保证
CREATE TABLE IF NOT EXISTS post_review_power_price (
    id               BIGSERIAL PRIMARY KEY,
    post_review_id   BIGINT       NOT NULL,
    item_no          VARCHAR(32),
    item_name        VARCHAR(128),
    remark           TEXT,
    period_data_json TEXT,
    deleted          SMALLINT     DEFAULT 0,
    creator          VARCHAR(64),
    create_time      TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater          VARCHAR(64),
    update_time      TIMESTAMP(6) DEFAULT pg_systimestamp()
);

CREATE INDEX IF NOT EXISTS idx_post_review_power_price ON post_review_power_price (post_review_id, item_no);
COMMENT ON TABLE post_review_power_price IS '后评价项目电量电价';
COMMENT ON COLUMN post_review_power_price.post_review_id IS '关联后评价ID';
COMMENT ON COLUMN post_review_power_price.period_data_json IS '动态年份数据JSON，每个年份包含电量/电价/电费';
