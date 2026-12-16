# 番茄时钟 APP（前端）

番茄时钟专注管理 APP 的前端工程，基于 React + TypeScript 构建，可运行于 Web 浏览器，并通过 Capacitor 打包为 Android 原生应用。

## 项目定位

帮助用户利用番茄工作法提升专注力、管理时间，核心功能包括：专注时长设置、专注标签管理、极简倒计时、专注记录与统计、预设事项（Todo List）以及个性化设置。

## 技术栈

- **框架**：React 18 + TypeScript
- **构建工具**：Vite 6
- **UI 组件库**：Ant Design 5
- **样式**：Tailwind CSS
- **状态管理**：Zustand
- **路由**：React Router 6
- **网络请求**：Axios
- **时间处理**：dayjs
- **移动端打包**：Capacitor 8（Android）

## 目录结构

```
tomato-app/
├── android/                 # Capacitor Android 原生工程
├── dosc/                    # 项目文档（PRD、接口设计等）
├── public/                  # 静态资源
├── src/
│   ├── api/                 # 接口请求封装
│   ├── components/          # 通用组件（布局、导航、路由守卫等）
│   ├── pages/               # 页面（登录、首页、专注、统计、待办、设置）
│   ├── router/              # 路由配置
│   ├── stores/              # 状态管理（Zustand）
│   ├── types/               # TypeScript 类型定义
│   ├── App.tsx              # 应用入口组件
│   ├── config.ts            # 全局配置（后端地址等）
│   ├── index.css            # 全局样式
│   └── main.tsx             # 应用入口
├── capacitor.config.ts      # Capacitor 配置
├── index.html               # HTML 模板
├── package.json
├── tailwind.config.js
├── tsconfig.json
└── vite.config.ts           # Vite 配置（含 /v1 代理）
```

## 环境要求

- Node.js 18+（推荐 20+）
- npm

## 快速开始

```bash
# 安装依赖
npm install

# 启动开发服务器（默认 http://localhost:5173）
npm run dev
```

## 构建与打包

```bash
# 构建生产版本（产物输出到 dist/）
npm run build

# 预览生产构建
npm run preview

# 同步 Capacitor 原生工程
npm run cap:sync

# 构建并打开 Android 工程
npm run cap:build
```

## 后端地址配置

后端接口地址在 [src/config.ts](src/config.ts) 中配置：

- Web 开发环境默认通过 Vite 代理访问后端，代理规则见 [vite.config.ts](vite.config.ts)（`/v1` → `http://8.140.200.186:8088`）。
- Android 原生环境默认使用 `PRODUCTION_SERVER_URL`，需根据实际部署地址修改。

## 相关文档

- [产品需求文档（PRD）](dosc/prd.md)
- [接口文档](dosc/apiDoc.md)
- [数据库表设计](dosc/tableDesign.md)

后端服务见 [tomato-svc](../tomato-svc/tomato)。
