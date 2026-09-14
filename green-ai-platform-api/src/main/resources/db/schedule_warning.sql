-- ============================================================
-- 进度预警表（按行政区划 + 年度 + 前期阶段）
-- 阶段（warning_stage）: 1储备 2立项 3可研审查 4投资决策
-- city_level: 0全国 1省 2市 3县；全国/省级的 parent_city_code 默认为 0
-- 滞后MW 可为空（对应图中“–”），也可由 计划MW - 完成MW 推算
-- ============================================================
CREATE TABLE IF NOT EXISTS `schedule_warning` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `city_code`        VARCHAR(32)   NOT NULL COMMENT '行政区划代码',
    `city_name`        VARCHAR(64)   NOT NULL COMMENT '行政区划名称',
    `city_level`       TINYINT       NOT NULL COMMENT '区划级别: 0全国 1省 2市 3县',
    `parent_city_code` VARCHAR(32)   NOT NULL DEFAULT '0' COMMENT '父级区划代码（全国/省级默认0）',
    `target_year`      INT           NOT NULL COMMENT '年度（如2026）',
    `warning_stage`    TINYINT       NOT NULL COMMENT '进度预警阶段: 1储备 2立项 3可研审查 4投资决策',
    `plan_mw`          DECIMAL(12,4)           COMMENT '计划（MW）',
    `completed_mw`     DECIMAL(12,4)  NOT NULL DEFAULT 0 COMMENT '完成（MW）',
    `lag_mw`           DECIMAL(12,4)           COMMENT '滞后（MW），可为空',
    `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_region_year_stage` (`city_code`, `target_year`, `warning_stage`),
    INDEX `idx_parent_city_code` (`parent_city_code`),
    INDEX `idx_year_stage` (`target_year`, `warning_stage`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='进度预警表（按行政区划/前期阶段）';
