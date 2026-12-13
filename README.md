# 诗词收纳平台

一个基于 Java Servlet + JSP + MySQL 的诗词收纳 Web 项目。

## 目录结构

- `src/main/java/poem/` — Java 后端源码
- `src/main/webapp/` — JSP 页面、样式、图片与依赖
- `database/` — 数据库建表、初始化脚本

## 运行准备

1. 导入 `database/01_schema.sql`、`02_seed.sql` 等脚本初始化数据库。
2. 将 `src/main/java/db.properties.example` 复制为 `src/main/java/db.properties`，并填写自己的数据库连接信息。
3. 使用 Maven 打包为 WAR（`mvn package`），部署到 Tomcat。

`db.properties` 含数据库凭据，已加入 `.gitignore`，请勿提交到公开仓库。
