# 番茄时钟 APP（后端服务）

番茄时钟专注管理 APP 的后端服务，基于 Spring Boot 构建，提供用户认证、专注标签、预设任务、专注记录与统计等 RESTful API。

## 项目定位

为番茄时钟 APP 提供后端能力支撑，包括：用户注册/登录（JWT 认证）、专注标签管理、预设任务（Todo List）管理、专注记录与统计、专注时长配置以及用户个性化设置。

## 技术栈

- **框架**：Spring Boot 3.5.3
- **语言**：Java 21
- **数据访问**：Spring Data JPA
- **安全认证**：Spring Security + JWT（jjwt 0.11.5）
- **数据库**：MySQL 8.0
- **API 文档**：springdoc-openapi 2.3.0（Swagger）
- **构建工具**：Maven（含 wrapper）
- **测试数据库**：H2（内存数据库）

## 目录结构

```
tomato/
├── dosc/                              # 项目文档（PRD、接口设计等）
├── src/
│   ├── main/
│   │   ├── java/com/clock/tomato/
│   │   │   ├── config/                # 配置与数据初始化
│   │   │   ├── controller/            # REST 控制器
│   │   │   ├── exception/             # 全局异常处理
│   │   │   ├── filter/                # JWT 认证过滤器
│   │   │   ├── pojo/                  # DTO / 实体(PO) / VO
│   │   │   ├── repository/            # 数据访问层
│   │   │   ├── service/               # 业务逻辑层（含 impl）
│   │   │   ├── util/                  # 工具类
│   │   │   ├── SecurityConfig.java    # 安全配置
│   │   │   └── TomatoApplication.java # 启动类
│   │   └── resources/
│   │       ├── application.properties # 应用配置
│   │       ├── tableCreate.sql        # 建表脚本
│   │       ├── demoData.sql           # 示例数据
│   │       └── messages*.properties   # 国际化消息
│   └── test/                          # 单元/集成测试
├── pom.xml
└── mvnw / mvnw.cmd                    # Maven wrapper
```

## 主要 API 模块

| 模块 | 说明 |
| --- | --- |
| User（用户） | 注册、登录、个人信息、个人设置 |
| Task（任务） | 预设事项（Todo List）管理 |
| Tag（标签） | 专注标签管理 |
| Record（记录） | 专注记录与统计 |
| Duration（时长） | 专注时长配置 |

## 环境要求

- JDK 21
- Maven 3.8+（或使用项目自带的 `mvnw`）
- MySQL 8.0

## 快速开始

### 1. 准备数据库

在 MySQL 中创建数据库（名称与 `application.properties` 中的配置一致，默认为 `tomato`）：

```sql
CREATE DATABASE IF NOT EXISTS tomato DEFAULT CHARACTER SET utf8mb4;
```

表结构默认由 JPA 自动创建（`ddl-auto=update`），也可手动执行 [tableCreate.sql](src/main/resources/tableCreate.sql)。

### 2. 修改配置

根据本地环境修改 [application.properties](src/main/resources/application.properties) 中的数据库账号、密码等信息。

### 3. 启动服务

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

启动成功后，服务监听 `http://localhost:8088/v1`。

## API 文档

启动后访问 Swagger UI：

- Swagger UI：http://localhost:8088/v1/swagger-ui.html
- OpenAPI JSON：http://localhost:8088/v1/api-docs

## 测试

```bash
# Windows
mvnw.cmd test

# Linux / macOS
./mvnw test
```

测试使用 H2 内存数据库，无需额外配置 MySQL。

## 相关文档

- [产品需求文档（PRD）](dosc/prd.md)
- [接口文档](dosc/apiDoc.md)
- [数据库表设计](dosc/tableDesign.md)

前端工程见 [tomato-app](../../tomato-app)。
