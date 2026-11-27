-- =====================================================================
-- 基于 Spring Boot 的连锁医美预约管理系统 —— 数据库建表脚本
-- 严格按《数据库设计说明书》V1.0（15 张表）编写
-- 数据库：MySQL 8.0    字符集：utf8mb4    引擎：InnoDB
-- 说明：
--   1. 主键统一为 id，BIGINT 自增；关联字段为逻辑外键，不建立物理外键。
--   2. 字段名、类型、是否允许为空与文档第四节逐字对应。
--   3. 索引按文档第五节设置（唯一索引 / 普通索引 / 联合索引）。
--   4. 状态字段使用 TINYINT，取值见各字段说明。
-- =====================================================================

CREATE DATABASE IF NOT EXISTS `beauty_appointment`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;
USE `beauty_appointment`;

SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 4.1 用户表（sys_user）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    `username`    VARCHAR(50)  NOT NULL COMMENT '登录账号，唯一',
    `password`    VARCHAR(100) NOT NULL COMMENT '加密后的登录密码',
    `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '用户昵称或姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号码',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    `role`        VARCHAR(20)  NOT NULL COMMENT '角色：CUSTOMER、STORE_ADMIN、HEAD_ADMIN',
    `store_id`    BIGINT       DEFAULT NULL COMMENT '所属门店ID，顾客及总部管理员为空',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态：0禁用、1启用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表';

-- ---------------------------------------------------------------------
-- 4.2 门店表（store）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `store`;
CREATE TABLE `store` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '门店主键',
    `store_name`     VARCHAR(100) NOT NULL COMMENT '门店名称',
    `address`        VARCHAR(255) NOT NULL COMMENT '门店地址',
    `phone`          VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `business_hours` VARCHAR(100) DEFAULT NULL COMMENT '营业时间',
    `status`         TINYINT      NOT NULL DEFAULT 1 COMMENT '0停业、1营业',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '门店表';

-- ---------------------------------------------------------------------
-- 4.3 项目分类表（project_category）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `project_category`;
CREATE TABLE `project_category` (
    `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类主键',
    `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort`          INT         NOT NULL DEFAULT 0 COMMENT '展示排序，数值越小越靠前',
    `status`        TINYINT     NOT NULL DEFAULT 1 COMMENT '0停用、1启用',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '项目分类表';

-- ---------------------------------------------------------------------
-- 4.4 项目表（project）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project` (
    `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '项目主键',
    `category_id`  BIGINT         NOT NULL COMMENT '项目分类ID',
    `project_name` VARCHAR(100)   NOT NULL COMMENT '项目名称',
    `description`  TEXT           DEFAULT NULL COMMENT '项目介绍',
    `image`        VARCHAR(255)   DEFAULT NULL COMMENT '项目图片地址',
    `price`        DECIMAL(10, 2) NOT NULL COMMENT '项目单价',
    `duration`     INT            DEFAULT NULL COMMENT '服务时长，单位分钟',
    `status`       TINYINT        NOT NULL DEFAULT 1 COMMENT '0下架、1上架',
    `create_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '项目表';

-- ---------------------------------------------------------------------
-- 4.5 医生表（doctor）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `doctor`;
CREATE TABLE `doctor` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '医生主键',
    `store_id`     BIGINT       NOT NULL COMMENT '所属门店ID',
    `doctor_name`  VARCHAR(50)  NOT NULL COMMENT '医生姓名',
    `avatar`       VARCHAR(255) DEFAULT NULL COMMENT '医生头像',
    `title`        VARCHAR(50)  DEFAULT NULL COMMENT '医生职称',
    `introduction` TEXT         DEFAULT NULL COMMENT '医生简介',
    `phone`        VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '0停用、1在职',
    PRIMARY KEY (`id`),
    KEY `idx_store_id` (`store_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '医生表';

