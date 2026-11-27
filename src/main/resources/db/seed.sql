-- =====================================================================
-- 演示数据（可重复执行）
-- 统一口令：123456（BCrypt 加密后存入，仅用于本地演示）
-- 覆盖：门店 2 / 分类 4 / 项目 8 / 医生 4 / 排班 24 / 套餐 3 / 用户 3
-- =====================================================================
USE `beauty_appointment`;
SET NAMES utf8mb4;

-- 先清掉本脚本写入的演示数据，保证可重复执行
DELETE FROM `doctor_schedule`  WHERE `doctor_id` BETWEEN 1 AND 4;
DELETE FROM `package_project`  WHERE `package_id` BETWEEN 1 AND 3;
DELETE FROM `doctor`           WHERE `id` BETWEEN 1 AND 4;
DELETE FROM `project`          WHERE `id` BETWEEN 1 AND 8;
DELETE FROM `project_category` WHERE `id` BETWEEN 1 AND 4;
DELETE FROM `package_info`     WHERE `id` BETWEEN 1 AND 3;
DELETE FROM `sys_user`         WHERE `id` BETWEEN 1 AND 3;
DELETE FROM `store`            WHERE `id` BETWEEN 1 AND 2;

-- ---------------------------- 门店 ----------------------------
INSERT INTO `store` (`id`, `store_name`, `address`, `phone`, `business_hours`, `status`) VALUES
(1, '厦门思明旗舰店', '厦门市思明区湖滨南路 88 号 3 层', '0592-8810001', '09:00-21:00', 1),
(2, '厦门湖里店',     '厦门市湖里区仙岳路 1288 号 2 层', '0592-8810002', '10:00-20:00', 1);

-- ---------------------------- 用户 ----------------------------
-- 口令统一为 123456
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `phone`, `role`, `store_id`, `status`) VALUES
(1, 'customer01', '$2a$10$RwDWjqaAumRvXlZaseQmGuj.G6A3ER/NaYMQPAMexV6ufGGMdPuri', '林小雨', '13850001111', 'CUSTOMER',    NULL, 1),
(2, 'store01',    '$2a$10$RwDWjqaAumRvXlZaseQmGuj.G6A3ER/NaYMQPAMexV6ufGGMdPuri', '郑店长', '13850002222', 'STORE_ADMIN', 1,    1),
(3, 'admin',      '$2a$10$RwDWjqaAumRvXlZaseQmGuj.G6A3ER/NaYMQPAMexV6ufGGMdPuri', '总部管理员', '13850003333', 'HEAD_ADMIN', NULL, 1);

-- ---------------------------- 项目分类 ----------------------------
INSERT INTO `project_category` (`id`, `category_name`, `sort`, `status`) VALUES
(1, '面部护理', 1, 1),
(2, '光电美肤', 2, 1),
(3, '注射微整', 3, 1),
(4, '身体塑形', 4, 1);

-- ---------------------------- 项目 ----------------------------
INSERT INTO `project` (`id`, `category_id`, `project_name`, `description`, `price`, `duration`, `status`) VALUES
(1, 1, '深层清洁护理', '深层清洁毛孔，改善出油与黑头，适合油性与混合性肌肤。', 298.00,  60, 1),
(2, 1, '小气泡净肤',   '负压吸除角质与污垢，配合精华导入，即时提亮。',       398.00,  45, 1),
(3, 2, '光子嫩肤',     '强脉冲光改善肤色不均、红血丝与浅表色斑。',           1280.00, 40, 1),
(4, 2, '热玛吉全脸',   '射频能量刺激胶原新生，紧致提拉面部轮廓。',           6800.00, 90, 1),
(5, 3, '肉毒素除皱',   '针对鱼尾纹、抬头纹等动态纹，注射后 3 至 7 天见效。', 1980.00, 30, 1),
(6, 3, '玻尿酸填充',   '改善泪沟、法令纹，塑造面部立体感。',                 3200.00, 40, 1),
(7, 4, '燃脂塑形',     '射频配合手法按摩，改善局部脂肪堆积。',               1580.00, 60, 1),
(8, 4, '肩颈舒缓',     '缓解肩颈酸痛与僵硬，适合久坐人群。',                 268.00,  45, 1);

-- ---------------------------- 医生 ----------------------------
INSERT INTO `doctor` (`id`, `store_id`, `doctor_name`, `title`, `introduction`, `phone`, `status`) VALUES
(1, 1, '张雅琴', '主任医师',   '皮肤科临床工作 15 年，擅长光电联合治疗。', '13900001001', 1),
(2, 1, '李明轩', '副主任医师', '专注注射微整与面部年轻化方案设计。',       '13900001002', 1),
(3, 2, '王思琪', '主治医师',   '擅长敏感肌修复与面部护理项目。',           '13900001003', 1),
(4, 2, '陈志远', '副主任医师', '身体塑形与抗衰项目经验丰富。',             '13900001004', 1);

-- ---------------------------- 排班（今天起 3 天，每天 2 个时段） ----------------------------
INSERT INTO `doctor_schedule`
    (`doctor_id`, `store_id`, `schedule_date`, `start_time`, `end_time`, `max_appointments`, `status`)
SELECT d.`id`, d.`store_id`, DATE_ADD(CURDATE(), INTERVAL n.n DAY), t.start_time, t.end_time, t.max_app, 1
FROM `doctor` d
JOIN (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2) n
JOIN (
    SELECT CAST('10:00:00' AS TIME) AS start_time, CAST('11:00:00' AS TIME) AS end_time, 2 AS max_app
    UNION ALL
    SELECT CAST('14:00:00' AS TIME), CAST('15:00:00' AS TIME), 3
) t
WHERE d.`id` BETWEEN 1 AND 4;

-- ---------------------------- 套餐 ----------------------------
INSERT INTO `package_info` (`id`, `package_name`, `description`, `price`, `validity_days`, `status`) VALUES
(1, '轻医美焕肤套餐', '含 3 次深层清洁、3 次小气泡净肤、1 次光子嫩肤，适合初次尝试医美的人群。', 1999.00, 90, 1),
(2, '抗衰紧致套餐',   '含 2 次光子嫩肤、1 次热玛吉全脸、1 次肉毒素除皱，主打面部抗衰。',       8888.00, 90, 1),
(3, '局部塑形套餐',   '含 2 次燃脂塑形、4 次肩颈舒缓，适合久坐与局部塑形需求。',             3888.00, 90, 1);

INSERT INTO `package_project` (`package_id`, `project_id`, `quantity`) VALUES
(1, 1, 3), (1, 2, 3), (1, 3, 1),
(2, 3, 2), (2, 4, 1), (2, 5, 1),
(3, 7, 2), (3, 8, 4);

SELECT '演示数据已导入' AS result,
       (SELECT COUNT(*) FROM `store`)            AS 门店,
       (SELECT COUNT(*) FROM `sys_user`)         AS 用户,
       (SELECT COUNT(*) FROM `project_category`) AS 分类,
       (SELECT COUNT(*) FROM `project`)          AS 项目,
       (SELECT COUNT(*) FROM `doctor`)           AS 医生,
       (SELECT COUNT(*) FROM `doctor_schedule`)  AS 排班,
       (SELECT COUNT(*) FROM `package_info`)     AS 套餐,
       (SELECT COUNT(*) FROM `package_project`)  AS 套餐项目;
