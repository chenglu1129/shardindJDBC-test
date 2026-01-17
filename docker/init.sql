-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS sharding_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sharding_db;

-- 创建分表 user_0
CREATE TABLE IF NOT EXISTS user_0 (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    age INT COMMENT '年龄',
    email VARCHAR(100) COMMENT '邮箱',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (user_id),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表_0';

-- 创建分表 user_1
CREATE TABLE IF NOT EXISTS user_1 (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    age INT COMMENT '年龄',
    email VARCHAR(100) COMMENT '邮箱',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (user_id),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表_1';

-- 插入测试数据到 user_0 (偶数 user_id)
INSERT INTO user_0 (user_id, username, age, email) VALUES
(2, '张三', 25, 'zhangsan@example.com'),
(4, '李四', 30, 'lisi@example.com'),
(6, '王五', 28, 'wangwu@example.com'),
(8, '赵六', 35, 'zhaoliu@example.com'),
(10, '孙七', 22, 'sunqi@example.com');

-- 插入测试数据到 user_1 (奇数 user_id)
INSERT INTO user_1 (user_id, username, age, email) VALUES
(1, '周一', 26, 'zhouyi@example.com'),
(3, '吴二', 29, 'wuer@example.com'),
(5, '郑三', 31, 'zhengsan@example.com'),
(7, '钱四', 27, 'qiansi@example.com'),
(9, '陈五', 24, 'chenwu@example.com');

-- 显示表结构和数据
SELECT 'user_0 表数据：' AS info;
SELECT * FROM user_0;

SELECT 'user_1 表数据：' AS info;
SELECT * FROM user_1;
