# 番茄时钟 APP 接口文档（后端真实 API）

> 本文档根据实际 Spring Boot 后端代码生成，字段命名使用 **camelCase**，所有示例均为真实请求/响应格式。

---

## 一、通用规范

### 1.1 基础信息

| 项目 | 值 |
|------|-----|
| 基础 URL | `http://localhost:8088/v1` |
| 认证方式 | JWT Token，通过请求头 `token` 传递 |
| 请求格式 | GET 用 Query String，POST/PUT 用 JSON Body |
| 响应格式 | `{ "code": int, "message": "string", "data": T }` |
| 日期时间格式 | `yyyy-MM-dd`（日期） / `yyyy-MM-ddTHH:mm:ss`（ISO 8601 日期时间） |

### 1.2 响应封装

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

| code | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或 token 过期 |
| 500 | 服务器内部错误 |

### 1.3 认证说明

- 登录/注册成功后，响应中的 `token` 字段即为 JWT 令牌
- 后续所有需要认证的请求，在请求头中携带：`token: <jwt令牌>`
- 未认证的请求返回 401

### 1.4 无需认证的接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/users/register` | 用户注册 |
| POST | `/users/login` | 用户登录 |
| GET | `/swagger-ui/**`, `/v3/api-docs/**`, `/api-docs/**` | API 文档 |

---

## 二、用户接口 `/users`

### 2.1 用户注册

```
POST /users/register
```

**Request Body:**
```json
{
  "username": "alice",
  "password": "123456"
}
```
| 字段 | 类型 | 必填 | 约束 |
|------|------|------|------|
| username | string | 是 | 3-50 字符 |
| password | string | 是 | 6-20 字符 |

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "alice",
    "avatar": null,
    "createdTime": "2026-06-13T22:00:00",
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```
**Response (400 用户名已存在):**
```json
{
  "code": 400,
  "message": "用户名已存在",
  "data": null
}
```

### 2.2 用户登录

```
POST /users/login
```

**Request Body:**
```json
{
  "username": "alice",
  "password": "123456"
}
```

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "alice",
    "avatar": null,
    "createdTime": "2026-06-13T22:00:00",
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```
**Response (401):**
```json
{
  "code": 401,
  "message": "用户名或密码错误",
  "data": null
}
```

### 2.3 获取用户信息

```
GET /users/profile
Header: token: <jwt>
```

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "alice",
    "avatar": null,
    "createdTime": "2026-06-13T22:00:00",
    "token": null
  }
}
```
> 注：`token` 字段在 profile 接口中始终为 null，仅登录/注册时返回 JWT。

### 2.4 更新用户信息

```
PUT /users/profile
Header: token: <jwt>
```

**Request Body (可选字段):**
```json
{
  "username": "alice_new",
  "avatar": "https://example.com/avatar.png"
}
```
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | string | 否 | 新用户名，3-50 字符 |
| avatar | string | 否 | 头像 URL |

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "alice_new",
    "avatar": "https://example.com/avatar.png",
    "createdTime": null,
    "token": null
  }
}
```

### 2.5 获取用户设置

```
GET /users/settings
Header: token: <jwt>
```

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "theme": "light",
    "darkMode": false,
    "fontSize": "medium",
    "sound": true,
    "language": "zh_CN"
  }
}
```
| 字段 | 类型 | 说明 |
|------|------|------|
| theme | string | 主题，如 "light"、"dark" |
| darkMode | boolean | 是否深色模式 |
| fontSize | string | 字体大小，如 "small"、"medium"、"large" |
| sound | boolean | 是否开启提示音 |
| language | string | 语言，如 "zh_CN"、"en_US" |

### 2.6 更新用户设置

```
PUT /users/settings
Header: token: <jwt>
```

**Request Body (全可选):**
```json
{
  "theme": "dark",
  "darkMode": true,
  "fontSize": "large",
  "sound": false,
  "language": "en_US"
}
```

**Response (200):** 同 2.5 获取设置响应结构。

---

## 三、标签接口 `/tags`

### 3.1 获取标签列表

```
GET /tags
Header: token: <jwt>
```

**Query Parameters:**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| is_default | int | 否 | 0=自定义标签, 1=系统预设标签；不传则返回全部 |

> 注：此参数使用 snake_case `is_default`（与后端 `@RequestParam(value="is_default")` 一致）

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "learn",
      "color": "#FF9800",
      "isDefault": 1,
      "createdTime": "2026-06-13T22:00:00"
    },
    {
      "id": 2,
      "name": "work",
      "color": "#2196F3",
      "isDefault": 1,
      "createdTime": "2026-06-13T22:00:00"
    },
    {
      "id": 5,
      "name": "冥想",
      "color": "#9C27B0",
      "isDefault": 0,
      "createdTime": "2026-06-13T22:30:00"
    }
  ]
}
```
| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 标签 ID |
| name | string | 标签名称 |
| color | string | 颜色值，如 "#FF9800" |
| isDefault | int | 0=自定义, 1=系统预设 |
| createdTime | string | 创建时间 ISO8601 |

