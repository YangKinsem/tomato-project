# 项目 AI 改造学习文档

> 面向人群：前端工程师，正在向 AI 应用工程师转型。
> 本文以「番茄时钟」项目为样本，复盘一次从「纯前后端 CRUD」到「具备 AI 对话能力」的改造全过程。
> 写作风格：**教学讲解 + 逐文件精读** 结合 —— 先讲清"为什么这样做"，再落到"代码里长什么样"。

---

## 0. 前置说明

### 0.1 改造前后对比

| 维度 | 改造前 | 改造后 |
|------|--------|--------|
| 用户入口 | 页面表单 + 按钮 | 页面表单 + 按钮 + **AI 对话**（自然语言操作） |
| 交互方式 | 精确操作（选状态、填字段） | 模糊意图（"帮我加个写周报的待办"） |
| 后端能力 | Java 提供 REST 接口 | Java 提供 REST 接口，**AI 服务作为"翻译官"调用这些接口** |
| 数据写入 | 只有前端手动写 | 前端手动写 + **LLM 通过工具写** |
| 部署形态 | 前后端两件套 | 前后端 + AI 服务 + 反代，多容器编排 |

一句话概括本次改造的核心思想：

> **没有重写任何业务逻辑，而是在 Java 后端之上加了一层"AI 翻译层"，让 LLM 把自然语言翻译成对既有 REST 接口的调用。**

这是最优雅、也最务实的 AI 改造方式——**AI 复用已有能力，而不是 AI 重新实现一遍业务**。

### 0.2 真实落地范围（避免读者误读）

本文档基于项目实际代码撰写，需要如实说明两点：

1. **Function Calling 已完整落地**：查询专注统计、待办列表、标签、时长预设，以及创建/更新/归档待办，全部通过 LLM 工具调用 Java 接口实现，可直接对话操作数据库。
2. **RAG 尚未落地**：全库搜索不到 embedding、向量库、文档切片相关代码。当前 AI 只拥有"工具能力"（能查数据库），**没有"知识能力"（不能基于你的私有资料回答）**。

因此第 3 章 RAG 只写「扩展展望」，不讲实现细节。这一点与很多" AI 应用 = RAG + Function Calling"的通用叙事不同，本项目是**先做 Function Calling、RAG 留作后续**的典型阶段。

---

## 1. 整体架构演进

### 1.1 三层架构总览

改造后系统由三个"语言"的服务串联，各司其职：

```
┌─────────────────────────────────────────────────────────┐
│                      用户浏览器 (React)                    │
│      ChatPanel.tsx / ChatFAB.tsx / api/ai.ts            │
└───────────────┬──────────────────────┬──────────────────┘
                │ /ai (SSE 流式)        │ /v1 (REST JSON)
                ▼                        ▼
        ┌──────────────┐        ┌──────────────────┐
        │   Nginx 反代  │        │   Nginx 反代      │
        └──────┬───────┘        └────────┬─────────┘
               │                         │
               ▼                         ▼
     ┌──────────────────┐      ┌──────────────────────┐
     │  AI 服务 (Python) │      │  业务后端 (Java)      │
     │  FastAPI+LangChain│─────▶│  Spring Boot + JPA    │
     │  chat.py 编排     │ httpx│  TaskController 等    │
     └────────┬─────────┘      └──────────┬───────────┘
              │ SQLite                     │ JDBC
              ▼                            ▼
        ai_agent_data 卷            ┌──────────────┐
        (会话历史)                   │   MySQL 8.0   │
                                    └──────────────┘
```

**三个关键角色：**

1. **React 前端**：负责 UI 与流式渲染，既直接调 Java 接口（老功能），也调 AI 服务（新功能）。
2. **Python AI 服务**：本次改造的**新增核心**。它不碰业务数据库，只做三件事——接收自然语言、调 LLM 做意图识别、把识别出的意图转成对 Java 接口的 HTTP 调用。
3. **Java 后端**：**几乎没变**，依旧提供 REST 接口，只是多了一批由 AI 服务发起的调用。

### 1.2 为什么要在中间加一层 Python？

这是前端工程师最容易问的问题："Java 不能直接调 LLM 吗？为什么非得加个 Python 服务？"

答案是**生态**，不是能力。理由有三：

1. **LangChain 的 Python 生态最成熟**。`ChatOpenAI`、`@tool` 装饰器、`bind_tools`、消息模型（`SystemMessage`/`HumanMessage`/`AIMessage`/`ToolMessage`）这套工具循环的封装，Python 侧最完善，几十行就能写出来。
2. **解耦 LLM 与业务**。LLM 供应商、模型、提示词随时会换，隔离在一个独立服务里，Java 业务代码零感知。AI 服务挂了也不影响老功能。
3. **独立伸缩与独立限流**。LLM 调用慢、贵、易超时，和短平快的 CRUD 接口放在一起会互相拖累。拆开后可以单独给 AI 服务配超时、限流、降级。

> 一句话：**Java 负责"可靠地做业务"，Python 负责"聪明地理解用户"**，两者通过 HTTP + JSON 契约松耦合。

