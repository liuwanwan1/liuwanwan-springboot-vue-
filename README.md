# 在线考试系统

这是一个基于 `Spring Boot 3 + Vue 3` 的前后端分离在线考试系统，适合课程设计、毕业设计、企业内部考试或在线测评场景演示。

## 技术栈

- 后端：Spring Boot 3、Spring MVC、Spring Data JPA、H2 Database、Maven
- 前端：Vue 3、Vite、TypeScript、Pinia、Vue Router、Axios
- 鉴权：简化版 Bearer Token 登录鉴权
- 数据库：H2 文件数据库，启动时自动创建示例账号、题目和试卷

## 功能概览

- 登录鉴权：管理员和学生分角色登录
- 管理工作台：用户、学生、题目、考试、提交记录等统计
- 题库管理：支持单选题、多选题、判断题的新增、编辑、删除
- 考试管理：创建考试、选择题目、设置分值、发布考试
- 学生考试：查看已发布考试、开始答题、倒计时显示、提交试卷
- 自动评分：按题目标准答案自动判分并生成成绩记录
- 成绩记录：查看历史考试、总分、每题答案和得分明细

## 目录结构

```text
.
├── backend   # Spring Boot 后端
├── frontend  # Vue 3 前端
└── README.md # 项目说明
```

## 默认账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 学生 | `student` | `student123` |

## 本地启动

### 启动后端

```powershell
cd backend
mvn spring-boot:run
```

后端默认地址：`http://localhost:8080`

H2 控制台：`http://localhost:8080/h2-console`

H2 连接信息：

- JDBC URL：`jdbc:h2:file:./data/examdb`
- 用户名：`sa`
- 密码：留空

### 启动前端

```powershell
cd frontend
npm install
npm run dev
```

前端默认地址：`http://localhost:5173`

开发环境下，前端会将 `/api` 请求代理到 `http://localhost:8080`。

## 构建检查

后端测试：

```powershell
cd backend
mvn test
```

前端构建：

```powershell
cd frontend
npm run build
```

## 主要接口

### 登录与用户

- `POST /api/auth/login` 登录
- `GET /api/auth/me` 获取当前登录用户

### 仪表盘

- `GET /api/dashboard` 获取统计数据
- `GET /api/dashboard/stats` 获取统计数据

### 题库管理

- `GET /api/questions` 题目列表
- `POST /api/questions` 新增题目
- `GET /api/questions/{id}` 题目详情
- `PUT /api/questions/{id}` 更新题目
- `DELETE /api/questions/{id}` 删除题目

### 考试管理

- `GET /api/exams` 考试列表
- `POST /api/exams` 新增考试
- `GET /api/exams/{id}` 考试详情
- `PUT /api/exams/{id}` 更新考试
- `DELETE /api/exams/{id}` 删除考试
- `POST /api/exams/{id}/publish` 发布考试

### 学生考试

- `GET /api/student/exams` 可参加考试列表
- `GET /api/student/exams/{id}` 考试详情
- `POST /api/student/exams/{id}/start` 开始考试
- `GET /api/student/attempts` 考试记录
- `GET /api/student/attempts/{id}` 考试记录详情
- `POST /api/student/attempts/{id}/submit` 提交试卷

## 说明

项目默认使用演示级明文密码和内存 Token，便于本地运行和教学展示。生产环境应替换为安全的密码加密、JWT 或 Session 方案，并使用 MySQL、PostgreSQL 等正式数据库。
