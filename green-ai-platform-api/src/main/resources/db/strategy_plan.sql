-- ============================================================
-- 战略规划数据表（合并指标+完成结构，外部系统同步，增量 upsert，仅存最新值）
-- 注意：测试/生产环境为 GaussDB(PostgreSQL)，实际建表脚本见 db/postgresql/strategy_plan_data_pg.sql
-- data_type: 1指标（编码扩展） 2完成结构（1火电 2风电 3光伏，子项如户用光伏）
-- 指标的 completed_value=完成值；结构的 completed_value=实际完成
-- 区划字段保留但暂固定全国/集团级：city_code = '0'
-- ============================================================
CREATE TABLE IF NOT EXISTS `strategy_plan_data` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `plan_period`     VARCHAR(16)   NOT NULL COMMENT '规划期，如「十五五」',
    `data_type`       TINYINT       NOT NULL COMMENT '数据类型: 1指标 2完成结构',
    `city_code`       VARCHAR(32)   NOT NULL DEFAULT '0' COMMENT '行政区划代码（暂固定全国/集团级0）',
    `city_name`       VARCHAR(64)            DEFAULT '全国' COMMENT '行政区划名称',
    `city_level`      TINYINT       NOT NULL DEFAULT 0 COMMENT '区划级别: 0全国 1省 2市 3县',
    `parent_city_code` VARCHAR(32)  NOT NULL DEFAULT '0' COMMENT '父级区划代码',
    `item_code`       VARCHAR(64)   NOT NULL COMMENT '条目编码：指标编码（TOTAL_ENSURE_TARGET等）或能源类型（1火电 2风电 3光伏）',
    `item_name`       VARCHAR(128)  NOT NULL COMMENT '条目名称：指标名称或能源类型名称',
    `unit`            VARCHAR(16)            COMMENT '单位：万kW / %',
    `target_value`    DECIMAL(16,2)          COMMENT '目标值',
    `completed_value` DECIMAL(16,2)          COMMENT '完成值（指标）/实际完成（结构）',
    `sub_item_name`   VARCHAR(64)            COMMENT '子项名称（如户用光伏），结构类型专用',
    `sub_item_value`  DECIMAL(16,2)          COMMENT '子项数值，结构类型专用',
    `remark`          VARCHAR(255)           COMMENT '备注',
    `source_system`   VARCHAR(64)   NOT NULL COMMENT '来源系统标识',
    `sync_batch_no`   VARCHAR(64)            COMMENT '同步批次号',
    `sync_time`       DATETIME               COMMENT '同步时间',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_period_region_type_item` (`plan_period`, `city_code`, `data_type`, `item_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='战略规划数据表（指标+完成结构，同步）';