### 1.3 部署形态：四容器编排

`docker-compose.yml` 定义了 4 个服务：

| 服务 | 镜像/构建 | 职责 | 关键配置 |
|------|-----------|------|----------|
| `nginx` | 自建 | 反向代理 + 静态托管 | 宿主机 8080 → 容器 80 |
| `java` | 自建 | 业务后端 | 依赖 mysql 健康检查 |
| `ai-agent` | 自建 | AI 服务 | 挂 `ai_agent_data` 卷持久化 SQLite |
| `mysql` | `mysql:8.0` | 业务数据库 | 挂 `mysql_data` 卷 |

**nginx 的路由分发（`nginx/conf.d/default.conf`）** 是整个架构的"总调度"：

```
/       → 前端静态资源（SPA 回退到 index.html）
/v1/    → java:8088（业务接口）
/ai/    → ai-agent:8000（AI 接口，SSE 特配）
```

注意 `ai-agent` 的 FastAPI 里路由挂的是 `/ai` 前缀（见 `main.py`），nginx 转发到 `ai-agent:8000` 时保留了 `/ai` 路径，所以后端收到的路径恰好是 `/ai/chat`，前后端路径天然对齐。

### 1.4 数据流总览（一图流）

```
用户输入一句话
    │
    ▼
前端 ChatPanel  →  POST /ai/chat (SSE)  →  Nginx(关缓冲)  →  FastAPI chat.py
    │                                                          │
    │                                                    1. 校验 token → userId
    │                                                    2. 加载/新建会话历史
    │                                                    3. 组装 System+历史+当前问题
    │                                                    4. bind_tools 后 ainvoke
    │                                                          │
    │                                               LLM 决定：要不要调工具？
    │                                          ┌───────────────┴───────────────┐
    │                                          │ 要调工具                      │ 不要调工具
    │                                          ▼                               ▼
    │                                    执行 @tool → httpx 调 Java      astream 流式输出文本
    │                                          │                               │
    │                                          └── 结果作为 ToolMessage 回喂 ──┘
    │                                                          │
    │◀────────────────  SSE 事件流（text/done/tool_call...）────┘
    ▼
前端逐字增量渲染 + 写操作后触发页面刷新
```

这条链路会在下一章逐节点拆解。

---

## 2. 核心链路剖析（重点）

这是全文最核心的一章。我们把"用户发一句话 → 数据落库 → 流式渲染"这条链路拆成 8 个节点，逐个讲清**发生了什么、代码在哪、为什么这样设计**。

> 全链路源码入口：前端 `ChatPanel.tsx` 的 `handleSend` → `ai.ts` 的 `sendChatMessage` → 后端 `chat.py` 的 `chat` 端点 → `_run_agent`。

### 节点 1：前端发起

用户输入"添加待办：写周报"，回车触发 `ChatPanel.tsx` 的 `handleSend`：

```ts
const handleSend = async (raw?: string) => {
  const text = (raw ?? input).trim()
  if (!text || sending) return

  // 先本地乐观渲染：一条 user 消息 + 一条空 assistant 占位
  const userMsg = { id: genId(), role: 'user', text, status: 'done' }
  const assistantMsg = { id: genId(), role: 'assistant', text: '', status: 'streaming' }
  assistantIdRef.current = assistantMsg.id
  setMessages((prev) => [...prev, userMsg, assistantMsg])
  ...
}
```

**设计要点：乐观渲染 + 占位气泡。** 用户消息立即上屏，AI 回复先放一个"正在思考…"的空气泡，后续每个 SSE 事件都通过 `assistantMsg.id` 精准 `patchMessage` 更新这条气泡。这样做的好处是**用户体感零延迟**，LLM 首 token 还没回来时界面已经有反馈了。

### 节点 2：鉴权

前端 `ai.ts` 在发起 SSE 请求时，把登录 token 放在**请求头 `token`** 里（不是标准 `Authorization`）：

```ts
await fetchEventSource(`${AI_BASE_URL}/chat`, {
  method: 'POST',
  headers: { 'Content-Type': 'application/json', token },
  body: JSON.stringify({ message, session_id: sessionId }),
  ...
})
```

后端 `chat.py` 拿 token 调 `auth.py` 的 `get_user_id_from_token`，用 `jwt` 库校验签名并解出 `userId`：

```python
user_id = get_user_id_from_token(token)
```

`auth.py` 里解的是 `payload["sub"]`（subject），这与 Java 侧 `JwtUtil.generateToken` 把 `userId` 写进 `setSubject` 完全对应。**两边共享同一个 `jwt_secret`**（见 `config.py` 与 `docker-compose.yml` 里的 `JWT_SECRET` 环境变量），所以 Python 能直接校验 Java 签发的 token，无需再问 Java "这个 token 是谁"。

### 节点 3：会话加载 / 新建

`_run_agent` 开头决定是复用旧会话还是新建：

```python
if session_id and session_exists(session_id, user_id):
    history = get_messages(session_id, user_id)
else:
    session_id = create_session(user_id, message)
    history = []
    yield _sse("session_id", {"session_id": session_id})
```

