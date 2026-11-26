-- 后评价风机设备（解析 Scada风机坐标对应表 生成）
-- 唯一性由程序按 post_review_id + 规范化风机编号 保证
CREATE TABLE IF NOT EXISTS post_review_device (
    id              BIGSERIAL PRIMARY KEY,
    post_review_id  BIGINT      NOT NULL,
    device_code     VARCHAR(64) NOT NULL,
    longitude       VARCHAR(64),
    latitude        VARCHAR(64),
    hub_height      NUMERIC(10,2),
    deleted         SMALLINT    DEFAULT 0,
    creator         VARCHAR(64),
    create_time     TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater         VARCHAR(64),
    update_time     TIMESTAMP(6) DEFAULT pg_systimestamp()
);

CREATE INDEX IF NOT EXISTS idx_post_review_device_post_review_id ON post_review_device (post_review_id);
COMMENT ON TABLE post_review_device IS '后评价风机设备（风机坐标解析结果）';
COMMENT ON COLUMN post_review_device.post_review_id IS '关联后评价ID';
COMMENT ON COLUMN post_review_device.device_code IS '风机编号，如 #1';
COMMENT ON COLUMN post_review_device.longitude IS '经度/X，保留模板原始文本';
COMMENT ON COLUMN post_review_device.latitude IS '纬度/Y，保留模板原始文本';
COMMENT ON COLUMN post_review_device.hub_height IS '轮毂高度(m)';
