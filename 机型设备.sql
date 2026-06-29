/*
 Navicat Premium Data Transfer

 Source Server         : 5h_test_root
 Source Server Type    : MySQL
 Source Server Version : 50744 (5.7.44)
 Source Host           : 47.94.242.53:3306
 Source Schema         : wh_det

 Target Server Type    : MySQL
 Target Server Version : 50744 (5.7.44)
 File Encoding         : 65001

 Date: 04/06/2026 10:33:54
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for det_design_hoist_platform
-- ----------------------------
DROP TABLE IF EXISTS `det_design_hoist_platform`;
CREATE TABLE `det_design_hoist_platform` (
                                             `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                             `project_id` bigint(20) NOT NULL COMMENT '项目ID',
                                             `soil_condition` varchar(16) DEFAULT NULL COMMENT '土石方情况：ROCK-岩质 SOIL-土质',
                                             `hoist_range` text COMMENT '平台边界数据',
                                             `earthwork_volume_str` text COMMENT '土石方总量str excel上传的数据 ',
                                             `hoist_files` json DEFAULT NULL COMMENT '文件集合',
                                             `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                             `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                             `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                             `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                             `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                             PRIMARY KEY (`id`),
                                             KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='设计数据-吊装平台表';

-- ----------------------------
-- Table structure for det_design_road_main
-- ----------------------------
DROP TABLE IF EXISTS `det_design_road_main`;
CREATE TABLE `det_design_road_main` (
                                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                        `project_id` bigint(20) NOT NULL COMMENT '项目ID',
                                        `construction_files` json DEFAULT NULL COMMENT '施工图纸文件集合',
                                        `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                        `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                        `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                        PRIMARY KEY (`id`),
                                        KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设计数据-道路主表';

-- ----------------------------
-- Table structure for det_design_road_type
-- ----------------------------
DROP TABLE IF EXISTS `det_design_road_type`;
CREATE TABLE `det_design_road_type` (
                                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                        `road_type` tinyint(4) NOT NULL DEFAULT '0' COMMENT '道路类型 1 新建厂内道路 2 新建进站道路 3 改扩建道路 4 检修道路',
                                        `design_road__main_id` bigint(20) NOT NULL COMMENT '设计数据 - 道路主表',
                                        `road_length` decimal(8,2) DEFAULT NULL COMMENT '道路长度（m） -kml解析得到-前端传入',
                                        `road_width` decimal(8,2) DEFAULT NULL COMMENT '新建场内道路路面宽度（m）',
                                        `base_width` decimal(8,2) DEFAULT NULL COMMENT '新建场内道路路基宽度（m）',
                                        `road_center_line` text COMMENT '道路中心线',
                                        `vertical_elevation_str` text COMMENT '道路纵断高程海拔',
                                        `earthwork_volume_str` text COMMENT '土石方总量str excel上传的数据 ',
                                        `maintenance_road_width` decimal(8,2) DEFAULT NULL COMMENT '检修道路路面宽度（m）',
                                        `road_files` json DEFAULT NULL COMMENT '文件集合',
                                        `construction_sequence` json DEFAULT NULL COMMENT '施工工序配置，如 [{"step":"土石方","thickness":null},{"step":"基层","thickness":20},{"step":"面层","thickness":15}]',
                                        `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                        `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                        `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                        PRIMARY KEY (`id`),
                                        KEY `idx_design_road__main_id` (`design_road__main_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设计数据-道路表类型详细表';

-- ----------------------------
-- Table structure for det_design_substation_mian
-- ----------------------------
DROP TABLE IF EXISTS `det_design_substation_mian`;
CREATE TABLE `det_design_substation_mian` (
                                              `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                              `project_id` bigint(20) NOT NULL COMMENT '项目ID',
                                              `construction_files` json DEFAULT NULL COMMENT '施工图纸文件集合',
                                              `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                              `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                              `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                              `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                              `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                              PRIMARY KEY (`id`),
                                              KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设计数据-升压站表';

-- ----------------------------
-- Table structure for det_design_substation_type
-- ----------------------------
DROP TABLE IF EXISTS `det_design_substation_type`;
CREATE TABLE `det_design_substation_type` (
                                              `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                              `design_substation_mian_id` bigint(20) NOT NULL COMMENT '升压站表ID',
                                              `substation_rela_type` tinyint(4) NOT NULL DEFAULT '0' COMMENT '类型 1 综合楼  2 生产楼 3 附属用房 4 升压站站内道路 5 废弃房间',
                                              `building_main_height` decimal(10,2) DEFAULT NULL COMMENT '建筑主体高度(m)',
                                              `building_main_range` text COMMENT '建筑主体范围',
                                              `earthwork_condition` tinyint(4) NOT NULL COMMENT '土石方情况：1=岩质，2=土质',
                                              `road_width` decimal(8,2) DEFAULT NULL COMMENT '新建场内道路路面宽度（m）',
                                              `base_width` decimal(8,2) DEFAULT NULL COMMENT '新建场内道路路基宽度（m）',
                                              `road_center_line` text COMMENT '道路中心线',
                                              `vertical_elevation_str` text COMMENT '道路纵断高程海拔',
                                              `earthwork_volume_str` text COMMENT '土石方总量str excel上传的数据 ',
                                              `construction_sequence` json DEFAULT NULL COMMENT '施工工序配置，如 [{"step":"土石方"},{"step":"垫层","thickness":null},{"step":"绑扎钢筋"},{"step":"浇筑模板"},{"step":"混凝土基础"},{"step":"基础回填"},{"step":"平台恢复"}]',
                                              `construction_files` json DEFAULT NULL COMMENT '文件集合',
                                              `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                              `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                              `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                              `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                              `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                              PRIMARY KEY (`id`),
                                              KEY `idx_design_substation_mian_id` (`design_substation_mian_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设计数据-升压站关联表';

-- ----------------------------
-- Table structure for det_design_turbine_foundation_mian
-- ----------------------------
DROP TABLE IF EXISTS `det_design_turbine_foundation_mian`;
CREATE TABLE `det_design_turbine_foundation_mian` (
                                                      `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                      `project_id` bigint(20) NOT NULL COMMENT '项目ID',
                                                      `construction_files` json DEFAULT NULL COMMENT '施工图纸文件集合',
                                                      `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                                      `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                                      `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                                      `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                      `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                      PRIMARY KEY (`id`),
                                                      KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设计数据-风机基础表';

-- ----------------------------
-- Table structure for det_design_turbine_foundation_type
-- ----------------------------
DROP TABLE IF EXISTS `det_design_turbine_foundation_type`;
CREATE TABLE `det_design_turbine_foundation_type` (
                                                      `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                      `project_id` bigint(20) NOT NULL COMMENT '项目id',
                                                      `scheme_name` varchar(128) NOT NULL COMMENT '方案名称，如"基础方案1"、"7.5MW风机基础"',
                                                      `scheme_order` int(11) NOT NULL DEFAULT '1' COMMENT '方案排序序号',
                                                      `key_data` text COMMENT '关键数据 excel上传的数据',
                                                      `earthwork_volume_str` text COMMENT '土石方总量str excel上传的数据 ',
                                                      `soil_condition` varchar(16) DEFAULT NULL COMMENT '土石方情况：ROCK-岩质 SOIL-土质',
                                                      `turbine_files` json DEFAULT NULL COMMENT '文件集合',
                                                      `construction_sequence` json DEFAULT NULL COMMENT '施工工序配置，如 [{"step":"土石方"},{"step":"垫层","thickness":null},{"step":"绑扎钢筋"},{"step":"浇筑模板"},{"step":"混凝土基础"},{"step":"基础回填"},{"step":"平台恢复"}]',
                                                      `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                                      `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                                      `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                                      `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                      `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                      PRIMARY KEY (`id`),
                                                      KEY `idx_turbine_foundation_mian_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设计数据-风机基础方案表';

-- ----------------------------
-- Table structure for det_device_construction_data
-- ----------------------------
DROP TABLE IF EXISTS `det_device_construction_data`;
CREATE TABLE `det_device_construction_data` (
                                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                `project_id` bigint(20) DEFAULT NULL COMMENT '项目id',
                                                `design_turbine_type_id` bigint(20) DEFAULT NULL COMMENT '设计数据-风机基础方案表',
                                                `device_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '风机名称',
                                                `design_excavation_volume` decimal(10,2) DEFAULT NULL COMMENT '设计挖方量',
                                                `design_fill_volume` decimal(10,2) DEFAULT NULL COMMENT '设计填方量',
                                                `construction_status` int(11) DEFAULT NULL COMMENT '完工状态（0待启动 1施工中 2完工）',
                                                `start_construction_time` datetime DEFAULT NULL COMMENT '开始施工时间',
                                                `finish_construction_time` datetime DEFAULT NULL COMMENT '施工完成时间',
                                                `total_fill_volume` decimal(10,2) DEFAULT NULL COMMENT '实际施工累计的总填方量',
                                                `total_excavation_volume` decimal(10,2) DEFAULT NULL COMMENT '实际施工累计的总挖方量',
                                                `creator` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
                                                `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                `updater` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
                                                `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
                                                `monthly_progress_list` json DEFAULT NULL COMMENT '月度施工进度JSON 格式: [{"yearMonth":"2026-01","totalFillVolume":100,"totalExcavationVolume":100}]',
                                                PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=187 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每个风机的的实际施工数据';

-- ----------------------------
-- Table structure for det_hoist_platform_construction_data
-- ----------------------------
DROP TABLE IF EXISTS `det_hoist_platform_construction_data`;
CREATE TABLE `det_hoist_platform_construction_data` (
                                                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                        `project_id` bigint(20) DEFAULT NULL COMMENT '项目id',
                                                        `design_hoist_platform_id` bigint(20) DEFAULT NULL COMMENT '设计数据-吊装平台表ID',
                                                        `platform_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '吊装平台名称',
                                                        `design_excavation_volume` decimal(10,2) DEFAULT NULL COMMENT '设计挖方量',
                                                        `design_fill_volume` decimal(10,2) DEFAULT NULL COMMENT '设计填方量',
                                                        `construction_status` int(11) DEFAULT NULL COMMENT '完工状态（0待启动 1施工中 2完工）',
                                                        `start_construction_time` datetime DEFAULT NULL COMMENT '开始施工时间',
                                                        `finish_construction_time` datetime DEFAULT NULL COMMENT '施工完成时间',
                                                        `total_fill_volume` decimal(10,2) DEFAULT NULL COMMENT '实际施工累计的总填方量',
                                                        `total_excavation_volume` decimal(10,2) DEFAULT NULL COMMENT '实际施工累计的总挖方量',
                                                        `monthly_progress_list` json DEFAULT NULL COMMENT '月度施工进度JSON',
                                                        `creator` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
                                                        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                        `updater` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
                                                        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                        `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
                                                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='吊装平台实际施工数据表';

-- ----------------------------
-- Table structure for det_hoist_platform_schedule_task
-- ----------------------------
DROP TABLE IF EXISTS `det_hoist_platform_schedule_task`;
CREATE TABLE `det_hoist_platform_schedule_task` (
                                                    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                    `task_no` varchar(128) NOT NULL COMMENT '任务编号（风机编号_工序_日期）',
                                                    `project_id` bigint(20) NOT NULL COMMENT '项目ID',
                                                    `file_process_id` bigint(20) DEFAULT NULL COMMENT '文件处理ID',
                                                    `platform_code` varchar(16) NOT NULL COMMENT '吊装平台编号（如P01）',
                                                    `turbine_no` varchar(8) DEFAULT NULL COMMENT '风机编号',
                                                    `process_code` int(4) NOT NULL COMMENT '施工工序代码：00原始地貌 01土石方 02挡墙',
                                                    `process_name` varchar(64) NOT NULL COMMENT '施工工序名称',
                                                    `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '任务状态：PENDING-待处理 DISPATCHED-已分发 PROCESSING-处理中 EXCHANGE-转换中 COMPLETED-已完成 FAILED-失败',
                                                    `start_date` varchar(12) DEFAULT NULL COMMENT '开始日期（第一个文件的日期）',
                                                    `end_date` varchar(12) DEFAULT NULL COMMENT '结束日期（最后一个文件的日期）',
                                                    `file_count` int(11) DEFAULT '0' COMMENT '文件数量',
                                                    `file_list_json` text COMMENT '包含的文件列表（JSON格式）',
                                                    `remote_base_path` varchar(256) DEFAULT NULL COMMENT '远程基础路径',
                                                    `local_path` varchar(512) DEFAULT NULL COMMENT '本地保存路径',
                                                    `description` text COMMENT '任务描述',
                                                    `start_time` datetime DEFAULT NULL COMMENT '开始处理时间',
                                                    `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
                                                    `fail_reason` text COMMENT '失败原因',
                                                    `third_party_url` varchar(256) DEFAULT NULL COMMENT '三方接口URL',
                                                    `request_params_json` text COMMENT '发送请求参数（JSON格式）',
                                                    `third_party_task_id` varchar(64) DEFAULT NULL COMMENT '三方任务ID',
                                                    `callback_data_json` text COMMENT '三方回调数据（JSON格式）',
                                                    `callback_time` datetime DEFAULT NULL COMMENT '回调时间',
                                                    `process_status` tinyint(1) DEFAULT '0' COMMENT '完工状态：0-未完工 1-完工 2-废弃',
                                                    `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                                    `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                                    `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                                    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                    `special_process` tinyint(1) DEFAULT '0' COMMENT '是否特殊工序任务（0否 1是）',
                                                    PRIMARY KEY (`id`),
                                                    KEY `idx_project_id` (`project_id`),
                                                    KEY `idx_task_no` (`task_no`),
                                                    KEY `idx_status` (`status`),
                                                    KEY `idx_platform_code` (`platform_code`),
                                                    KEY `idx_turbine_no` (`turbine_no`),
                                                    KEY `idx_process_code` (`process_code`),
                                                    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='吊装平台施工调度任务表';

-- ----------------------------
-- Table structure for det_project
-- ----------------------------
DROP TABLE IF EXISTS `det_project`;
CREATE TABLE `det_project` (
                               `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                               `project_local_path` varchar(256) NOT NULL COMMENT '项目对应服务器的文件夹地址',
                               `project_code` varchar(64) NOT NULL COMMENT '项目编号（系统生成）',
                               `project_name` varchar(256) NOT NULL COMMENT '项目名称',
                               `province` varchar(32) DEFAULT NULL COMMENT '省份',
                               `city` varchar(32) DEFAULT NULL COMMENT '城市',
                               `district` varchar(64) DEFAULT NULL COMMENT '区县',
                               `address` varchar(512) DEFAULT NULL COMMENT '详细地址',
                               `longitude` decimal(11,7) DEFAULT NULL COMMENT '项目中心点经度',
                               `latitude` decimal(10,7) DEFAULT NULL COMMENT '项目中心点纬度',
                               `start_date` date NOT NULL COMMENT '施工开始日期',
                               `end_date` date NOT NULL COMMENT '施工截止日期',
                               `manager_id` bigint(20) NOT NULL COMMENT '项目负责人用户ID',
                               `manager_name` varchar(64) DEFAULT NULL COMMENT '项目负责人姓名（冗余）',
                               `manager_phone` varchar(20) DEFAULT NULL COMMENT '项目负责人手机号（冗余）',
                               `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '项目状态：PENDING-待启动 IN_PROGRESS-施工中 SUSPENDED-暂停中 COMPLETED-已完工',
                               `status_start_date` date DEFAULT NULL COMMENT '当前状态开始日期',
                               `progress` decimal(5,2) DEFAULT NULL COMMENT '施工进度百分比（0-100）',
                               `description` text COMMENT '项目简介',
                               `area_content` text COMMENT '场区内容',
                               `fj_content` text COMMENT '风机点位内容',
                               `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                               `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                               `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                               `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (`id`),
                               UNIQUE KEY `uk_project_code` (`project_code`),
                               KEY `idx_manager_id` (`manager_id`),
                               KEY `idx_status` (`status`),
                               KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- ----------------------------
-- Table structure for det_project_file
-- ----------------------------
DROP TABLE IF EXISTS `det_project_file`;
CREATE TABLE `det_project_file` (
                                    `id` bigint(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                    `project_id` bigint(11) NOT NULL COMMENT '项目id',
                                    `file_path` text NOT NULL COMMENT '文件路径',
                                    `file_suffix` varchar(100) DEFAULT NULL COMMENT '文件后缀',
                                    `file_name` varchar(255) DEFAULT NULL COMMENT '文件名称',
                                    `file_type` tinyint(1) DEFAULT NULL COMMENT '文件类型  具体类型后续明确',
                                    `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                    `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                    `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7003 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='项目文件表';

-- ----------------------------
-- Table structure for det_project_new_file_process
-- ----------------------------
DROP TABLE IF EXISTS `det_project_new_file_process`;
CREATE TABLE `det_project_new_file_process` (
                                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增id',
                                                `project_id` bigint(20) DEFAULT NULL COMMENT '项目id',
                                                `file_path` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文件路径',
                                                `file_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文件名',
                                                `file_type` int(11) DEFAULT NULL COMMENT '文件类型（1道路 2风机 3吊装 4升压站）',
                                                `process_status` int(11) DEFAULT NULL COMMENT '处理状态（0待处理 1处理中 2已处理 3处理失败）',
                                                `creator` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
                                                `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                `updater` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
                                                `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
                                                PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=53 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='施工数据新增文件处理记录表';

-- ----------------------------
-- Table structure for det_road_schedule_task
-- ----------------------------
DROP TABLE IF EXISTS `det_road_schedule_task`;
CREATE TABLE `det_road_schedule_task` (
                                          `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                          `project_id` bigint(20) DEFAULT NULL COMMENT '项目id',
                                          `file_process_id` bigint(20) DEFAULT NULL COMMENT '项目id',
                                          `task_no` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '任务编号（路段_桩号_工序）',
                                          `road_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '路段名称（X01/G01）',
                                          `start_pile` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '起始桩号',
                                          `end_pile` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '结束桩号',
                                          `process_code` int(11) DEFAULT NULL COMMENT '施工工序代码（00原始地貌~07边沟）',
                                          `process_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '施工工序名称',
                                          `status` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '任务状态（PENDING/DISPATCHED/PROCESSING/COMPLETED/FAILED）',
                                          `start_date` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '开始日期（第一个文件的日期 yyyyMMddHHmmss）',
                                          `end_date` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '结束日期（最后一个文件的日期 yyyyMMddHHmmss）',
                                          `file_count` int(11) DEFAULT NULL COMMENT '文件数量',
                                          `file_list_json` text COLLATE utf8mb4_unicode_ci COMMENT '包含的文件列表（JSON格式）',
                                          `remote_base_path` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '远程基础路径',
                                          `local_path` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '本地保存路径',
                                          `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '任务描述',
                                          `start_time` datetime DEFAULT NULL COMMENT '开始处理时间',
                                          `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
                                          `fail_reason` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
                                          `third_party_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '三方接口URL',
                                          `request_params_json` text COLLATE utf8mb4_unicode_ci COMMENT '发送请求参数（JSON格式）',
                                          `third_party_task_id` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '三方任务ID',
                                          `callback_data_json` text COLLATE utf8mb4_unicode_ci COMMENT '三方回调数据（JSON格式）',
                                          `callback_time` datetime DEFAULT NULL COMMENT '回调时间',
                                          `process_status` int(11) DEFAULT NULL COMMENT '完工状态（0未完工 1完工 2废弃）',
                                          `special_process` tinyint(1) DEFAULT '0' COMMENT '是否特殊工序任务（0否 1是）',
                                          `creator` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
                                          `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          `updater` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
                                          `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                          `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
                                          PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=187 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='道路施工调度任务表';

-- ----------------------------
-- Table structure for det_road_section_construction_data
-- ----------------------------
DROP TABLE IF EXISTS `det_road_section_construction_data`;
CREATE TABLE `det_road_section_construction_data` (
                                                      `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                      `project_id` bigint(20) DEFAULT NULL COMMENT '项目id',
                                                      `design_road_type_id` bigint(20) DEFAULT NULL COMMENT '道路表类型详细表id',
                                                      `road_section` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '路段名称',
                                                      `design_excavation_volume` decimal(10,2) DEFAULT NULL COMMENT '设计挖方量',
                                                      `design_fill_volume` decimal(10,2) DEFAULT NULL COMMENT '设计填方量',
                                                      `design_road_width` decimal(10,2) DEFAULT NULL COMMENT '设计新建场内道路路面宽度',
                                                      `design_road_base_width` decimal(10,2) DEFAULT NULL COMMENT '设计新建场内道路路基宽度',
                                                      `construction_status` int(11) DEFAULT NULL COMMENT '完工状态（0待启动 1施工中 2完工）',
                                                      `start_construction_time` datetime DEFAULT NULL COMMENT '开始施工时间',
                                                      `finish_construction_time` datetime DEFAULT NULL COMMENT '施工完成时间',
                                                      `total_fill_volume` decimal(10,2) DEFAULT NULL COMMENT '实际施工累计的总填方量',
                                                      `total_excavation_volume` decimal(10,2) DEFAULT NULL COMMENT '实际施工累计的总挖方量',
                                                      `creator` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
                                                      `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                      `updater` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
                                                      `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                      `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
                                                      `monthly_progress_list` json DEFAULT NULL COMMENT '月度施工进度JSON 格式: [{"yearMonth":"2026-01","totalFillVolume":100,"totalExcavationVolume":100}]',
                                                      PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=187 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='道路路段的实际施工数据';

-- ----------------------------
-- Table structure for det_substation_construction_data
-- ----------------------------
DROP TABLE IF EXISTS `det_substation_construction_data`;
CREATE TABLE `det_substation_construction_data` (
                                                    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                    `project_id` bigint(20) DEFAULT NULL COMMENT '项目id',
                                                    `design_substation_type_id` bigint(20) DEFAULT NULL COMMENT '设计数据-升压站类型表ID',
                                                    `building_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '建筑物名称（如综合楼、生产楼等）',
                                                    `substation_rela_type` int(11) DEFAULT NULL COMMENT '建筑物类型: 1综合楼 2生产楼 3附属用房 4站内道路 5废弃房间',
                                                    `building_main_height` decimal(10,2) DEFAULT NULL COMMENT '建筑主体高度(m)',
                                                    `design_excavation_volume` decimal(10,2) DEFAULT NULL COMMENT '设计挖方量',
                                                    `design_fill_volume` decimal(10,2) DEFAULT NULL COMMENT '设计填方量',
                                                    `construction_status` int(11) DEFAULT NULL COMMENT '完工状态（0待启动 1施工中 2完工）',
                                                    `start_construction_time` datetime DEFAULT NULL COMMENT '开始施工时间',
                                                    `finish_construction_time` datetime DEFAULT NULL COMMENT '施工完成时间',
                                                    `total_fill_volume` decimal(10,2) DEFAULT NULL COMMENT '实际施工累计的总填方量',
                                                    `total_excavation_volume` decimal(10,2) DEFAULT NULL COMMENT '实际施工累计的总挖方量',
                                                    `monthly_progress_list` json DEFAULT NULL COMMENT '月度施工进度JSON',
                                                    `creator` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
                                                    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                    `updater` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
                                                    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
                                                    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='升压站建筑物实际施工数据表';

-- ----------------------------
-- Table structure for det_substation_schedule_task
-- ----------------------------
DROP TABLE IF EXISTS `det_substation_schedule_task`;
CREATE TABLE `det_substation_schedule_task` (
                                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                `task_no` varchar(128) NOT NULL COMMENT '任务编号（建筑物编号_工序_日期）',
                                                `project_id` bigint(20) NOT NULL COMMENT '项目ID',
                                                `file_process_id` bigint(20) DEFAULT NULL COMMENT '文件处理ID',
                                                `building_code` varchar(16) NOT NULL COMMENT '建筑物编号（如S01）',
                                                `building_name` varchar(64) DEFAULT NULL COMMENT '建筑物名称',
                                                `process_code` int(4) NOT NULL COMMENT '施工工序代码：00原始地貌 01场地平整 02基坑开挖 03垫层 04底板钢筋 05底板浇筑 06基础钢筋绑扎 07基础浇筑 08框架钢筋绑扎 09框架浇筑 10升压站总平 11设备安装',
                                                `process_name` varchar(64) NOT NULL COMMENT '施工工序名称',
                                                `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '任务状态：PENDING-待处理 DISPATCHED-已分发 PROCESSING-处理中 EXCHANGE-转换中 COMPLETED-已完成 FAILED-失败',
                                                `start_date` varchar(12) DEFAULT NULL COMMENT '开始日期（第一个文件的日期）',
                                                `end_date` varchar(12) DEFAULT NULL COMMENT '结束日期（最后一个文件的日期）',
                                                `file_count` int(11) DEFAULT '0' COMMENT '文件数量',
                                                `file_list_json` text COMMENT '包含的文件列表（JSON格式）',
                                                `remote_base_path` varchar(256) DEFAULT NULL COMMENT '远程基础路径',
                                                `local_path` varchar(512) DEFAULT NULL COMMENT '本地保存路径',
                                                `description` text COMMENT '任务描述',
                                                `start_time` datetime DEFAULT NULL COMMENT '开始处理时间',
                                                `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
                                                `fail_reason` text COMMENT '失败原因',
                                                `third_party_url` varchar(256) DEFAULT NULL COMMENT '三方接口URL',
                                                `request_params_json` text COMMENT '发送请求参数（JSON格式）',
                                                `third_party_task_id` varchar(64) DEFAULT NULL COMMENT '三方任务ID',
                                                `callback_data_json` text COMMENT '三方回调数据（JSON格式）',
                                                `callback_time` datetime DEFAULT NULL COMMENT '回调时间',
                                                `process_status` tinyint(1) DEFAULT '0' COMMENT '完工状态：0-未完工 1-完工 2-废弃',
                                                `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除(0-否 1-是)',
                                                `creator` varchar(11) DEFAULT '' COMMENT '创建人',
                                                `updater` varchar(11) DEFAULT '' COMMENT '变更人',
                                                `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                `special_process` tinyint(1) DEFAULT '0' COMMENT '是否特殊工序任务（0否 1是）',
                                                PRIMARY KEY (`id`),
                                                KEY `idx_project_id` (`project_id`),
                                                KEY `idx_task_no` (`task_no`),
                                                KEY `idx_status` (`status`),
                                                KEY `idx_building_code` (`building_code`),
                                                KEY `idx_process_code` (`process_code`),
                                                KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='升压站施工调度任务表';

-- ----------------------------
-- Table structure for det_wind_turbine_schedule_task
-- ----------------------------
DROP TABLE IF EXISTS `det_wind_turbine_schedule_task`;
CREATE TABLE `det_wind_turbine_schedule_task` (
                                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                  `task_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务编号(风机编号_工序_日期)',
                                                  `project_id` bigint(20) NOT NULL COMMENT '项目ID',
                                                  `file_process_id` bigint(20) DEFAULT NULL COMMENT '文件处理ID',
                                                  `turbine_no` varchar(8) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '风机编号',
                                                  `process_code` int(11) NOT NULL COMMENT '工序代码: 00原始地貌 01土石方 02垫层 03绑扎钢筋 04浇筑模板 05混凝土基础 06基础回填 07平台恢复',
                                                  `process_name` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '工序名称',
                                                  `status` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING' COMMENT '任务状态: PENDING-待处理, DISPATCHED-已分发, PROCESSING-处理中, EXCHANGE-转换中, COMPLETED-已完成, FAILED-失败',
                                                  `start_date` varchar(16) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '开始日期(第一个文件的日期)',
                                                  `end_date` varchar(16) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '结束日期(最后一个文件的日期)',
                                                  `file_count` int(11) DEFAULT '0' COMMENT '文件数量',
                                                  `file_list_json` text COLLATE utf8mb4_unicode_ci COMMENT '包含的文件列表(JSON格式)',
                                                  `remote_base_path` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '远程基础路径',
                                                  `local_path` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '本地保存路径',
                                                  `description` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '任务描述',
                                                  `start_time` datetime DEFAULT NULL COMMENT '开始处理时间',
                                                  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
                                                  `fail_reason` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
                                                  `third_party_url` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '三方接口URL',
                                                  `request_params_json` text COLLATE utf8mb4_unicode_ci COMMENT '发送请求参数(JSON格式)',
                                                  `third_party_task_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '三方任务ID',
                                                  `callback_data_json` text COLLATE utf8mb4_unicode_ci COMMENT '三方回调数据(JSON格式)',
                                                  `callback_time` datetime DEFAULT NULL COMMENT '回调时间',
                                                  `process_status` int(11) DEFAULT '0' COMMENT '完工状态: 0未完工, 1完工, 2废弃',
                                                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                  `creator` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
                                                  `updater` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
                                                  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0-未删除, 1-已删除',
                                                  `special_process` tinyint(1) DEFAULT '0' COMMENT '是否特殊工序任务（0否 1是）',
                                                  PRIMARY KEY (`id`),
                                                  UNIQUE KEY `uk_task_no` (`task_no`),
                                                  KEY `idx_project_id` (`project_id`),
                                                  KEY `idx_turbine_no` (`turbine_no`),
                                                  KEY `idx_status` (`status`),
                                                  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='风机基础调度任务表';

SET FOREIGN_KEY_CHECKS = 1;