- 前端第一次发消息时 `session_id` 为 `undefined`，后端就新建会话，并通过 SSE 的 `session_id` 事件把新 ID 回传，前端保存下来，后续消息都带上它，形成多轮对话。
- 新建会话时用**首条消息的前 20 个字符**当会话标题（见 `session_store.py` 的 `create_session`），这就是历史列表里显示的标题。

### 节点 4：时间注入

在组装消息前，`agent.py` 的 `build_system_prompt()` 会动态注入当前系统时间：

```python
now = datetime.now(_CST)  # 固定 UTC+8
weekday = "一二三四五六日"[now.weekday()]
return SYSTEM_PROMPT + f"\n当前系统时间：{now.strftime('%Y-%m-%d %H:%M')}（星期{weekday}，中国标准时间）。用户提到的时间（今天/明天/本周/周几等）请以该时间为准。"
```

**这是番茄时钟这类"时间敏感"应用的必修课。** LLM 本身没有"现在几点"的概念，模型参数里也没有实时时钟。用户说"我今天专注了多久"时，LLM 不知道"今天"是哪天，必须把时间注入到提示词里，并显式告诉它"以该时间为准"。

> 这里有个容易踩的坑：容器默认是 UTC 时区，如果直接 `datetime.now()` 拿到的是 UTC 时间，比北京时间慢 8 小时。所以代码用 `timezone(timedelta(hours=8))` **显式指定中国标准时间**，而不是依赖宿主机的时区设置。

### 节点 5：LLM 意图识别（工具循环的核心）

这是整个改造的"心脏"。`_run_agent` 用一个 **`while True` 手写循环**来实现"思考 → 调工具 → 再思考 → …"的 Agent 行为：

```python
llm = build_llm()
tools = build_read_tools(token) + build_write_tools(token)
llm_with_tools = llm.bind_tools(tools)   # 把工具"告诉" LLM

messages = [SystemMessage(content=build_system_prompt())]
messages.extend(_build_history_messages(history))
messages.append(HumanMessage(content=message))

while True:
    resp = await llm_with_tools.ainvoke(messages)  # 非流式探测

    if resp.tool_calls:
        # LLM 决定调工具 → 逐个执行 → 结果回喂
        messages.append(resp)
        for tc in resp.tool_calls:
            result = await tools_by_name[tc["name"]].ainvoke(tc["args"])
            messages.append(ToolMessage(content=result, tool_call_id=tc["id"]))
        continue  # 回到循环开头，让 LLM 基于工具结果再思考

    # 没有 tool_calls → 进入流式输出最终回答
    full_text = ""
    async for chunk in llm_with_tools.astream(messages):
        ...
    break
```

这里有两个非常值得学的设计：

**① 探测与流式分离（两阶段）。**
第一阶段用 `ainvoke`（非流式）拿完整响应，判断有没有 `tool_calls`。因为要调工具时，LLM 只会返回"要调哪个工具、参数是什么"，**不产生面向用户的文本**，流式没有意义。只有确定"这一轮不调工具了"，才进入第二阶段用 `astream`（流式）逐字吐文本。这样既避免了无谓的流式开销，又保证了最终回答的实时性。

**② 工具循环是"多轮"，而不是"一次"调用。**
LLM 可能一次要调多个工具（比如"查一下我的待办，再统计下专注时长"），也可能调完一个工具后基于结果决定再调另一个。所以 `while True` + `continue` 的循环结构是必须的，它模拟了人类"边做边想"的过程。

> 补充：这里用的是 **LangChain 的 `bind_tools` + 手写循环**，而不是 LangChain 现成的 `AgentExecutor`/`create_tool_calling_agent`。原因在于现成 Agent 封装厚、黑盒多，而手写循环可控性更强（能精确控制 SSE 事件在哪一步发出、结果如何回喂）。对学习而言，手写循环也更能看清 Agent 的本质。

### 节点 6：工具执行（调用 Java 接口）

当 LLM 返回 `tool_calls` 时，后端通过 `tc["name"]` 找到对应工具，用 `tc["args"]` 执行。工具内部用 `httpx` 同步调用 Java 接口（见 `read_tools.py` / `write_tools.py`）：

```python
# write_tools.py 的 create_task 内部
return _call_json(token, "POST", "/tasks", body)
```

`_call_json` 构造 `http://java:8088/v1/tasks` 请求，带上 token 和 JSON body，拿到 Java 返回的 `{code, message, data}`。

**关键点：token 通过闭包注入。** `build_write_tools(token)` 在每次请求时用当前请求的 token 构建工具函数，token 被"锁"进闭包，LLM 看到的工具签名里**只有业务参数（title、tagId 等），没有 token**。这防止了 token 泄漏给 LLM，也保证了工具一定以当前用户的身份调用。

### 节点 7：数据落库

Java 侧收到请求后，走正常的 Spring 三层（Controller → Service → Repository → MySQL）。以 `create_task` 为例：

