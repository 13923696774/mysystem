-- 健身管理系统数据库表结构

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

-- 创建预约表
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    booking_date DATE NOT NULL COMMENT '预约日期',
    status VARCHAR(20) DEFAULT 'booked' COMMENT '状态(booked:已预约,cancelled:已取消,completed:已完成)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id)
) COMMENT='预约表';

-- 表结构定义完成，测试数据将由data.sql加载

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
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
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

-- 会员卡类型表结构定义完成