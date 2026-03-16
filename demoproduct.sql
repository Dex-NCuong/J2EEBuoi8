-- Tao database demoproduct
CREATE DATABASE IF NOT EXISTS demoproduct
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE demoproduct;

-- Tao bang category
CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

-- Tao bang product
CREATE TABLE IF NOT EXISTS product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    price       BIGINT       NOT NULL,
    image       VARCHAR(200),
    category_id BIGINT       NOT NULL,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (id)
);

-- Tao bang role (Spring Security yeu cau prefix ROLE_)
CREATE TABLE IF NOT EXISTS role (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL
);

-- Tao bang account
CREATE TABLE IF NOT EXISTS account (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    login_name VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL
);

-- Bang trung gian account_role (quan he nhieu-nhieu giua account va role)
CREATE TABLE IF NOT EXISTS account_role (
    account_id INT NOT NULL,
    role_id    INT NOT NULL,
    PRIMARY KEY (account_id, role_id),
    FOREIGN KEY (account_id) REFERENCES account (id),
    FOREIGN KEY (role_id) REFERENCES role (id)
);

-- Du lieu mau cho bang category
INSERT INTO category (name) VALUES ('Laptop');
INSERT INTO category (name) VALUES ('Dien thoai');
INSERT INTO category (name) VALUES ('Phu kien');

-- Du lieu mau cho bang role
INSERT INTO role (name) VALUES ('ROLE_ADMIN');
INSERT INTO role (name) VALUES ('ROLE_USER');

-- Du lieu mau cho bang account
-- Mat khau: admin -> 123456 (BCrypt hash)
-- Mat khau: user1 -> 123456 (BCrypt hash)
INSERT INTO account (login_name, password) VALUES
    ('admin', '$2a$12$S38DS59b.rieg3pLeFaDIOanPh.ZGptD62C8dvygBYDEpXeCqFnu.'),
    ('user1', '$2a$12$XrGCkzlj16JNQeWl7yblEkw8Rk.dnHFUhL3hJOojopY7yhuD9B32m');

-- Gan quyen: admin -> ROLE_ADMIN, user1 -> ROLE_USER
INSERT INTO account_role (account_id, role_id) VALUES (1, 1);
INSERT INTO account_role (account_id, role_id) VALUES (2, 2);
