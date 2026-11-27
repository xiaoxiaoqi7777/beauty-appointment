-- =====================================================================
-- 基于 Spring Boot 的连锁医美预约管理系统 —— 数据库建表脚本
-- 数据库：MySQL 8.0    字符集：utf8mb4    引擎：InnoDB
-- 对应文档：数据库设计说明书 V1.1（共 22 张数据表）
-- 说明：
--   1. 主键统一为 BIGINT 自增；关联字段为逻辑外键，不建立物理外键约束。
--   2. 金额字段使用 DECIMAL(10,2)；状态字段使用 TINYINT，取值见文档 1.4 节。
--   3. 数量字段通过 CHECK 约束保证剩余次数非负、已使用次数不超过总次数。
-- =====================================================================

CREATE DATABASE IF NOT EXISTS `beauty_appointment`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;
USE `beauty_appointment`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------
-- 一、用户与权限管理
-- ---------------------------------------------------------------------

DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    `username`        VARCHAR(50)  NOT NULL COMMENT '登录账号',
    `password`        VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的登录密码',
    `nickname`        VARCHAR(50)  DEFAULT NULL COMMENT '昵称或显示名称',
    `real_name`       VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `gender`          TINYINT      DEFAULT NULL COMMENT '性别：0未知、1男、2女',
    `birthday`        DATE         DEFAULT NULL COMMENT '出生日期',
    `phone`           VARCHAR(20)  DEFAULT NULL COMMENT '手机号码',
    `avatar`          VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    `role_id`         BIGINT       NOT NULL COMMENT '角色ID，关联 sys_role.id',
    `store_id`        BIGINT       DEFAULT NULL COMMENT '所属门店ID，顾客与总部管理员为空',
    `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态：0禁用、1启用',
    `last_login_time` DATETIME     DEFAULT NULL COMMENT '最后登录时间',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_store_id` (`store_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表';

DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色主键',
    `role_code`   VARCHAR(30)  NOT NULL COMMENT '角色编码，如 CUSTOMER、STORE_ADMIN',
    `role_name`   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色说明',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '0停用、1启用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色表';

DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限主键',
    `parent_id`       BIGINT       NOT NULL DEFAULT 0 COMMENT '上级权限ID，0 表示顶级菜单',
    `permission_name` VARCHAR(50)  NOT NULL COMMENT '权限名称',
    `permission_type` TINYINT      NOT NULL DEFAULT 1 COMMENT '权限类型：1菜单、2按钮、3接口',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限标识，如 store:add',
    `path`            VARCHAR(200) DEFAULT NULL COMMENT '前端路由地址或后端接口地址',
    `sort`            INT          NOT NULL DEFAULT 0 COMMENT '排序值，数值越小越靠前',
    `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '0停用、1启用',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '权限表';

DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
    `id`            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `role_id`       BIGINT   NOT NULL COMMENT '角色ID，关联 sys_role.id',
    `permission_id` BIGINT   NOT NULL COMMENT '权限ID，关联 sys_permission.id',
    `create_time`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色权限关联表';

-- ---------------------------------------------------------------------
-- 二、门店管理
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
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '门店表';

-- ---------------------------------------------------------------------
-- 三、医美项目与医生管理
-- ---------------------------------------------------------------------

DROP TABLE IF EXISTS `project_category`;
CREATE TABLE `project_category` (
    `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类主键',
    `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort`          INT         NOT NULL DEFAULT 0 COMMENT '展示排序，数值越小越靠前',
    `status`        TINYINT     NOT NULL DEFAULT 1 COMMENT '0停用、1启用',
    `create_time`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '项目分类表';

DROP TABLE IF EXISTS `project`;
CREATE TABLE `project` (
    `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '项目主键',
    `category_id`  BIGINT         NOT NULL COMMENT '项目分类ID，关联 project_category.id',
    `project_name` VARCHAR(100)   NOT NULL COMMENT '项目名称',
    `description`  TEXT           DEFAULT NULL COMMENT '项目介绍',
    `image`        VARCHAR(255)   DEFAULT NULL COMMENT '项目图片地址',
    `price`        DECIMAL(10, 2) NOT NULL COMMENT '项目单价',
    `duration`     INT            DEFAULT NULL COMMENT '服务时长，单位分钟',
    `status`       TINYINT        NOT NULL DEFAULT 1 COMMENT '0下架、1上架',
    `create_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '项目表';

DROP TABLE IF EXISTS `doctor`;
CREATE TABLE `doctor` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '医生主键',
    `store_id`     BIGINT       NOT NULL COMMENT '所属门店ID，关联 store.id',
    `user_id`      BIGINT       DEFAULT NULL COMMENT '关联后台账号ID，医生登录后查看本人数据',
    `doctor_name`  VARCHAR(50)  NOT NULL COMMENT '医生姓名',
    `avatar`       VARCHAR(255) DEFAULT NULL COMMENT '医生头像',
    `title`        VARCHAR(50)  DEFAULT NULL COMMENT '医生职称',
    `introduction` TEXT         DEFAULT NULL COMMENT '医生简介',
    `phone`        VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '0停用、1在职',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_store_id` (`store_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '医生表';

DROP TABLE IF EXISTS `doctor_schedule`;
CREATE TABLE `doctor_schedule` (
    `id`               BIGINT   NOT NULL AUTO_INCREMENT COMMENT '排班主键',
    `doctor_id`        BIGINT   NOT NULL COMMENT '医生ID，关联 doctor.id',
    `store_id`         BIGINT   NOT NULL COMMENT '门店ID，关联 store.id',
    `schedule_date`    DATE     NOT NULL COMMENT '排班日期',
    `start_time`       TIME     NOT NULL COMMENT '开始时间',
    `end_time`         TIME     NOT NULL COMMENT '结束时间',
    `max_appointments` INT      NOT NULL DEFAULT 1 COMMENT '该时段最大预约人数',
    `booked_count`     INT      NOT NULL DEFAULT 0 COMMENT '已占用预约人数',
    `status`           TINYINT  NOT NULL DEFAULT 1 COMMENT '0停用、1正常',
    `create_time`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_doctor_slot` (`doctor_id`, `schedule_date`, `start_time`),
    KEY `idx_store_date` (`store_id`, `schedule_date`),
    CONSTRAINT `ck_schedule_booked` CHECK (`booked_count` >= 0 AND `booked_count` <= `max_appointments`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '医生排班表';

-- ---------------------------------------------------------------------
-- 四、套餐管理
-- ---------------------------------------------------------------------

DROP TABLE IF EXISTS `package_info`;
CREATE TABLE `package_info` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '套餐主键',
    `package_name`  VARCHAR(100)   NOT NULL COMMENT '套餐名称',
    `description`   TEXT           DEFAULT NULL COMMENT '套餐介绍',
    `image`         VARCHAR(255)   DEFAULT NULL COMMENT '套餐图片地址',
    `price`         DECIMAL(10, 2) NOT NULL COMMENT '套餐售价',
    `validity_days` INT            NOT NULL DEFAULT 90 COMMENT '有效天数，统一为90',
    `store_scope`   TINYINT        NOT NULL DEFAULT 1 COMMENT '适用范围：1全部门店、2指定门店',
    `status`        TINYINT        NOT NULL DEFAULT 1 COMMENT '0下架、1上架',
    `create_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    CONSTRAINT `ck_package_scope` CHECK (`store_scope` IN (1, 2))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '套餐表';

DROP TABLE IF EXISTS `package_project`;
CREATE TABLE `package_project` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `package_id`  BIGINT   NOT NULL COMMENT '套餐ID，关联 package_info.id',
    `project_id`  BIGINT   NOT NULL COMMENT '项目ID，关联 project.id',
    `quantity`    INT      NOT NULL DEFAULT 1 COMMENT '该项目包含次数',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_package_project` (`package_id`, `project_id`),
    KEY `idx_project_id` (`project_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '套餐项目关联表';

DROP TABLE IF EXISTS `package_store`;
CREATE TABLE `package_store` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `package_id`  BIGINT   NOT NULL COMMENT '套餐ID，关联 package_info.id',
    `store_id`    BIGINT   NOT NULL COMMENT '门店ID，关联 store.id',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_package_store` (`package_id`, `store_id`),
    KEY `idx_store_id` (`store_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '套餐适用门店表';

-- ---------------------------------------------------------------------
-- 五、购买订单与套餐权益
-- ---------------------------------------------------------------------

DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '订单主键',
    `order_no`      VARCHAR(50)    NOT NULL COMMENT '订单编号',
    `user_id`       BIGINT         NOT NULL COMMENT '用户ID，关联 sys_user.id',
    `package_id`    BIGINT         NOT NULL COMMENT '套餐ID，关联 package_info.id',
    `package_name`  VARCHAR(100)   NOT NULL COMMENT '下单时套餐名称快照',
    `package_price` DECIMAL(10, 2) NOT NULL COMMENT '下单时套餐单价快照',
    `total_amount`  DECIMAL(10, 2) NOT NULL COMMENT '订单金额',
    `pay_amount`    DECIMAL(10, 2) NOT NULL COMMENT '实付金额',
    `pay_type`      TINYINT        DEFAULT NULL COMMENT '支付方式：1模拟支付',
    `status`        TINYINT        NOT NULL DEFAULT 0 COMMENT '0待支付、1已支付、2已取消、3已退款',
    `pay_time`      DATETIME       DEFAULT NULL COMMENT '支付时间',
    `cancel_time`   DATETIME       DEFAULT NULL COMMENT '取消时间',
    `refund_time`   DATETIME       DEFAULT NULL COMMENT '退款时间',
    `remark`        VARCHAR(200)   DEFAULT NULL COMMENT '订单备注',
    `create_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status_create` (`status`, `create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单表';

DROP TABLE IF EXISTS `user_package`;
CREATE TABLE `user_package` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户套餐主键',
    `user_id`       BIGINT       NOT NULL COMMENT '用户ID，关联 sys_user.id',
    `order_id`      BIGINT       NOT NULL COMMENT '购买订单ID，关联 orders.id',
    `package_id`    BIGINT       NOT NULL COMMENT '套餐ID，关联 package_info.id',
    `package_name`  VARCHAR(100) NOT NULL COMMENT '套餐名称快照',
    `purchase_time` DATETIME     NOT NULL COMMENT '购买时间，取支付成功时间',
    `expire_time`   DATETIME     NOT NULL COMMENT '到期时间，购买时间加90天',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '1使用中、2已用完、3已过期、4已退款',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`),
    KEY `idx_user_status` (`user_id`, `status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户套餐权益表';

DROP TABLE IF EXISTS `user_package_item`;
CREATE TABLE `user_package_item` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_package_id` BIGINT       NOT NULL COMMENT '用户套餐ID，关联 user_package.id',
    `project_id`      BIGINT       NOT NULL COMMENT '项目ID，关联 project.id',
    `project_name`    VARCHAR(100) NOT NULL COMMENT '项目名称快照',
    `total_count`     INT          NOT NULL COMMENT '项目总次数',
    `used_count`      INT          NOT NULL DEFAULT 0 COMMENT '已使用次数',
    `remaining_count` INT          NOT NULL COMMENT '剩余次数',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_package_project` (`user_package_id`, `project_id`),
    CONSTRAINT `ck_item_count` CHECK (`remaining_count` >= 0 AND `used_count` >= 0 AND `used_count` <= `total_count`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户套餐项目明细表';

-- ---------------------------------------------------------------------
-- 六、预约、核销与消费
-- ---------------------------------------------------------------------

DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
    `id`                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约主键',
    `appointment_no`        VARCHAR(50)  NOT NULL COMMENT '预约编号',
    `user_id`               BIGINT       NOT NULL COMMENT '用户ID，关联 sys_user.id',
    `user_package_id`       BIGINT       NOT NULL COMMENT '用户套餐权益ID，关联 user_package.id',
    `user_package_item_id`  BIGINT       NOT NULL COMMENT '用户套餐项目明细ID，关联 user_package_item.id',
    `project_id`            BIGINT       NOT NULL COMMENT '预约项目ID，关联 project.id',
    `store_id`              BIGINT       NOT NULL COMMENT '预约门店ID，关联 store.id',
    `doctor_id`             BIGINT       NOT NULL COMMENT '医生ID，关联 doctor.id',
    `schedule_id`           BIGINT       NOT NULL COMMENT '排班ID，关联 doctor_schedule.id',
    `appointment_time`      DATETIME     NOT NULL COMMENT '预约开始时间',
    `qr_code_token`         VARCHAR(64)  NOT NULL COMMENT '唯一核销凭证',
    `status`                TINYINT      NOT NULL DEFAULT 0 COMMENT '0待到店、1已完成、2已取消、3已过期',
    `cancel_time`           DATETIME     DEFAULT NULL COMMENT '取消时间',
    `cancel_reason`         VARCHAR(200) DEFAULT NULL COMMENT '取消原因',
    `remark`                VARCHAR(200) DEFAULT NULL COMMENT '预约备注',
    `create_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_appointment_no` (`appointment_no`),
    UNIQUE KEY `uk_qr_code_token` (`qr_code_token`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_schedule_id` (`schedule_id`),
    KEY `idx_store_time` (`store_id`, `appointment_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预约表';

DROP TABLE IF EXISTS `verification_record`;
CREATE TABLE `verification_record` (
    `id`                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '核销记录主键',
    `appointment_id`       BIGINT       NOT NULL COMMENT '预约ID，关联 appointment.id',
    `user_id`              BIGINT       NOT NULL COMMENT '用户ID，关联 sys_user.id',
    `user_package_item_id` BIGINT       NOT NULL COMMENT '用户套餐项目明细ID，关联 user_package_item.id',
    `store_id`             BIGINT       NOT NULL COMMENT '核销门店ID，关联 store.id',
    `operator_id`          BIGINT       NOT NULL COMMENT '核销操作人用户ID，关联 sys_user.id',
    `verify_type`          TINYINT      NOT NULL DEFAULT 1 COMMENT '1扫码核销、2手工输入核销码',
    `verify_time`          DATETIME     NOT NULL COMMENT '核销时间',
    `remark`               VARCHAR(200) DEFAULT NULL COMMENT '核销备注',
    `create_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_appointment_id` (`appointment_id`),
    KEY `idx_store_time` (`store_id`, `verify_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '核销记录表';

DROP TABLE IF EXISTS `service_record`;
CREATE TABLE `service_record` (
    `id`                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '消费记录主键',
    `user_id`              BIGINT       NOT NULL COMMENT '用户ID，关联 sys_user.id',
    `appointment_id`       BIGINT       NOT NULL COMMENT '预约ID，关联 appointment.id',
    `user_package_item_id` BIGINT       NOT NULL COMMENT '用户套餐项目明细ID，关联 user_package_item.id',
    `project_id`           BIGINT       NOT NULL COMMENT '项目ID，关联 project.id',
    `project_name`         VARCHAR(100) NOT NULL COMMENT '项目名称快照',
    `store_id`             BIGINT       NOT NULL COMMENT '消费门店ID，关联 store.id',
    `doctor_id`            BIGINT       NOT NULL COMMENT '服务医生ID，关联 doctor.id',
    `consume_count`        INT          NOT NULL DEFAULT 1 COMMENT '本次消费次数',
    `service_time`         DATETIME     NOT NULL COMMENT '服务完成时间',
    `create_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_appointment_id` (`appointment_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_store_time` (`store_id`, `service_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消费记录表';

-- ---------------------------------------------------------------------
-- 七、售后、活动与日志
-- ---------------------------------------------------------------------

DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '工单主键',
    `feedback_no`    VARCHAR(50)  NOT NULL COMMENT '工单编号',
    `user_id`        BIGINT       NOT NULL COMMENT '用户ID，关联 sys_user.id',
    `appointment_id` BIGINT       DEFAULT NULL COMMENT '关联预约ID',
    `order_id`       BIGINT       DEFAULT NULL COMMENT '关联订单ID',
    `type`           TINYINT      NOT NULL DEFAULT 2 COMMENT '1服务评价、2售后工单',
    `content`        VARCHAR(500) NOT NULL COMMENT '反馈内容',
    `rating`         TINYINT      DEFAULT NULL COMMENT '评价星级，1至5',
    `status`         TINYINT      NOT NULL DEFAULT 0 COMMENT '0待处理、1处理中、2已处理、3已关闭',
    `handler_id`     BIGINT       DEFAULT NULL COMMENT '处理人用户ID，关联 sys_user.id',
    `handle_time`    DATETIME     DEFAULT NULL COMMENT '处理时间',
    `reply`          VARCHAR(500) DEFAULT NULL COMMENT '处理意见',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_feedback_no` (`feedback_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status_create` (`status`, `create_time`),
    CONSTRAINT `ck_rating` CHECK (`rating` IS NULL OR `rating` BETWEEN 1 AND 5)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '售后工单表';

DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '活动主键',
    `title`        VARCHAR(100) NOT NULL COMMENT '活动标题',
    `content`      TEXT         DEFAULT NULL COMMENT '活动内容',
    `image`        VARCHAR(255) DEFAULT NULL COMMENT '活动图片地址',
    `store_scope`  TINYINT      NOT NULL DEFAULT 1 COMMENT '适用范围：1全部门店、2指定门店',
    `publisher_id` BIGINT       NOT NULL COMMENT '发布人用户ID，关联 sys_user.id',
    `start_time`   DATETIME     NOT NULL COMMENT '活动开始时间',
    `end_time`     DATETIME     NOT NULL COMMENT '活动结束时间',
    `publish_time` DATETIME     DEFAULT NULL COMMENT '发布时间',
    `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '0草稿、1已发布、2已下架',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status_start` (`status`, `start_time`),
    CONSTRAINT `ck_activity_scope` CHECK (`store_scope` IN (1, 2))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '活动表';

DROP TABLE IF EXISTS `activity_store`;
CREATE TABLE `activity_store` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `activity_id` BIGINT   NOT NULL COMMENT '活动ID，关联 activity.id',
    `store_id`    BIGINT   NOT NULL COMMENT '门店ID，关联 store.id',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_activity_store` (`activity_id`, `store_id`),
    KEY `idx_store_id` (`store_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '活动适用门店表';

DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志主键',
    `user_id`        BIGINT       NOT NULL COMMENT '操作人用户ID，关联 sys_user.id',
    `store_id`       BIGINT       DEFAULT NULL COMMENT '操作所属门店ID，总部操作为空',
    `module`         VARCHAR(50)  NOT NULL COMMENT '业务模块',
    `operation_type` VARCHAR(50)  NOT NULL COMMENT '操作类型',
    `request_method` VARCHAR(10)  DEFAULT NULL COMMENT '请求方式',
    `request_url`    VARCHAR(255) DEFAULT NULL COMMENT '请求地址',
    `request_param`  TEXT         DEFAULT NULL COMMENT '请求参数摘要',
    `ip`             VARCHAR(50)  DEFAULT NULL COMMENT '操作IP',
    `result_status`  TINYINT      NOT NULL DEFAULT 1 COMMENT '1成功、0失败',
    `error_msg`      VARCHAR(500) DEFAULT NULL COMMENT '失败原因',
    `operation_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_store_time` (`store_id`, `operation_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '操作日志表';

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 八、基础数据：角色编码（对应文档 1.4 节）
-- ---------------------------------------------------------------------
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `description`, `status`) VALUES
    (1, 'CUSTOMER',    '普通顾客',     '使用用户端，浏览项目、购买套餐、在线预约', 1),
    (2, 'STORE_ADMIN', '门店管理员',   '管理所属门店的医生、排班、预约、订单与售后', 1),
    (3, 'HEAD_ADMIN',  '总部管理员',   '管理全部门店、项目、套餐、权限与经营数据', 1),
    (4, 'DOCTOR',      '医生',         '查看本人排班、预约安排与服务记录', 1),
    (5, 'STAFF',       '前台工作人员', '负责到店接待、预约查询与二维码核销', 1);

-- 首个总部管理员账号需由后端注册接口或初始化程序写入，
-- 密码必须为 BCrypt 加密结果，不要在脚本中保存明文密码。
