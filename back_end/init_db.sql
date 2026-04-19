-- 创建数据库
CREATE DATABASE IF NOT EXISTS performance_management_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE performance_management_system;

-- 创建用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_account VARCHAR(50) NOT NULL UNIQUE COMMENT '用户账号',
    user_password VARCHAR(100) NOT NULL COMMENT '用户密码',
    user_name VARCHAR(50) NOT NULL COMMENT '用户姓名',
    dept_name VARCHAR(50) COMMENT '部门名称',
    role_id INT DEFAULT 1 COMMENT '角色ID',
    user_status INT DEFAULT 1 COMMENT '用户状态 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建角色表
CREATE TABLE IF NOT EXISTS t_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_desc VARCHAR(200) COMMENT '角色描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 创建日报表
CREATE TABLE IF NOT EXISTS sys_daily_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    daily_date DATE NOT NULL COMMENT '日报日期',
    work_content TEXT COMMENT '工作内容',
    work_hour DECIMAL(5,2) COMMENT '工作时长',
    work_achievement TEXT COMMENT '工作成果',
    attachment_url VARCHAR(500) COMMENT '附件路径',
    daily_status VARCHAR(20) DEFAULT 'draft' COMMENT '日报状态 draft-草稿 pending-待审批 approved-已通过 rejected-已驳回',
    submit_time DATETIME COMMENT '提交时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建审批表
CREATE TABLE IF NOT EXISTS sys_approval (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    daily_id BIGINT NOT NULL COMMENT '日报ID',
    approver_id BIGINT NOT NULL COMMENT '审批人ID',
    approval_level INT NOT NULL COMMENT '审批层级',
    approval_result VARCHAR(20) COMMENT '审批结果 pass-通过 reject-驳回',
    approval_opinion TEXT COMMENT '审批意见',
    approval_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 创建操作日志表
CREATE TABLE IF NOT EXISTS t_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operate_user_id BIGINT NOT NULL COMMENT '操作人ID',
    operate_content VARCHAR(500) NOT NULL COMMENT '操作内容',
    operate_ip VARCHAR(50) COMMENT '操作IP',
    operate_result VARCHAR(20) DEFAULT 'success' COMMENT '操作结果 success-成功 failure-失败',
    operate_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 初始化角色数据
INSERT IGNORE INTO t_role (id, role_name, role_desc) VALUES 
(1, '职工', '普通员工，可填报日报'),
(2, '部门领导', '部门经理，可审批下属日报'),
(3, 'HR', 'HR绩效管理员，可配置流程、统计数据'),
(4, '系统管理员', '系统管理员，可管理用户、权限');

-- 初始化管理员账户 (密码是123456经过MD5加密加盐处理)
INSERT IGNORE INTO t_user (id, user_account, user_password, user_name, dept_name, role_id, user_status) VALUES 
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '系统管理部', 4, 1),
(2, 'hr', 'e10adc3949ba59abbe56e057f20f883e', 'HR管理员', '人力资源部', 3, 1);