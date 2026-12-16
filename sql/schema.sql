-- Student Enrollment Management System: database schema
CREATE DATABASE IF NOT EXISTS enrollment_db;
USE enrollment_db;

CREATE TABLE IF NOT EXISTS users (
    user_id   INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    role      VARCHAR(20)  NOT NULL      -- 'Administrator' or 'Enrollment Staff'
);

CREATE TABLE IF NOT EXISTS students (
    student_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NULL,
    student_number VARCHAR(20)  NOT NULL UNIQUE,
    name           VARCHAR(100) NOT NULL,
    address        VARCHAR(200),
    year_level     INT NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',  -- record state: 'ACTIVE' or 'ARCHIVED' (not enrollment status)
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    course_name VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS sections (
    section_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    section_name VARCHAR(50) NOT NULL,
    schedule VARCHAR(100) NOT NULL,
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);


CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    section_id INT NOT NULL,
    enrollment_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    academic_year VARCHAR(20) NOT NULL DEFAULT '2026-2027',
    status VARCHAR(20) NOT NULL DEFAULT 'ENROLLED',
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (section_id) REFERENCES sections(section_id),
    UNIQUE KEY unique_student_section (student_id, section_id)
);

INSERT IGNORE INTO users (username, password, role) VALUES
('Admin1', 'lChVhPvGQZnontDp3hvNvA==:rV7GfOERMMAcPSxPuxKDQzpk/PrQsjZeUwb3Rqi5t8A=', 'Enrollment Staff'),
('Admin2', 'lChVhPvGQZnontDp3hvNvA==:rV7GfOERMMAcPSxPuxKDQzpk/PrQsjZeUwb3Rqi5t8A=', 'Administrator');