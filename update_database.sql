DROP DATABASE IF EXISTS ApartmentPortal;
CREATE DATABASE ApartmentPortal;
USE ApartmentPortal;

-- 1. Bảng Tài khoản (Hệ thống định danh)
CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL, -- Thường dùng SĐT
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'RESIDENT') DEFAULT 'RESIDENT',
    status INT DEFAULT 1, -- Khớp với kiểu INT của teammate
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Bảng Căn hộ
CREATE TABLE apartments (
    apartment_id INT PRIMARY KEY AUTO_INCREMENT,
    room_number VARCHAR(255) NOT NULL,
    floor INT NOT NULL,
    area DECIMAL(5,2), -- Diện tích
    status VARCHAR(255) NOT NULL DEFAULT 'EMPTY'
);

-- 3. Bảng Cư dân (Bảng trọng tâm)
CREATE TABLE residents (
    resident_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE, 
    apartment_id INT,
    full_name VARCHAR(100) NOT NULL,
    identity_card VARCHAR(255) NOT NULL UNIQUE, -- CCCD 12 số
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    is_owner BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (apartment_id) REFERENCES apartments(apartment_id) ON DELETE SET NULL
);

-- 4. Bảng Hóa đơn (Phục vụ Test logic BE)
CREATE TABLE invoices (
    invoice_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    resident_id INT,
    apartment_id BIGINT DEFAULT NULL,
    type ENUM('ELECTRICITY', 'WATER', 'SERVICE', 'PARKING') NOT NULL,
    amount DECIMAL(38, 2) NOT NULL,
    electricity_old INT DEFAULT NULL,
    electricity_new INT DEFAULT NULL,
    electricity_price DECIMAL(38,2) DEFAULT NULL,
    water_old INT DEFAULT NULL,
    water_new INT DEFAULT NULL,
    water_price DECIMAL(38,2) DEFAULT NULL,
    service_fee DECIMAL(38,2) DEFAULT NULL,
    billing_month INT NOT NULL,
    billing_year INT NOT NULL,
    status ENUM('UNPAID', 'PAID') DEFAULT 'UNPAID',
    payment_date DATETIME NULL,
    created_at DATETIME(6) DEFAULT NULL,
    FOREIGN KEY (resident_id) REFERENCES residents(resident_id) ON DELETE CASCADE
);

-- 5. Bảng Phản ánh (Dùng để test luồng trạng thái)
CREATE TABLE feedbacks (
    feedback_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category ENUM('ELECTRICITY','OTHER','SANITATION','WATER') NOT NULL,
    resident_id INT,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    status ENUM('DONE','PENDING','PROCESSING') DEFAULT 'PENDING',
    created_at DATETIME(6) DEFAULT NULL,
    FOREIGN KEY (resident_id) REFERENCES residents(resident_id) ON DELETE CASCADE
);

-- 6. Bảng Thông báo
CREATE TABLE announcements (
    announcement_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME(6) DEFAULT NULL
);

-- 7. Bảng Yêu cầu đăng ký (Chờ Admin duyệt)
-- Dữ liệu từ Form đăng ký sẽ vào đây trước
CREATE TABLE registration_requests (
    request_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    identity_card VARCHAR(20) NOT NULL,
    room_number VARCHAR(10) NOT NULL,
    password VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME(6) DEFAULT NULL
);

-- Thêm các căn hộ mẫu cho Tòa A (Tầng 1 và 2)
INSERT INTO apartments (room_number, floor, area, status) VALUES 
('A-01-01', 1, 65.5, 'EMPTY'),
('A-01-02', 1, 65.5, 'EMPTY'), 
('A-02-01', 2, 70.0, 'EMPTY'),
('A-02-02', 2, 70.0, 'EMPTY');

-- Thêm các căn hộ mẫu cho Tòa B (Tầng 1)
INSERT INTO apartments (room_number, floor, area, status) VALUES 
('B-01-01', 1, 55.0, 'EMPTY'),
('B-01-02', 1, 55.0, 'EMPTY');

-- Thêm căn hộ mẫu cho Tòa C (Tầng 20) - Theo ảnh của bạn
INSERT INTO apartments (room_number, floor, area, status) VALUES 
('C-20-1', 20, 120.0, 'EMPTY'),
('C-20-2', 20, 120.0, 'EMPTY'); 

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_name VARCHAR(100) NOT NULL,     
    action_type VARCHAR(50) NOT NULL,      
    description TEXT NOT NULL,             
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP 
);
