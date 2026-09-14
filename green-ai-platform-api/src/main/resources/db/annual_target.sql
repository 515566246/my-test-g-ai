-- ============================================================
-- 年度目标表
-- 按行政区域 + 年度 + 类型（开发/投产）记录确保目标与已完成容量
-- city_level: 0全国 1省 2市 3县；省级及以上的 parent_city_code 默认为 0
-- ============================================================
CREATE TABLE IF NOT EXISTS `annual_target` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `city_code`        VARCHAR(32)   NOT NULL COMMENT '行政区划代码',
    `city_name`        VARCHAR(64)   NOT NULL COMMENT '行政区划名称',
    `city_level`       TINYINT       NOT NULL COMMENT '区划级别: 0全国 1省 2市 3县',
    `parent_city_code` VARCHAR(32)   NOT NULL DEFAULT '0' COMMENT '父级区划代码（全国/省级默认0）',
    `target_year`      INT           NOT NULL COMMENT '年度（如2026）',
    `target_type`      TINYINT       NOT NULL COMMENT '类型: 1开发 2投产',
    `ensure_target_mw` DECIMAL(12,4)           COMMENT '确保目标（MW）',
    `completed_mw`     DECIMAL(12,4)  NOT NULL DEFAULT 0 COMMENT '已完成（MW）',
    `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_region_year_type` (`city_code`, `target_year`, `target_type`),
    INDEX `idx_parent_city_code` (`parent_city_code`),
    INDEX `idx_year_type` (`target_year`, `target_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='年度目标表（按行政区划）';
