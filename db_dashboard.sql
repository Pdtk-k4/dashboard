-- ================================================
-- Database schema: Dashboard Management (To-Do List + RBAC)
-- ================================================

CREATE DATABASE IF NOT EXISTS db_dashboard;
USE db_dashboard;

-- ============================
-- Bảng users
-- ============================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE `user_auth_provider` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `auth_provider` varchar(255) NOT NULL,
  `user_id` bigint NOT NULL,
   avatar_url varchar(255),
   display_name varchar(50) not null,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_provider` (`user_id`,`auth_provider`),
  CONSTRAINT `FKq65xeo1x80q5scvru3ancypdi` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ;

-- ============================
-- Bảng roles
-- ============================
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,  -- OWNER, ADMIN, MEMBER, USER
    description VARCHAR(255)
);

-- ============================
-- Bảng permissions
-- ============================
CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,   -- e.g. CREATE_BOARD, DELETE_TASK
    description VARCHAR(255)
);

-- ============================
-- Bảng role_permissions (N-N)
-- ============================
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

-- ============================
-- Bảng workspaces
-- ============================
CREATE TABLE workspaces (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    owner_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	workspace_code VARCHAR(20) UNIQUE,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================
-- Bảng workspace_members
-- ============================
CREATE TABLE workspace_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    UNIQUE (workspace_id, user_id)
);

-- ============================
-- Bảng boards
-- ============================
CREATE TABLE boards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    workspace_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE
);

-- ============================
-- Bảng groups
-- ============================
CREATE TABLE groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    board_id BIGINT NOT NULL,
    position INT DEFAULT 0,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE
);

-- ============================
-- Bảng tasks
-- ============================
CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status ENUM('TODO','DOING','DONE') DEFAULT 'TODO',
    priority ENUM('LOW','MEDIUM','HIGH') DEFAULT 'MEDIUM',
    label VARCHAR(100),
    due_date DATE,
    start_date DATE,
    end_date DATE,
    assignee_id BIGINT,
    group_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (assignee_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE
);

-- ============================
-- Bảng attachments
-- ============================
CREATE TABLE attachments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_url VARCHAR(255) NOT NULL,
    task_id BIGINT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE
);

-- ============================
-- Bảng comments
-- ============================
CREATE TABLE comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);


-- ============================
-- Permissions (hành động trong hệ thống)
-- ============================
INSERT INTO permissions (name, description) VALUES
-- Workspace
('CREATE_WORKSPACE', 'Tạo workspace mới'),
('DELETE_WORKSPACE', 'Xóa workspace'),
('UPDATE_WORKSPACE', 'Cập nhật thông tin workspace'),
('INVITE_MEMBER', 'Mời thành viên vào workspace'),
('REMOVE_MEMBER', 'Xóa thành viên khỏi workspace'),

-- Board
('CREATE_BOARD', 'Tạo board mới trong workspace'),
('UPDATE_BOARD', 'Cập nhật thông tin board'),
('DELETE_BOARD', 'Xóa board khỏi workspace'),

-- Group (nhóm trong board)
('CREATE_GROUP', 'Tạo group mới trong board'),
('UPDATE_GROUP', 'Cập nhật thông tin group'),
('DELETE_GROUP', 'Xóa group khỏi board'),

-- Task
('CREATE_TASK', 'Tạo task mới trong group'),
('UPDATE_TASK', 'Chỉnh sửa task'),
('DELETE_TASK', 'Xóa task khỏi group'),
('ASSIGN_TASK', 'Gán task cho thành viên'),
('COMMENT_TASK', 'Bình luận trong task'),

-- Timeline & View
('VIEW_TIMELINE', 'Xem tiến độ timeline'),
('MANAGE_TIMELINE', 'Quản lý và chỉnh sửa timeline'),
('VIEW_ALL_TASKS', 'Xem tất cả task trong workspace');

-- OWNER (toàn quyền)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r
JOIN permissions p
WHERE r.name = 'OWNER';

-- ADMIN (gần full, trừ quyền delete workspace)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r
JOIN permissions p
WHERE r.name = 'ADMIN'
AND p.name NOT IN ('DELETE_WORKSPACE');

-- MEMBER (giới hạn: tạo/sửa task, comment, xem board, timeline)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r
JOIN permissions p
WHERE r.name = 'MEMBER'
AND p.name IN (
    'VIEW_TIMELINE',
    'VIEW_ALL_TASKS',
    'CREATE_TASK',
    'UPDATE_TASK',
    'COMMENT_TASK'
);
