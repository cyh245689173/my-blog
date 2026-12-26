# syntax=docker/dockerfile:1
# 注意：构建上下文为仓库根目录（docker-compose.yml 中 context: .）
# ========== 构建阶段 ==========
FROM node:20-alpine AS build
WORKDIR /app

# 可配置的 npm 镜像源（默认 npmmirror；海外可改为 https://registry.npmjs.org）
ARG NPM_REGISTRY=https://registry.npmmirror.com
RUN npm install -g pnpm@10.12.3 --registry=${NPM_REGISTRY}

COPY frontend/package.json frontend/pnpm-lock.yaml ./
RUN pnpm install --frozen-lockfile --registry=${NPM_REGISTRY}

COPY frontend/ ./
RUN pnpm build

# ========== 运行阶段 ==========
FROM nginx:1.27-alpine
COPY deploy/nginx/default.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
