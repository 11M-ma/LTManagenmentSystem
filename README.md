# 物流运输管理系统 (LTMS)

Logistics & Transportation Management System

---

## 一、项目概述

本系统是一个物流运输管理平台，支持**管理员**和**运输公司**两种角色登录，各自拥有不同的功能权限。

| 角色 | 测试账号 | 密码 | 权限范围 |
|------|---------|------|---------|
| 管理员 (ADMIN) | admin | admin123 | 全部功能 |
| 运输公司 (COMPANY) | company | company123 | 工作台、运输任务、智能助手 |

---

## 二、技术栈

### 后端 (ltms-server)
| 技术 | 说明 |
|------|------|
| Java 17+ | 运行环境 |
| Spring Boot 3.x | 后端框架 |
| Spring Security + JWT | 认证鉴权 |
| MyBatis-Plus | ORM 框架 |
| MySQL | 数据库 |
| Spring AI + 大模型 | 智能助手 |
| EasyExcel | Excel 导出 |
| Lombok | 代码简化 |

### 前端 (ltms-web)
| 技术 | 说明 |
|------|------|
| Vue 3 + TypeScript | 前端框架 |
| Vite | 构建工具 |
| Element Plus | UI 组件库 |
| ECharts | 图表 |
| Pinia | 状态管理 |
| Vue Router | 路由 |
| Axios | HTTP 请求 |

---

## 三、项目结构

```
LTManagenmentSystem/
├── ltms-server/                          # 后端 Spring Boot 项目
│   ├── pom.xml
│   └── src/main/java/com/sdut/ltms/
│       ├── LtmsApplication.java          # 启动类
│       ├── common/                       # 公共类
│       │   ├── R.java                    # 统一响应体
│       │   ├── BusinessException.java    # 业务异常
│       │   ├── GlobalExceptionHandler.java
│       │   └── enums/                    # 枚举（角色、任务状态等）
│       ├── config/                       # 配置类
│       │   ├── SecurityConfig.java       # Security 安全配置 ⭐
│       │   ├── CorsConfig.java           # 跨域配置
│       │   ├── MyBatisPlusConfig.java    # 分页插件
│       │   └── DataInitializer.java     # 测试数据初始化
│       ├── entity/                       # 实体类
│       │   ├── User.java                 # 用户
│       │   ├── TransportTask.java        # 运输任务
│       │   ├── Vehicle.java              # 车辆
│       │   ├── Driver.java               # 司机
│       │   ├── Settlement.java           # 结算单
│       │   └── ChatHistory.java          # AI对话记录
│       ├── dto/                          # 请求/响应 DTO
│       ├── mapper/                       # MyBatis-Plus Mapper
│       ├── service/                      # 业务逻辑层
│       └── controller/                   # REST 控制器
│
├── ltms-web/                             # 前端 Vue 3 项目
│   ├── index.html                        # 入口 HTML
│   ├── vite.config.ts                    # Vite 配置
│   └── src/
│       ├── main.ts                       # 应用启动
│       ├── App.vue                       # 根组件
│       ├── router/
│       │   └── index.ts                  # 路由配置（admin + company） ⭐
│       ├── store/
│       │   ├── user.ts                   # 用户状态（登录/退出） ⭐
│       │   └── app.ts                    # 应用状态（侧边栏折叠）
│       ├── utils/
│       │   └── auth.ts                   # Token/角色工具函数 ⭐
│       ├── api/                          # API 接口封装
│       ├── components/layout/            # 布局组件
│       │   ├── AdminLayout.vue           # 管理端布局
│       │   ├── AdminSidebar.vue          # 管理端菜单
│       │   ├── AdminHeader.vue           # 管理端顶部栏
│       │   ├── CompanyLayout.vue         # 公司端布局
│       │   ├── CompanySidebar.vue        # 公司端菜单
│       │   └── CompanyHeader.vue         # 公司端顶部栏
│       └── views/                        # 页面视图
│           ├── login/LoginView.vue       # 登录页
│           ├── dashboard/DashboardView.vue # 工作台
│           ├── task/                     # 运输任务
│           │   ├── TaskList.vue          # 任务列表
│           │   └── TaskDetail.vue        # 任务详情
│           ├── vehicle/VehicleList.vue   # 车辆管理（仅管理端）
│           ├── driver/DriverList.vue     # 司机管理（仅管理端）
│           ├── settlement/SettlementList.vue # 费用结算（仅管理端）
│           ├── report/ReportView.vue     # 报表统计（仅管理端）
│           └── aichat/AiChatView.vue     # 智能助手
```

