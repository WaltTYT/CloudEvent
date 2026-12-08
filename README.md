# CloudEvent - 云事件管理系统

基于 Spring Boot + Spring Cloud 微服务架构的文章管理系统，提供用户管理、文章发布、分类管理、文件上传等功能。

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 4.0.3 | 后端框架 |
| Spring Cloud | 2025.1.0 | 微服务框架 |
| Spring Cloud Alibaba | 2025.1.0.0 | Nacos 服务发现与配置 |
| MyBatis | 4.0.0 | ORM 框架 |
| PageHelper | 1.4.6 | 分页插件 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 3.2.100 | 缓存 / Token 存储 |
| RabbitMQ | 4.2.4 | 消息队列 |
| JWT (java-jwt) | 4.4.0 | 身份认证 |
| Spring Validation | 内置 | 参数校验 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5.32 | 前端框架 |
| Element Plus | 2.14.0 | UI 组件库 |
| Pinia | 3.0.4 | 状态管理 |
| Vue Router | 5.0.4 | 路由 |
| Vite | 8.0.8 | 构建工具 |
| Axios | 1.16.1 | HTTP 客户端 |
| ECharts | 6.1.0 | 图表 |

### 基础设施

| 技术 | 版本 | 用途 |
|------|------|------|
| Nginx | 1.20.2 | 反向代理 / 静态资源 |
| Nacos | 3.1.1 | 服务注册与配置中心 |
| Redis | 3.2.100 | 缓存 / Token 存储 |
| RabbitMQ | 4.2.4 | 消息队列 |

## 项目结构

```
CloudEvent/
├── cloud-event-common/          # 公共模块（实体类、工具类、配置、拦截器）
├── cloud-event-gateway/         # 网关服务（路由转发、鉴权过滤）
├── cloud-event-user/            # 用户服务（注册、登录、信息管理）
├── cloud-event-category/        # 分类服务（分类 CRUD）
├── cloud-event-article/         # 文章服务（文章 CRUD、消息消费）
├── cloud-event-file/            # 文件服务（图片上传）
├── frontend/CLoudEventFron/     # Vue 前端项目
└── Repo/                        # 上传文件存储目录
```

### 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| cloud-event-gateway | 8090 | 网关，统一入口 |
| cloud-event-user | 8081 | 用户服务 |
| cloud-event-category | 8082 | 分类服务 |
| cloud-event-article | 8083 | 文章服务 |
| cloud-event-file | 8084 | 文件服务 |
| Nginx | 80 | 反向代理 |

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.9+
- Node.js 20.19+（Vite 8 要求，推荐 22 LTS）
- MySQL 8.0+
- Redis 3.2.100
- RabbitMQ 4.2.4
- Nacos 3.1.1

### 数据库初始化

创建以下数据库：
- `cloud_event_user`
- `cloud_event_category`
- `cloud_event_article`

### 启动中间件

```bash
# 启动 Nacos
startup.cmd -m standalone

# 启动 Redis
redis-server

# 启动 RabbitMQ
rabbitmq-server
```

### Windows 一键脚本

```bash
.doc\start-middleware.bat   # Redis / Nacos / Nginx / RabbitMQ
.doc\start-backend.bat      # 需先有构建产物，启动 5 个后端服务
.doc\start-frontend.bat     # 构建前端 dist 并 reload Nginx
```

### 启动后端

```bash
# 编译整个项目
mvn clean compile

# 分别启动各服务（建议按以下顺序）
# 1. 网关
cd cloud-event-gateway && mvn spring-boot:run
# 2. 用户服务
cd cloud-event-user && mvn spring-boot:run
# 3. 分类服务
cd cloud-event-category && mvn spring-boot:run
# 4. 文章服务
cd cloud-event-article && mvn spring-boot:run
# 5. 文件服务
cd cloud-event-file && mvn spring-boot:run
```

### 启动前端

```bash
cd frontend/CLoudEventFron
npm install
npm run dev
```

### 访问地址

- 前端页面：`http://localhost`（Nginx）
- 网关入口：`http://localhost:8090/api/...`

## 功能模块

### 用户管理
- 用户注册 / 登录（JWT Token 认证）
- 登录失败限流（账号 5 次 / 5 分钟、IP 20 次 / 5 分钟）
- 个人信息查看与修改
- 头像上传
- 密码修改

### 分类管理
- 分类的增删改查
- 按用户隔离分类数据
- 删除前通过 Feign 校验分类下是否仍有文章，无法确认时拒绝删除

### 文章管理
- 文章发布 / 编辑 / 删除
- 文章状态管理（草稿 / 已发布）
- 分页查询（支持分类和状态筛选）
- 已发布文章列表（前台展示，首页支持分页）
- 已发布列表 Redis 缓存（缓存总数与 ID 顺序，5 分钟 TTL，写操作版本号失效）
- 文章详情查询（远程填充分类名称和作者名称，名称缓存 30 分钟）

### 文件上传
- 图片上传，返回 Nginx 可访问的 URL

### 消息队列

- 3 个 Direct Exchange、4 个业务队列，文章 / 用户 / 文件模块的生产端与消费端均已接通；
- 消费者：`ArticlePublishConsumer`、`ArticleLogConsumer`、`UserLogConsumer`、`FileUploadConsumer`；
- 生产者开启 publisher confirm 与 returns，投递失败会记录日志；
- 消费失败重试 3 次（1 秒起、2 倍递增、上限 10 秒），之后不重回队列；
- 失败消息经 Broker 侧策略转入 `dlx.exchange` 下对应的 `*.dlq`。

## 核心链路

1. **登录**：`user` 服务校验用户名与密码，签发 JWT，并把 Token 写入 Redis（有效期 1 小时）。
2. **鉴权**：请求经 Gateway 的 `AuthFilter` 验签，用户信息写入 `X-User-Claims`；下游 `LoginInterceptor` 再查 Redis 确认 Token 有效。
3. **文章列表**：`article` 服务用 PageHelper 分页查询，再通过 OpenFeign 调 `category` / `user` 服务填充分类名与作者名。
4. **消息**：文章、用户、文件模块向 RabbitMQ 发送消息，4 个业务队列均有消费者；失败重试 3 次后转入死信队列。

## 安全设计与已知限制

- JWT 采用 HS256 签名，有效期 1 小时；登录成功后 Token 同时写入 Redis，登出或修改密码后删除，实现主动失效。
- 网关 `AuthFilter` 统一校验 JWT，并把用户信息通过 `X-User-Claims` 透传给下游；业务服务的 `LoginInterceptor` 再校验 Redis 中 Token 是否存在，避免只信任签名。
- 密码当前使用 **MD5 哈希（未加盐）** 存储，属于项目早期实现。生产环境应迁移到 **BCrypt / Argon2** 等带盐慢哈希；迁移时可在用户下次登录成功后按新算法重写密码。
- 登录失败限流已实现：账号 5 次 / 5 分钟、IP 20 次 / 5 分钟，任一超限即拒绝；失败文案统一为“用户名或密码错误”，超限返回“尝试次数过多，请稍后重试”。
- JWT 密钥、数据库密码、RabbitMQ 凭据目前使用项目默认值，仅适合本地开发；公网部署前应改为环境变量或 Nacos 配置注入，并轮换默认值。
- 参数校验使用 Spring Validation；网关统一鉴权，业务服务通过登录拦截器保护受保护路由。


