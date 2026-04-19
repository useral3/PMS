/*
 Navicat Premium Dump SQL

 Source Server         : mysql
 Source Server Type    : MySQL
 Source Server Version : 80030 (8.0.30)
 Source Host           : localhost:3306
 Source Schema         : performance_management_system

 Target Server Type    : MySQL
 Target Server Version : 80030 (8.0.30)
 File Encoding         : 65001

 Date: 31/03/2026 14:02:18
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for performance_approval
-- ----------------------------
DROP TABLE IF EXISTS `performance_approval`;
CREATE TABLE `performance_approval`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '审批记录唯一标识',
  `daily_id` int NOT NULL COMMENT '关联日报表（performance_daily.id），标识审批的日报',
  `approver_id` int NOT NULL COMMENT '关联用户表（sys_user.id），标识审批人',
  `approval_level` int NOT NULL DEFAULT 1 COMMENT '审批层级（1~5级，对应需求中自定义多级审批）',
  `approval_result` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '审批结果：通过、驳回',
  `approval_opinion` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批意见（审批人填写的备注）',
  `approval_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '审批操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_approval_daily`(`daily_id` ASC) USING BTREE COMMENT '关联日报表外键索引',
  INDEX `fk_approval_approver`(`approver_id` ASC) USING BTREE COMMENT '关联审批人外键索引',
  CONSTRAINT `fk_approval_approver` FOREIGN KEY (`approver_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_approval_daily` FOREIGN KEY (`daily_id`) REFERENCES `performance_daily` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '审批表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for performance_daily
-- ----------------------------
DROP TABLE IF EXISTS `performance_daily`;
CREATE TABLE `performance_daily`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '日报唯一标识',
  `user_id` int NOT NULL COMMENT '关联用户表（sys_user.id），标识日报提交人',
  `daily_date` date NOT NULL COMMENT '日报对应日期（如2026-03-31）',
  `work_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '工作内容（日报核心内容）',
  `work_hour` decimal(5, 1) NOT NULL COMMENT '工作时长（单位：小时，如8.5）',
  `work_achievement` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '工作成果（简要说明当日成果）',
  `attachment_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '附件路径（存储附件上传后的服务器路径，支持多附件用逗号分隔）',
  `daily_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '草稿' COMMENT '日报状态：草稿、待审批、已通过、已驳回',
  `submit_time` datetime NULL DEFAULT NULL COMMENT '日报提交时间（草稿状态时为空）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '日报创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '日报更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_daily_user`(`user_id` ASC) USING BTREE COMMENT '关联用户表外键索引',
  CONSTRAINT `fk_daily_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '日报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_operation_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '日志唯一标识',
  `operate_user_id` int NOT NULL COMMENT '关联用户表（sys_user.id），标识操作人',
  `operate_content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作内容（如“登录系统”“提交日报”“审批日报”）',
  `operate_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作IP地址',
  `operate_result` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '成功' COMMENT '操作结果：成功、失败',
  `operate_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_log_user`(`operate_user_id` ASC) USING BTREE COMMENT '关联用户表外键索引',
  CONSTRAINT `fk_log_user` FOREIGN KEY (`operate_user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '角色唯一标识',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称（职工、部门领导、HR、管理员）',
  `role_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述（简要说明角色权限范围）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '角色创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_name`(`role_name` ASC) USING BTREE COMMENT '角色名称唯一约束'
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
  `user_account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户账号（登录用，不可重复）',
  `user_password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户密码（不可逆加密存储，如MD5+盐值）',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户真实姓名',
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户所属部门（如技术部、人事部）',
  `role_id` int NOT NULL COMMENT '关联角色表（sys_role.id），标识用户角色',
  `user_status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '用户状态：1-正常，0-禁用（管理员可操作）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '用户创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '用户信息更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_account`(`user_account` ASC) USING BTREE COMMENT '用户账号唯一约束',
  INDEX `fk_user_role`(`role_id` ASC) USING BTREE COMMENT '关联角色表外键索引',
  CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
