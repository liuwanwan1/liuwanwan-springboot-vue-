# 后端说明

后端基于 `Spring Boot 3 + Java 17 + Maven` 开发，提供在线考试系统的 REST API。

## 启动方式

```powershell
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080`。

H2 控制台地址：`http://localhost:8080/h2-console`

H2 连接信息：

- JDBC URL：`jdbc:h2:file:./data/examdb`
- 用户名：`sa`
- 密码：留空

## 默认账号

- 管理员：`admin / admin123`
- 学生：`student / student123`

## 鉴权方式

登录接口：

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

登录成功后，后续请求在请求头中携带 Token：

```http
Authorization: Bearer <token>
```

## 主要接口

### 登录与当前用户

- `POST /api/auth/login`
- `GET /api/auth/me`

### 题库管理

- `GET /api/questions`
- `POST /api/questions`
- `GET /api/questions/{id}`
- `PUT /api/questions/{id}`
- `DELETE /api/questions/{id}`

### 考试管理

- `GET /api/exams`
- `POST /api/exams`
- `GET /api/exams/{id}`
- `PUT /api/exams/{id}`
- `POST /api/exams/{id}/publish`
- `DELETE /api/exams/{id}`

### 学生考试

- `GET /api/student/exams`
- `GET /api/student/exams/{id}`
- `POST /api/student/exams/{id}/start`

### 考试记录

- `GET /api/attempts`
- `GET /api/attempts/{id}`
- `POST /api/attempts/{id}/submit`
- `GET /api/student/attempts`
- `GET /api/student/attempts/{id}`
- `POST /api/student/attempts/{id}/submit`

### 仪表盘

- `GET /api/dashboard`
- `GET /api/dashboard/stats`

## 权限说明

- 题库管理、考试管理接口需要管理员角色。
- 学生考试、提交试卷接口需要学生角色。
- 考试记录接口会根据当前用户角色返回对应数据：管理员可查看全部记录，学生只能查看自己的记录。
