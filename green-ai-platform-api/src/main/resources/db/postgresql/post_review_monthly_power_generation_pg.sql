-- 后评价场区月发电量（解析场区月发电量表模板生成）
-- 唯一性由程序按 post_review_id + station_name + data_scope + stat_month 保证
CREATE TABLE IF NOT EXISTS post_review_monthly_power_generation (
    id                               BIGSERIAL PRIMARY KEY,
    post_review_id                   BIGINT       NOT NULL,
    station_name                     VARCHAR(128),
    data_scope                       VARCHAR(64),
    stat_month                       DATE         NOT NULL,
    generation_power                 NUMERIC(16,4),
    online_power                     NUMERIC(16,4),
    purchased_power                  NUMERIC(16,4),
    station_use_power                NUMERIC(16,4),
    limit_load_power                 NUMERIC(16,4),
    comprehensive_plant_use_power    NUMERIC(16,4),
    plant_use_rate                   NUMERIC(16,6),
    availability_rate                NUMERIC(16,6),
    loss_power                       NUMERIC(16,4),
    planned_stop_loss_power          NUMERIC(16,4),
    fault_loss_power                 NUMERIC(16,4),
    transmission_block_loss_power    NUMERIC(16,4),
    peak_shaving_loss_power          NUMERIC(16,4),
    icing_loss_power                 NUMERIC(16,4),
    companion_stop_loss_power        NUMERIC(16,4),
    deleted                          SMALLINT     DEFAULT 0,
    creator                          VARCHAR(64),
    create_time                      TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater                          VARCHAR(64),
    update_time                      TIMESTAMP(6) DEFAULT pg_systimestamp()
);

-- 兼容已存在的表：新增陪停损失电量字段
ALTER TABLE post_review_monthly_power_generation
    ADD COLUMN IF NOT EXISTS companion_stop_loss_power NUMERIC(16,4);

CREATE INDEX IF NOT EXISTS idx_post_review_monthly_power ON post_review_monthly_power_generation (post_review_id, station_name, data_scope, stat_month);
COMMENT ON TABLE post_review_monthly_power_generation IS '后评价场区月发电量';
COMMENT ON COLUMN post_review_monthly_power_generation.post_review_id IS '关联后评价ID';
COMMENT ON COLUMN post_review_monthly_power_generation.station_name IS '场站名称';
COMMENT ON COLUMN post_review_monthly_power_generation.data_scope IS '范围，如 全场总数据';
COMMENT ON COLUMN post_review_monthly_power_generation.stat_month IS '统计月份，存当月1号';