1. `TaskController.createTask` 拿 `@RequestBody TaskCreateDTO`，`AuthUtils.getCurrentUserId()` 取当前用户。
2. `TaskServiceImpl.createTask` 把 DTO 拷进实体 `FocusTask`，补齐 `userId`、`status="pending"`、`completedDuration=0`、时间戳，`save` 落库。
3. 返回 `ApiResponse.success(vo)`。

**注意：LLM 调 Java 接口时，`userId` 不是 LLM 传来的，而是 Java 自己从 token 里解出来的。** 所以 LLM 永远无法伪造"给别人创建待办"，安全性由 Java 侧兜底。这是"AI 调后端"的安全范式：**AI 只提供业务参数，身份与权限始终由后端从鉴权上下文里取，绝不信任 AI 传的身份信息。**

落库结果（`data` 字段）会被工具序列化后作为 `ToolMessage` 回喂给 LLM，LLM 据此生成"已帮你添加待办「写周报」"这样的自然语言回复。

### 节点 8：结果回流与流式渲染

后端全程用 SSE（Server-Sent Events）推送事件，前端 `ai.ts` 的 `onmessage` 根据事件名分发：

| 事件名 | 含义 | 前端处理 |
|--------|------|----------|
| `session_id` | 新会话 ID | 保存到 state，刷新历史列表 |
| `tool_call` | 开始调某个工具 | 显示"正在查询待办…"提示 |
| `tool_result` | 工具执行完 | 清除提示 |
| `text` | 一段文本增量 | 拼接到气泡文字末尾 |
| `done` | 本轮结束 | 标记完成，触发页面刷新 |
| `error` | 出错 | 显示错误 |

前端流式渲染的核心是 `onText` 回调里做**增量拼接**：

```ts
onText: (delta) => {
  patchMessage(assistantMsg.id, (m) => ({ ...m, text: m.text + delta }))
}
```

`patchMessage` 用 `setMessages` 的不可变更新，按 `id` 精准替换那一条 assistant 消息，把新 delta 拼到 `text` 末尾。因为 SSE 的 `text` 事件会高频推送小片段，界面就呈现出"逐字打字"的效果。

**节点 8 的隐藏细节：写操作后的页面联动。** 如果这一轮调用过写工具（`create_task`/`update_task`/`archive_task`），`onDone` 时前端会广播一个自定义事件：

```ts
if (wroteRef.current) {
  window.dispatchEvent(new CustomEvent('tomato:data-changed'))
  wroteRef.current = false
}
```

专注事项页监听这个事件主动刷新列表，这样"AI 里加了个待办，收起 AI 面板后页面立即能看到新数据"。`WRITE_NAMES` 集合 + `wroteRef` 记录"本轮是否写过"，避免只读查询也触发无谓刷新。

---

## 3. RAG 检索链路（扩展展望）

### 3.1 现状：为什么本项目暂不需要 RAG

当前 AI 助手的能力全部来自 **Function Calling**——它"懂"用户靠的是 LLM 的通用理解力，"拿数据"靠的是调用 Java 接口查 MySQL。这些数据是**结构化、实时、有权限边界**的，天然适合用工具查，而不是用 RAG 检索。

RAG 解决的是另一类问题：**"给 LLM 喂它训练时没见过、且不适合塞进提示词的私有非结构化知识"**。比如：

- 番茄钟使用手册、常见问题 FAQ
- 用户过往的专注复盘笔记
- 产品需求文档、团队规范

本项目目前没有这类"外部知识库"需求，所以 RAG 没有落地，是**合理的技术取舍**，不是缺陷。

### 3.2 如果要做 RAG，组件长什么样

供后续扩展参考，RAG 典型分「离线建库」和「在线召回」两段：

**离线建库（一次性 / 定时）：**

```
文档 → 切分(chunk) → embedding(向量化) → 向量库(存向量+原文)
```

- **切分**：把长文档按语义切成几百字的片段，切分策略直接影响召回质量。
- **Embedding**：用 embedding 模型把每段文本转成向量（如 `text-embedding-3-small`）。
- **向量库**：存储向量及对应原文，支持相似度检索（如 Chroma、Milvus、pgvector、FAISS）。

**在线召回（每次对话）：**

```
用户问题 → embedding 转成向量 → 向量库相似度检索 Top-K 片段 → 拼进提示词 → LLM 回答
```

### 3.3 RAG 与 Function Calling 的分工

两者不是二选一，而是**互补**，很多成熟 AI 应用同时具备：

| 维度 | Function Calling | RAG |
|------|------------------|-----|
| 解决的问题 | "帮我**做**一件事"（查/改结构化数据） | "基于资料**回答**一个问题"（非结构化知识） |
| 数据来源 | 后端实时接口 | 离线向量库 |
| 时效性 | 实时 | 取决于建库频率 |
| 结果可解释 | 是（明确调用接口） | 弱（靠相似度，可能有幻觉） |
| 落地成本 | 低（本项目已做） | 中高（需建库 + 维护） |

