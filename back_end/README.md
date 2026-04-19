# 绩效管理系统后端

## 项目概述
这是一个基于Spring Boot 3 + MyBatis-Plus + MySQL的绩效管理系统后端，实现了完整的绩效管理功能，包括用户管理、日报填报、审批流程、数据统计等功能。

## 技术栈
- Spring Boot 3.3.0
- MyBatis-Plus 3.5.3.1
- MySQL 8.0
- JWT身份验证
- Lombok
- Apache POI (Excel导出)

## 主要功能模块

### 1. 用户与权限管理模块
- 用户登录/退出
- 用户信息管理
- 角色权限管理
- 密码加密存储

### 2. 日报管理模块
- 日报填报、修改、删除
- 草稿保存
- 附件上传
- 日报提交

### 3. 审批流程管理模块
- 待审批任务管理
- 审批操作（通过/驳回）
- 审批记录查询

### 4. 数据统计与导出模块
- 个人日报统计
- 部门日报统计
- 全公司日报统计
- Excel导出功能

### 5. 系统管理模块
- 操作日志管理
- 数据备份

## 数据库设计
数据库包含以下主要表：
- `t_user`: 用户表
- `t_role`: 角色表
- `t_daily_report`: 日报表
- `sys_approval`: 审批表
- `t_operation_log`: 操作日志表

## 快速开始

### 1. 环境准备
- JDK 21+
- Maven 3.8+
- MySQL 8.0

### 2. 数据库初始化
执行 init_db.sql 脚本创建数据库表结构

```sql
CREATE DATABASE performance_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE performance_management;
SOURCE init_db.sql;
```

### 3. 配置文件修改
修改 `src/main/resources/application.properties` 中的数据库连接信息

### 4. 启动应用
```bash
mvn spring-boot:run
```

## API接口说明

### 认证接口
- POST `/api/auth/login` - 用户登录
- POST `/api/auth/logout` - 用户退出

### 用户管理接口
- GET `/api/users` - 获取用户列表
- GET `/api/users/{id}` - 获取用户详情
- PUT `/api/users/{id}` - 更新用户信息
- PUT `/api/users/{id}/password` - 修改密码
- PUT `/api/users/{id}/status` - 更改用户状态

### 日报管理接口
- POST `/api/daily-reports` - 新增日报
- PUT `/api/daily-reports/{id}` - 更新日报
- DELETE `/api/daily-reports/{id}` - 删除日报
- PUT `/api/daily-reports/{id}/submit` - 提交日报
- GET `/api/daily-reports/my-list` - 获取个人日报列表
- GET `/api/daily-reports/dept-list` - 获取部门日报列表
- PUT `/api/daily-reports/{id}/attachment` - 上传附件

### 审批管理接口
- GET `/api/approvals/pending` - 获取待审批列表
- GET `/api/approvals/handled` - 获取已处理审批列表
- PUT `/api/approvals/{id}/handle` - 处理审批
- GET `/api/approvals/record/{dailyId}` - 获取审批记录

### 统计接口
- GET `/api/statistics/daily-stat` - 个人日报统计
- GET `/api/statistics/dept-stat` - 部门日报统计
- GET `/api/statistics/company-stat` - 公司日报统计

### 日志接口
- GET `/api/logs` - 获取操作日志

## 项目结构
```
src/main/java/org/example/back_end/
├── controller/           # 控制器层
├── entity/              # 实体类
├── mapper/              # 数据访问层
├── service/             # 业务逻辑层
│   └── impl/            # 业务实现层
├── dto/                 # 数据传输对象
├── utils/               # 工具类
├── config/              # 配置类
├── exception/           # 异常处理
└── common/              # 通用类
```

## 安全措施
- 使用JWT进行身份验证
- 密码使用MD5加盐加密
- 实现了RBAC权限控制模型

## 部署说明
- 应用默认端口为8080
- 上下文路径为/api
- 配置生产环境的数据库连接信息