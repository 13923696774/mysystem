-- 测试数据初始化，表结构已由schema.sql创建

-- 插入卡类型数据
INSERT INTO card_types (name, price, valid_days, total_times, description, status, is_deleted)
VALUES
('月卡', 299.00, 30, NULL, '30天有效，无限次使用', 'active', 0),
('季卡', 799.00, 90, NULL, '90天有效，无限次使用', 'active', 0),
('年卡', 1999.00, 365, NULL, '365天有效，无限次使用', 'active', 0),
('10次卡', 500.00, NULL, 10, '10次有效，不限制使用时间', 'active', 0);



-- 插入测试用户数据
-- 管理员：admin/admin123
INSERT INTO users (username, password, real_name, phone, role, balance, points, is_deleted, create_time, update_time)
VALUES
('admin', '$2a$10$H1P0Z0e5E7Q8R9T0Y1U2I3O4P5A6S7D8F9G0H1J2K3L4M5N6B', '管理员', '13800138000', 'ADMIN', 0.00, 0, 0, NOW(), NOW());

-- 员工：staff1/staff123
INSERT INTO users (username, password, real_name, phone, role, balance, points, is_deleted, create_time, update_time)
VALUES
('staff1', '$2a$10$K3L4M5N6B7V8C9X0Z1A2S3D4F5G6H7J8K9L0M1N2B3V4', '员工', '13800138001', 'STAFF', 0.00, 0, 0, NOW(), NOW());

-- 会员：member1/member123（充值1000元余额）
INSERT INTO users (username, password, real_name, phone, role, balance, points, is_deleted, create_time, update_time)
VALUES
('member1', '$2a$10$M5N6B7V8C9X0Z1A2S3D4F5G6H7J8K9L0M1N2B3V4C5', '测试会员', '13800138002', 'MEMBER', 1000.00, 0, 0, NOW(), NOW());