### 3.2 创建标签

```
POST /tags
Header: token: <jwt>
```

**Request Body:**
```json
{
  "name": "冥想",
  "color": "#9C27B0"
}
```
| 字段 | 类型 | 必填 | 约束 |
|------|------|------|------|
| name | string | 是 | 1-50 字符 |
| color | string | 是 | 颜色值，如 "#9C27B0" |

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 5,
    "name": "冥想",
    "color": "#9C27B0",
    "isDefault": 0,
    "createdTime": "2026-06-13T22:30:00"
  }
}
```

### 3.3 更新标签

```
PUT /tags/{id}
Header: token: <jwt>
```

**Request Body (全可选):**
```json
{
  "name": "禅修",
  "color": "#673AB7"
}
```

**Response (200):** 同标签结构。系统预设标签(iSDefault=1)不可更新，会返回 400 错误。

### 3.4 删除标签

```
DELETE /tags/{id}
Header: token: <jwt>
```

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```
> 系统预设标签不可删除，会返回 400 错误。

---

## 四、时长接口 `/durations`

### 4.1 获取时长列表

```
GET /durations
Header: token: <jwt>
```

**Query Parameters:**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| isDefault | int | 否 | 0=自定义, 1=系统预设；不传返回全部 |
| isFrequent | int | 否 | 0=非常用, 1=常用；不传返回全部 |

> 注：这两个参数使用 **camelCase** (`isDefault`, `isFrequent`)

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "duration": 25,
      "isDefault": 1,
      "isFrequent": 1,
      "createdTime": "2026-06-13T22:00:00"
    },
    {
      "id": 2,
      "duration": 45,
      "isDefault": 1,
      "isFrequent": 0,
      "createdTime": "2026-06-13T22:00:00"
    }
  ]
}
```
| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 时长 ID |
| duration | int | 时长（分钟） |
| isDefault | int | 0=自定义, 1=系统预设 |
| isFrequent | int | 0=非常用, 1=常用（首页快捷选择） |
| createdTime | string | 创建时间 ISO8601 |

### 4.2 创建时长预设

```
POST /durations
Header: token: <jwt>
```

**Request Body:**
```json
{
  "duration": 90,
  "isFrequent": 1
}
```
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| duration | int | 是 | 时长（分钟），范围 5-180 |
| isFrequent | int | 是 | 0=非常用, 1=常用 |

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 4,
    "duration": 90,
    "isDefault": 0,
    "isFrequent": 1,
    "createdTime": "2026-06-13T22:30:00"
  }
}
```

### 4.3 更新时长预设

```
PUT /durations/{id}
Header: token: <jwt>
```

**Request Body:**
```json
{
  "isFrequent": 0
}
```
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| isFrequent | int | 是 | 0=非常用, 1=常用 |

> 系统预设时长（isDefault=1）不可更新，会返回 400 错误。

**Response (200):** 同时长结构。

### 4.4 删除时长预设

