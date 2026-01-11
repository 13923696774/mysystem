-- 健身管理系统数据库表结构

-- 先删除并重新创建整个数据库
DROP DATABASE IF EXISTS gym_management;
CREATE DATABASE gym_management;
USE gym_management;

-- 创建用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'MEMBER' COMMENT '角色(ADMIN, STAFF, MEMBER)',
    balance DECIMAL(10, 2) DEFAULT 0.00 COMMENT '余额',
    points INT DEFAULT 0 COMMENT '积分',
    avatar VARCHAR(255) COMMENT '头像地址',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '软删除标记(0:未删除,1:已删除)'
) COMMENT='用户表';

-- 创建课程表
CREATE TABLE courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '课程ID',
    name VARCHAR(100) NOT NULL COMMENT '课程名称',
    description TEXT COMMENT '课程描述',
    teacher VARCHAR(50) NOT NULL COMMENT '教练',
    duration INT NOT NULL COMMENT '课程时长(分钟)',
    price DECIMAL(10, 2) NOT NULL COMMENT '课程价格',
    room VARCHAR(50) COMMENT '教室',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态(active:正常,disabled:禁用)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='课程表';

-- 创建教练表
CREATE TABLE coaches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '教练ID',
    name VARCHAR(50) NOT NULL COMMENT '教练姓名',
    phone VARCHAR(20) COMMENT '手机号',
    specialty VARCHAR(100) COMMENT '专业领域',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态(active:在职,inactive:离职)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='教练表';

-- 创建排班表
CREATE TABLE schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '排班ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    coach_id BIGINT NOT NULL COMMENT '教练ID',
    start_time TIMESTAMP NOT NULL COMMENT '开始时间',
    end_time TIMESTAMP NOT NULL COMMENT '结束时间',
    max_capacity INT NOT NULL COMMENT '最大容量',
    booked_count INT DEFAULT 0 COMMENT '已预约人数',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态(active:正常,cancelled:已取消)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (course_id) REFERENCES courses(id),
    FOREIGN KEY (coach_id) REFERENCES coaches(id)
) COMMENT='排班表';

-- 创建会员卡类型表
CREATE TABLE card_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '卡类型ID',
    name VARCHAR(50) NOT NULL COMMENT '卡类型名称',
    price DECIMAL(10, 2) NOT NULL COMMENT '价格',
    valid_days INT COMMENT '有效期(天)',
    total_times INT COMMENT '总次数',
    description TEXT COMMENT '描述',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态(active:正常,disabled:禁用)',
    is_deleted TINYINT DEFAULT 0 COMMENT '软删除标记(0:未删除,1:已删除)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='会员卡类型表';

-- 创建会员卡表
CREATE TABLE member_cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会员卡ID',
    member_id BIGINT NOT NULL COMMENT '用户ID',
    card_type_id BIGINT NOT NULL COMMENT '卡类型ID',
    card_no VARCHAR(50) NOT NULL UNIQUE COMMENT '卡号',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE NOT NULL COMMENT '结束日期',
    remaining_times INT COMMENT '剩余次数',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态(active:正常,expired:过期,cancelled:已取消)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (member_id) REFERENCES users(id),
    FOREIGN KEY (card_type_id) REFERENCES card_types(id)
) COMMENT='会员卡表';

-- 创建预约表
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    schedule_id BIGINT NOT NULL COMMENT '排班ID',
    card_used_id BIGINT COMMENT '使用的卡ID',
    status VARCHAR(20) DEFAULT 'booked' COMMENT '状态(booked:已预约,checked_in:已签到,canceled:已取消,no_show:未到场)',
    book_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    checkin_time TIMESTAMP COMMENT '签到时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (member_id) REFERENCES users(id),
    FOREIGN KEY (schedule_id) REFERENCES schedules(id),
    FOREIGN KEY (card_used_id) REFERENCES member_cards(id)
) COMMENT='预约表';

-- 添加唯一索引防止重复预约
ALTER TABLE bookings 
ADD UNIQUE INDEX uk_member_schedule (member_id, schedule_id, status);

-- 添加常用查询字段的索引
CREATE INDEX idx_booking_status ON bookings(status);
CREATE INDEX idx_booking_member ON bookings(member_id);
CREATE INDEX idx_booking_schedule ON bookings(schedule_id);

-- 插入管理员用户 (密码为明文'123456'的BCrypt加密结果)
INSERT IGNORE INTO users (username, password, real_name, phone, role, balance, points, create_time, update_time) VALUES
('admin', '$2a$10$8B9b6H5e4D3c2B1a0A9Z8Y7X6W5V4U3T2S1R0Q9P8', '系统管理员', '13800138000', 'ADMIN', 0.00, 0, NOW(), NOW());

-- 插入测试数据
-- 插入员工用户
INSERT IGNORE INTO users (username, password, real_name, phone, role, balance, points, create_time, update_time) VALUES
('staff1', '$2a$10$8B9b6H5e4D3c2B1a0A9Z8Y7X6W5V4U3T2S1R0Q9P8', '员工张三', '13800138001', 'STAFF', 0.00, 0, NOW(), NOW()),
('staff2', '$2a$10$8B9b6H5e4D3c2B1a0A9Z8Y7X6W5V4U3T2S1R0Q9P8', '员工李四', '13800138002', 'STAFF', 0.00, 0, NOW(), NOW());

