# 阶段1：构建前端静态资源（前端为纯静态 SPA，无需独立运行容器）
FROM node:20-alpine AS frontend-build
WORKDIR /app
COPY tomato-app/package.json tomato-app/package-lock.json ./
RUN npm ci
COPY tomato-app ./
RUN npm run build

# 阶段2：Nginx 托管前端静态 + 反向代理
FROM nginx:alpine
COPY --from=frontend-build /app/dist /usr/share/nginx/html
COPY nginx/conf.d/default.conf /etc/nginx/conf.d/default.conf
