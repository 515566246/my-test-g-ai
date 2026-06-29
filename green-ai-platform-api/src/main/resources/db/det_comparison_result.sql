-- ============================================================
-- 工程量对比结果表（P0 基础版本）
-- 统一定义：每条记录 = 一次对比回调中的一个对比指标
-- taskType 区分域（1道路/2风机/3吊装/4升压）
-- 指标详细信息通过 JSON 字段柔性存储，后续可按需求拆分为独立列
-- ============================================================
CREATE TABLE IF NOT EXISTS `det_comparison_result` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `project_id`      BIGINT       NOT NULL COMMENT '项目ID',
    `task_id`         BIGINT       NOT NULL COMMENT '调度任务ID（关联各 det_xxx_schedule_task 表）',
    `task_type`       TINYINT      NOT NULL COMMENT '任务类型: 1道路 2风机基础 3吊装平台 4升压站',
    `process_code`    INT                   COMMENT '施工工序代码',
    `process_name`    VARCHAR(64)           COMMENT '施工工序名称',
    `target_name`     VARCHAR(128) NOT NULL COMMENT '目标名称（路段名/风机号/平台编号/建筑物名称）',
    `indicator_name`  VARCHAR(64)  NOT NULL COMMENT '对比指标名称（如"宽度""纵断高程""土石方量"）',
    `indicator_code`  VARCHAR(32)           COMMENT '对比指标编码（如 WIDTH/ELEVATION/EARTHWORK）',
    `design_value_json` TEXT                 COMMENT '设计值JSON {"value":4.0,"tolerance":"+0.0","unit":"m"}',
    `unit`            VARCHAR(16)           COMMENT '单位（m/mm/m³等）',
    `total_samples`   INT                   COMMENT '采样总数',
    `qualified_samples` INT                COMMENT '合格采样数',
    `unqualified_samples` INT              COMMENT '不合格采样数',
    `qualification_rate` DECIMAL(5,4)       COMMENT '合格率（0-1之间）',
    `min_value`       DECIMAL(18,4)         COMMENT '最小值',
    `max_value`       DECIMAL(18,4)         COMMENT '最大值',
    `mean_value`      DECIMAL(18,4)         COMMENT '平均值',
    `sample_points_json` TEXT               COMMENT '采样点详情JSON [{"pointName":"K0+200-1",...}]',
    `vector_file_path` VARCHAR(512)         COMMENT '矢量文件路径（shp/geojson等）',
    `callback_time`   DATETIME             COMMENT '回调时间',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    INDEX `idx_project_id` (`project_id`),
    INDEX `idx_task_id` (`task_id`),
    INDEX `idx_task_type_target` (`task_type`, `target_name`),
    INDEX `idx_indicator_code` (`indicator_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工程量对比结果表';
