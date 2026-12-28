# i-boot4

[English](README_EN.md) · [Apache-2.0](LICENSE) · [参与贡献](CONTRIBUTING.md) · [安全反馈](SECURITY.md) · [第三方组件](THIRD_PARTY_NOTICES.md) · [变更记录](CHANGELOG.md)

用 Spring Boot 4 和 Vue 构建 PostgreSQL 后台管理系统。脚手架生成可独立运行的 Maven 工程和管理前端，内置登录、菜单、角色权限、数据字典和[定时任务](docs/定时任务.md)。接入业务表后，可以一次生成后端接口、管理页面和权限迁移。

**Java 25 · Spring Boot 4.1.1 · MyBatis-Flex · PostgreSQL · Vue 3 · TypeScript · Ant Design Vue**

[新建项目](#新建项目) · [从表生成页面](#从表生成页面) · [接手已有项目](docs/新人接手-10分钟.md) · [运行仓库示例](#运行仓库示例) · [虚机部署](docs/虚机部署.md) · [Docker 部署](#docker-部署)

<a id="5-新建项目"></a>

## 新建项目

```mermaid
flowchart LR
    A[生成工程] --> B[启动开发库]
    B --> C[创建业务表]
    C --> D[生成接口、页面和权限]
    D --> E[登录验收]
    E --> F[虚机或 Docker 部署]
```

下面创建一个带商品管理的 `mall` 项目。所有命令都从 **i-boot4 仓库根目录** 执行。生成后，业务代码写在 `mall/` 里；如果只想修改框架本身，直接看[运行仓库示例](#运行仓库示例)。

### 1. 准备环境

| 工具 | 要求 |
| --- | --- |
| JDK 和 Maven | JDK 25、Maven 3.9.x。用 `mvn -v` 确认 Maven 实际使用的 Java 版本 |
| Node.js 和 pnpm | Node.js 18+。脚手架使用 pnpm 8.13.1，管理前端使用 8.15.0 |
| Docker Compose（可选） | 本地开发脚本和容器部署需要 Docker，虚机部署可跳过。确认 `docker compose up` 支持 `--wait`。本地数据库由脚本创建 |

首次使用源码构建时，先把 Starter 安装到本地 Maven 仓库。若制品库已有当前版本，可跳过第一条命令。

```bash
mvn -pl i-web/i-boot4-admin-web-starter,i-web/i-boot4-api-web-starter -am install
pnpm --dir i-tools/i-boot4-initializr install
pnpm --dir i-tools/i-boot4-initializr build
```

### 2. 生成并启动

选择空目录或尚不存在的目录作为输出路径。下面的 `init` 只需执行一次。

```bash
node i-tools/i-boot4-initializr/dist/index.js init \
  --groupId com.acme --artifactId mall --package com.acme.mall \
  --example -o ./mall
```

**部署到 Linux 虚机**：生成后直接按[虚机部署指南](docs/虚机部署.md)打包，无需启动开发容器。

**本地体验**：执行以下命令启动开发环境。

```bash
node mall/dev.mjs
```

启动脚本用 Docker 运行 PostgreSQL，在本机启动 Spring Boot 和 Vite。默认使用 Caffeine 缓存，无需单独安装 Redis。

打开 [本地管理台](http://localhost:3000/login)，用 `iboot` 登录。初始密码取自 `mall/.env.dev.local` 中的 `IBOOT_ADMIN_PASSWORD`，只在首次迁移时写入数据库。进入[商品管理](http://localhost:3000/business/product)，新增一件商品，再按名称查询，确认保存成功。

### 3. 停止、重启与验证

在启动终端按 Ctrl+C 停止前后端。数据库容器会继续运行。

| 目的 | 命令 |
| --- | --- |
| 继续开发 | `node mall/dev.mjs` |
| 验证后端、前端测试和生产构建 | 停止前后端后运行 `node mall/dev.mjs verify` |
| 停止开发容器，保留 PostgreSQL 数据卷 | `node mall/dev.mjs down` |

<details>
<summary>选择工程结构、缓存或关闭示例</summary>

也可以执行 `node i-tools/i-boot4-initializr/dist/index.js create` 交互创建项目。

| `init` 参数 | 用途 |
| --- | --- |
| `--example` | 附带商品管理和流程测试。省略即可从空白业务开始 |
| `--with redis` | 将默认的 Caffeine 换为 Redis，开发脚本会启动 Redis 容器 |
| `--type api` | 生成 API 应用，默认类型为 `admin` |
| `--no-admin-web` | 只生成后端。`--example` 和下文的开发、交付脚本都需要管理后端及前端 |
| `--modules` | 用逗号分隔多个 Maven 模块，按模块名选择 Starter |

例如，让管理端和 API 共享一个核心模块：

```bash
node i-tools/i-boot4-initializr/dist/index.js init \
  --groupId com.acme --artifactId shop --package com.acme.shop \
  --modules shop-admin,shop-api,shop-core --with redis -o ./shop
```

</details>

## 从表生成页面

以新增「客户管理」为例。生成器读取数据库中已经存在的表，因此先让 Flyway 执行建表迁移，再运行生成命令。

**第一步：建表。** 在上面的示例项目中新建 `mall/src/main/resources/db/migration/V20261230__create_customer.sql`。如果项目已有其他迁移，改用比当前最大版本更高的唯一版本号。

```sql
CREATE TABLE biz_customer (
    id bigint PRIMARY KEY,
    customer_name varchar(60) NOT NULL,
    score integer
);

COMMENT ON COLUMN biz_customer.customer_name IS '客户名称';
COMMENT ON COLUMN biz_customer.score IS '积分';
```

**第二步：生成代码。** 启动或重启 `node mall/dev.mjs`，等后端完成迁移后，在另一个终端执行：

```bash
node i-tools/i-boot4-initializr/dist/index.js generate crud \
  --table biz_customer --title 客户管理 --local -o ./mall
```

`--local` 通过开发容器读取表结构。连接外部数据库时，配置本机 `psql` 的连接环境变量，去掉 `--local`，用 `--schema` 指定目标模式（默认 `public`）。

表需要非自增的 `bigint` 单主键 `id` 和至少一个文本字段。生成器用第一个文本字段做查询条件，用列注释做字段标题，支持 `varchar`、`text`、`integer`、`bigint` 和 `numeric`。目标文件已存在时会停止，不会覆盖已有代码。

**第三步：检查结果。** 重启前后端，让 Flyway 写入菜单和角色授权。重新登录后打开[客户管理](http://localhost:3000/business/customer)，新增客户、按名称查询、修改积分并删除测试记录。

| 想继续修改 | 在 `mall/` 中打开 |
| --- | --- |
| 查询条件、接口和业务规则 | `src/main/java/com/acme/mall/business/customer/` |
| 表单、列表和请求 | `mall-web/src/views/business/customer/List.vue`、`mall-web/src/api/business/customer.ts` |
| 菜单和按钮授权 | `src/main/resources/db/migration/` 下以 `__biz_customer_menu.sql` 结尾的迁移 |

新增权限时，保持 `sys_menu.permission_mark`、后端 `@SaCheckPermission` 和前端 `v-permission` 一致。页面入口对应 `biz:customer:page`，角色授权记录在 `sys_role_menu`。已执行的迁移保持原样，后续变更另建迁移。

## 运行仓库示例

仓库 Demo 用于调试框架，使用自己的开发配置和初始化脚本。它和 `mall` 的开发容器不共用数据库。

**已有团队后端**时，只需启动 [i-ui](i-ui/README.md)。把地址替换成团队后端地址，末尾不带 `/apis`。

```bash
pnpm --dir i-ui install
VITE_API_TARGET=http://localhost:8081 pnpm --dir i-ui dev
```

**本机运行后端**时，先对照[开发配置](i-demo/i-demo-admin/src/main/resources/application-dev.yml)准备 PostgreSQL（本机 5432，库 `postgres`）和 Redis（本机 16379，DB 11）。首次启动设置 IBOOT_ADMIN_PASSWORD、ACTUATOR_PASSWORD，并设置 `SPRING_DATASOURCE_PASSWORD` 和 `SPRING_DATA_REDIS_PASSWORD`。

> [Demo 初始化脚本](i-demo/i-demo-admin/src/main/resources/db/migration/V2026__baseline.sql)使用与 CLI 相同的空库基线。仅在独立开发库使用，以应用用户执行 `CREATE SCHEMA "i-boot";` 创建专用空 schema。不要将 Demo 指向业务库。

```bash
mvn -pl i-demo/i-demo-admin -am install -Dmaven.test.skip=true
mvn -f i-demo/i-demo-admin/pom.xml spring-boot:run -Dspring-boot.run.profiles=dev
```

另开终端执行上面的前端命令。访问 [登录页](http://localhost:3000/login)，确认验证码能显示。想跟踪一次从页面到数据库的查询，可照着[通知管理实战](docs/新人接手-10分钟.md)添加筛选条件。

## 定时任务与初始配置

管理端内置单实例调度器，无需单独启动任务服务。进入「定时任务监控」，可修改 Cron、启停、执行一次和查看记录。新任务默认停用，[注册任务与权限说明](docs/定时任务.md)提供可运行示例。

- 本版以空数据库为起点。首次迁移为每个管理库生成 RSA 登录密钥，并用环境变量 IBOOT_ADMIN_PASSWORD 初始化 iboot 账号。保留数据库时重启不会重置密码。
- Demo 的数据库和 Redis 密码也可以通过 POSTGRES_PASSWORD、REDIS_PASSWORD 提供。独立监控服务使用 iboot 和 SBA_PASSWORD 登录，邮件通知默认关闭，按需配置 MAIL_ENABLED、MAIL_HOST、MAIL_USERNAME、MAIL_PASSWORD、MAIL_FROM 和 MAIL_TO。
- CLI 项目附带三级示例区域。IP 归属地数据库需自行提供，见[数据说明](THIRD_PARTY_NOTICES.md)。

## 源码导航

以管理端请求为例，Vite 把 `/apis` 转发到本地后端，Admin Starter 接收请求，系统服务执行查询。业务页面和系统页面共用管理端的登录与权限体系。

| 目录 | 职责 |
| --- | --- |
| [i-ui](i-ui/src/) | 管理端页面、路由、API 和组件，也是生成项目的前端模板来源 |
| [i-web](i-web/) | Admin、API Starter；`i-web-core` 提供公共 Web 能力，`i-boot4-system-base` 实现系统业务 |
| [i-core](i-core/) | 认证、缓存、数据访问、文件存储、规则与办公组件。可参考 [Excel 导入测试](i-core/i-office/i-excel/src/test/java/com/i/boot/excel/ExcelImportHelperTest.java) |
| [i-demo](i-demo/) | 管理端、API的启动示例 |
| [i-service](i-service/) | 应用监控 |
| [i-tools/i-boot4-initializr](i-tools/i-boot4-initializr/) | 项目初始化和业务代码生成。修改前端模板时先改 `i-ui`，再构建 CLI |

修改框架后，按受影响的模块运行测试。更多开发约定见 [AGENTS.md](AGENTS.md)。

```bash
mvn -pl i-core/i-cache -am test
pnpm --dir i-ui test
pnpm --dir i-ui build
pnpm --dir i-tools/i-boot4-initializr test
```

## 构建与部署

前面生成的 `mall` 支持两种部署方式。两者都需要独立的 PostgreSQL 库和 schema，通过环境变量加载[生产配置](i-tools/i-boot4-initializr/templates/dev/application-prod.yml)。

| 部署方式 | 后端 | 前端 |
| --- | --- | --- |
| [Linux 虚机](docs/虚机部署.md) | systemd 运行 Java 25 和 `mall.jar` | Nginx 提供 `dist/` 静态文件并转发 `/apis/` |
| [Docker Compose](#docker-部署) | Spring Boot 镜像 | Nginx 镜像 |

| 用途 | 环境变量 |
| --- | --- |
| PostgreSQL | `POSTGRES_HOST`、`POSTGRES_PORT`（默认 5432）、`POSTGRES_DATABASE`、`POSTGRES_SCHEMA`、`POSTGRES_USERNAME`、`POSTGRES_PASSWORD` |
| 账号 | `ACTUATOR_PASSWORD` 和首次初始化所需的 `IBOOT_ADMIN_PASSWORD` |
| Redis（选择 Redis 时） | `REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD` |
| 管理台端口（仅 Docker） | `WEB_PORT`，默认 3000 |

### Docker 部署

选择一条命令执行。两者都会运行 Maven 验证、前端测试和构建，并生成后端与 Nginx 镜像。

```bash
# 仅构建镜像
node mall/deliver.mjs

# 构建镜像并启动服务
node mall/deliver.mjs up
```

启动后通过管理台登录并查询一条业务记录。自建网关时，将同源 `/apis` 请求转发到管理后端。配置细节见[生产配置模板](i-tools/i-boot4-initializr/templates/dev/application-prod.yml)和[交付脚本](i-tools/i-boot4-initializr/templates/dev/deliver.mjs)。

## 常见问题

| 现象 | 先检查 |
| --- | --- |
| Maven 找不到 Starter | 确认当前源码版本已安装到本地 Maven 仓库，或制品库提供了相同版本 |
| 验证码不显示 | 查看 `GET /apis/sys/admin/captcha/get2` 的响应。确认后端正在运行，代理地址没有重复的 `/apis` |
| 修改初始密码后仍无法登录 | `IBOOT_ADMIN_PASSWORD` 只在首次初始化生效。保留数据卷后仍需原密码，已有账号走密码重置流程 |
| 新页面没有菜单 | 确认菜单迁移执行成功、角色已授权，然后重新登录 |
| Flyway 报版本冲突 | 核对当前库、schema 和 `flyway_schema_history`，检查应用与 Starter 是否使用了相同版本号 |
