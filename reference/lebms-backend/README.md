# LEBMS 后端（Spring Boot + MyBatis）

## 环境要求
- JDK 8（或更高，兼容至 21）
- Maven 3.6+
- MySQL 8.0

## 启动步骤

1. **建库建表**：在 MySQL 中执行 `../db/lebms.sql`（Navicat / 命令行均可）。
   ```
   mysql -uroot -p < ../db/lebms.sql
   ```

2. **修改数据库密码**：编辑 `src/main/resources/application.yml`，把
   `spring.datasource.password` 改为本机 MySQL 的 root 密码。

3. **启动**：IDEA 打开本目录，等待 Maven 依赖下载完成，运行
   `com.example.lab.LEBMSApplication`，或命令行：
   ```
   mvn spring-boot:run
   ```

4. 启动成功后访问 http://localhost:8080 ，接口前缀为 `/api`。

## 默认账号（首次启动自动创建，密码均为 `123456`）

| 用户名 | 角色 | 说明 |
|---|---|---|
| admin | SYS_ADMIN | 系统管理员 |
| labadmin | LAB_ADMIN | 实验室管理员 |
| student | STUDENT | 学生用户 |

> 前提：先执行 `db/lebms.sql`（写入 3 个角色），后端才会自动创建这三个账号。

## 核心接口示例

```bash
# 登录（返回 token）
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student","password":"123456"}'

# 查询设备（需带 token）
curl http://localhost:8080/api/equipment?page=1&size=12 \
  -H "Authorization: Bearer <token>"
```

## 分层结构

`controller → service/service.impl → mapper → MySQL`，统一返回 `{code, message, data}`，
登录鉴权走 `AuthInterceptor`（JWT），角色控制走 `@RequireRole` 注解。
