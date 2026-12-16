-- 用户表（users）
CREATE TABLE IF NOT EXISTS users (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    avatar VARCHAR(255),
    created_time DATETIME NOT NULL,
    updated_time DATETIME NOT NULL,
    settings TEXT,
    UNIQUE INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 专注标签表（focus_tags）
CREATE TABLE IF NOT EXISTS focus_tags (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    name VARCHAR(50) NOT NULL,
    color VARCHAR(20) NOT NULL,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    deleted TINYINT(1) NOT NULL DEFAULT 0,
    created_time DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ALTER TABLE focus_tags ADD COLUMN IF NOT EXISTS deleted TINYINT(1) NOT NULL DEFAULT 0;

-- 专注时长表（focus_durations）
CREATE TABLE IF NOT EXISTS focus_durations (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    duration INT NOT NULL,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    is_frequent TINYINT(1) NOT NULL DEFAULT 0,
    created_time DATETIME NOT NULL,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 专注记录表（focus_records）
CREATE TABLE IF NOT EXISTS focus_records (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    tag_id INT NOT NULL,
    task_id INT,
    duration INT NOT NULL,
    actual_duration INT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_time DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_tag_id (tag_id),
    INDEX idx_task_id (task_id),
    INDEX idx_start_time (start_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 专注事项表（focus_tasks）
CREATE TABLE IF NOT EXISTS focus_tasks (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    tag_id INT NOT NULL,
    target_duration INT NOT NULL,
    completed_duration INT NOT NULL DEFAULT 0,
    due_date DATE,
    reminder_time DATETIME,
    status VARCHAR(20) NOT NULL,
    created_time DATETIME NOT NULL,
    updated_time DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_tag_id (tag_id),
    INDEX idx_due_date (due_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 测试数据（密码均为 123456 的 BCrypt 哈希）
INSERT INTO users (username, password, avatar, created_time, updated_time, settings) VALUES
('alice', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '/avatars/alice.png', NOW(), NOW(), '{"theme":"light","darkMode":false}'),
('bob', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '/avatars/bob.png', NOW(), NOW(), '{"theme":"dark","darkMode":true}'),
('charlie', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '/avatars/charlie.png', NOW(), NOW(), '{"theme":"blue","darkMode":false}');

INSERT INTO focus_tags (user_id, name, color, is_default, created_time) VALUES
(NULL, '学习', '#FF9800', 0, NOW()),
(NULL, '工作', '#2196F3', 0, NOW()),
(NULL, '阅读', '#4CAF50', 0, NOW()),
(NULL, '运动', '#E91E63', 0, NOW());

INSERT INTO focus_durations (user_id, duration, is_default, is_frequent, created_time) VALUES
(NULL, 15, 1, 1, NOW()),
(NULL, 25, 1, 1, NOW()),
(NULL, 45, 1, 0, NOW()),
(NULL, 60, 1, 0, NOW()),
(NULL, 90, 1, 0, NOW());

INSERT INTO focus_tasks (user_id, title, description, tag_id, target_duration, completed_duration, due_date, status, created_time, updated_time) VALUES
(1, '背单词', '每天背20个新单词', 1, 25, 0, '2024-06-30', 'pending', NOW(), NOW()),
(1, '写日报', '完成今日工作日报', 2, 45, 10, '2024-06-28', 'in_progress', NOW(), NOW()),
(2, '读书', '阅读技术书籍', 3, 60, 30, '2024-07-01', 'in_progress', NOW(), NOW()),
(3, '晨跑', '每天早上跑步3公里', 4, 30, 30, '2024-06-29', 'completed', NOW(), NOW());

INSERT INTO focus_records (user_id, tag_id, task_id, duration, actual_duration, start_time, end_time, status, created_time) VALUES
(1, 1, 1, 25, 25, NOW(), DATE_ADD(NOW(), INTERVAL 25 MINUTE), 'completed', NOW()),
(1, 2, 2, 45, 30, NOW(), DATE_ADD(NOW(), INTERVAL 30 MINUTE), 'interrupted', NOW()),
(2, 3, 3, 60, 30, NOW(), DATE_ADD(NOW(), INTERVAL 30 MINUTE), 'completed', NOW()),
(3, 4, 4, 30, 30, NOW(), DATE_ADD(NOW(), INTERVAL 30 MINUTE), 'completed', NOW());