-- 插入会员用户
INSERT IGNORE INTO users (username, password, real_name, phone, role, balance, points, create_time, update_time) VALUES
('member1', '$2a$10$8B9b6H5e4D3c2B1a0A9Z8Y7X6W5V4U3T2S1R0Q9P8', '会员王五', '13800138003', 'MEMBER', 1000.00, 100, NOW(), NOW()),
('member2', '$2a$10$8B9b6H5e4D3c2B1a0A9Z8Y7X6W5V4U3T2S1R0Q9P8', '会员赵六', '13800138004', 'MEMBER', 500.00, 50, NOW(), NOW()),
('member3', '$2a$10$8B9b6H5e4D3c2B1a0A9Z8Y7X6W5V4U3T2S1R0Q9P8', '会员孙七', '13800138005', 'MEMBER', 2000.00, 200, NOW(), NOW());

-- 插入课程数据
INSERT IGNORE INTO courses (name, description, teacher, duration, price, room, status, create_time, update_time) VALUES
('动感单车', '高强度有氧运动，提高心肺功能', '张教练', 60, 80.00, 'A-01', 'active', NOW(), NOW()),
('瑜伽课程', '放松身心，增强柔韧性', '李教练', 90, 120.00, 'B-02', 'active', NOW(), NOW()),
('力量训练', '增强肌肉力量，塑造体型', '王教练', 75, 100.00, 'C-03', 'active', NOW(), NOW()),
('普拉提', '核心训练，改善姿态', '赵教练', 60, 90.00, 'B-01', 'active', NOW(), NOW()),
('有氧操', '欢乐有氧，燃烧脂肪', '周教练', 60, 70.00, 'A-02', 'active', NOW(), NOW());

-- 插入今日预约数据
INSERT IGNORE INTO bookings (member_id, schedule_id, status, book_time, create_time, update_time) VALUES
(3, 1, 'booked', NOW(), NOW(), NOW()),
(4, 2, 'booked', NOW(), NOW(), NOW()),
(5, 3, 'booked', NOW(), NOW(), NOW()),
(3, 4, 'booked', NOW(), NOW(), NOW()),
(4, 5, 'booked', NOW(), NOW(), NOW());

-- 创建会员卡类型表
CREATE TABLE card_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '卡类型ID',
    name VARCHAR(50) NOT NULL COMMENT '卡类型名称',
    price DECIMAL(10, 2) NOT NULL COMMENT '价格',
    valid_days INT COMMENT '有效期(天)',
    total_times INT COMMENT '总次数',
    description TEXT COMMENT '描述',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态(active:正常,disabled:禁用)',
    is_deleted TINYINT DEFAULT 0 COMMENT '软删除标记(0:未删除,1:已删除)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='会员卡类型表';

-- 创建会员卡表
CREATE TABLE member_cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会员卡ID',
    member_id BIGINT NOT NULL COMMENT '用户ID',
    card_type_id BIGINT NOT NULL COMMENT '卡类型ID',
    card_no VARCHAR(50) NOT NULL UNIQUE COMMENT '卡号',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE NOT NULL COMMENT '结束日期',
    remaining_times INT COMMENT '剩余次数',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态(active:正常,expired:过期,cancelled:已取消)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (member_id) REFERENCES users(id),
    FOREIGN KEY (card_type_id) REFERENCES card_types(id)
) COMMENT='会员卡表';

-- 创建交易记录表
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '交易ID',
    member_id BIGINT NOT NULL COMMENT '用户ID',
    type VARCHAR(20) NOT NULL COMMENT '交易类型(CONSUME:消费,RECHARGE:充值,REFUND:退款)',
    amount DECIMAL(10, 2) NOT NULL COMMENT '金额',
    payment_method VARCHAR(20) COMMENT '支付方式(balance:余额,alipay:支付宝,wechat:微信)',
    description TEXT COMMENT '交易描述',
    status VARCHAR(20) DEFAULT 'SUCCESS' COMMENT '交易状态(SUCCESS:成功,FAILED:失败,PENDING:处理中)',
    order_no VARCHAR(50) COMMENT '订单号',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (member_id) REFERENCES users(id)
) COMMENT='交易记录表';

-- 创建操作日志表
CREATE TABLE operation_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型',
    description TEXT COMMENT '操作描述',
    operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    FOREIGN KEY (operator_id) REFERENCES users(id)
) COMMENT='操作日志表';

-- 插入会员卡类型数据
INSERT IGNORE INTO card_types (name, price, valid_days, total_times, description, status, create_time, update_time) VALUES
('日卡', 50.00, 1, NULL, '日卡，有效期1天', 'active', NOW(), NOW()),
('月卡', 300.00, 30, NULL, '月卡，有效期30天', 'active', NOW(), NOW()),
('年卡', 2800.00, 365, NULL, '年卡，有效期365天', 'active', NOW(), NOW()),
('次卡', 500.00, NULL, 10, '次卡，共10次使用次数', 'active', NOW(), NOW());