**扩展建议**：未来若要加 RAG，可沿用本项目 AI 服务的架构——在 `_run_agent` 里，于组装 `messages` 前先做一次向量检索，把召回片段作为额外上下文拼进 `SystemMessage` 或 `HumanMessage`，其余工具循环逻辑完全不变。即：**"RAG 负责补充上下文，Function Calling 负责执行动作"，二者共用同一套 Agent 循环。**

---

## 4. Function Calling 链路

这一章专门讲：**Java 的 REST 接口是怎么变成 LLM 能调用的 Tool 的，参数又是怎么校验的。**

### 4.1 整体链路

```
Java REST 接口  ──httpx封装──▶  Python @tool 函数  ──bind_tools──▶  LLM 可用工具
   /tasks  POST                        create_task(title, tagId, ...)
```

Java 接口本身**不需要任何改动**，Python 侧用 `@tool` 装饰器把它"包装"成 LLM 认识的工具。这是本次改造"Java 零侵入"的关键。

### 4.2 `@tool` 装饰器：如何把函数变成工具

`write_tools.py` 里的一个完整工具定义：

```python
@tool
def create_task(title: str, tagId: int = 0, description: str = "", targetDuration: int = 0, dueDate: str = "") -> str:
    """创建待办事项。

    参数:
    - title: 标题，必填
    - tagId: 标签ID，0 表示不关联标签
    - description: 描述，可空
    - targetDuration: 目标专注时长（分钟），0 表示不设置
    - dueDate: 截止日期，格式 yyyy-MM-dd，可空
    """
    body = {"title": title}
    if tagId:
        body["tagId"] = tagId
    ...
    return _call_json(token, "POST", "/tasks", body)
```

LangChain 的 `@tool` 装饰器做了三件关键的事：

1. **函数签名 → JSON Schema**：`title: str` 变成 `{"type":"string"}`，`tagId: int` 变成 `{"type":"integer"}`，默认值变成 `required` 之外的选填字段。
2. **docstring → 工具描述**：那段中文 docstring 会作为工具的 `description` 发给 LLM，LLM 就是靠读这段文字来决定"什么时候该用这个工具、参数该填什么"。**docstring 写得好不好，直接决定 LLM 调工具的准确率。**
3. **封装成 BaseTool**：生成带 `.name`、`.args_schema`、`.ainvoke()` 的可执行对象。

> 教学要点：**docstring 就是给 LLM 的"使用说明书"**。参数含义、取值约束、格式要求，都要写清楚。比如 `dueDate` 明确写了 `格式 yyyy-MM-dd`，`status` 明确列出 `pending/in_progress/completed`，否则 LLM 可能填出五花八门的格式。

### 4.3 参数校验的两道防线

很多初学者以为"LLM 填了参数，Java 收到就用"，其实参数校验分**两层**：

**第一层：LLM 侧的"软约束"（schema + docstring）。**
`bind_tools` 时，工具的 JSON Schema 会发给 LLM，LLM 会尽量让生成的 `args` 符合 schema。但这是**概率性的软约束**——LLM 偶尔会填错类型、填漏必填项。所以不能只依赖这一层。

**第二层：Java 侧的"硬校验"（真正的安全边界）。**
以 `TaskServiceImpl.updateTask` 为例，最关键的**归属校验**：

```java
private FocusTask getUserTask(Long userId, Long taskId) {
    Optional<FocusTask> opt = taskRepository.findById(taskId);
    if (opt.isEmpty() || !opt.get().getUserId().equals(userId)) {
        throw new CustomException(...);  // 任务不存在 或 不属于当前用户
    }
    return opt.get();
}
```

`updateTask`、`deleteTask`、`archiveTask` 全都先过 `getUserTask`：**任务必须存在，且 `userId` 必须等于当前登录用户**。这堵死了"LLM 拿着别人的 taskId 去改/删别人数据"的越权漏洞。

`RecordServiceImpl.createRecord` 里对标签、事项也做了同样的归属校验（标签须为系统预设或本人自定义且未删除，事项须属于本人）。

> 核心结论：**LLM 侧的 schema 是"提示"，Java 侧的校验才是"兜底"**。AI 应用的安全原则是——永远不信任 LLM 生成的参数，涉及身份、归属、权限的判断一律在可信后端做。

### 4.4 写工具 vs 读工具：两类不同的封装

代码刻意把工具分成两个文件，对应两种不同的 httpx 封装策略：

| | 读工具 `read_tools.py` | 写工具 `write_tools.py` |
|---|---|---|
| HTTP 方法 | GET | POST / PUT |
| 封装函数 | `_call_get` | `_call_json` |
| 参数传递 | URL query params | JSON body |
| 工具 | get_focus_stats / list_tasks / list_tags / list_durations | create_task / update_task / archive_task |

两者共同的核心逻辑是**先判 `body.code` 再取 `data`**：

```python
if resp.status_code == 200 and data.get("code") == 200:
    return json.dumps(data.get("data"), ensure_ascii=False)
return json.dumps({"error": data.get("message", ...)}, ensure_ascii=False)
```

