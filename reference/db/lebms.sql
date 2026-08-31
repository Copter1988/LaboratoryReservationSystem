-- ============================================================
-- 实验室设备预约与借用管理平台 (LEBMS) 数据库脚本
-- 对应《详细设计书》第四章 4.4 物理结构设计（表 4-1 ~ 4-10）
-- MySQL 8.0 / utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS `lebms` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `lebms`;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `operation_log`;
DROP TABLE IF EXISTS `notification`;
DROP TABLE IF EXISTS `maintenance`;
DROP TABLE IF EXISTS `borrow_record`;
DROP TABLE IF EXISTS `reservation`;
DROP TABLE IF EXISTS `equipment`;
DROP TABLE IF EXISTS `equipment_category`;
DROP TABLE IF EXISTS `laboratory`;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS `role`;
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 表 4-1 role 角色表
-- ------------------------------------------------------------
CREATE TABLE `role` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name`   VARCHAR(50)  NOT NULL COMMENT '角色名称',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_name` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ------------------------------------------------------------
-- 表 4-2 user 用户表
-- ------------------------------------------------------------
CREATE TABLE `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
  `password`    VARCHAR(100) NOT NULL COMMENT '密码（加盐哈希）',
  `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `role_id`     BIGINT       NOT NULL COMMENT '所属角色',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态（1启用/0禁用）',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_id` (`role_id`),
  CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 表 4-3 laboratory 实验室表
-- ------------------------------------------------------------
CREATE TABLE `laboratory` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '实验室ID',
  `lab_name`    VARCHAR(100) NOT NULL COMMENT '实验室名称',
  `location`    VARCHAR(200) DEFAULT NULL COMMENT '实验室位置',
  `manager_id`  BIGINT       DEFAULT NULL COMMENT '负责管理员',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_manager` (`manager_id`),
  CONSTRAINT `fk_lab_manager` FOREIGN KEY (`manager_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室表';

-- ------------------------------------------------------------
-- 表 4-4 equipment_category 设备分类表
-- ------------------------------------------------------------
CREATE TABLE `equipment_category` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` VARCHAR(50)  NOT NULL COMMENT '分类名称',
  `description`   VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备分类表';

-- ------------------------------------------------------------
-- 表 4-5 equipment 设备表
-- ------------------------------------------------------------
CREATE TABLE `equipment` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `equipment_no`   VARCHAR(50)  NOT NULL COMMENT '设备编号',
  `equipment_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
  `category_id`    BIGINT       NOT NULL COMMENT '所属分类',
  `laboratory_id`  BIGINT       NOT NULL COMMENT '所属实验室',
  `brand`          VARCHAR(50)  DEFAULT NULL COMMENT '品牌',
  `model`          VARCHAR(50)  DEFAULT NULL COMMENT '型号',
  `description`    VARCHAR(500) DEFAULT NULL COMMENT '设备描述',
  `status`         VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态',
  `image_url`      VARCHAR(200) DEFAULT NULL COMMENT '设备图片地址',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_equipment_no` (`equipment_no`),
  KEY `idx_category` (`category_id`),
  KEY `idx_laboratory` (`laboratory_id`),
  CONSTRAINT `fk_equip_category` FOREIGN KEY (`category_id`) REFERENCES `equipment_category` (`id`),
  CONSTRAINT `fk_equip_lab` FOREIGN KEY (`laboratory_id`) REFERENCES `laboratory` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- ------------------------------------------------------------
-- 表 4-6 reservation 预约表
-- ------------------------------------------------------------
CREATE TABLE `reservation` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `user_id`       BIGINT       NOT NULL COMMENT '预约用户',
  `equipment_id`  BIGINT       NOT NULL COMMENT '预约设备',
  `reserve_date`  DATE         NOT NULL COMMENT '预约日期',
  `start_time`    TIME         NOT NULL COMMENT '开始时间',
  `end_time`      TIME         NOT NULL COMMENT '结束时间',
  `reason`        VARCHAR(200) DEFAULT NULL COMMENT '用途说明',
  `status`        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  `audit_user_id` BIGINT       DEFAULT NULL COMMENT '审核人',
  `audit_time`    DATETIME     DEFAULT NULL COMMENT '审核时间',
  `reject_reason` VARCHAR(200) DEFAULT NULL COMMENT '拒绝原因',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_equip_date` (`equipment_id`, `reserve_date`),
  CONSTRAINT `fk_resv_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_resv_equip` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- ------------------------------------------------------------