```
DELETE /durations/{id}
Header: token: <jwt>
```

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```
> 系统预设时长不可删除，会返回 400 错误。

---

## 五、事项接口 `/tasks`

### 5.1 获取事项列表

```
GET /tasks
Header: token: <jwt>
```

**Query Parameters:**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| status | string | 否 | pending / inProgress / completed / archived |
| tagId | int | 否 | 按标签筛选 |
| dueDate | string | 否 | 按到期日期筛选，格式 yyyy-MM-dd |
| page | int | 否 | 页码，默认 1 |
| limit | int | 否 | 每页条数，默认 20 |

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "title": "完成项目报告",
        "description": "需要在下周前完成",
        "tagId": 2,
        "tagName": "work",
        "targetDuration": 120,
        "completedDuration": 45,
        "dueDate": "2026-06-20",
        "reminderTime": "2026-06-20T09:00:00",
        "status": "inProgress",
        "createdTime": "2026-06-13T22:00:00",
        "updatedTime": "2026-06-13T22:30:00"
      }
    ],
    "pageable": { ... },
    "totalPages": 1,
    "totalElements": 1,
    "last": true,
    "first": true,
    "size": 20,
    "number": 0,
    "sort": { ... },
    "numberOfElements": 1,
    "empty": false
  }
}
```
| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 事项 ID |
| title | string | 事项标题 |
| description | string | 事项描述（可 null） |
| tagId | long | 关联标签 ID |
| tagName | string | 关联标签名称 |
| targetDuration | int | 目标时长（分钟） |
| completedDuration | int | 已完成时长（分钟） |
| dueDate | string | 到期日期 yyyy-MM-dd（可 null） |
| reminderTime | string | 提醒时间 ISO8601（可 null） |
| status | string | pending / inProgress / completed / archived |
| createdTime | string | 创建时间 ISO8601 |
| updatedTime | string | 更新时间 ISO8601 |

### 5.2 创建事项

```
POST /tasks
Header: token: <jwt>
```

**Request Body:**
```json
{
  "title": "完成项目报告",
  "description": "需要在下周前完成",
  "tagId": 2,
  "targetDuration": 120,
  "dueDate": "2026-06-20",
  "reminderTime": "2026-06-20T09:00:00"
}
```
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 是 | 事项标题 |
| description | string | 否 | 事项描述 |
| tagId | int | 是 | 关联标签 ID |
| targetDuration | int | 是 | 目标时长（分钟） |
| dueDate | string | 否 | 到期日期 yyyy-MM-dd |
| reminderTime | string | 否 | 提醒时间 ISO8601 |

**Response (200):** 同事项结构，status 默认为 "pending"。

### 5.3 更新事项

```
PUT /tasks/{id}
Header: token: <jwt>
```

**Request Body (全可选):**
```json
{
  "title": "完成项目报告v2",
  "description": "更新了描述",
  "tagId": 2,
  "targetDuration": 150,
  "completedDuration": 60,
  "dueDate": "2026-06-25",
  "reminderTime": "2026-06-25T10:00:00",
  "status": "inProgress"
}
```
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| status | string | 否 | pending / inProgress / completed |
| 其它字段同创建接口，全部可选 | | | |

**Response (200):** 同事项结构。

### 5.4 删除事项

```
DELETE /tasks/{id}
Header: token: <jwt>
```

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

### 5.5 归档事项

```
PUT /tasks/{id}/archive
Header: token: <jwt>
```

**Response (200):** 同事项结构，status 变为 "archived"。

---

## 六、专注记录接口 `/records`

### 6.1 创建专注记录

```
POST /records
Header: token: <jwt>
```