这段代码体现了 Java 后端的"恒 200"契约（详见 6.2 节），也是 AI 服务最容易踩的坑——**如果只看 HTTP 状态码，会把业务错误当成成功**。

### 4.5 归档优于删除：LLM 误操作的保险丝

写工具里刻意用了 `archive_task`（归档）而不是 `delete_task`（硬删除）：

```python
@tool
def archive_task(id: int) -> str:
    """归档（删除）待办事项。归档后可恢复，属于可撤销的删除。"""
    return _call_json(token, "PUT", f"/tasks/{id}/archive", {})
```

Java 侧的 `archiveTask` 只是把 `status` 改成 `"archived"`，数据仍在库里，可以恢复。原因在于 **LLM 有一定概率误判意图**（比如用户说"删掉那个"但指代错了），硬删除不可逆，归档则可撤销。**凡是交给 LLM 触发的破坏性操作，都应该设计成可撤销的。** 这是 AI 应用工程化的一个重要安全意识。

---

## 5. 关键代码精读

从全链路中挑 5 个最具代表性、最值得反复读的文件，讲清它们的**设计模式与改造点**。

### 5.1 `ai-agent/app/chat.py` —— 手写 Agent 循环 + SSE 端点

**设计模式：编排器（Orchestrator）+ 生成器（Generator）。**

这是 AI 服务的"大脑"，两个核心部分：

**① `_run_agent` 是异步生成器**，用 `yield` 把每个 SSE 事件"流式泵"出去，而不是一次性返回。`EventSourceResponse(_run_agent(...))` 正是 FastAPI + `sse-starlette` 的标准流式范式。

**② `_run_agent` 内部是手写工具循环**（已在 2.5 节详解），核心价值在于：
- **探测/流式分离**：`ainvoke` 判工具，`astream` 出文本。
- **工具循环**：`while True + continue` 支持多轮工具调用。
- **结果回喂**：工具执行结果包装成 `ToolMessage(tool_call_id=tc["id"])` 追加，`tool_call_id` 必须与 LLM 返回的 `tc["id"]` 一致，否则模型无法把工具结果和那次调用对上号。

**改造点**：相比初始版，这里从"直接调 LLM 返回一句话"升级为"完整 Agent 工具循环"，是本次改造最核心的代码增量。

### 5.2 `ai-agent/app/tools/read_tools.py` + `write_tools.py` —— Tool 注册与 httpx 封装

**设计模式：工厂函数 + 闭包注入 + 适配器（Adapter）。**

- **工厂函数**：`build_tools(token)` / `build_write_tools(token)` 每次请求生成一套"绑定当前用户"的工具，避免跨请求串号。
- **闭包注入**：token 通过闭包捕获，工具签名对 LLM 透明，兼顾安全与简洁。
- **适配器**：`_call_get`/`_call_json` 把 Java 的 `{code,message,data}` 契约适配成 LLM 需要的字符串（成功返回 `data` 的 JSON，失败返回 `{error:...}`），同时把 HTTP 调用、超时、异常全部兜底。

**改造点**：读/写分离 + token 闭包，是本次改造中"安全"与"可维护"最集中的体现。尤其 `_call_json` 里 `if resp.status_code == 200 and data.get("code") == 200` 的双重判断，值得反复体会。

### 5.3 `ai-agent/app/session_store.py` —— SQLite 多轮上下文持久化

**设计模式：数据访问层（DAO）+ 用户隔离。**

- 两张表：`sessions`（会话）+ `messages`（消息），外键级联删除。
- `messages` 只存 `user` / `assistant` 两种角色的**文本消息**，**不存 System 提示词、不存 Tool 调用过程**。
- 所有查询都带 `user_id` 条件（如 `session_exists` 同时查 `id AND user_id`），防止越权读他人会话。

**为什么不用现成数据库而用 SQLite？** 因为 AI 服务需要持久化的是"轻量会话历史"，SQLite 零运维、够用、还能挂卷持久化。业务数据在 MySQL，会话历史在 SQLite，各管各的，互不干扰。

**改造点**：多轮对话的关键——每次请求都 `get_messages` 重放历史，再拼接新消息。这是最朴素的"上下文管理"方案，配合"不存工具过程"的取舍，避免了 token 无限膨胀（详见 6.3）。

### 5.4 `tomato-app/src/api/ai.ts` —— 前端 SSE 流式消费

**设计模式：回调驱动的流式客户端。**

- 用 `@microsoft/fetch-event-source` 的 `fetchEventSource` 发 POST 请求并消费 SSE（原生 `EventSource` 不支持 POST，所以必须用这个库）。
- `onmessage` 里用 `switch (ev.event)` 分发到 `onToolCall`/`onToolResult`/`onText`/`onDone`/`onSessionId`/`onError` 回调。
- `onerror` 里判断 `signal.aborted`：用户主动停止（abort）不算错误，直接 `throw`；真错误才提示，且 `throw` 以**停止库的自动重试**（否则 fetch-event-source 默认会无限重连）。
- `AbortController` 贯穿全程，前端"停止"按钮通过 `controllerRef.current?.abort()` 中断流。