---

## 四、路由设计

系统使用**单页面 + 角色路由**架构。登录后根据角色自动进入对应端。

```
/login                          # 登录页（公用）
/admin/*                        # 管理端（需 ADMIN 角色）
  ├── /admin/dashboard           # 工作台
  ├── /admin/tasks               # 运输任务列表
  ├── /admin/tasks/:id           # 任务详情
  ├── /admin/vehicles            # 车辆管理
  ├── /admin/drivers             # 司机管理
  ├── /admin/settlements         # 费用结算
  ├── /admin/reports             # 报表统计
  └── /admin/ai-chat             # 智能助手
/company/*                      # 公司端（需 COMPANY 角色）
  ├── /company/dashboard         # 工作台
  ├── /company/tasks             # 运输任务列表
  ├── /company/tasks/:id         # 任务详情
  └── /company/ai-chat           # 智能助手
```

**路由守卫逻辑**（`router/index.ts`）：
- 未登录访问任何页面 → 跳转 `/login`
- 管理员访问 `/company/*` → 自动跳转 `/admin/dashboard`
- 公司用户访问 `/admin/*` → 自动跳转 `/company/dashboard`
- 已登录访问 `/login` → 根据角色跳转到对应工作台

---

## 五、API 接口与权限

**Base URL**: `http://localhost:8082/api/v1`

### 5.1 认证接口（无需登录）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/auth/login` | 用户登录，返回 JWT Token |

请求体：
```json
{ "username": "admin", "password": "admin123" }
```

响应：
```json
{
  "code": 200,
  "data": {
    "token": "eyJ...",
    "userId": 1,
    "username": "admin",
    "realName": "系统管理员",
    "role": "ADMIN"
  }
}
```

### 5.2 运输任务接口

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/tasks` | ADMIN, COMPANY | 分页查询任务列表 |
| GET | `/tasks/{id}` | ADMIN, COMPANY | 任务详情 |
| POST | `/tasks` | ADMIN | 创建任务 |
| PUT | `/tasks/{id}` | ADMIN | 编辑任务 |
| DELETE | `/tasks/{id}` | ADMIN | 删除任务 |
| PUT | `/tasks/{id}/status` | ADMIN, COMPANY | 更新任务状态 |
| GET | `/tasks/{id}/status-logs` | ADMIN, COMPANY | 状态变更记录 |
| PUT | `/tasks/{id}/assign` | ADMIN | 分配司机车辆 |

### 5.3 车辆管理接口（仅 ADMIN）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/vehicles` | 分页查询车辆 |
| GET | `/vehicles/all` | 全部空闲车辆 |
| POST | `/vehicles` | 录入车辆 |
| PUT | `/vehicles/{id}` | 更新车辆 |
| DELETE | `/vehicles/{id}` | 删除车辆 |

### 5.4 司机管理接口（仅 ADMIN）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/drivers` | 分页查询司机 |
| GET | `/drivers/all` | 全部空闲司机 |
| POST | `/drivers` | 添加司机 |
| PUT | `/drivers/{id}` | 更新司机 |
| DELETE | `/drivers/{id}` | 删除司机 |