**Request Body:**
```json
{
  "tagId": 1,
  "taskId": 1,
  "duration": 25,
  "actualDuration": 23,
  "startTime": "2026-06-13T22:00:00",
  "endTime": "2026-06-13T22:23:00",
  "status": "completed"
}
```
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tagId | int | 是 | 标签 ID |
| taskId | int | 否 | 关联事项 ID |
| duration | int | 是 | 计划时长（分钟） |
| actualDuration | int | 是 | 实际专注时长（分钟） |
| startTime | string | 是 | 开始时间 ISO8601 |
| endTime | string | 是 | 结束时间 ISO8601 |
| status | string | 是 | completed / interrupted / paused |

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "tagId": 1,
    "taskId": 1,
    "duration": 25,
    "actualDuration": 23,
    "startTime": "2026-06-13T22:00:00",
    "endTime": "2026-06-13T22:23:00",
    "status": "completed",
    "createdTime": "2026-06-13T22:23:00"
  }
}
```
| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 记录 ID |
| tagId | long | 标签 ID |
| taskId | long | 事项 ID（可 null） |
| duration | int | 计划时长 |
| actualDuration | int | 实际专注时长 |
| startTime | string | 开始时间 ISO8601 |
| endTime | string | 结束时间 ISO8601 |
| status | string | completed / interrupted / paused |
| createdTime | string | 创建时间 ISO8601 |

> 注：记录列表不包含 `tagName`、`taskTitle` 等关联信息，前端需通过 tagId/taskId 自行查找。

### 6.2 获取记录列表（分页）

```
GET /records
Header: token: <jwt>
```

**Query Parameters:**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| startDate | string | 否 | 开始日期 yyyy-MM-dd |
| endDate | string | 否 | 结束日期 yyyy-MM-dd |
| tagId | int | 否 | 按标签筛选 |
| taskId | int | 否 | 按事项筛选 |
| status | string | 否 | completed / interrupted / paused |
| page | int | 否 | 页码，默认 1 |
| limit | int | 否 | 每页条数，默认 20 |

**Response (200):** 分页结构同事项列表，`content` 数组中每条为记录结构（同 6.1 响应）。

### 6.3 获取统计数据

```
GET /records/stats
Header: token: <jwt>
```

**Query Parameters:**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| type | string | 是 | daily / weekly / monthly |
| startDate | string | 否 | 开始日期 yyyy-MM-dd |
| endDate | string | 否 | 结束日期 yyyy-MM-dd |

**Response (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalDuration": 120,
    "totalCount": 5,
    "completedCount": 4,
    "interruptedCount": 1,
    "tagDistribution": [
      {
        "tagId": 1,
        "tagName": "learn",
        "duration": 75,
        "count": 3
      },
      {
        "tagId": 2,
        "tagName": "work",
        "duration": 45,
        "count": 2
      }
    ],
    "dailyData": [
      {
        "date": "2026-06-13",
        "duration": 120,
        "count": 5
      }
    ]
  }
}
```
| 字段 | 类型 | 说明 |
|------|------|------|
| totalDuration | int | 总专注时长（分钟） |
| totalCount | int | 总专注次数 |
| completedCount | int | 完成次数 |
| interruptedCount | int | 中断次数 |
| tagDistribution | array | 按标签分布 |
| tagDistribution[].tagId | int | 标签 ID |
| tagDistribution[].tagName | string | 标签名称 |
| tagDistribution[].duration | int | 该标签下专注时长 |
| tagDistribution[].count | int | 该标签下专注次数 |
| dailyData | array | 按日分组数据 |
| dailyData[].date | string | 日期 yyyy-MM-dd |
| dailyData[].duration | int | 当日专注时长 |
| dailyData[].count | int | 当日专注次数 |

---

## 七、接口总览

| 模块 | 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|------|
| 用户 | POST | `/users/register` | 否 | 注册 |
| 用户 | POST | `/users/login` | 否 | 登录 |
| 用户 | GET | `/users/profile` | 是 | 获取用户信息 |
| 用户 | PUT | `/users/profile` | 是 | 更新用户信息 |
| 用户 | GET | `/users/settings` | 是 | 获取设置 |
| 用户 | PUT | `/users/settings` | 是 | 更新设置 |
| 标签 | GET | `/tags` | 是 | 标签列表 |
| 标签 | POST | `/tags` | 是 | 创建标签 |
| 标签 | PUT | `/tags/{id}` | 是 | 更新标签 |
| 标签 | DELETE | `/tags/{id}` | 是 | 删除标签 |
| 时长 | GET | `/durations` | 是 | 时长列表 |
| 时长 | POST | `/durations` | 是 | 创建时长 |
| 时长 | PUT | `/durations/{id}` | 是 | 更新时长 |
| 时长 | DELETE | `/durations/{id}` | 是 | 删除时长 |
| 事项 | GET | `/tasks` | 是 | 事项列表 |
| 事项 | POST | `/tasks` | 是 | 创建事项 |
| 事项 | PUT | `/tasks/{id}` | 是 | 更新事项 |
| 事项 | DELETE | `/tasks/{id}` | 是 | 删除事项 |
| 事项 | PUT | `/tasks/{id}/archive` | 是 | 归档事项 |
| 记录 | POST | `/records` | 是 | 创建记录 |
| 记录 | GET | `/records` | 是 | 记录列表 |
| 记录 | GET | `/records/stats` | 是 | 统计数据 |

**共计 5 个模块，22 个接口。**
