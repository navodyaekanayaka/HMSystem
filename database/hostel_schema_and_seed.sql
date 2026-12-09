DROP DATABASE IF EXISTS hostel_management_db;
CREATE DATABASE hostel_management_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hostel_management_db;

-- 1. USERS TABLE (Warden, Student, Maintenance Staff)
CREATE TABLE users (
    user_id VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('WARDEN', 'STUDENT', 'STAFF')),
    phone VARCHAR(15) NOT NULL,
    reg_no VARCHAR(25) UNIQUE,
    faculty VARCHAR(100),
    intake_period VARCHAR(30),
    trade_skill VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 2. ROOMS TABLE (2-Bed and 4-Bed Shared Rooms)
CREATE TABLE rooms (
    room_no VARCHAR(15) PRIMARY KEY,
    block_name VARCHAR(30) NOT NULL,
    shared_tier VARCHAR(20) NOT NULL CHECK (shared_tier IN ('TWO_BED', 'FOUR_BED')),
    total_beds INT NOT NULL CHECK (total_beds IN (2, 4)),
    occupied_beds INT NOT NULL DEFAULT 0 CHECK (occupied_beds >= 0),
    base_monthly_fee DECIMAL(10, 2) NOT NULL CHECK (base_monthly_fee > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE', 'FULL')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 3. ALLOCATIONS TABLE (Bed-Level Tracking)
CREATE TABLE allocations (
    allocation_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    room_no VARCHAR(15) NOT NULL,
    bed_number VARCHAR(10) NOT NULL,
    check_in_date DATE NOT NULL,
    expected_checkout DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'VACATED')),
    FOREIGN KEY (student_id) REFERENCES users(user_id),
    FOREIGN KEY (room_no) REFERENCES rooms(room_no)
);

-- 4. PAYMENTS TABLE (Multi-Faculty Monthly Welfare Fees)
CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    billing_month VARCHAR(20) NOT NULL,
    amount_due DECIMAL(10, 2) NOT NULL CHECK (amount_due >= 0),
    late_fine DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    due_date DATE NOT NULL,
    paid_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PAID', 'PENDING', 'OVERDUE')),
    FOREIGN KEY (student_id) REFERENCES users(user_id)
);

-- 5. MAINTENANCE TICKETS TABLE
CREATE TABLE maintenance_tickets (
    ticket_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    room_no VARCHAR(15) NOT NULL,
    assigned_staff_id VARCHAR(20),
    category VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'IN_PROGRESS', 'RESOLVED')),
    remarks TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(user_id),
    FOREIGN KEY (room_no) REFERENCES rooms(room_no),
    FOREIGN KEY (assigned_staff_id) REFERENCES users(user_id)
);

-- 6. LEAVE LOGS TABLE (Weekend & Academic Leave)
CREATE TABLE leave_logs (
    leave_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    destination VARCHAR(150) NOT NULL,
    departure_time DATETIME NOT NULL,
    expected_return DATETIME NOT NULL,
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED')),
    FOREIGN KEY (student_id) REFERENCES users(user_id)
);

-- 7. VISITOR LOGS TABLE (Gate Security & Audit)
CREATE TABLE visitor_logs (
    visitor_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    visitor_name VARCHAR(100) NOT NULL,
    nic_number VARCHAR(20) NOT NULL,
    purpose VARCHAR(150) NOT NULL,
    check_in DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    check_out DATETIME,
    FOREIGN KEY (student_id) REFERENCES users(user_id)
);

-- ==========================================================
-- SAMPLE SEED DATA (For Testing & Demonstration)
-- ==========================================================

