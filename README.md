# 实验室设备预约与借用管理平台（LEBMS）

南京理工大学 · 软件课程设计 I · 1-13 组

## 项目组成

| 目录 | 说明 |
|---|---|
| `1-13组详细设计书.docx` | 需求分析与详细设计说明书（源文档） |
| `代码实施方案.md` | 代码实施方案（技术选型 / 架构 / 接口 / 实施步骤） |
| `db/lebms.sql` | 数据库 DDL + 种子数据（10 张表） |
| `lebms-backend/` | 后端：Spring Boot 2.7 + MyBatis + MySQL |
| `lebms-frontend/` | 前端：Vue3 + Vite + Element Plus |
| `需求分析草稿/` | 设计书历史版本（可忽略） |

## 技术栈
- 后端：Spring Boot 2.7、MyBatis、MySQL 8、JWT、BCrypt
- 前端：Vue 3、Vite、Element Plus、Vue Router、Pinia、Axios
- 架构：前后端分离，RESTful JSON 接口，统一返回 `{code, message, data}`

## 快速开始

### 1. 初始化数据库
```bash
mysql -uroot -p < db/lebms.sql
```

### 2. 启动后端（详见 lebms-backend/README.md）
- 修改 `lebms-backend/src/main/resources/application.yml` 中的数据库密码
- IDEA 打开 `lebms-backend`，运行 `LEBMSApplication`
- 首次启动自动创建三个默认账号（密码均为 `123456`）

### 3. 启动前端（详见 lebms-frontend/README.md）
```bash
cd lebms-frontend
npm install
npm run dev
```

### 4. 访问
- 前端：http://localhost:5173
- 后端接口：http://localhost:8080/api

## 默认账号
| 用户名 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 系统管理员 |
| labadmin | 123456 | 实验室管理员 |
| student | 123456 | 学生 |

## 核心业务闭环
学生查询设备 → 提交预约（冲突检测）→ 管理员审核 → 办理借出 → 办理归还（正常/损坏）→ 维修恢复，设备状态在「可用 / 已预约 / 借用中 / 维修中 / 停用」间流转。
