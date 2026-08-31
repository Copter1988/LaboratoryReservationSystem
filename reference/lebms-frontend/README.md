# LEBMS 前端（Vue3 + Vite + Element Plus）

## 环境要求
- Node.js 16+（建议 18+）

## 启动步骤

1. 安装依赖：
   ```
   npm install
   ```

2. 启动开发服务器：
   ```
   npm run dev
   ```

3. 浏览器访问 http://localhost:5173

> 开发时通过 Vite 代理把 `/api` 转发到后端 `http://localhost:8080`，
> 请先启动后端（见 `../lebms-backend/README.md`）。

## 默认账号
| 用户名 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 系统管理员 |
| labadmin | 123456 | 实验室管理员 |
| student | 123456 | 学生 |

## 页面结构
- 用户端：设备查询 `/equipment`、设备详情+预约 `/equipment/:id`、我的预约 `/reservation`、我的借用 `/borrow`、个人中心 `/profile`
- 管理端：数据统计 `/admin/dashboard`、设备管理 `/admin/equipment`、预约审核 `/admin/reservation`、借用管理 `/admin/borrow`、维修管理 `/admin/maintenance`、用户管理 `/admin/user`
