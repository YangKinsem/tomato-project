# 番茄时钟APP数据库设计 (MySQL)

## 1. 用户表（users）

- id：INT NOT NULL AUTO_INCREMENT，用户ID，主键
- username：VARCHAR(50) NOT NULL，用户名/昵称
- avatar：VARCHAR(255)，用户头像路径，可选
- created_time：DATETIME NOT NULL，创建时间
- updated_time：DATETIME NOT NULL，更新时间
- settings：JSON，用户个性化设置，存储主题色、深色模式等设置（MySQL 5.7+）

索引：

- PRIMARY KEY (id)
- UNIQUE INDEX idx_username (username)

存储引擎：InnoDB
字符集：utf8mb4
排序规则：utf8mb4_unicode_ci

## 2. 专注标签表（focus_tags）

- id：INT NOT NULL AUTO_INCREMENT，标签ID，主键
- user_id：INT，所属用户ID，外键，系统预设标签为NULL
- name：VARCHAR(50) NOT NULL，标签名称，如"学习"、"工作"、"阅读"等
- color：VARCHAR(20) NOT NULL，标签颜色，颜色代码
- is_default：TINYINT(1) NOT NULL DEFAULT 0，是否为系统预设
- created_time：DATETIME NOT NULL，创建时间

索引：

- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)
- INDEX idx_name (name)

存储引擎：InnoDB
字符集：utf8mb4
排序规则：utf8mb4_unicode_ci

## 3. 专注时长表（focus_durations）

- id：INT NOT NULL AUTO_INCREMENT，时长ID，主键
- user_id：INT，所属用户ID，外键，系统预设时长为NULL
- duration：INT NOT NULL，时长（分钟），如25、45、60等
- is_default：TINYINT(1) NOT NULL DEFAULT 0，是否为系统预设
- is_frequent：TINYINT(1) NOT NULL DEFAULT 0，是否为常用时长，用于首页快捷选择
- created_time：DATETIME NOT NULL，创建时间

索引：

- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)

存储引擎：InnoDB
字符集：utf8mb4
排序规则：utf8mb4_unicode_ci

## 4. 专注记录表（focus_records）

- id：INT NOT NULL AUTO_INCREMENT，记录ID，主键
- user_id：INT NOT NULL，用户ID，外键
- tag_id：INT NOT NULL，标签ID，外键
- task_id：INT，关联事项ID，外键，可为NULL
- duration：INT NOT NULL，计划时长（分钟）
- actual_duration：INT NOT NULL，实际专注时长（分钟）
- start_time：DATETIME NOT NULL，开始时间
- end_time：DATETIME NOT NULL，结束时间
- status：VARCHAR(20) NOT NULL，状态，完成/中断/暂停
- created_time：DATETIME NOT NULL，创建时间

索引：

- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)
- INDEX idx_tag_id (tag_id)
- INDEX idx_task_id (task_id)
- INDEX idx_start_time (start_time)
- INDEX idx_status (status)

存储引擎：InnoDB
字符集：utf8mb4
排序规则：utf8mb4_unicode_ci

## 5. 专注事项表（focus_tasks）

- id：INT NOT NULL AUTO_INCREMENT，事项ID，主键
- user_id：INT NOT NULL，用户ID，外键
- title：VARCHAR(100) NOT NULL，事项标题
- description：TEXT，事项描述，可选
- tag_id：INT NOT NULL，标签ID，外键
- target_duration：INT NOT NULL，目标时长（分钟）
- completed_duration：INT NOT NULL DEFAULT 0，已完成时长（分钟）
- due_date：DATE，到期日期，可选
- reminder_time：DATETIME，提醒时间，可选
- status：VARCHAR(20) NOT NULL，状态，未开始/进行中/已完成/已归档
- created_time：DATETIME NOT NULL，创建时间
- updated_time：DATETIME NOT NULL，更新时间

索引：

- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)
- INDEX idx_tag_id (tag_id)
- INDEX idx_due_date (due_date)
- INDEX idx_status (status)

存储引擎：InnoDB
字符集：utf8mb4
排序规则：utf8mb4_unicode_ci
