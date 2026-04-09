CREATE DATABASE IF NOT EXISTS welfare_shopping DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE welfare_shopping;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role INT DEFAULT 0 COMMENT '0-普通用户 1-管理员',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT DEFAULT 0,
    description TEXT,
    status INT DEFAULT 1 COMMENT '0-下架 1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type INT NOT NULL COMMENT '1-立减券 2-满减券',
    amount DECIMAL(10, 2) NOT NULL,
    threshold DECIMAL(10, 2) DEFAULT 0 COMMENT '满减门槛，立减券为0',
    status INT DEFAULT 0 COMMENT '0-未使用 1-已使用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    quantity INT NOT NULL,
    original_price DECIMAL(10, 2) NOT NULL,
    coupon_id BIGINT NULL,
    discount_amount DECIMAL(10, 2) DEFAULT 0,
    final_price DECIMAL(10, 2) NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO users (name, phone, password, role) VALUES 
('系统管理员', '13800000000', 'Admin@123', 1);

INSERT INTO products (name, price, stock, description, status) VALUES 
('员工福利礼盒A', 299.00, 100, '精选优质商品组合，包含坚果、茶叶、巧克力等', 1),
('员工福利礼盒B', 199.00, 150, '经济实惠型礼盒，适合日常福利发放', 1),
('高端商务礼盒', 599.00, 50, '高端商务礼品，适合重要客户赠送', 1),
('健康养生礼盒', 399.00, 80, '包含养生保健品，适合中老年员工', 1),
('数码配件套装', 159.00, 200, '实用数码配件，适合年轻员工', 1);
