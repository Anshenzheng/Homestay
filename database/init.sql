-- 民宿预订管理系统数据库初始化脚本
-- 数据库: homestay_db

-- 创建数据库
CREATE DATABASE IF NOT EXISTS homestay_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE homestay_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    role ENUM('USER', 'HOST') NOT NULL DEFAULT 'USER',
    avatar VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    status TINYINT DEFAULT 1 COMMENT '1: 正常, 0: 禁用'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 房型表
CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    host_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    original_price DECIMAL(10, 2),
    max_guests INT NOT NULL DEFAULT 2,
    bed_count INT NOT NULL DEFAULT 1,
    bathroom_count INT NOT NULL DEFAULT 1,
    area INT COMMENT '面积（平方米）',
    floor VARCHAR(50),
    address VARCHAR(500) NOT NULL,
    city VARCHAR(100) NOT NULL,
    amenities TEXT COMMENT '设施列表，JSON格式',
    images TEXT COMMENT '图片URL列表，JSON格式',
    main_image VARCHAR(500) COMMENT '主图URL',
    check_in_time TIME DEFAULT '14:00:00',
    check_out_time TIME DEFAULT '12:00:00',
    cancellation_policy TEXT,
    status ENUM('ACTIVE', 'INACTIVE', 'SOLD_OUT') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (host_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 房态日历表
CREATE TABLE IF NOT EXISTS room_calendar (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    date DATE NOT NULL,
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    available BOOLEAN DEFAULT TRUE,
    booked BOOLEAN DEFAULT FALSE,
    order_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_room_date (room_id, date),
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    host_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    guest_count INT NOT NULL DEFAULT 2,
    nights INT NOT NULL DEFAULT 1,
    total_price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    daily_price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    guest_name VARCHAR(100) NOT NULL,
    guest_phone VARCHAR(20) NOT NULL,
    special_requests TEXT,
    status ENUM('PENDING', 'CONFIRMED', 'CHECKED_IN', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    cancel_reason TEXT,
    cancelled_by ENUM('USER', 'HOST'),
    cancelled_at TIMESTAMP NULL,
    confirmed_at TIMESTAMP NULL,
    checked_in_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (host_id) REFERENCES users(id),
    FOREIGN KEY (room_id) REFERENCES rooms(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单明细表
CREATE TABLE IF NOT EXISTS order_details (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    date DATE NOT NULL,
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    UNIQUE KEY unique_order_date (order_id, date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏表
CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_room (user_id, room_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评论表
CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    rating INT NOT NULL DEFAULT 5 COMMENT '1-5星',
    content TEXT,
    images TEXT COMMENT '图片URL列表，JSON格式',
    reply TEXT,
    replied_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    status TINYINT DEFAULT 1 COMMENT '1: 显示, 0: 隐藏',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (room_id) REFERENCES rooms(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建索引
CREATE INDEX idx_rooms_host ON rooms(host_id);
CREATE INDEX idx_rooms_city ON rooms(city);
CREATE INDEX idx_rooms_status ON rooms(status);
CREATE INDEX idx_calendar_room ON room_calendar(room_id);
CREATE INDEX idx_calendar_date ON room_calendar(date);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_host ON orders(host_id);
CREATE INDEX idx_orders_room ON orders(room_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_checkin ON orders(check_in_date);
CREATE INDEX idx_reviews_room ON reviews(room_id);

-- 插入测试数据
-- 插入两个测试用户（密码都是 123456，使用 BCrypt 加密）
INSERT INTO users (username, password, real_name, phone, email, role) VALUES
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张三', '13800138001', 'zhangsan@example.com', 'USER'),
('host1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李四', '13800138002', 'lisi@example.com', 'HOST'),
('host2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '王五', '13800138003', 'wangwu@example.com', 'HOST');

-- 插入测试房型
INSERT INTO rooms (host_id, name, description, price, original_price, max_guests, bed_count, bathroom_count, area, floor, address, city, amenities, images, main_image, status) VALUES
(2, '温馨阳光大床房', '位于市中心的温馨民宿，阳光充足，设施齐全。步行5分钟可达地铁站，周边有多个知名景点和美食街。房间朝南，采光极佳，让您在旅途中感受到家的温暖。', 399.00, 499.00, 2, 1, 1, 35, '3层', '北京市朝阳区建国路88号', '北京', '["WiFi", "空调", "独立卫浴", "热水", "电视", "洗衣机", "冰箱", "吹风机"]', '["https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cozy%20sunny%20bedroom%20with%20warm%20lighting%20and%20wooden%20furniture&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20bathroom%20with%20shower%20and%20warm%20tiles&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=living%20room%20with%20cozy%20sofa%20and%20natural%20light&image_size=square_hd"]', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cozy%20sunny%20bedroom%20with%20warm%20lighting%20and%20wooden%20furniture&image_size=square_hd', 'ACTIVE'),
(2, '舒适双床房', '简约舒适的双床房，适合家庭出行或朋友结伴。房间干净整洁，配备齐全的生活设施，让您的旅途更加便捷舒适。', 299.00, 399.00, 4, 2, 1, 45, '2层', '北京市朝阳区建国路88号', '北京', '["WiFi", "空调", "独立卫浴", "热水", "电视", "吹风机", "免费洗漱用品"]', '["https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=comfortable%20twin%20room%20with%20two%20beds%20warm%20colors&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=clean%20bathroom%20modern%20fixtures&image_size=square_hd"]', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=comfortable%20twin%20room%20with%20two%20beds%20warm%20colors&image_size=square_hd', 'ACTIVE'),
(3, '豪华海景套房', '面朝大海，春暖花开。这套豪华海景套房拥有独立阳台，可欣赏到美丽的海景。装修精致典雅，是情侣度假或蜜月旅行的理想选择。', 899.00, 1299.00, 2, 1, 2, 80, '15层', '三亚市海棠区龙海路168号', '三亚', '["WiFi", "中央空调", "独立阳台", "海景", "浴缸", "迷你吧", "保险柜", "熨衣设备", "24小时热水"]', '["https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=luxury%20sea%20view%20suite%20with%20balcony%20ocean%20view&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=elegant%20bedroom%20with%20king%20bed%20luxury&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=bathroom%20with%20bathtub%20and%20sea%20view&image_size=square_hd"]', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=luxury%20sea%20view%20suite%20with%20balcony%20ocean%20view&image_size=square_hd', 'ACTIVE'),
(3, '花园家庭房', '坐落在私家花园旁的温馨家庭房，适合带孩子出行的家庭。房间宽敞明亮，配备儿童友好设施，让全家都能享受舒适的假期。', 599.00, 799.00, 4, 2, 1, 60, '1层', '三亚市海棠区龙海路168号', '三亚', '["WiFi", "空调", "独立卫浴", "热水", "电视", "洗衣机", "花园景观", "儿童设施", "免费停车"]', '["https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cozy%20family%20room%20with%20garden%20view%20warm%20colors&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=bright%20living%20area%20with%20garden%20view&image_size=square_hd"]', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cozy%20family%20room%20with%20garden%20view%20warm%20colors&image_size=square_hd', 'ACTIVE');
