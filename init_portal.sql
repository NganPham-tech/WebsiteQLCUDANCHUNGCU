DROP DATABASE IF EXISTS ApartmentPortal;
CREATE DATABASE ApartmentPortal;
USE ApartmentPortal;

-- 1. Bảng Tài khoản (Hệ thống định danh)
CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL, -- Thường dùng SĐT
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'RESIDENT') DEFAULT 'RESIDENT',
    status TINYINT DEFAULT 1, -- 1: Active, 0: Locked
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Bảng Căn hộ
CREATE TABLE apartments (
    apartment_id INT PRIMARY KEY AUTO_INCREMENT,
    room_number VARCHAR(10) UNIQUE NOT NULL,
    floor INT NOT NULL,
    area DECIMAL(5,2), -- Diện tích
    status ENUM('EMPTY', 'OCCUPIED') DEFAULT 'EMPTY'
);

-- 3. Bảng Cư dân (Bảng trọng tâm)
CREATE TABLE residents (
    resident_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE, 
    apartment_id INT,
    full_name VARCHAR(100) NOT NULL,
    identity_card VARCHAR(20) UNIQUE NOT NULL, -- CCCD 12 số
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    is_owner BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (apartment_id) REFERENCES apartments(apartment_id) ON DELETE SET NULL
);

-- 4. Bảng Hóa đơn (Phục vụ Test logic BE)
CREATE TABLE invoices (
    invoice_id INT PRIMARY KEY AUTO_INCREMENT,
    resident_id INT,
    type ENUM('ELECTRICITY', 'WATER', 'SERVICE', 'PARKING') NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    billing_month INT NOT NULL,
    billing_year INT NOT NULL,
    status ENUM('UNPAID', 'PAID') DEFAULT 'UNPAID',
    payment_date DATETIME NULL,
    FOREIGN KEY (resident_id) REFERENCES residents(resident_id) ON DELETE CASCADE
);

-- 5. Bảng Phản ánh (Dùng để test luồng trạng thái)
CREATE TABLE feedbacks (
    feedback_id INT PRIMARY KEY AUTO_INCREMENT,
    resident_id INT,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(50) NOT NULL,
    status ENUM('PENDING', 'PROCESSING', 'DONE') DEFAULT 'PENDING',
    image_url VARCHAR(255),
    is_anonymous BOOLEAN DEFAULT FALSE,
    rating INT DEFAULT NULL,
    rating_comment TEXT DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (resident_id) REFERENCES residents(resident_id) ON DELETE CASCADE
);

-- 6. Bảng Trao đổi trên phản ánh (Chat)
CREATE TABLE feedback_messages (
    message_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    feedback_id INT NOT NULL,
    sender_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (feedback_id) REFERENCES feedbacks(feedback_id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(user_id) ON DELETE CASCADE
);



-- 6. Bảng Thông báo
CREATE TABLE announcements (
    announcement_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 7. Bảng Yêu cầu đăng ký (Chờ Admin duyệt)
-- Dữ liệu từ Form đăng ký sẽ vào đây trước
CREATE TABLE registration_requests (
    request_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    identity_card VARCHAR(20) NOT NULL,
    room_number VARCHAR(10) NOT NULL,
    password VARCHAR(255) NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Thêm các căn hộ mẫu
INSERT INTO apartments (room_number, floor, area, status) VALUES 
('A-01-01', 1, 65.5, 'EMPTY'),
('A-01-02', 1, 65.5, 'EMPTY'), 
('A-02-01', 2, 70.0, 'EMPTY'),
('A-02-02', 2, 70.0, 'EMPTY'),
('B-01-01', 1, 55.0, 'EMPTY'),
('B-01-02', 1, 55.0, 'EMPTY'),
('C-20-1', 20, 120.0, 'EMPTY'),
('C-20-2', 20, 120.0, 'EMPTY');

-- Kiểm tra lại danh sách
SELECT * FROM apartments;

-- Nhật ký hệ thống (Audit) — Admin thao tác
-- Nếu dùng Hibernate ddl-auto=update, bảng có thể được tạo tự động từ entity.
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_name VARCHAR(255) NOT NULL,
    action VARCHAR(100) NOT NULL,
    description TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
