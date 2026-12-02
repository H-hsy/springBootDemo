# spring-boot-demo

一个标准的 Spring Boot 单模块示例项目。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| Spring Boot | 2.7.12 |
| Java | 11 |
| 构建工具 | Maven 3.6.3 |
| 数据访问 | MyBatis（mybatis-spring-boot-starter 2.3.1） |
| 数据库 | MySQL 8（com.mysql:mysql-connector-j 8.0.33） |
| 工具 | Lombok |

## 目录结构

```
spring-boot-demo
├── pom.xml
└── src
    ├── main
    │   ├── java/com/example/demo
    │   │   ├── SpringBootDemoApplication.java   # 启动类（含 @MapperScan）
    │   │   ├── controller/HelloController.java  # REST 接口示例
    │   │   ├── entity/User.java                 # 实体（Lombok @Data）
    │   │   └── mapper/UserMapper.java           # MyBatis Mapper 接口
    │   └── resources
    │       ├── application.yml                  # 配置文件
    │       └── mapper/UserMapper.xml            # MyBatis SQL
    └── test/java/com/example/demo
        └── SpringBootDemoApplicationTests.java
```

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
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

启动后访问 <http://localhost:8080/hello>，应返回 `Hello, Spring Boot!`。

## 说明

- 数据访问采用 MyBatis 经典 XML 方式，`UserMapper.findAll()` 对应的 SQL 在
  `src/main/resources/mapper/UserMapper.xml`。
- 启动类上的 `@MapperScan("com.example.demo.mapper")` 会自动注册 mapper 接口，
  无需在每个接口上加 `@Mapper`。
- 若只想验证 Web 部分而暂不连数据库，可临时注释掉 `application.yml` 中的
  `spring.datasource` 配置并在启动类上排除 `DataSourceAutoConfiguration`，
  但本示例默认按“已配置 MySQL”来运行。
- 如需升级到最新 2.7.x，可把 `pom.xml` 中 `spring-boot-starter-parent` 版本改为
  `2.7.18`。