### 5.5 费用结算接口（仅 ADMIN）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/settlements/calculate/{taskId}` | 计算费用 |
| POST | `/settlements/generate/{taskId}` | 生成结算单 |
| PUT | `/settlements/{id}/confirm` | 确认结算 |
| GET | `/settlements` | 结算单列表 |
| GET | `/settlements/{id}` | 结算单详情 |

### 5.6 报表接口

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/reports/task-summary` | ADMIN, COMPANY | 任务统计（工作台使用） |
| GET | `/reports/driver-performance` | ADMIN | 司机绩效 |
| GET | `/reports/cost-summary` | ADMIN | 费用汇总 |
| GET | `/reports/export/tasks` | ADMIN | 导出任务报表 |
| GET | `/reports/export/settlements` | ADMIN | 导出结算报表 |

### 5.7 AI 智能助手接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/ai/chat` | 智能问答（非流式） |
| POST | `/ai/chat/stream` | 智能问答（SSE 流式） |
| GET | `/ai/history` | 对话历史 |

---

## 六、核心业务流程

### 6.1 运输任务生命周期

```
管理员创建任务 → [待发货]
    │
    ├── 管理员分配司机+车辆
    │
    └── 运输公司点击"开始运输" → [运输中]
            │
            └── 运输公司点击"确认送达" → [已送达]
                    │
                    └── 管理员进行费用结算
```

### 6.2 角色分工

**管理员 (ADMIN)**：
- 创建、编辑、删除运输任务
- 为待发货任务分配司机和车辆
- 管理车辆信息（CRUD）
- 管理司机信息（CRUD）
- 计算费用、生成结算单、确认结算
- 查看报表统计（任务统计、司机绩效、费用汇总）
- 导出 Excel 报表

**运输公司 (COMPANY)**：
- 查看分配给自己公司的运输任务
- 更新任务状态：待发货 → 运输中 → 已送达
- 查看任务详情和状态变更记录
- 查看工作台统计面板
- 使用 AI 智能助手

---

## 七、启动与运行

### 前置条件
- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+

### 1. 初始化数据库

创建 MySQL 数据库 `ltms`，系统启动时会自动建表并插入测试数据。

### 2. 启动后端

```bash
cd ltms-server
mvn spring-boot:run
# 默认端口 8082，数据库配置见 application.yml
```

### 3. 启动前端

```bash
cd ltms-web
npm install
npm run dev
# 默认端口 5173，自动代理 /api 到 localhost:8082
```

### 4. 访问

浏览器打开 `http://localhost:5173`
- 管理员：admin / admin123
- 运输公司：company / company123

---

## 八、权限设计说明

权限控制分为两层：

**1. Spring Security 配置层**（`SecurityConfig.java`）：
- URL 级别的角色限制（`hasRole("ADMIN")`）
- JWT Token 无状态认证
- 对 `/api/v1/vehicles/**`, `/api/v1/drivers/**`, `/api/v1/settlements/**` 强制要求 ADMIN 角色

**2. 方法级注解层**（`@PreAuthorize`）：
- 控制器方法级别的角色控制
- 例如创建任务 `@PreAuthorize("hasRole('ADMIN')")`
- 更新状态 `@PreAuthorize("hasAnyRole('ADMIN', 'COMPANY')")`

**前端路由守卫**（`router/index.ts`）：
- 路由 meta.role 标记路由所属角色
- 管理员访问公司路由 → 重定向到管理端
- 公司用户访问管理路由 → 重定向到公司端

---

## 九、数据库表

| 表名 | 说明 |
|------|------|
| `ltms_user` | 用户表 |
| `ltms_transport_task` | 运输任务表 |
| `ltms_vehicle` | 车辆表 |
| `ltms_driver` | 司机表 |
| `ltms_settlement` | 结算单表 |
| `ltms_cost_config` | 费用配置表 |
| `ltms_transport_status_log` | 任务状态变更记录 |
| `ltms_chat_history` | AI 对话历史 |
"# LTManagenmentSystem" 
"# LTManagenmentSystem" 
"# LTManagenmentSystem" 
