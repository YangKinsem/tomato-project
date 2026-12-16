-- 系统预设标签 (不依赖user，测试自行注册用户)
INSERT INTO focus_tags (user_id, name, color, is_default, deleted, created_time) VALUES
(NULL, 'learn', '#FF9800', 1, 0, CURRENT_TIMESTAMP),
(NULL, 'work', '#2196F3', 1, 0, CURRENT_TIMESTAMP),
(NULL, 'reading', '#4CAF50', 1, 0, CURRENT_TIMESTAMP),
(NULL, 'sport', '#E91E63', 1, 0, CURRENT_TIMESTAMP);

-- 系统预设时长
INSERT INTO focus_durations (user_id, duration, is_default, is_frequent, created_time) VALUES
(NULL, 25, 1, 1, CURRENT_TIMESTAMP),
(NULL, 45, 1, 0, CURRENT_TIMESTAMP),
(NULL, 60, 1, 0, CURRENT_TIMESTAMP);
