-- =============================================================================
-- 助农商城 agrimall-backend — 完整表结构（无数据）
-- 与当前 Java 实体及 spring.sql.init 用表一致：user / category / product /
-- product_image / comment / notice / orders / order_item / cart / media_asset
--
-- 用法（会删除并重建库 farmers，请确认无重要数据）：
--   mysql -u root -p < farmers_schema_only.sql
-- 或在 Navicat / MySQL Workbench 中执行本文件
--
-- 若仅想在已有库中建表：注释掉下方 DROP DATABASE / CREATE DATABASE，改为手动
--   CREATE DATABASE IF NOT EXISTS farmers ...;
--   USE farmers;
-- 并将下面一段替换为：先按依赖顺序 DROP TABLE，再执行各 CREATE TABLE。
-- =============================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS `farmers`;
CREATE DATABASE `farmers` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `farmers`;

-- ------------------------------------------------------------------ user
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(64) NOT NULL COMMENT '登录名',
    `password` VARCHAR(128) NOT NULL,
    `nickname` VARCHAR(64) DEFAULT NULL,
    `avatar` VARCHAR(512) DEFAULT NULL,
    `avatar_asset_id` BIGINT DEFAULT NULL COMMENT '头像媒体id，对应 media_asset.id',
    `phone` VARCHAR(20) DEFAULT NULL,
    `email` VARCHAR(128) DEFAULT NULL,
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '0普通 1管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1正常',
    `create_time` DATETIME DEFAULT NULL,
    `update_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ category
CREATE TABLE `category` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(64) NOT NULL,
    `icon` VARCHAR(32) DEFAULT NULL,
    `sort` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ product
CREATE TABLE `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(256) NOT NULL,
    `category_id` INT DEFAULT NULL,
    `price` DECIMAL(12,2) NOT NULL,
    `original_price` DECIMAL(12,2) DEFAULT NULL,
    `stock` INT DEFAULT 0,
    `main_image` VARCHAR(512) DEFAULT NULL,
    `images` TEXT COMMENT '详情图 JSON 数组',
    `description` TEXT,
    `origin` VARCHAR(128) DEFAULT NULL,
    `unit` VARCHAR(16) DEFAULT '斤',
    `sales` INT NOT NULL DEFAULT 0 COMMENT '销量',
    `status` TINYINT DEFAULT 1 COMMENT '0下架 1上架',
    `create_time` DATETIME DEFAULT NULL,
    `update_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ product_image
CREATE TABLE `product_image` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL,
    `asset_id` BIGINT DEFAULT NULL COMMENT '指向 media_asset.id；新数据可仅用此字段',
    `image_path` VARCHAR(512) DEFAULT NULL COMMENT '历史相对路径，可为空',
    `sort_order` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ comment
CREATE TABLE `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `content` VARCHAR(1024) NOT NULL,
    `rating` TINYINT DEFAULT 5 COMMENT '1-5',
    `create_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ notice
CREATE TABLE `notice` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(256) NOT NULL,
    `content` TEXT,
    `type` TINYINT DEFAULT 0,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ orders（主表 + order_item 明细，无行内 product_id）
CREATE TABLE `orders` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(64) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `total_amount` DECIMAL(12,2) DEFAULT NULL,
    `status` TINYINT DEFAULT 1 COMMENT '0待付款 1待发货 2已发货 3已完成 4已取消',
    `receiver_name` VARCHAR(64) DEFAULT NULL,
    `receiver_phone` VARCHAR(32) DEFAULT NULL,
    `receiver_address` VARCHAR(512) DEFAULT NULL,
    `tracking_no` VARCHAR(128) DEFAULT NULL COMMENT '物流单号',
    `remark` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME DEFAULT NULL,
    `pay_time` DATETIME DEFAULT NULL,
    `update_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_orders_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ order_item
CREATE TABLE `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `product_name` VARCHAR(256) DEFAULT NULL,
    `product_image` VARCHAR(512) DEFAULT NULL,
    `price` DECIMAL(12,2) NOT NULL,
    `quantity` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ cart
CREATE TABLE `cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `quantity` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME DEFAULT NULL,
    `update_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_cart_user_product` (`user_id`, `product_id`),
    KEY `idx_cart_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------ media_asset（全站图片 BLOB）
CREATE TABLE `media_asset` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `image_data` LONGBLOB NOT NULL,
    `image_mime` VARCHAR(64) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
