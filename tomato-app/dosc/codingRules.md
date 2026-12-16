# 番茄时钟APP技术栈规范

## 前端技术栈（React相关）

- **框架**: React 18 + TypeScript
- **构建工具**: Vite 6
- **UI组件库**: Ant Design 5（antd）
- **样式方案**: Tailwind CSS 3
- **状态管理**: Zustand
- **路由**: React Router 6
- **网络请求**: Axios
- **时间处理**: dayjs
- **移动端打包**: Capacitor 8（Android）

## 后端技术栈（Java相关）

- **框架**: Spring Boot 3.5.3
- **语言**: Java 21
- **安全认证**: Spring Security + JWT（jjwt 0.11.5）
- **数据访问**: Spring Data JPA
- **数据库**: MySQL 8.0
- **测试数据库**: H2（内存数据库）
- **API文档**: springdoc-openapi 2.3.0（Swagger UI）
- **构建工具**: Maven（含 wrapper）

## 开发规范

- 前端采用组件化开发，遵循React最佳实践
- 使用TypeScript进行类型检查
- 后端遵循RESTful API设计规范，统一响应封装（ApiResponse）
- 统一异常处理（GlobalExceptionHandler）和日志记录机制
- 后端采用分层架构：controller → service → repository → pojo
- 认证通过 JWT 过滤器（JwtAuthenticationFilter）统一处理

## 性能优化重点

- 应用冷启动时间优化
- 倒计时精确性保证
- 数据持久化与同步策略
- 低功耗设计，尤其是倒计时界面
