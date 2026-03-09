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

-- Du lieu mau cho bang category
INSERT INTO category (name) VALUES ('Laptop');
INSERT INTO category (name) VALUES ('Dien thoai');
INSERT INTO category (name) VALUES ('Phu kien');