-- 表 4-7 borrow_record 借用记录表
-- ------------------------------------------------------------
CREATE TABLE `borrow_record` (
  `id`                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '借用记录ID',
  `reservation_id`       BIGINT       DEFAULT NULL COMMENT '关联预约',
  `equipment_id`         BIGINT       NOT NULL COMMENT '设备',
  `user_id`              BIGINT       NOT NULL COMMENT '借用用户',
  `borrow_time`          DATETIME     DEFAULT NULL COMMENT '借出时间',
  `expected_return_time` DATETIME     DEFAULT NULL COMMENT '预计归还时间',
  `actual_return_time`   DATETIME     DEFAULT NULL COMMENT '实际归还时间',
  `borrow_operator`      BIGINT       DEFAULT NULL COMMENT '借出经办人',
  `return_operator`      BIGINT       DEFAULT NULL COMMENT '归还经办人',
  `status`               VARCHAR(20)  NOT NULL DEFAULT 'BORROWED' COMMENT '状态',
  `remark`               VARCHAR(200) DEFAULT NULL COMMENT '备注',
  `create_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_equip` (`equipment_id`),
  CONSTRAINT `fk_borrow_resv` FOREIGN KEY (`reservation_id`) REFERENCES `reservation` (`id`),
  CONSTRAINT `fk_borrow_equip` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`),
  CONSTRAINT `fk_borrow_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借用记录表';

-- ------------------------------------------------------------
-- 表 4-8 maintenance 维修记录表
-- ------------------------------------------------------------
CREATE TABLE `maintenance` (
  `id`                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '维修记录ID',
  `equipment_id`       BIGINT       NOT NULL COMMENT '设备',
  `report_user_id`     BIGINT       DEFAULT NULL COMMENT '报修人',
  `fault_description`  VARCHAR(500) DEFAULT NULL COMMENT '故障描述',
  `maintenance_reason` VARCHAR(500) DEFAULT NULL COMMENT '维修原因',
  `start_time`         DATETIME     DEFAULT NULL COMMENT '维修开始时间',
  `end_time`           DATETIME     DEFAULT NULL COMMENT '维修结束时间',
  `maintenance_result` VARCHAR(500) DEFAULT NULL COMMENT '维修结果',
  `status`             VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  `remark`             VARCHAR(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_equip` (`equipment_id`),
  CONSTRAINT `fk_maint_equip` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修记录表';

-- ------------------------------------------------------------
-- 表 4-9 notification 通知表
-- ------------------------------------------------------------
CREATE TABLE `notification` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id`     BIGINT       NOT NULL COMMENT '接收用户',
  `title`       VARCHAR(100) DEFAULT NULL COMMENT '通知标题',
  `content`     VARCHAR(500) DEFAULT NULL COMMENT '通知内容',
  `is_read`     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已读（0/1）',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  CONSTRAINT `fk_notify_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- ------------------------------------------------------------
-- 表 4-10 operation_log 操作日志表
-- ------------------------------------------------------------
CREATE TABLE `operation_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id`     BIGINT       DEFAULT NULL COMMENT '操作用户',
  `operation`   VARCHAR(100) DEFAULT NULL COMMENT '操作内容',
  `module`      VARCHAR(50)  DEFAULT NULL COMMENT '所属模块',
  `ip`          VARCHAR(50)  DEFAULT NULL COMMENT '操作IP',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 种子数据
-- ============================================================

-- 角色（对应表 1-1 三类角色）
INSERT INTO `role` (`id`, `role_name`, `description`) VALUES
  (1, 'STUDENT',    '学生用户'),
  (2, 'LAB_ADMIN',  '实验室管理员'),
  (3, 'SYS_ADMIN',  '系统管理员');

-- 默认账号（密码统一为 123456，由后端 DataInitializer 以 BCrypt 加密后写入，
-- 若此处需要直接预置，请替换 password 字段为合法 BCrypt 哈希）
-- 说明：后端启动时会自动创建 admin / labadmin / student 三个账号（密码 123456），
-- 因此这里默认不插入 user，避免与启动初始化冲突。
-- 若需手工插入，取消注释并填入 BCrypt 哈希：
-- INSERT INTO `user` (`username`,`password`,`real_name`,`role_id`,`status`) VALUES
--   ('admin','$2a$10$...','系统管理员',3,1);

-- 设备分类
INSERT INTO `equipment_category` (`id`, `category_name`, `description`) VALUES
  (1, '测量仪器', '示波器、万用表、频谱仪等'),
  (2, '电源设备', '直流电源、信号发生器、电子负载等'),
  (3, '通信设备', '路由器、交换机、光模块等'),
  (4, '制造设备', '3D打印机、雕刻机、焊接台等');

-- 实验室（manager_id 暂置 NULL，管理员账号创建后可在系统管理中维护）
INSERT INTO `laboratory` (`id`, `lab_name`, `location`, `status`) VALUES
  (1, '电子技术实验室', '实验楼A-301', 1),
  (2, '通信原理实验室', '实验楼A-405', 1),
  (3, '嵌入式实验室',   '实验楼B-202', 1),
  (4, '创新制造实验室', '实验楼B-110', 1);

-- 示例设备
INSERT INTO `equipment` (`equipment_no`,`equipment_name`,`category_id`,`laboratory_id`,`brand`,`model`,`description`,`status`) VALUES
  ('EQ-1001','数字示波器', 1, 1, 'Tektronix', 'TBS1102', '双通道 100MHz 数字示波器', 'AVAILABLE'),
  ('EQ-1002','数字万用表', 1, 1, 'Fluke',     '15B+',    '高精度手持万用表',       'AVAILABLE'),
  ('EQ-1003','直流稳压电源',2, 1, 'Rigol',     'DP832',   '三通道可编程直流电源',   'AVAILABLE'),
  ('EQ-2001','信号发生器', 2, 2, 'Keysight',  '33500B',  '任意波形发生器',         'AVAILABLE'),
  ('EQ-2002','频谱分析仪', 1, 2, 'Rohde',     'FPC1000', '频谱分析仪',             'MAINTENANCE'),
  ('EQ-3001','开发板套件', 4, 3, 'ST',        'STM32F4', 'STM32 开发板套件',       'AVAILABLE'),
  ('EQ-4001','3D打印机',   4, 4, 'Creality',  'Ender-3', '桌面级 FDM 3D 打印机',   'AVAILABLE');
