# 博客系统 (Blog System)

基于 Spring Boot 3 的全栈博客系统，支持多用户、JWT 认证、Redis 缓存、Kafka 消息队列。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.x |
| 数据库 | MySQL 8.0 |
| ORM | MyBatis |
| 缓存 | Redis |
| 消息队列 | Apache Kafka |
| 认证 | JWT (jjwt 0.12.x) |
| API文档 | Knife4j / Swagger |
| 构建工具 | Maven |

## 功能特性

- 用户注册与登录（JWT 无状态认证）
- 文章增删改查（多用户数据隔离）
- Redis 缓存加速（文章列表与详情）
- Kafka 消息队列（文章操作事件记录）
- 统一返回格式与全局异常处理
- AOP 日志切面
- Swagger 接口文档
- 内置演示前端页面

## 快速启动

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 7.0+
- Kafka 3.x

### 1. 创建数据库
```sql
CREATE DATABASE blog;