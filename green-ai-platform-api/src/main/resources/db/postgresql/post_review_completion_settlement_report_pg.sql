-- 后评价竣工结算总表（只取附表3 总结算表的 A-L 列）
-- 只入库中文序号大类；工程动态投资额外入库单位千瓦静态投资、单位千瓦动态投资
-- 唯一性由程序按 post_review_id + item_no + item_name 保证
CREATE TABLE IF NOT EXISTS post_review_completion_settlement_report (
    id                           BIGSERIAL PRIMARY KEY,
    post_review_id               BIGINT       NOT NULL,
    item_no                      VARCHAR(32),
    item_name                    VARCHAR(128),
    approved_equipment_cost      NUMERIC(16,4),
    approved_installation_cost   NUMERIC(16,4),
    approved_construction_cost   NUMERIC(16,4),
    approved_other_cost          NUMERIC(16,4),
    approved_total               NUMERIC(16,4),
    settlement_equipment_cost    NUMERIC(16,4),
    settlement_installation_cost NUMERIC(16,4),
    settlement_construction_cost NUMERIC(16,4),
    settlement_other_cost        NUMERIC(16,4),
    settlement_total             NUMERIC(16,4),
    deleted                      SMALLINT     DEFAULT 0,
    creator                      VARCHAR(64),
    create_time                  TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater                      VARCHAR(64),
    update_time                  TIMESTAMP(6) DEFAULT pg_systimestamp()
);

CREATE INDEX IF NOT EXISTS idx_post_review_completion_settlement ON post_review_completion_settlement_report (post_review_id, item_no);
COMMENT ON TABLE post_review_completion_settlement_report IS '后评价竣工结算总表（附表3）';
COMMENT ON COLUMN post_review_completion_settlement_report.post_review_id IS '关联后评价ID';
