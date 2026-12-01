# 博客系统 (Blog System)

> 基于 Spring Boot 3 的全栈博客系统。在原有「多用户社交博客」基础上，升级为**三级角色分权 + 内容治理闭环 + 平台公告 + 审计留痕**的可运营系统；同时**保持运维接口无鉴权、原有社交功能零改动**，供独立 AI 运维助手直接调用。

---

## 目录

- [一、技术栈](#一技术栈)
- [二、核心功能](#二核心功能)
- [三、快速开始](#三快速开始)
- [四、权限模型](#四权限模型)
- [五、API 接口一览](#五api-接口一览)
- [六、前端页面](#六前端页面)
- [七、数据库结构](#七数据库结构)
- [八、配置说明](#八配置说明)
- [九、项目结构](#九项目结构)
- [十、相关文档](#十相关文档)
- [十一、生产环境建议与风险提示](#十一生产环境建议与风险提示)

---

## 一、技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 后端框架 | Spring Boot 3.3.2 | Java 17 |
| 数据库 | MySQL 8.0 | InnoDB / utf8mb4 |
| ORM | MyBatis 3.0.3 | 驼峰映射开启 |
| 缓存 | Redis 7+ | Lettuce 连接池，文章列表/详情缓存 |
| 消息队列 | Apache Kafka 3.x | 文章操作事件；**可开关，默认关闭并同步落库** |
| 认证 | JWT (jjwt 0.12.6) | 无状态令牌，密钥/有效期可配 |
| 密码加密 | BCrypt (spring-security-crypto) | 密码不以明文存储 |
| API 文档 | Knife4j / Swagger (OpenAPI 3) | `/doc.html` |
| AOP | spring-boot-starter-aop | 访问日志 + 角色鉴权切面 |
| 构建工具 | Maven | 提供 `mvnw` 包装脚本 |

---

## 二、核心功能

### 2.1 三级角色权限

| 角色 | role 值 | 典型能力 |
|------|---------|----------|
| 游客 | 未登录 | 阅读公开文章、评论、用户主页；登录/注册；**所有写操作返回 401** |
| 普通用户 | 1 | 发表/修改/删除**自己**的文章、评论、点赞、关注、私信、分享、举报、申诉 |
| 管理员 | 3 | 用户管理、内容审核、举报处理、申诉复核、公告发布、审计日志；**仅在后台，登录后直达 `/admin.html`** |

- 角色与账号状态**每次请求实时查库**，改角色/禁用后旧令牌立即失效。
- JWT 本身不含角色，前端拿到的 `role` 仅用于决定登录落点，**真实权限以后端校验为准**。

### 2.2 内容治理闭环

`举报 → 管理员处理 → 作者申诉 → 管理员复核 → 恢复公开` 全链路可追溯：

1. 用户在文章页或评论处提交举报（防重复）。
2. 管理员「维持原状」或「下架」；下架采取**转私密**（`status=0, taken_down=1`），不物理删除。
3. 系统私信通知**举报人处理结果**与**作者下架原因及申诉途径**（绕过「未互关最多 3 条」限制）。
4. 作者仅可对自己被下架的文章提交一次申诉。
5. 管理员批准申诉**仅标记通过，不自动公开**；需管理员在内容审核中手动「恢复公开」。
6. 被下架文章：作者不能自行重新公开，接口返回 403 并引导走申诉。

### 2.3 平台公告

管理员在后台发布公告，事务内给所有正常状态用户逐条发送站内通知（管理员本人跳过）；用户端 `dashboard.html` 展示「平台公告」。

### 2.4 运维接口（供独立 Agent 助手，保持无鉴权）

> **硬约束**：`/api/ops/**` 与 `/api/stats/**` 无条件放行，接口路径、鉴权方式、返回结构均未改变，独立运维助手**零改动**即可调用。切勿为这些接口添加鉴权。

| 接口 | 方法 | 用途 |
|------|------|------|
| `/api/ops/health` | GET | 健康检查（含 Redis 连通性） |
| `/api/ops/metrics` | GET | JVM 内存、CPU 核数、线程数 |
| `/api/ops/clear-cache` | POST | 清除 `blog:article:*` 缓存 |
| `/api/ops/restart-request` | POST | 记录重启请求（不真正重启） |
| `/api/stats/overview` | GET | 用户/文章/评论总数 |
| `/api/stats/logs` | GET | 读取最近系统日志 |

### 2.5 基础设施能力

- 统一返回格式 `Result` + 全局异常处理 `BizException` / `GlobalExceptionHandler`
- AOP 访问日志与管理端 `@RequireRole` 鉴权切面
- Redis 缓存加速、MyBatis 驼峰映射、线程池配置
- Kafka 事件链路支持**优雅降级**（见 [8.3 Kafka 开关](#83-kafka-开关)）

---

## 三、快速开始

### 3.1 环境要求

- JDK 17+
- MySQL 8.0+
- Redis 7.0+
- Kafka 3.x（**可选**：本地无 Kafka 时可关闭，走同步落库降级）

### 3.2 数据库初始化

```sql
CREATE DATABASE IF NOT EXISTS blog DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

按以下顺序执行脚本（缺任一脚本，对应接口会报 500）：

```bash
# 1) 导入基础表结构（首次部署；可参考仓库内数据库备份 .workbuddy/backup/blog_backup_20261201.sql）
# 2) 依次执行三个升级脚本
mysql -uroot -p blog < docs/sql/权限升级脚本.sql
mysql -uroot -p blog < docs/sql/举报申诉升级脚本.sql
mysql -uroot -p blog < docs/sql/公告功能升级脚本.sql
```

> ⚠️ 执行升级脚本前请先备份：`mysqldump -uroot -p blog > blog_backup.sql`

### 3.3 配置文件

复制模板并修改本地配置：

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

关键项（完整模板见 [八、配置说明](#八配置说明)）：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/blog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:your-local-db-password}
spring.data.redis.host=localhost
spring.data.redis.port=6379
blog.kafka.enabled=false
blog.jwt.secret=请替换为至少32字符的密钥
blog.jwt.expireMillis=3600000
```

> `application.properties` 已从 git 索引移除，仅本地保留；模板中敏感项均为占位符。

### 3.4 启动应用

```bash
# 方式一：Maven 插件
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package -DskipTests
java -jar target/blog-0.0.1-SNAPSHOT.jar
```

默认端口 `8080`，启动后：

- 前端入口：<http://localhost:8080/>
- 接口文档：<http://localhost:8080/doc.html>

### 3.5 初始化第一个管理员

先通过 `/register` 注册一个普通账号，再由 DBA 在数据库中提升角色：

```sql
-- 将目标账号提升为管理员（role=3, status=1）
UPDATE user SET role = 3, status = 1 WHERE username = '你的管理员账号';
```

> ⚠️ 管理员密码必须存 BCrypt 哈希，禁止明文；首次登录后立即修改密码，不要把明文密码写进任何脚本或文档。

---

## 四、权限模型

### 4.1 鉴权链路

```
请求 → JwtInterceptor 解析令牌
     ├─ GuestAccessRule 命中（路径 + HTTP 方法）→ 直接放行
     ├─ 未命中且无有效令牌 → 401
     └─ 有令牌 → 实时查库校验 status（禁用即失效）
           └─ 管理员接口经 @RequireRole + RoleAspect 校验 role=3
```

放行决策集中在 `GuestAccessRule`，按「路径 + HTTP 方法」双维度判定，杜绝「按路径放行导致写接口越权」。

### 4.2 游客可访问范围

| 类别 | 路径 |
|------|------|
| 页面 | `/`、`/index.html`、`/login.html`、`/register.html`、`/article.html`、`/dashboard.html`、`/messages.html`、`/user.html`、`/settings.html`、`/admin.html` |
| 认证 | `POST /login`、`POST /register`、`GET /info`、`GET /hello` |
| 公开数据（仅 GET） | `/public/**`、`/users/{id}`、`/users/{id}/follow-stats`、`/articles/{id}/comments` |
| 接口文档 | `/doc.html`、`/v3/api-docs/**`、`/swagger-ui/**` |
| 运维接口 | `/api/ops/**`、`/api/stats/**`（无条件放行） |

其余接口（关注、私信、评论、点赞、分享、举报、申诉、公告、管理端等）一律要求登录。

---

## 五、API 接口一览

> 统一返回结构：`{ "code": 200, "message": "success", "data": ... }`；令牌通过 `Authorization: Bearer <token>` 传递。

### 5.1 认证与用户

| 接口 | 方法 | 鉴权 | 说明 |
|------|------|------|------|
| `/register` | POST | 游客 | 注册，role 固定为 1，防自助提权 |
| `/login` | POST | 游客 | 返回 token/userId/nickname/**role**；管理员据此直达后台 |
| `/info` | GET | 游客 | 当前登录用户信息 |
| `/users/{id}` | GET | 游客 | 用户公开主页 |
| `/users/avatar` | PUT | 登录 | 修改头像 |
| `/users/nickname` | PUT | 登录 | 修改昵称 |
| `/users/password` | PUT | 登录 | 修改密码 |
| `/users/account` | DELETE | 登录 | 注销账号 |

### 5.2 文章与互动

| 接口 | 方法 | 鉴权 | 说明 |
|------|------|------|------|
| `/public/articles` | GET | 游客 | 公开文章列表（分页） |
| `/public/articles/{id}` | GET | 游客 | 公开文章详情 |
| `/public/users/{userId}/articles` | GET | 游客 | 指定用户公开文章 |
| `/public/search` | GET | 游客 | 公开搜索 |
| `/articles` | GET | 登录 | 我的文章列表 |
| `/articles/{id}` | GET | 登录 | 文章详情 |
| `/articles` | POST | 登录 | 发布文章 |
| `/articles/{id}` | PUT | 登录 | 修改自己的文章 |
| `/articles/{id}/status` | PUT | 登录 | 切换公开/私密（**被下架文章禁止**） |
| `/articles/{id}` | DELETE | 登录 | 删除自己的文章 |
| `/articles/{articleId}/comments` | GET | 游客 | 评论列表（含楼中楼） |
| `/articles/{articleId}/comments` | POST | 登录 | 发表评论 |
| `/comments/{id}` | DELETE | 登录 | 删除自己的评论 |
| `/articles/{articleId}/like` | POST | 登录 | 点赞/取消点赞 |
| `/articles/{articleId}/like/status` | GET | 登录 | 我的点赞状态 |
| `/articles/{articleId}/share` | POST | 登录 | 分享文章 |

### 5.3 关注与私信

| 接口 | 方法 | 鉴权 | 说明 |
|------|------|------|------|
| `/users/{followedId}/follow` | POST / DELETE | 登录 | 关注 / 取消关注 |
| `/users/{userId}/follow-status` | GET | 游客 | 关注状态 |
| `/users/{userId}/following` | GET | 游客 | 关注列表 |
| `/users/{userId}/followers` | GET | 游客 | 粉丝列表 |
| `/users/{userId}/mutual` | GET | 游客 | 互关列表 |
| `/users/{userId}/follow-stats` | GET | 游客 | 关注统计 |
| `/messages` | POST | 登录 | 发送私信（未互关最多 3 条） |
| `/messages/conversation` | GET | 登录 | 会话详情 |
| `/messages/received` | GET | 登录 | 收件箱 |
| `/messages/sent` | GET | 登录 | 发件箱 |
| `/messages/{id}/read` | PUT | 登录 | 标记已读 |
| `/messages/read-all` | PUT | 登录 | 全部标记已读 |

### 5.4 举报 / 申诉 / 公告

| 接口 | 方法 | 鉴权 | 说明 |
|------|------|------|------|
| `/api/reports` | POST | 登录 | 提交举报（`targetType=ARTICLE/COMMENT`），防重复 |
| `/api/appeals` | POST | 登录 | 作者对被下架文章提交申诉 |
| `/api/appeals/mine` | GET | 登录 | 查看我的申诉 |
| `/api/notices` | GET | 登录 | 查看平台公告（倒序，默认 20 条） |

### 5.5 管理端（全部 `@RequireRole`，仅管理员）

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/admin/overview` | GET | 运营概览（用户/文章/评论/待处理数） |
| `/api/admin/users` | GET | 用户列表（密码脱敏） |
| `/api/admin/users/{id}/role` | PUT | 修改角色（禁止改自己） |
| `/api/admin/users/{id}/status` | PUT | 禁用/启用（禁止禁用自己） |
| `/api/admin/articles` | GET | 全部文章（含私密） |
| `/api/admin/articles/{id}` | DELETE | 下架文章（转私密 + 通知作者） |
| `/api/admin/articles/{id}/restore` | PUT | 恢复公开（需存在已批准申诉） |
| `/api/admin/comments` | GET | 全部评论 |
| `/api/admin/comments/{id}` | DELETE | 删除违规评论（含子回复） |
| `/api/admin/reports` | GET | 举报列表 |
| `/api/admin/reports/{id}/handle` | PUT | 处理举报（维持/下架，双向通知） |
| `/api/admin/appeals` | GET | 申诉列表 |
| `/api/admin/appeals/{id}/handle` | PUT | 复核申诉（批准/驳回） |
| `/api/admin/notices` | POST / DELETE | 发布公告 / 删除公告 |
| `/api/admin/audit-logs` | GET | 管理操作审计（最近 50 条） |
| `/api/admin/article-logs` | GET | 文章事件日志 |
| `/api/admin/system-logs` | GET | 应用系统日志末尾 N 行 |

---

## 六、前端页面

| 页面 | 说明 |
|------|------|
| `index.html` | 首页；管理员登录态会**自动改道到后台，不展示首页** |
| `login.html` | 登录；写入 role，管理员直达 `/admin.html`，普通用户回首页 |
| `register.html` | 注册 |
| `dashboard.html` | 个人中心；含「平台公告」模块与管理员入口 |
| `article.html` | 文章详情；文章/评论**举报入口**、被下架提示、**作者申诉入口** |
| `messages.html` | 私信与系统通知（举报结果、下架通知、公告通知） |
| `user.html` | 用户主页 |
| `settings.html` | 个人设置 |
| `admin.html` | **管理后台**：概览、用户、内容、举报、申诉、公告、日志七模块 |

---

## 七、数据库结构

### 7.1 基础表

`user`、`article`、`comment`、`article_like`、`article_share`、`user_follow`、`friendship`、`message`、`article_log`。

### 7.2 改造新增

| 变更 | 说明 |
|------|------|
| `user.status` | 账号状态：1 正常 / 0 禁用（禁用后令牌即时失效） |
| `article.taken_down` | 是否被管理员下架：0 否 / 1 是（区分作者主动私密） |
| `report` | 举报（防重复：`reporter_id + target_type + target_id` 唯一） |
| `admin_audit` | 管理操作审计 |
| `appeal` | 下架申诉 |
| `notice` | 平台公告 |

对应脚本：`docs/sql/` 下三个升级脚本，**必须按 权限 → 举报申诉 → 公告 顺序执行**。

---

## 八、配置说明

### 8.1 服务与数据源

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `server.port` | `8080` | 服务端口 |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/blog...` | 数据库连接 |
| `spring.datasource.username` | `${DB_USER:root}` | 支持环境变量覆盖 |
| `spring.datasource.password` | `${DB_PASSWORD:...}` | **生产必须环境变量注入** |
| `spring.data.redis.host/port` | `localhost:6379` | Redis 连接 |
| `mybatis.configuration.map-underscore-to-camel-case` | `true` | 驼峰映射 |

### 8.2 JWT

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `blog.jwt.secret` | 开发用占位密钥 | 至少 32 字符（256 位），**生产必须替换** |
| `blog.jwt.expireMillis` | `3600000` | 有效期（毫秒），默认 1 小时 |

### 8.3 Kafka 开关

| 取值 | 行为 | 适用场景 |
|------|------|----------|
| `blog.kafka.enabled=false`（默认） | 生产者/消费者不注册；文章操作日志**同步写入 `article_log`**，不丢日志、不刷屏 | 本地开发、无 Kafka 环境 |
| `blog.kafka.enabled=true` | 启用 Kafka 异步事件链路；发送失败时仍自动降级同步落库 | 有 Kafka、需异步解耦 |

其他 Kafka 配置：`spring.kafka.bootstrap-servers=localhost:9092`，生产者 String 序列化、消费者 String 反序列化、`group-id=blog-group`、`auto-offset-reset=earliest`。

> ⚠️ 从 `false` 切回 `true` 且使用 `earliest` 时，消费者会重放历史消息导致 `article_log` 重复；可改为 `latest` 或重置消费组位点。

### 8.4 接口文档

```properties
springdoc.swagger-ui.path=/doc.html
knife4j.enable=true
```

---

## 九、项目结构

```
src/main/java/com/example/day1/
├── common/         # Roles、UserStatus、RequireRole、GuestAccessRule、Result、SystemNotice 等
├── config/         # WebConfig、JwtProperties、Knife4jConfig、RedisConfig、ThreadPoolConfig
├── interceptor/    # JwtInterceptor（统一鉴权入口）
├── aop/            # LogAspect（访问日志）、RoleAspect（角色校验）
├── controller/     # Auth / Article / Comment / User / Follow / Like / Share / Message
│                   # Report / Appeal / Notice / Admin / Ops / StatsApi / Log
├── service/        # 各领域业务 + AdminAuditService、ArticleLogService
├── mapper/         # MyBatis 接口
├── entity/         # User、Article、Report、Appeal、Notice、AdminAudit 等
├── exception/      # BizException、GlobalExceptionHandler
├── kafka/          # KafkaProducerService（含降级）、KafkaConsumerService（可开关）
└── utils/          # JWTUtil
src/main/resources/
├── static/         # 9 个前端页面（含 admin.html）
├── application.properties.example
├── logback-spring.xml
docs/
├── sql/            # 三个升级脚本
├── 权限改造-配置与自测说明.md
├── 权限改造-测试报告.md
├── 博客智能运维助手-实施方案.md
└── 改造前后对比报告.md
```

---

## 十、相关文档

| 文档 | 用途 |
|------|------|
| [权限改造-配置与自测说明.md](docs/权限改造-配置与自测说明.md) | 接口鉴权矩阵、自测步骤、Kafka 开关 |
| [权限改造-测试报告.md](docs/权限改造-测试报告.md) | 游客边界、登录态、举报/下架/申诉/公告闭环实测结论 |
| [博客智能运维助手-实施方案.md](docs/博客智能运维助手-实施方案.md) | 运维/统计接口对接方案（无鉴权） |
| [改造前后对比报告.md](docs/改造前后对比报告.md) | 改造基线、逐项功能对比、数据库变化 |

---

## 十一、生产环境建议与风险提示

1. **敏感配置外置**：数据库密码、JWT 密钥一律用环境变量注入，禁止提交真实值；`application.properties` 不入库。
2. **管理员安全**：密码存 BCrypt；首次登录改密；管理员仅存在于后台，前端隐藏不能代替后端 `@RequireRole` 校验。
3. **运维接口暴露面**：`/api/ops/**`、`/api/stats/**` 无鉴权是刻意设计（供独立 Agent 助手），部署时**务必通过网络层（防火墙/Nginx/内网）限制来源 IP**，避免公网裸奔。
4. **SQL 升级顺序**：权限 → 举报申诉 → 公告，执行前备份；缺脚本会导致对应接口 500。
5. **Kafka 降级**：本地默认 `blog.kafka.enabled=false`；切回 `true` 时注意 `auto-offset-reset=earliest` 的消息重放导致日志重复。
6. **日志膨胀**：Kafka 不可用时会产生大量重连日志，建议开启日志滚动（见 `logback-spring.xml`）并定期清理 `logs/blog.log`。
7. **编译验证**：`mvn -o compile`；前端内联 JS 可用 `node --check` 校验。

---

> 项目遵循阿里巴巴 Java 开发手册编码规范；所有改造保持原有社交功能与运维接口调用方式不变。
