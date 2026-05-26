# App Server Workspace

本仓库包含一个 Vue 2 前端和一个 Spring Boot 后端：

- 前端目录：`ZTEX`
- 后端目录：`app-server`

## 环境要求

- Node.js 16 及以上
- npm 8 及以上
- JDK 17
- Maven 3.9 及以上
- SQL Server 2008 R2 及以上

## 前端开发与打包

前端工程目录为 `ZTEX`。

安装依赖：

```bash
cd ZTEX
npm install
```

本地启动：

```bash
cd ZTEX
npm run dev
```

前端打包：

```bash
cd ZTEX
npm run build
```

打包产物默认输出到 `ZTEX/dist`。

## 后端开发与打包

后端工程目录为 `app-server`，启动类为 `com.example.app.AppServerApplication`。

先执行测试：

```bash
mvn -pl app-server -am test
```

本地启动后端：

```bash
mvn -pl app-server spring-boot:run 切换prod模式用bin\run-app-server-prod-legacy-db.bat 启动
```

后端打包：

```bash
mvn clean package -pl app-server -am -DskipTests
```

打包完成后，Jar 文件默认位于：

```text
app-server/target/app-server.jar
```

直接运行 Jar：

```bash
java -jar app-server/target/app-server.jar
```

## SQL Server 2008 R2 TLS Compatibility

If the remote SQL Server 2008 R2 instance only supports TLS 1.0, JDK 17 will reject the handshake by default even when the JDBC URL uses `encrypt=false`.

For this repository, use the dedicated startup script:

```bat
bin\run-app-server-prod-legacy-db.bat
```

This script only relaxes TLS settings for the current process so the application can connect to the legacy database with the `prod` profile.

## 默认端口

- 前端开发端口：`8088`
- 后端端口：`8081`

## 后端数据库环境修改

### 场景一：只更换 SQL Server 实例或数据库名

如果仍然使用 SQL Server，只是切换数据库服务器、端口、库名、用户名或密码，主要修改下面这个文件：

- `app-server/src/main/resources/application-local.yml`

当前数据源配置示例：

```yml
spring:
  datasource:
    driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
    url: jdbc:sqlserver://localhost:1433;databaseName=ZTEXtemp;encrypt=false;trustServerCertificate=true
    username: sa
    password: 123456
```

通常需要改这几项：

- `url`
- `username`
- `password`
- `driver-class-name`（一般保持 SQL Server 驱动不变）

如果你还需要切换启动环境，也要检查：

- `app-server/src/main/resources/application.yml`

当前默认启用的是：

```yml
spring:
  profiles:
    active: local
```

如果后续新增了 `application-dev.yml`、`application-prod.yml` 等文件，需要同步调整 `active`，或者在启动时通过参数指定。

### 场景二：切换为其他数据库类型

如果后端不是继续使用 SQL Server，而是改成 MySQL、PostgreSQL 等其他数据库类型，除了修改连接配置，还需要一起检查下面这些内容。

1. 修改数据源配置

- `app-server/src/main/resources/application-local.yml`

需要改：

- JDBC URL
- 用户名密码
- 驱动类名

2. 修改 Maven 数据库驱动依赖

- `app-server/pom.xml`

当前后端依赖的是 SQL Server 驱动：

```xml
<dependency>
    <groupId>com.microsoft.sqlserver</groupId>
    <artifactId>mssql-jdbc</artifactId>
    <version>12.8.1.jre11</version>
</dependency>
```

切换数据库类型后，需要替换成对应数据库驱动。

3. 修改初始化脚本

当前 SQL 脚本目录：

- `sql/`
- `sql/app-server/`

这些脚本当前明显是 SQL Server 版本，里面使用了例如：

- `IDENTITY`
- `GETDATE()`
- `ISNULL()`
- `SCOPE_IDENTITY()`
- `OFFSET ... FETCH NEXT ...`

如果换成其他数据库，初始化脚本需要同步改写。

4. 修改 MyBatis Mapper SQL

Mapper 文件位于：

- `app-server/src/main/resources/mapper/`

当前部分 SQL 写法绑定了 SQL Server 语法，例如：

- 分页：`OFFSET #{offset} ROWS FETCH NEXT #{pageSize} ROWS ONLY`
- 主键回填：`SELECT CAST(SCOPE_IDENTITY() AS INT) AS id`

切换数据库类型后，这些 SQL 也要一起调整，否则应用即使能启动，查询和新增也可能直接报错。

## 常用接口

- 健康检查：`GET /api/system/health`
- Swagger：`/swagger-ui.html`

## 说明

- 当前后端是独立的 Spring Boot 工程，不再依赖旧版 RuoYi 运行时模块。
- 如果只需要更新部署包，通常执行前端 `npm run build` 和后端 `mvn clean package -pl app-server -am -DskipTests` 即可。
