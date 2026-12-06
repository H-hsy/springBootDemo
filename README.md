# spring-boot-demo

一个标准的 Spring Boot 单模块示例项目，包含 MySQL / MyBatis / Redis 与 JWT 鉴权示例。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| Spring Boot | 2.7.12 |
| Java | 11 |
| 构建工具 | Maven 3.6.3 |
| 数据访问 | MyBatis（mybatis-spring-boot-starter 2.3.1） |
| 数据库 | MySQL 8（com.mysql:mysql-connector-j 8.0.33） |
| 缓存 | Redis（spring-boot-starter-data-redis） |
| 安全认证 | JWT（jjwt 0.11.5，HS256） |
| 参数校验 | spring-boot-starter-validation |
| 工具 | Lombok |

## 目录结构

```
spring-boot-demo
├── pom.xml
└── src
    ├── main
    │   ├── java/com/example/demo
    │   │   ├── SpringBootDemoApplication.java   # 启动类（含 @MapperScan）
    │   │   ├── config/
    │   │   │   ├── JwtProperties.java           # @ConfigurationProperties 绑定 jwt.*
    │   │   │   └── WebConfig.java               # 注册拦截器 + 白名单
    │   │   ├── controller/
    │   │   │   ├── AuthController.java          # 登录 / 签发 Token
    │   │   │   ├── HelloController.java         # /hello、/me、/cache 示例
    │   │   │   └── UserController.java          # 用户 CRUD 接口
    │   │   ├── entity/User.java                 # 实体（Lombok @Data）
    │   │   ├── exception/
    │   │   │   ├── AuthException.java           # 鉴权异常
    │   │   │   └── GlobalExceptionHandler.java  # 统一 401 响应
    │   │   ├── interceptor/JwtInterceptor.java  # 校验 Token
    │   │   ├── mapper/UserMapper.java           # MyBatis Mapper 接口
    │   │   └── util/JwtUtils.java               # Token 签发 / 解析 / 校验
    │   └── resources
    │       ├── application.yml                  # 配置文件（含 jwt.*）
    │       └── mapper/UserMapper.xml            # MyBatis SQL
    └── test/java/com/example/demo
        └── SpringBootDemoApplicationTests.java
```

## JWT 鉴权

采用 **jjwt 0.11.5 + 自定义 HandlerInterceptor** 的方式，不引入 Spring Security，
流程清晰、便于理解 JWT 本身：

```
客户端               拦截器 JwtInterceptor              JwtUtils
  |                        |                              |
  |-- 请求 (Bearer Token) -->|                              |
  |                        |-- 解析 + 验签 + 检查过期 ------>|
  |                        |<------------- Claims ----------|
  |                        |-- 存入 request.currentUser      |
  |<--- 正常业务响应 --------|                              |
```

关键组件：

- **JwtProperties**：`@ConfigurationProperties(prefix = "jwt")` 把 `application.yml`
  中的 `jwt.*` 绑定到字段；`secret` 至少 32 字节，生产环境用环境变量覆盖。
- **JwtUtils**：用 `Keys.hmacShaKeyFor(...)` 生成 HS256 签名密钥（构造时缓存），
  `generateToken()` 签发，`parseClaims()` 解析并验签、校验过期。
- **JwtInterceptor**：从 `Authorization: Bearer <token>` 中提取 Token，校验通过后
  把 subject 写入 `request.setAttribute("currentUser", ...)`。
- **WebConfig**：拦截 `/**`，白名单放 `/auth/login`、`/error`。
- **GlobalExceptionHandler**：把鉴权异常统一转成 HTTP 401 + JSON。

### 接口清单

| 方法 | 路径 | 是否鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | `/auth/login?username=admin&password=123456` | 否 | 登录，返回 token |
| GET | `/hello` | 是 | 示例接口 |
| GET | `/me` | 是 | 返回当前登录用户 |
| GET | `/users` | 是 | 用户列表 |
| GET | `/users/{id}` | 是 | 用户详情，不存在返回 404 |
| POST | `/users` | 是 | 新增用户，返回带 id 的对象（201） |
| PUT | `/users/{id}` | 是 | 全量更新用户 |
| DELETE | `/users/{id}` | 是 | 删除用户（204） |
| POST | `/cache` | 是 | 写 Redis 缓存（需 Redis） |