-- Sample Users (1 Warden, 3 Students across faculties, 2 Maintenance Staff)
INSERT INTO users (user_id, full_name, email, password, role, phone, reg_no, faculty, intake_period, trade_skill, is_active) VALUES
('USR-001', 'Dr. Kasun Perera', 'warden@hostel.uni.lk', 'warden123', 'WARDEN', '0771234567', NULL, NULL, NULL, NULL, TRUE),
('USR-002', 'Nimal Silva', 'nimal@student.uni.lk', 'student123', 'STUDENT', '0712345678', 'FC/2026/0101', 'Computing', '2026/27-A', NULL, TRUE),
('USR-003', 'Sanduni Jayawardena', 'sanduni@student.uni.lk', 'student123', 'STUDENT', '0763456789', 'AS/2026/0205', 'Applied Sciences', '2026/27-B', NULL, TRUE),
('USR-004', 'Tharindu Bandara', 'tharindu@student.uni.lk', 'student123', 'STUDENT', '0754567890', 'EN/2026/0312', 'Engineering', '2026/27-A', NULL, TRUE),
('USR-005', 'Sunil Rathnayake', 'sunil@staff.uni.lk', 'staff123', 'STAFF', '0785678901', NULL, NULL, NULL, 'Plumbing', TRUE),
('USR-006', 'Chaminda Fernando', 'chaminda@staff.uni.lk', 'staff123', 'STAFF', '0726789012', NULL, NULL, NULL, 'Electrical', TRUE);

-- Sample Shared Rooms (2-Bed and 4-Bed)
INSERT INTO rooms (room_no, block_name, shared_tier, total_beds, occupied_beds, base_monthly_fee, status, is_active) VALUES
('A-101', 'Block A', 'TWO_BED', 2, 1, 5000.00, 'AVAILABLE', TRUE),
('A-102', 'Block A', 'FOUR_BED', 4, 4, 3500.00, 'FULL', TRUE),
('B-201', 'Block B', 'TWO_BED', 2, 0, 5000.00, 'AVAILABLE', TRUE),
('B-202', 'Block B', 'FOUR_BED', 4, 2, 3500.00, 'AVAILABLE', TRUE);

-- Sample Bed Allocations
INSERT INTO allocations (student_id, room_no, bed_number, check_in_date, expected_checkout, status) VALUES
('USR-002', 'A-101', 'B1', '2026-09-01', '2027-06-30', 'ACTIVE'),
('USR-003', 'B-202', 'B1', '2026-10-15', '2027-07-31', 'ACTIVE'),
('USR-004', 'B-202', 'B2', '2026-09-01', '2027-06-30', 'ACTIVE');

-- Sample Fee Payments (Paid, Overdue, and Pending)
INSERT INTO payments (student_id, billing_month, amount_due, late_fine, due_date, paid_date, status) VALUES
('USR-002', '2026-11', 6250.00, 0.00, '2026-11-10', '2026-11-08', 'PAID'),
('USR-002', '2026-12', 6250.00, 300.00, '2026-12-03', NULL, 'OVERDUE'),
('USR-003', '2026-12', 3500.00, 0.00, '2026-12-15', NULL, 'PENDING');

-- Sample Maintenance Tickets
INSERT INTO maintenance_tickets (student_id, room_no, assigned_staff_id, category, description, status, remarks, created_at) VALUES
('USR-002', 'A-101', 'USR-005', 'Plumbing', 'Bathroom tap is leaking continuously.', 'IN_PROGRESS', 'Valve replacement scheduled.', '2026-12-07 09:30:00'),
('USR-003', 'B-202', NULL, 'Electrical', 'Study desk tube light flickering.', 'PENDING', NULL, '2026-12-08 14:15:00');

-- Sample Weekend Leave Logs
INSERT INTO leave_logs (student_id, destination, departure_time, expected_return, approval_status) VALUES
('USR-002', 'Kurunegala (Home)', '2026-12-11 16:30:00', '2026-12-13 19:00:00', 'APPROVED'),
('USR-003', 'Kandy', '2026-12-12 08:00:00', '2026-12-13 18:00:00', 'PENDING');

-- Sample Visitor Logs
INSERT INTO visitor_logs (student_id, visitor_name, nic_number, purpose, check_in, check_out) VALUES
('USR-002', 'Rohan Silva', '197512345678', 'Parent Visit - Delivering Books', '2026-12-06 10:15:00', '2026-12-06 11:45:00'),
('USR-004', 'Kamal Bandara', '200123456789', 'Brother Visit', '2026-12-09 10:00:00', NULL);