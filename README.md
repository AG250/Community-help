# 社区志愿服务管理系统

一个基于 Spring Boot 3 开发的社区志愿服务管理系统，活动管理、志愿者服务、失物招领等功能。

## 技术栈

- **后端框架**: Spring Boot 3.2.0
- **JDK版本**: Java 17
- **数据库**: MySQL 8.x
- **持久层**: MyBatis-Plus 3.5.5
- **安全认证**: JWT (JSON Web Token)
- **API文档**: SpringDoc OpenAPI 2.3.0 (Swagger UI)
- **对象存储**: 阿里云 OSS
- **工具类**: Hutool 5.8.23
- **构建工具**: Maven

## 功能模块

### 用户模块

- 用户注册/登录
- 实名认证
- 个人信息管理
- JWT Token认证

### 社区公告模块

- 公告发布
- 公告列表查询
- 公告详情查看

### 活动模块

- 志愿活动发布
- 活动报名/取消报名
- 活动状态管理

### 失物招领模块

- 失物信息发布
- 招领信息发布
- 物品状态管理

### 评论模块

- 评论发布
- 评论列表查询

### 管理员模块

- 数据统计看板
- 活动审核
- 志愿者审核
- 用户管理

### 文件模块

- 图片上传
- 阿里云OSS集成

## 项目结构

```
community/
├── src/main/java/com/xxx/community/
│   ├── CommunityApplication.java    # 启动类
│   ├── config/                       # 配置类
│   │   ├── jwt/                      # JWT配置
│   │   ├── oss/                      # OSS配置
│   │   ├── swagger/                  # Swagger配置
│   │   ├── JacksonConfig.java        # Jackson配置
│   │   └── MyBatisPlusConfig.java    # MyBatis-Plus配置
│   ├── common/                       # 公共类
│   │   ├── exception/                # 异常处理
│   │   ├── result/                   # 统一返回结果
│   │   └── utils/                    # 工具类
│   ├── interceptor/                  # 拦截器
│   ├── scheduler/                    # 定时任务
│   └── module/                       # 业务模块
│       ├── user/                     # 用户模块
│       ├── post/                     # 帖子/公告模块
│       ├── activity/                 # 活动模块
│       ├── lost/                     # 失物招领模块
│       ├── comment/                  # 评论模块
│       ├── category/                 # 分类模块
│       ├── admin/                    # 管理员模块
│       └── file/                     # 文件模块
├── src/main/resources/
│   ├── application.yml               # 主配置文件
│   ├── application-dev.yml           # 开发环境配置
│   └── mapper/                       # MyBatis XML映射文件
└── pom.xml                           # Maven依赖
```

## 快速开始

### 1. 环境准备

- JDK 17+
- MySQL 8.x
- Maven 3.8+

### 2. 数据库配置

创建数据库：

```sql
CREATE DATABASE community CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 配置文件

复制 `application-example.yml` 为 `application.yml`，并修改以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/community?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: your_username
    password: your_password

jwt:
  secret: your-secret-key-must-be-at-least-256-bits-long-for-security

aliyun:
  oss:
    endpoint: your-oss-endpoint
    accessKeyId: your-access-key-id
    accessKeySecret: your-access-key-secret
    bucketName: your-bucket-name
```

### 4. 运行项目

```bash
# 方式一：使用 Maven
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package
java -jar target/community-1.0.0.jar
```

### 5. 访问 API 文档

启动成功后，访问 Swagger UI：

```
http://localhost:8080/swagger-ui.html
```

## API 接口概览

| 模块   | 接口路径               | 说明     |
| ---- | ------------------ | ------ |
| 用户   | `/api/user/**`     | 用户相关接口 |
| 公告   | `/api/post/**`     | 社区公告接口 |
| 活动   | `/api/activity/**` | 志愿活动接口 |
| 失物招领 | `/api/lost/**`     | 失物招领接口 |
| 评论   | `/api/comment/**`  | 评论接口   |
| 分类   | `/api/category/**` | 分类接口   |
| 文件   | `/api/file/**`     | 文件上传接口 |
| 管理员  | `/api/admin/**`    | 管理员接口  |

## 项目特点

- 采用 RESTful API 设计风格
- 统一的异常处理和返回结果封装
- JWT 无状态认证机制
- MyBatis-Plus 简化数据库操作
- 集成 Swagger 自动生成 API 文档
- 阿里云 OSS 实现文件存储
- 定时任务自动更新活动状态

## 开发计划

- [ ] 前端页面开发
- [ ] 消息通知功能
- [ ] 积分系统
- [ ] 数据统计报表
- [ ] 系统日志管理

## 许可证

MIT License

## 联系方式

如有问题或建议，欢迎提交 Issue 或 Pull Request。