### 快速验证

```bash
# 1. 登录拿 Token（演示账号 admin / 123456）
curl -X POST "http://localhost:8080/auth/login?username=admin&password=123456"

# 2. 不带 Token 访问 -> 401 {"code":401,"message":"未登录或 Token 缺失"}
curl "http://localhost:8080/hello"

# 3. 带 Token 访问 -> 200 Hello, Spring Boot
curl -H "Authorization: Bearer <上一步返回的 token>" "http://localhost:8080/hello"

# 4. 查看当前登录用户
curl -H "Authorization: Bearer <token>" "http://localhost:8080/me"

# 5. 用户 CRUD（均需带 Token，且需要 MySQL）
curl -H "Authorization: Bearer <token>" "http://localhost:8080/users"
curl -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -X POST -d '{"username":"alice","email":"alice@example.com"}' "http://localhost:8080/users"
curl -H "Authorization: Bearer <token>" "http://localhost:8080/users/1"
curl -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -X PUT -d '{"username":"alice2","email":"alice2@example.com"}' "http://localhost:8080/users/1"
curl -H "Authorization: Bearer <token>" -X DELETE "http://localhost:8080/users/1"
```

### 面试常问点

- **JWT 三段结构**：Header（算法/类型）、Payload（标准声明 + 自定义 claims）、
  Signature（对前两段签名，防篡改）。Base64Url 编码不是加密，别在 Payload 放敏感信息。
- **签名算法**：HS256（对称，同一把密钥签发/校验）vs RS256（非对称，私钥签发、
  公钥校验）。jjwt 中密钥太短会抛 `WeakKeyException`。
- **校验失败分类**：`ExpiredJwtException`（过期）、`SignatureException`（签名不匹配）、
  `MalformedJwtException`（格式错误）都继承 `JwtException`，可统一捕获。
- **Token 无法主动失效**：JWT 无状态，服务端不下发即无法作废。常见方案：短有效期 +
  Refresh Token、Redis 黑名单（注销时把 jti 加入黑名单）、改密码提升 token 版本号。
- **拦截器 vs 过滤器**：`HandlerInterceptor` 是 Spring MVC 层，能拿到 Handler 方法、
  方便注入 Bean；`Filter` 是 Servlet 层，执行更早。只做鉴权两者皆可。

## 运行前准备（MySQL）

1. 启动本地 MySQL，创建数据库和示例表：

```sql
CREATE DATABASE IF NOT EXISTS `demo` DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `username`    VARCHAR(64)  NOT NULL,
  `email`       VARCHAR(128) DEFAULT NULL,
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4;
```

2. 修改 `src/main/resources/application.yml` 中的数据库连接（`url` / `username` / `password`）。

## 构建与运行

```bash
# 编译
mvn clean compile

# 打包
mvn clean package

# 运行
mvn spring-boot:run
```

启动后：

- 登录：<http://localhost:8080/auth/login?username=admin&password=123456>
- 受保护示例：<http://localhost:8080/hello>（需带 Authorization 请求头）

## 说明

- 数据访问采用 MyBatis 经典 XML 方式，用户 CRUD 的 SQL 都在
  `src/main/resources/mapper/UserMapper.xml`（insert 用 `useGeneratedKeys` 回填自增主键）。
- `@Valid` 校验失败由 `GlobalExceptionHandler` 统一返回 400 + 字段错误信息。
- 启动类上的 `@MapperScan("com.example.demo.mapper")` 会自动注册 mapper 接口，
  无需在每个接口上加 `@Mapper`。
- 登录目前使用内存账号 `admin/123456` 演示；真实项目应改为查库 + BCrypt 校验，
  见 `AuthController.login()` 的注释。
- 若只想验证 Web/JWT 部分而暂不连数据库，可临时注释掉 `application.yml` 中的
  `spring.datasource` 配置并在启动类上排除 `DataSourceAutoConfiguration`。
- 如需升级到最新 2.7.x，可把 `pom.xml` 中 `spring-boot-starter-parent` 版本改为
  `2.7.18`。
