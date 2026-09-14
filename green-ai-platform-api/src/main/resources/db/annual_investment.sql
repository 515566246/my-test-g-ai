-- ============================================================
-- 投资概况表（按行政区划 + 年度 + 类别 + 项目名称）
-- 类别（invest_category）: 1建设投资 2乡村振兴
-- 金额单位：万元
-- city_level: 0全国 1省 2市 3县；全国/省级的 parent_city_code 默认为 0
-- 完成率不落库，由 本年完成/本年计划 计算
-- ============================================================
CREATE TABLE IF NOT EXISTS `annual_investment` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `city_code`        VARCHAR(32)   NOT NULL COMMENT '行政区划代码',
    `city_name`        VARCHAR(64)   NOT NULL COMMENT '行政区划名称',
    `city_level`       TINYINT       NOT NULL COMMENT '区划级别: 0全国 1省 2市 3县',
    `parent_city_code` VARCHAR(32)   NOT NULL DEFAULT '0' COMMENT '父级区划代码（全国/省级默认0）',
    `target_year`      INT           NOT NULL COMMENT '年度（如2026）',
    `invest_category`  TINYINT       NOT NULL COMMENT '投资类别: 1建设投资 2乡村振兴',
    `item_name`        VARCHAR(128)  NOT NULL COMMENT '项目名称（年计划口径/风电项目/帮扶项目等）',
    `plan_amount`      DECIMAL(16,2)           COMMENT '本年计划（万元）',
    `completed_amount` DECIMAL(16,2)  NOT NULL DEFAULT 0 COMMENT '本年完成（万元）',
    `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_region_year_cat_item` (`city_code`, `target_year`, `invest_category`, `item_name`),
    INDEX `idx_parent_city_code` (`parent_city_code`),
    INDEX `idx_year_category` (`target_year`, `invest_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投资概况表（按行政区划/投资类别）';
