CREATE DATABASE IF NOT EXISTS food DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE food;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(200) NOT NULL,
  role VARCHAR(20) NOT NULL,
  store_id BIGINT NOT NULL DEFAULT 1001,
  nickname VARCHAR(50),
  avatar_url VARCHAR(255),
  phone VARCHAR(30),
  email VARCHAR(100),
  default_address VARCHAR(255),
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_address (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  contact_name VARCHAR(50),
  contact_phone VARCHAR(30),
  address_line VARCHAR(255) NOT NULL,
  is_default TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_address_user (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS store (
  id BIGINT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  address VARCHAR(255) NOT NULL,
  phone VARCHAR(30),
  open_hours VARCHAR(100),
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS category (
  id BIGINT PRIMARY KEY,
  name VARCHAR(60) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dish (
  id BIGINT PRIMARY KEY,
  store_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  category_id BIGINT NOT NULL,
  flavor VARCHAR(60),
  unit VARCHAR(20),
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  sold_count INT NOT NULL DEFAULT 0,
  discount DECIMAL(5,2) NOT NULL DEFAULT 1.00,
  image_url VARCHAR(255),
  description TEXT,
  recommend_flag TINYINT NOT NULL DEFAULT 0,
  sort_order INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'ON_SALE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_dish_category (category_id),
  INDEX idx_dish_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS combo (
  id BIGINT PRIMARY KEY,
  store_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  combo_type VARCHAR(30) NOT NULL DEFAULT '单人餐',
  person_count INT NOT NULL DEFAULT 1,
  price DECIMAL(10,2) NOT NULL,
  original_price DECIMAL(10,2),
  stock INT NOT NULL DEFAULT 0,
  sold_count INT NOT NULL DEFAULT 0,
  image_url VARCHAR(255),
  description TEXT,
  status VARCHAR(20) NOT NULL DEFAULT 'ON_SALE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS combo_item (
  id BIGINT PRIMARY KEY,
  combo_id BIGINT NOT NULL,
  dish_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_combo_item_combo (combo_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cart_item (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  store_id BIGINT NOT NULL,
  item_type VARCHAR(20) NOT NULL,
  item_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_cart_user (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY,
  order_no VARCHAR(40) NOT NULL UNIQUE,
  user_id BIGINT NOT NULL,
  store_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  status VARCHAR(30) NOT NULL,
  dining_type VARCHAR(20) NOT NULL,
  note VARCHAR(255),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_order_user (user_id),
  INDEX idx_order_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_item (
  id BIGINT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  item_type VARCHAR(20) NOT NULL,
  item_id BIGINT NOT NULL,
  item_name VARCHAR(120) NOT NULL,
  item_price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_order_item_order (order_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS favorite (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  item_type VARCHAR(20) NOT NULL,
  item_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_favorite_user (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS review (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  store_id BIGINT NOT NULL,
  item_type VARCHAR(20) NOT NULL DEFAULT 'DISH',
  item_id BIGINT NOT NULL,
  rating DECIMAL(2,1) NOT NULL,
  content TEXT,
  image_urls TEXT,
  reply_content TEXT,
  reply_image_urls TEXT,
  reply_at DATETIME,
  status VARCHAR(20) NOT NULL DEFAULT 'VISIBLE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_review_item (item_id),
  INDEX idx_review_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS content (
  id BIGINT PRIMARY KEY,
  type VARCHAR(20) NOT NULL,
  title VARCHAR(120) NOT NULL,
  image_url VARCHAR(255),
  content TEXT,
  start_at DATETIME,
  end_at DATETIME,
  sort_order INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_content_type (type),
  INDEX idx_content_status (status)
) ENGINE=InnoDB;