**改造点**：把后端约定的 SSE 事件名（`session_id`/`tool_call`/`tool_result`/`text`/`done`/`error`）与前端回调一一映射，形成稳定的前后端契约。这部分是前端在 AI 改造中**新写的核心**——传统 axios 的请求-响应模型不适用于流式，需要引入新范式。

### 5.5 `tomato-app/src/components/ChatPanel.tsx` —— 流式增量渲染 + 状态联动

**设计模式：不可变状态更新 + 观察者模式（自定义事件）。**

- **流式增量渲染**：`patchMessage(id, updater)` 用 `setMessages(prev => prev.map(...))` 做不可变更新，按 `id` 精准定位那条 assistant 气泡，`onText` 里 `m.text + delta` 增量拼接。
- **工具过程提示**：`TOOL_HINTS` 映射把工具名翻译成"正在查询待办…"等人话，`onToolCall` 显示、`onToolResult`/`onText` 清除，让用户感知到"AI 在干活"。
- **写操作联动**：`WRITE_NAMES` 集合 + `wroteRef` 标记本轮是否写过数据，`onDone` 时广播 `tomato:data-changed` 自定义事件，通知业务页刷新（观察者模式）。

**改造点**：这是前端从"一次性渲染"到"流式渲染"的关键跨越。三个难点——按 id 精准更新、工具过程的中间态提示、AI 写数据后与其他页面的状态同步——都在这个文件里解决了。

---

## 6. 工程化踩坑与避坑指南

这一章是"血泪经验"，每个坑都是真实踩过或需要特别注意的。

### 6.1 SSE 流式输出被反向代理"憋住"

**现象**：本地开发流式输出正常，部署到 nginx 后，回复变成"憋到最后一次性吐出来"，打字机效果消失。

**根因**：nginx 默认开启 `proxy_buffering`，会把上游的响应先攒进缓冲区，等攒够或结束才发给客户端，SSE 的实时性被破坏。

**解法**（见 `nginx/conf.d/default.conf` 的 `/ai/` 段）：

```nginx
location /ai/ {
    proxy_pass http://ai-agent:8000;
    proxy_http_version 1.1;      # 强制 HTTP/1.1
    proxy_buffering off;          # 关缓冲，关键
    proxy_cache off;              # 关缓存
    proxy_read_timeout 3600s;     # 拉长读超时，LLM 慢
    proxy_send_timeout 3600s;
    proxy_set_header Connection "";       # 清空 Connection，避免 keep-alive 冲突
    proxy_set_header X-Accel-Buffering no; # 双重保险，禁止缓冲
}
```

> 记忆点：**SSE 反代三件套 = `proxy_buffering off` + `proxy_read_timeout` 拉长 + `X-Accel-Buffering no`**。缺一个都可能出现"憋住"或"超时断开"。

### 6.2 Java 恒返回 HTTP 200 + `body.code` 业务码

**现象**：AI 服务调 Java 接口，HTTP 明明返回 200，但实际是业务错误（比如"任务不存在"）。

**根因**：Java 后端统一封装了 `ApiResponse{code, message, data}`，**所有业务结果（包括错误）都返回 HTTP 200**，真正的成败在 `body.code` 里（`code==200` 成功，`code==401` 未登录，其他为业务错误）。

**解法**：AI 服务（以及前端）的封装必须**双重判断**：

```python
if resp.status_code == 200 and data.get("code") == 200:  # 才算成功
    return json.dumps(data.get("data"))
return json.dumps({"error": data.get("message")})        # 否则取业务错误信息
```

前端 `client.ts` 的响应拦截器也据此处理 `code===401` 跳登录。**这个契约一旦确立，所有调用方都要遵守**，否则错误会被静默吞掉。

### 6.3 多轮对话的上下文管理：别把工具过程存进去

**现象**：多轮对话越聊越慢、token 越耗越多，甚至超出模型上下文窗口。

**根因**：如果把每一轮的 System 提示词、工具调用参数、工具返回的完整 JSON 全部入库并重放，上下文会像滚雪球一样膨胀。

**解法**（本项目采用的策略）：

1. **只存 user/assistant 的文本消息**，不存 System、不存工具过程（见 `session_store.py`）。
2. 每轮重放时，System 提示词**重新现算**（`build_system_prompt()` 每次都注入最新时间），历史只取 user/assistant。
3. 工具调用的中间态只在**当轮内存里**流转，不落库。

这样每轮发给 LLM 的上下文是"干净的对话史"，token 消耗可控。代价是 LLM 看不到历史轮次的工具细节——但通常不需要，因为"人话对话史"已足够 LLM 理解语境。

### 6.4 token 头鉴权：不是 `Authorization`

**现象**：前端用标准 `Authorization: Bearer xxx` 发请求，后端却读不到。

**根因**：本项目约定请求头叫 **`token`**（不是 `Authorization`）。Java 侧 `JwtAuthenticationFilter` 读 `request.getHeader("token")`，Python 侧 `get_user_id_from_token(request.headers.get("token"))` 也是读 `token`。

