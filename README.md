# Ader CRM 开发文档

## 1. 项目简介 (Project Introduction)
Ader CRM 是一个基于 Spring Boot 3.5.8 和 JDK 21 构建的模块化客户关系管理系统。
项目采用 **领域驱动设计 (DDD)** 思想，根据业务领域划分模块，集成 JWT 认证、多租户支持、Swagger 接口文档等企业级功能。

## 2. 技术栈 (Tech Stack)
- **开发语言**: Java 21
- **核心框架**: Spring Boot 3.5.8
- **数据存储**: PostgreSQL 15+
- **缓存中间件**: Redis 7+
- **ORM 框架**: Spring Data JPA
- **安全框架**: Spring Security + JWT
- **API 文档**: SpringDoc (Swagger 3)
- **构建工具**: Maven

## 3. 领域模型与模块划分 (Domain Model & Modules)
基于 DDD 领域划分，项目结构如下：

### 3.1 领域图 (Domain Map)
- **外贸CRM (A)**
    - **核心子域 (B)**
        - B1: 客户管理 (Customer) -> `ader-customer`
        - B2: 订单管理 (Order) -> `ader-order`
        - B3: 产品目录 (Product) -> `ader-product`
    - **支撑子域 (C)**
        - C1: 用户与权限 (User & Perms) -> `ader-system`
        - C2: 业务报表 (Report) -> `ader-report`
        - C3: 系统集成 (Integration) -> `ader-integration`
    - **通用子域 (D)**
        - D1: 认证授权 (Auth) -> `ader-auth`
        - D2: 数据同步 (Sync) -> `ader-sync`
        - D3: 文件服务 (File) -> `ader-file`

### 3.2 模块结构 (Module Structure)
| 模块名称 | 说明 | 依赖关系 |
| :--- | :--- | :--- |
| **ader-common** | **公共基础**：Result, Utils, Constants | 无 |
| **ader-framework** | **技术底座**：Security Config, Tenant, Exception Handler | 依赖 ader-common |
| **ader-system** | **C1 用户权限**：用户、角色、菜单管理 | 依赖 ader-framework |
| **ader-auth** | **D1 认证授权**：登录、Token生成、SSO对接 | 依赖 ader-system |
| **ader-customer** | **B1 客户管理**：客户全生命周期管理 | 依赖 ader-framework |
| **ader-order** | **B2 订单管理**：订单处理、状态流转 | 依赖 ader-framework |
| **ader-product** | **B3 产品目录**：产品信息、分类、价格 | 依赖 ader-framework |
| **ader-report** | **C2 业务报表**：统计分析、报表生成 | 依赖 ader-framework |
| **ader-integration** | **C3 系统集成**：第三方API集成 (ERP, 邮件等) | 依赖 ader-framework |
| **ader-sync** | **D2 数据同步**：多源数据同步任务 | 依赖 ader-framework |
| **ader-file** | **D3 文件服务**：OSS, 本地文件上传下载 | 依赖 ader-framework |
| **ader-start** | **启动入口**：Application, application.yml | 依赖所有业务模块 |

## 4. 包结构规范 (Package Structure - DDD)
每个业务模块内部严格遵循 DDD 分层架构：

```
com.ader.crm.{module}
├── interfaces      # 用户接口层 (Interface Layer)
│   ├── web         # Rest Controller
│   └── facade      # Facade 接口 (可选)
├── application     # 应用层 (Application Layer)
│   ├── service     # 应用服务 (Application Service, 事务控制)
│   ├── dto         # 数据传输对象 (DTO)
│   └── assembler   # DTO/Entity 转换器
├── domain          # 领域层 (Domain Layer)
│   ├── entity      # 领域实体 (Entity)
│   ├── repository  # 仓储接口 (Repository Interface)
│   └── service     # 领域服务 (Domain Service, 复杂业务逻辑)
└── infrastructure  # 基础设施层 (Infrastructure Layer)
    ├── repository  # 仓储实现 (Repository Impl)
    └── util        # 模块内部工具
```

## 5. 环境搭建 (Setup)
1.  **启动基础设施**: `docker-compose up -d` (PostgreSQL, Redis)
2.  **构建项目**: `mvn clean install`
3.  **启动应用**: 运行 `ader-start` 下的 `AderCrmApplication`。
4.  **API 文档**: `http://localhost:8080/swagger-ui.html`

## 6. 开发规范 (Development Standards)
-   **统一响应**: 必须返回 `Result<T>`。
-   **异常处理**: 抛出 `RuntimeException`，由全局处理器捕获。
-   **代码风格**: 遵循 Google Java Style，类名 PascalCase，方法名 camelCase。
-   **提交信息**: `<type>(<scope>): <subject>` (e.g., `feat(order): add create order api`)

## 7. 部署与安全 (Deployment & Security)

### 7.1 密钥管理 (Key Management)
- **JWT Secret**: 生产环境必须修改 `jwt.secret`。建议使用环境变量注入：
  ```bash
  export JWT_SECRET="YOUR_SECURE_HEX_STRING_AT_LEAST_64_BYTES"
  java -jar ader-crm.jar
  ```
- **数据库密码**: 不要将真实密码提交到代码库，使用环境变量或外部配置中心。

### 7.2 HTTPS 要求
- 由于 JWT 认证涉及 Token 传输，生产环境 **必须** 启用 HTTPS。
- 建议在 Nginx 层配置 SSL 证书，反向代理到后端服务。

### 7.3 审计日志
- 关键操作（登录、登出、权限变更）已记录在审计日志中，建议对接 ELK 或其他日志分析平台。

### 7.4 测试资源
- **Postman 集合**: `docs/postman/Ader_CRM_Auth.postman_collection.json` 可用于测试认证接口。
---
**注意**: 新增模块时，请务必在 Root `pom.xml` 和 `ader-start` 依赖中注册。
