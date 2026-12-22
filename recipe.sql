SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS recipe_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE recipe_db;

DROP TABLE IF EXISTS notification;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS recipe;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  user_role VARCHAR(20) NOT NULL DEFAULT 'USER',
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE recipe (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(100) NOT NULL,
  category VARCHAR(30) NOT NULL,
  summary VARCHAR(300) DEFAULT NULL,
  cover VARCHAR(500) DEFAULT NULL,
  ingredients TEXT NOT NULL,
  steps TEXT NOT NULL,
  author_id BIGINT NOT NULL,
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审核 1已发布 2已拒绝',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_recipe_author (author_id),
  KEY idx_recipe_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱表';

CREATE TABLE favorite (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  recipe_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_recipe (user_id, recipe_id),
  KEY idx_favorite_recipe (recipe_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  recipe_id BIGINT NOT NULL,
  recipe_title VARCHAR(100) NOT NULL,
  buyer_id BIGINT NOT NULL,
  buyer_name VARCHAR(50) NOT NULL,
  chef_id BIGINT NOT NULL,
  chef_name VARCHAR(50) NOT NULL,
  remark VARCHAR(200) DEFAULT NULL,
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0待接单 1已接单 2已完成 3已拒绝',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_orders_buyer (buyer_id),
  KEY idx_orders_chef (chef_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';

CREATE TABLE notification (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(100) NOT NULL,
  content VARCHAR(300) NOT NULL,
  is_read TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_notification_user (user_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

CREATE USER IF NOT EXISTS 'recipe'@'%' IDENTIFIED BY 'Recipe@123456';
ALTER USER 'recipe'@'%' IDENTIFIED BY 'Recipe@123456';
GRANT ALL PRIVILEGES ON recipe_db.* TO 'recipe'@'%';
FLUSH PRIVILEGES;

INSERT INTO users (username, password, nickname, user_role) VALUES
('admin', SHA2('123456', 256), '管理员', 'ADMIN'),
('chef1', SHA2('123456', 256), '王师傅', 'CHEF'),
('user1', SHA2('123456', 256), '小明', 'USER');

INSERT INTO recipe (title, category, summary, ingredients, steps, author_id, status) VALUES
('番茄炒蛋', '家常菜', '酸甜开胃的10分钟快手菜', '番茄2个；鸡蛋3个；盐；糖；葱花', '1. 鸡蛋打散炒熟盛出。\n2. 番茄切块下锅炒出汁。\n3. 倒入鸡蛋，加盐和少许糖，撒葱花出锅。', 2, 1),
('可乐鸡翅', '家常菜', '甜咸入味，新手也能成功', '鸡翅中8个；可乐1罐；姜片；生抽；老抽', '1. 鸡翅焯水。\n2. 煎至两面金黄。\n3. 加可乐、生抽、老抽和姜片，小火收汁。', 2, 1),
('麻婆豆腐', '川菜', '麻辣鲜香，下饭神器', '嫩豆腐1盒；牛肉末100克；豆瓣酱；花椒粉；蒜末；淀粉', '1. 豆腐切块焯水。\n2. 炒香肉末和豆瓣酱。\n3. 加豆腐和水煮入味，勾芡后撒花椒粉。', 2, 1),
('糖醋排骨', '家常菜', '等待管理员审核的示例菜谱', '排骨500克；冰糖；醋；生抽；姜片', '1. 排骨焯水。\n2. 炒糖色后下排骨。\n3. 加调料和热水炖煮，最后收汁。', 2, 0);