**解法**：全链路统一用 `token` 头。前端 `ai.ts` 和 `client.ts` 都设的是 `token`。**如果混用，AI 服务会拿不到 token，直接 401。**

> 另一个关键点：**JWT 共享密钥**。Java 签发 token、Python 校验 token，两边必须用同一个 `jwt_secret`（`docker-compose.yml` 里通过 `JWT_SECRET` 环境变量注入两个服务）。密钥不一致会导致 Python 校验失败。

### 6.5 时间注入：LLM 没有"现在几点"

**现象**：用户问"我今天专注了多久"，AI 却按错误日期查数据。

**根因**：LLM 没有实时时钟，训练数据里也没有"当前时间"。它理解"今天/明天/本周"必须依赖外部注入。

**解法**（见 `agent.py`）：

1. 在 System 提示词里动态注入当前时间（含星期）。
2. **显式指定时区**（`timezone(timedelta(hours=8))`），不要依赖容器宿主机时区。
3. 明确告诉 LLM"用户提到的时间以该时间为准"。

对番茄时钟这类**强时间语义**应用，这一步是正确性的关键，不是锦上添花。

### 6.6 `.dockerignore` 镜像瘦身

**现象**：`docker build` 时把 `node_modules`、`target`、`.venv`、`.env` 全拷进构建上下文，镜像臃肿、还可能泄漏密钥。

**解法**：根目录 `.dockerignore` 排除构建产物、依赖目录、虚拟环境，**尤其排除 `.env` 和 `.env.*`**（避免密钥写进镜像层）。本项目 `.dockerignore` 已覆盖 `.git`、`node_modules`、`dist`、`target`、`__pycache__`、`.venv`、`.env` 等。

### 6.7 归档可撤销：LLM 误操作的保险丝

**现象**：直接让 LLM 调硬删除接口，一旦误判意图（指代错、理解错），数据永久丢失。

**解法**：把删除设计为**归档**（`archive_task` → 状态改 `archived`），可恢复。凡是 LLM 触发的破坏性操作，都优先考虑可撤销方案。本项目 System 提示词也明确写了"写操作执行前会请求用户确认"（配合前端内联确认按钮），进一步降低误操作风险。

### 6.8 跨域与多端：三个环境三种 baseURL

**现象**：浏览器、原生 App（Capacitor）、生产部署，请求地址各不相同，硬编码会处处出错。

**解法**（见 `client.ts`）：

```ts
const getBaseURL = () => {
  if (Capacitor.isNativePlatform()) {
    // 原生环境无 Vite proxy，指向真实服务器地址
    const stored = localStorage.getItem('tomato_server_url')
    return stored || 'http://8.140.200.186:8088/v1'
  }
  return '/v1'  // 浏览器开发/生产走相对路径，由 Vite proxy 或 nginx 反代
}
```

三种环境：
- **开发（浏览器）**：Vite 代理 `/ai`、`/v1` 到本地后端，规避跨域。
- **生产（浏览器）**：nginx 同域反代 `/ai`、`/v1`，天然无跨域。
- **原生 App**：无浏览器代理，直连服务器地址（可配置）。

> 核心思想：**能用同域反代解决跨域，就别上 CORS**。反代还顺带隐藏了后端真实端口、统一了鉴权。

---

## 附：全文技术栈速查

| 层 | 技术 | 关键依赖 |
|----|------|----------|
| 前端 | React + TypeScript | antd、tailwind、axios、`@microsoft/fetch-event-source`、Capacitor |
| AI 服务 | Python + FastAPI | LangChain（`langchain_core`/`langchain_openai`）、`sse-starlette`、`httpx`、`jwt`、`pydantic-settings` |
| 业务后端 | Java + Spring Boot | Spring Web、Spring Data JPA、Spring Security、`jjwt`、MySQL |
| 部署 | Docker Compose | nginx 反代 + 静态托管、4 容器编排、卷持久化 |

## 附：一条链路串起来的完整调用清单

```
ChatPanel.handleSend (ChatPanel.tsx)
  └─ sendChatMessage (api/ai.ts)  POST /ai/chat + SSE
       └─ nginx /ai/ → ai-agent:8000
            └─ chat.chat (chat.py)
                 ├─ auth.get_user_id_from_token (auth.py)  校验 token
                 ├─ agent.build_system_prompt (agent.py)   注入时间
                 ├─ session_store (session_store.py)       加载/新建会话
                 └─ _run_agent (chat.py)
                      ├─ build_read_tools (read_tools.py)   GET 工具
                      ├─ build_write_tools (write_tools.py) POST/PUT 工具
                      ├─ llm.bind_tools → ainvoke/astream   LLM 意图识别+流式
                      └─ httpx → Java 接口
                           └─ TaskController/RecordController (Java)
                                └─ *ServiceImpl (Java)      归属校验 + JPA 落库
                                     └─ MySQL
```

---

*本文档基于项目实际代码撰写，所有代码引用均可对照源码复现。建议配合源码逐段阅读，效果最佳。*