-- ---------------------------------------------------------------------
-- 4.6 医生排班表（doctor_schedule）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `doctor_schedule`;
CREATE TABLE `doctor_schedule` (
    `id`               BIGINT   NOT NULL AUTO_INCREMENT COMMENT '排班主键',
    `doctor_id`        BIGINT   NOT NULL COMMENT '医生ID',
    `store_id`         BIGINT   NOT NULL COMMENT '门店ID',
    `schedule_date`    DATE     NOT NULL COMMENT '排班日期',
    `start_time`       TIME     NOT NULL COMMENT '开始时间',
    `end_time`         TIME     NOT NULL COMMENT '结束时间',
    `max_appointments` INT      NOT NULL COMMENT '最大预约人数',
    `status`           TINYINT  NOT NULL DEFAULT 1 COMMENT '0停用、1正常',
    PRIMARY KEY (`id`),
    KEY `idx_doctor_date` (`doctor_id`, `schedule_date`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '医生排班表';

-- ---------------------------------------------------------------------
-- 4.7 套餐表（package_info）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `package_info`;
CREATE TABLE `package_info` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '套餐主键',
    `package_name`  VARCHAR(100)   NOT NULL COMMENT '套餐名称',
    `description`   TEXT           DEFAULT NULL COMMENT '套餐介绍',
    `image`         VARCHAR(255)   DEFAULT NULL COMMENT '套餐图片地址',
    `price`         DECIMAL(10, 2) NOT NULL COMMENT '套餐售价',
    `validity_days` INT            NOT NULL COMMENT '有效天数',
    `status`        TINYINT        NOT NULL DEFAULT 1 COMMENT '0下架、1上架',
    `create_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '套餐表';

-- ---------------------------------------------------------------------
-- 4.8 套餐项目关联表（package_project）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `package_project`;
CREATE TABLE `package_project` (
    `id`         BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `package_id` BIGINT NOT NULL COMMENT '套餐ID',
    `project_id` BIGINT NOT NULL COMMENT '项目ID',
    `quantity`   INT    NOT NULL DEFAULT 1 COMMENT '该项目包含次数',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_package_project` (`package_id`, `project_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '套餐项目关联表';

-- ---------------------------------------------------------------------
-- 4.9 订单表（orders）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
    `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '订单主键',
    `order_no`     VARCHAR(50)    NOT NULL COMMENT '订单编号，唯一',
    `user_id`      BIGINT         NOT NULL COMMENT '用户ID',
    `package_id`   BIGINT         NOT NULL COMMENT '套餐ID',
    `total_amount` DECIMAL(10, 2) NOT NULL COMMENT '订单金额',
    `pay_amount`   DECIMAL(10, 2) NOT NULL COMMENT '实际支付金额',
    `status`       TINYINT        NOT NULL DEFAULT 0 COMMENT '0待支付、1已支付、2已取消',
    `pay_time`     DATETIME       DEFAULT NULL COMMENT '支付时间',
    `create_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单表';

-- ---------------------------------------------------------------------
-- 4.10 用户套餐表（user_package）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `user_package`;
CREATE TABLE `user_package` (
    `id`            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '用户套餐主键',
    `user_id`       BIGINT   NOT NULL COMMENT '用户ID',
    `order_id`      BIGINT   NOT NULL COMMENT '购买订单ID，唯一',
    `package_id`    BIGINT   NOT NULL COMMENT '套餐ID',
    `purchase_time` DATETIME NOT NULL COMMENT '购买时间',
    `expire_time`   DATETIME NOT NULL COMMENT '到期时间',
    `status`        TINYINT  NOT NULL DEFAULT 1 COMMENT '0待生效、1正常、2已过期、3已失效',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户套餐表';

-- ---------------------------------------------------------------------
-- 4.11 用户套餐项目明细表（user_package_item）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `user_package_item`;
CREATE TABLE `user_package_item` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_package_id` BIGINT       NOT NULL COMMENT '用户套餐ID',
    `project_id`      BIGINT       NOT NULL COMMENT '项目ID',
    `project_name`    VARCHAR(100) NOT NULL COMMENT '项目名称快照',
    `total_count`     INT          NOT NULL COMMENT '项目总次数',
    `remaining_count` INT          NOT NULL COMMENT '项目剩余次数',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_package_project` (`user_package_id`, `project_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户套餐项目明细表';

-- ---------------------------------------------------------------------
-- 4.12 预约表（appointment）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
    `id`                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约主键',
    `appointment_no`       VARCHAR(50)  NOT NULL COMMENT '预约编号，唯一',
    `user_id`              BIGINT       NOT NULL COMMENT '用户ID',
    `user_package_item_id` BIGINT       NOT NULL COMMENT '用户套餐项目ID',
    `project_id`           BIGINT       NOT NULL COMMENT '预约项目ID',
    `store_id`             BIGINT       NOT NULL COMMENT '预约门店ID',
    `doctor_id`            BIGINT       NOT NULL COMMENT '医生ID',
    `schedule_id`          BIGINT       NOT NULL COMMENT '排班ID',
    `appointment_time`     DATETIME     NOT NULL COMMENT '预约时间',
    `qr_code_token`        VARCHAR(100) DEFAULT NULL COMMENT '唯一核销令牌',
    `status`               TINYINT      NOT NULL DEFAULT 0 COMMENT '0待确认、1已预约、2已取消、3已完成',
    `remark`               VARCHAR(200) DEFAULT NULL COMMENT '预约备注',
    `create_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_appointment_no` (`appointment_no`),
    UNIQUE KEY `uk_qr_code_token` (`qr_code_token`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_schedule_id` (`schedule_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预约表';

-- ---------------------------------------------------------------------
-- 4.13 核销记录表（verification_record）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `verification_record`;
CREATE TABLE `verification_record` (
    `id`             BIGINT   NOT NULL AUTO_INCREMENT COMMENT '核销记录主键',
    `appointment_id` BIGINT   NOT NULL COMMENT '预约ID，唯一',
    `operator_id`    BIGINT   NOT NULL COMMENT '核销操作人，即店员用户ID',
    `verify_time`    DATETIME NOT NULL COMMENT '核销时间',
    `status`         TINYINT  NOT NULL DEFAULT 1 COMMENT '核销结果，1成功',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_appointment_id` (`appointment_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '核销记录表';

-- ---------------------------------------------------------------------
-- 4.14 消费记录表（service_record）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `service_record`;
CREATE TABLE `service_record` (
    `id`                   BIGINT   NOT NULL AUTO_INCREMENT COMMENT '消费记录主键',
    `user_id`              BIGINT   NOT NULL COMMENT '用户ID',
    `appointment_id`       BIGINT   NOT NULL COMMENT '预约ID，唯一',
    `user_package_item_id` BIGINT   NOT NULL COMMENT '用户套餐项目ID',
    `project_id`           BIGINT   NOT NULL COMMENT '项目ID',
    `store_id`             BIGINT   NOT NULL COMMENT '消费门店ID',
    `doctor_id`            BIGINT   NOT NULL COMMENT '服务医生ID',
    `consume_count`        INT      NOT NULL DEFAULT 1 COMMENT '本次消费次数',
    `service_time`         DATETIME NOT NULL COMMENT '服务时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_appointment_id` (`appointment_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消费记录表';

-- ---------------------------------------------------------------------
-- 4.15 反馈表（feedback）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '反馈主键',
    `user_id`        BIGINT       NOT NULL COMMENT '用户ID',
    `appointment_id` BIGINT       DEFAULT NULL COMMENT '关联预约ID',
    `content`        VARCHAR(500) NOT NULL COMMENT '反馈内容',
    `rating`         TINYINT      DEFAULT NULL COMMENT '评价星级',
    `status`         TINYINT      NOT NULL DEFAULT 0 COMMENT '0待处理、1已处理',
    `reply`          VARCHAR(500) DEFAULT NULL COMMENT '管理员回复',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '反馈表';
