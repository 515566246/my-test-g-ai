-- 后评价风机Scada风速发电量数据（解析各风机Scada CSV 生成）
-- 唯一性由程序按 post_review_device_id + data_time 保证
CREATE TABLE IF NOT EXISTS post_review_device_scada_data (
    id                     BIGSERIAL PRIMARY KEY,
    post_review_device_id  BIGINT       NOT NULL,
    device_code            VARCHAR(64),
    device_type            VARCHAR(64),
    data_time              TIMESTAMP(6) NOT NULL,
    avg_wind_speed         NUMERIC(12,4),
    avg_grid_active_power  NUMERIC(12,3),
    deleted                SMALLINT     DEFAULT 0,
    creator                VARCHAR(64),
    create_time            TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater                VARCHAR(64),
    update_time            TIMESTAMP(6) DEFAULT pg_systimestamp()
);

CREATE INDEX IF NOT EXISTS idx_post_review_scada_data_device_time ON post_review_device_scada_data (post_review_device_id, data_time);
COMMENT ON TABLE post_review_device_scada_data IS '后评价风机Scada风速发电量数据';
COMMENT ON COLUMN post_review_device_scada_data.post_review_device_id IS '关联 post_review_device ID';
COMMENT ON COLUMN post_review_device_scada_data.device_code IS 'CSV中的风机编号，如 002#';
COMMENT ON COLUMN post_review_device_scada_data.device_type IS '风机类型，如 MySE4.0MW';
COMMENT ON COLUMN post_review_device_scada_data.data_time IS '时间';
COMMENT ON COLUMN post_review_device_scada_data.avg_wind_speed IS '平均风速';
COMMENT ON COLUMN post_review_device_scada_data.avg_grid_active_power IS '平均电网有功功率';
