# 逸风智能助手 / Yifeng AI Assistant

逸风智能助手是一个基于 RAG（Retrieval-Augmented Generation，检索增强生成）技术构建的 AI 知识库问答系统，支持文档上传、解析、分块、向量化、语义检索和多轮智能问答，适用于企业内部知识管理、资料检索和智能客服等场景。

## 技术栈

- 后端：Spring Boot 3、Spring Security、JPA、WebSocket、Kafka
- 前端：Vue 3、TypeScript、Vite、Pinia、Naive UI
- 存储与检索：MySQL、Redis、MinIO、Elasticsearch
- AI 能力：DeepSeek API、DashScope Embedding API

## 本地配置

敏感配置不提交到仓库。请复制 `.env.example` 为 `.env.local` 并填写本地密钥、密码和 API Key。

```bash
cp .env.example .env.local
```

启动后端前加载环境变量：

```bash
set -a; source .env.local; set +a
mvn spring-boot:run
```

启动基础设施：

```bash
cd docs
docker compose --env-file ../.env.local up -d
```

启动前端：

```bash
cd frontend
pnpm install
pnpm dev
```
