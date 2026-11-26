-- 后评价贷款合同明细（解析贷款合同明细表模板生成）
-- 唯一性由程序按 post_review_id + item_no + loan_institution 保证
CREATE TABLE IF NOT EXISTS post_review_loan_info (
    id                BIGSERIAL PRIMARY KEY,
    post_review_id    BIGINT       NOT NULL,
    item_no           VARCHAR(32),
    sign_date         DATE,
    loan_institution  VARCHAR(256),
    loan_amount       NUMERIC(16,4),
    loan_term         NUMERIC(10,2),
    contract_rate     NUMERIC(12,6),
    deleted           SMALLINT     DEFAULT 0,
    creator           VARCHAR(64),
    create_time       TIMESTAMP(6) DEFAULT pg_systimestamp(),
    updater           VARCHAR(64),
    update_time       TIMESTAMP(6) DEFAULT pg_systimestamp()
);

CREATE INDEX IF NOT EXISTS idx_post_review_loan_info ON post_review_loan_info (post_review_id, item_no);
COMMENT ON TABLE post_review_loan_info IS '后评价贷款合同明细';
COMMENT ON COLUMN post_review_loan_info.post_review_id IS '关联后评价ID';
COMMENT ON COLUMN post_review_loan_info.sign_date IS '签订时间';
COMMENT ON COLUMN post_review_loan_info.contract_rate IS '合同利率，小数形式如0.018';
