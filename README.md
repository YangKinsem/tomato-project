# 番茄时钟（Tomato）

一个集 **番茄专注计时** 与 **AI 智能助手** 于一体的应用。在传统番茄时钟（专注计时、待办、标签、统计）基础上，接入了大模型（LLM），支持通过自然语言对话查询专注数据、管理待办事项。

- 前端：React 18 + TypeScript + Vite + Ant Design + Capacitor（可打包 Android）
- 后端：Spring Boot 3 + Java 21 + JPA + MySQL
- AI 服务：Python + FastAPI + LangChain（DeepSeek）
- 部署：Docker Compose 四容器编排 + Nginx 反向代理

---

## 功能特性

- **专注计时**：番茄专注记录，支持开始/结束、中断状态与时长统计。
- **待办事项**：创建、更新、删除（归档）、状态流转（`pending` / `in_progress` / `completed` / `archived`）。
- **标签管理**：系统预设标签 + 用户自定义标签。
- **专注时长预设**：专注页面可选的时间档位。
- **专注统计**：按日 / 周 / 月维度统计专注次数、时长、完成率，及标签分布。
- **用户体系**：注册 / 登录，JWT 鉴权。
- **AI 智能助手**：通过自然语言对话操作上述数据 —— 查询专注统计、待办、标签、时长预设，以及创建 / 更新 / 归档待办（Function Calling 实现）。

---

## 系统架构

系统由三个服务串联，通过 Nginx 统一对外：

```
                 ┌──────────────────────────────┐
                 │        浏览器 / App (React)    │
                 └───────┬──────────────┬───────┘
                         │ /ai (SSE)    │ /v1 (REST)
                         ▼              ▼
                 ┌──────────────────────────────┐
                 │          Nginx（反向代理）      │
                 └───────┬──────────────┬───────┘
                         │ /ai/         │ /v1/
                         ▼              ▼
              ┌─────────────────┐   ┌──────────────────────┐
              │  AI 服务 (Python) │   │   业务后端 (Java)     │
              │  FastAPI+LangChain│──▶│   Spring Boot + JPA   │
              └────────┬────────┘   └───────────┬──────────┘
                       │ SQLite                  │ JDBC
                       ▼                         ▼
               ai_agent_data 卷           ┌────────────┐
                                         │  MySQL 8.0  │
                                         └────────────┘
```

| 服务 | 技术栈 | 说明 |
|------|--------|------|
| `tomato-app` | React + TypeScript + Vite | 前端 SPA，也用于打包 Android |
| `tomato-svc` | Spring Boot + Java 21 + JPA | 业务后端，提供 REST 接口 |
| `ai-agent` | FastAPI + LangChain | AI 服务，把自然语言翻译成对 Java 接口的调用 |
| `nginx` | Nginx | 托管前端静态资源 + 反向代理 `/v1`、`/ai` |

> 关键设计：AI 服务**不直接操作业务数据库**，而是通过 HTTP 调用 Java 后端既有的 REST 接口完成数据读写。这样 AI 复用已有能力，Java 业务逻辑零侵入。详细讲解见 [docs/AI改造学习文档.md](docs/AI改造学习文档.md)。

---

## 技术栈

| 层 | 技术 |
|----|------|
| 前端 | React 18、TypeScript、Vite 6、Ant Design 5、Tailwind CSS 3、Zustand、React Router、Capacitor 8、`@microsoft/fetch-event-source` |
| 后端 | Java 21、Spring Boot 3.5、Spring Web、Spring Data JPA、Spring Security、MySQL 8、JJWT、springdoc-openapi |
| AI 服务 | Python 3.12、FastAPI、LangChain（`langchain-openai` / `langchain-core`）、DeepSeek、`sse-starlette`、`httpx`、`PyJWT`、SQLite |
| 部署 | Docker、Docker Compose、Nginx |

---

## 目录结构

```
tomato/
├── tomato-app/            # 前端（React + Vite + Capacitor）
├── tomato-svc/
│   └── tomato/            # 后端（Spring Boot）
├── ai-agent/              # AI 服务（FastAPI + LangChain）
├── nginx/                 # Nginx 配置与前端构建 Dockerfile
├── docs/                  # 文档
├── docker-compose.yml     # 容器编排
├── .env.example           # 环境变量示例
├── .dockerignore
└── .gitignore
```

---

## 快速开始

### 方式一：Docker 一键部署（推荐）

**前置条件**：安装 Docker 及 Docker Compose。

```bash
# 1. 克隆仓库
git clone <your-repo-url>
cd tomato

# 2. 准备环境变量
cp .env.example .env
# 编辑 .env，至少填写 DEEPSEEK_API_KEY（AI 功能必需）

# 3. 构建并启动所有服务
docker compose up -d --build

# 4. 访问
# 前端：http://localhost:8080
```

启动后共 4 个容器：`nginx`（8080）、`java`（8088，仅内网）、`ai-agent`（8000，仅内网）、`mysql`（3306，仅内网）。

### 方式二：本地分模块开发

**前置条件**：Node.js 20+、JDK 21、Maven 3.9+、Python 3.12、MySQL 8。

**1. 前端**

```bash
cd tomato-app
npm install
npm run dev          # http://localhost:5173
```

开发环境通过 Vite 代理转发 `/v1`、`/ai` 到后端（见 `tomato-app/vite.config.ts`，如需本地联调请将 `proxy` 的 `target` 改为本地后端地址）。

**2. 业务后端**

```bash
cd tomato-svc/tomato
# 先准备 MySQL，并通过环境变量 DB_URL / DB_USERNAME / DB_PASSWORD 指定连接
mvn spring-boot:run   # http://localhost:8088/v1
```

**3. AI 服务**

```bash
cd ai-agent
pip install -r requirements.txt
# 配置环境变量 DEEPSEEK_API_KEY、JAVA_BASE_URL、JWT_SECRET
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

> 本地分模块开发时，注意三端需共享同一个 `JWT_SECRET`，否则 AI 服务无法校验前端签发的 token。

---

## 环境变量说明

根目录 `.env` 用于 `docker-compose.yml`，主要变量如下（完整示例见 `.env.example`）：

| 变量 | 说明 | 必填 | 默认值 |
|------|------|------|--------|
| `DEEPSEEK_API_KEY` | DeepSeek API Key（OpenAI 兼容） | AI 功能必填 | 无 |
| `JWT_SECRET` | JWT 签名密钥，需 ≥ 32 字节，Java 与 Python 共享 | 必填 | 无（缺失则服务启动失败） |
| `MYSQL_ROOT_PASSWORD` | MySQL root 密码 | 可选 | `123456` |

Java 后端还支持通过环境变量覆盖数据库连接（容器内默认走 `mysql` 服务名）：

| 变量 | 说明 |
|------|------|
| `DB_URL` | JDBC 连接串 |
| `DB_USERNAME` | 数据库用户名 |
| `DB_PASSWORD` | 数据库密码 |

---

## API 文档

- **业务后端（Java）**：部署后访问 Swagger UI —— `http://localhost:8080/v1/swagger-ui.html`（本地开发为 `http://localhost:8088/v1/swagger-ui.html`）。
- **AI 服务（Python）**：聊天接口 `POST /ai/chat`（SSE 流式），会话管理 `GET /ai/sessions`、`GET /ai/sessions/{id}/messages`、`DELETE /ai/sessions/{id}`。

---

## 相关文档

- [项目 AI 改造学习文档](docs/AI改造学习文档.md)：详细讲解架构演进、核心链路、Function Calling 与工程化踩坑。
