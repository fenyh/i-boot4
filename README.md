# i-boot4

[English](README_EN.md) · [Apache-2.0](LICENSE) · [参与贡献](CONTRIBUTING.md) · [安全反馈](SECURITY.md) · [第三方组件](THIRD_PARTY_NOTICES.md) · [变更记录](CHANGELOG.md)

用 Spring Boot 4 和 Vue 构建 PostgreSQL 后台管理系统。脚手架生成可独立运行的 Maven 工程和管理前端，内置登录、菜单、角色权限、数据字典和[定时任务](docs/定时任务.md)。接入业务表后，可以一次生成后端接口、管理页面和权限迁移。

**1.0.4 · Java 25 · Spring Boot 4.1.1 · MyBatis-Flex · PostgreSQL · Vue 3 · TypeScript · Ant Design Vue**

后续功能开发和缺陷修复统一在 i-boot4 的 `main` 分支进行。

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

在线用户仅在 Redis 模式可用。流控和热点管理默认关闭。使用 API 时请先启动 Admin 完成数据库迁移，再启动共享该库和 schema 的 API。配置开关、生效方式和 1.0.3 升级步骤见[流控与在线用户](docs/流控与在线用户.md)。

## 从表生成页面

以新增「客户管理」为例。生成器读取数据库中已经存在的表，因此先让 Flyway 执行建表迁移，再运行生成命令。

**第一步：建表。** 在上面的示例项目中新建 `mall/src/main/resources/db/migration/V20270103__create_customer.sql`。如果项目已有其他迁移，改用比当前最大版本更高的唯一版本号。

```sql
CREATE TABLE biz_customer (
    id bigint PRIMARY KEY,
    customer_name varchar(60) NOT NULL,
    score integer,
    dic_status varchar(1) NOT NULL,
    featured integer,
    photo text,
    document_url text,
    joined_at timestamp(0)
);

COMMENT ON COLUMN biz_customer.customer_name IS '客户名称';
COMMENT ON COLUMN biz_customer.score IS '积分';
COMMENT ON COLUMN biz_customer.dic_status IS '状态';
COMMENT ON COLUMN biz_customer.featured IS '是否推荐';
COMMENT ON COLUMN biz_customer.photo IS '照片';
COMMENT ON COLUMN biz_customer.document_url IS '公开资料';
COMMENT ON COLUMN biz_customer.joined_at IS '加入时间';
```

**第二步：生成代码。** 启动或重启 `node mall/dev.mjs`，等后端完成迁移后，在另一个终端执行：

```bash
node i-tools/i-boot4-initializr/dist/index.js generate crud \
  --table biz_customer --title 客户管理 --local -o ./mall \
  --dict dic_status=sys_status_code featured=sys_yes_no \
  --image photo --attachment document_url --range score joined_at
```

`--local` 通过开发容器读取表结构。连接外部数据库时，配置本机 `psql` 的连接环境变量，去掉 `--local`，用 `--schema` 指定目标模式（默认 `public`）。

`--dict` 可省略。每项写成 `数据库列名=已有字典编码`，多项用空格分隔。示例使用内置的状态和是否字典。生成后，表单用下拉框选择，列表显示字典标签，查询时按编码精确匹配，多个条件与关键词同时生效。表中保存编码，不保存显示名。绑定支持 `varchar`、`text`、`integer`、`bigint`；整数列请使用整数编码。生成器不创建字典，也不校验字典内容。

用 `--image` 或 `--attachment` 指定 `text` 或长度足够的 `varchar` 列，每列保存一个上传地址。图片可预览，附件可下载。上传立即生效，移除、替换或取消表单不会删除存储中的文件。

`--range` 支持整数、数值、日期和无时区时间戳。起止值均包含在范围内，可单独填写。接口参数为字段驼峰名加 `Start` 或 `End`，如 `scoreStart=0&scoreEnd=100`。同一列只能指定一种用途。

表需要非自增的 `bigint` 单主键 `id` 和至少一个未绑定字典或文件的文本字段。生成器用第一个未绑定字典或文件的文本字段做查询条件，用列注释做字段标题，支持 `varchar`、`text`、`integer`、`bigint`、`numeric`、`boolean`、`date` 和 `timestamp without time zone`。目标文件已存在时会停止，不会覆盖已有代码。

布尔值可选“是”或“否”，可空列还可清空。日期格式为 `yyyy-MM-dd`，时间戳按本地时间精确到秒（`yyyy-MM-dd HH:mm:ss`），不做时区转换。需要保留小数秒的列不适合用此表单编辑。

**生产上传配置。** 开发环境默认启用。生产环境默认关闭，需要时给管理端设置 `IBOOT_FILE_UPLOAD=true`（Compose 在运行 `node deliver.mjs up` 前导出该变量）。本地存储默认目录为 `/tmp/upload/file/`，正式使用时将持久化目录挂载到该路径；虚机可用 `IBOOT_FILE_DIR` 指定可写目录，以斜杠结尾。上传需登录，生成的 `/apis/file/` 地址可直接访问，只用于公开文件。

**第三步：检查结果。** 重启前后端，让 Flyway 写入菜单和角色授权。重新登录后打开[客户管理](http://localhost:3000/business/customer)，新增客户、按名称和状态组合查询、修改积分并删除测试记录。

| 想继续修改 | 在 `mall/` 中打开 |
| --- | --- |
| 查询条件、接口和业务规则 | `src/main/java/com/acme/mall/business/customer/` |
| 表单、列表和请求 | `mall-web/src/views/business/customer/List.vue`、`mall-web/src/api/business/customer.ts` |
| 菜单和按钮授权 | `src/main/resources/db/migration/` 下以 `__biz_customer_menu.sql` 结尾的迁移 |

新增权限时，保持 `sys_menu.permission_mark`、后端 `@SaCheckPermission` 和前端 `v-permission` 一致。页面入口对应 `biz:customer:page`，角色授权记录在 `sys_role_menu`。已执行的迁移保持原样，后续变更另建迁移。

### 树、主从表和关联选择

以下是独立示例，先在新的管理工程中通过 Flyway 建表，再运行生成命令。所有表位于同一个 schema，业务连接的默认 schema 要与生成时一致。

```sql
CREATE TABLE biz_group (id bigint PRIMARY KEY, group_name text NOT NULL);
CREATE TABLE biz_store (
    id bigint PRIMARY KEY,
    store_name text NOT NULL,
    parent_id bigint REFERENCES biz_store(id),
    group_id bigint REFERENCES biz_group(id)
);
CREATE TABLE biz_item (
    id bigint PRIMARY KEY,
    store_id bigint NOT NULL REFERENCES biz_store(id),
    item_name text NOT NULL,
    quantity integer NOT NULL CHECK (quantity > 0)
);
```

```bash
node i-tools/i-boot4-initializr/dist/index.js generate crud --local -o ./mall \
  --table biz_store --title 门店管理 --tree parent_id \
  --lookup group_id=biz_group.group_name --detail biz_item.store_id
```

- `--tree`：根节点的上级为 NULL。树形模式返回全部匹配行，不分页，过滤后缺少上级的行会显示在顶层。不能把自己或下级设为上级，有下级时不能删除。
- `--lookup`：用关联表的文本列选择和展示名称，按 bigint ID 筛选。选项接口读取指定表全部 ID 和名称，适合当前页面用户均可查看的小型基础表。
- `--detail`：主表和明细共用主表权限。新增、编辑提交完整的 `details` 数组，已有行保留 ID，省略某行即删除，空数组清空。主从写入在同一事务中，删除主表时同时删除明细。每个页面各支持一个上级列、一个关联选择和一张明细表。

### 可视化配置与 AI 建议

```bash
node i-tools/i-boot4-initializr/dist/index.js generate crud --local -o ./mall \
  --table biz_store --title 门店管理 --design store.html
```

打开新生成的 `store.html` 选择字段用途，按需展开 AI 辅助配置，复制提示词并粘贴模型返回的 JSON，例如 `{"parent_id":"tree","group_id":"lookup:biz_group.group_name"}`。也可在设计命令追加 `--ai /path/to/model-command`，指定程序从标准输入读取包含表名和列信息的提示词，标准输出只返回 JSON 对象。页面不联网；程序是否调用外部服务取决于你的配置。检查后复制命令执行，未安装全局 CLI 时将开头的 `i-boot4` 替换为 `node i-tools/i-boot4-initializr/dist/index.js`。

### 对比工程差异与本地打包

```bash
node i-tools/i-boot4-initializr/dist/index.js upgrade -o ./mall
node i-tools/i-boot4-initializr/dist/index.js upgrade -o ./mall --export ./mall-review
pnpm --dir i-tools/i-boot4-initializr release:local
```

`upgrade` 检查管理工程根目录及一级模块 POM 的显式 i-boot4 版本和前端公共组件、定时任务页面及请求处理。即使版本号相同也比较文件内容。`--export` 仅向新目录写入候选文件，需手动比对合并。不会改动已有业务代码、迁移或配置。

`release:local` 运行 CLI 测试和 Maven install，将框架 JAR、POM、CLI 压缩包及 SHA-256 清单存入 CLI 的 `target/release-1.0.4/`。重复打包请追加新目录名，例如 `release:local target/build-b`。依赖已缓存时可设置 `IBOOT_OFFLINE=true` 让 Maven 离线运行。交付目录不含第三方依赖，不会推送到远程仓库。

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

## AI 助手

登录后点击顶部「AI 助手」，输入与后台模型服务匹配的 API Key。Key 仅保留在页面内存中，每次请求经管理后端转发给模型服务。刷新、退出登录或点击「清空对话和 Key」即可清除。关闭抽屉仍保留对话。

- 后端默认使用 `i.ai.base-url=https://api.openai.com/v1`、`i.ai.model=gpt-4.1-mini`。切换服务时，在管理后端设置 `I_AI_BASE_URL` 和 `I_AI_MODEL` 后重启。后台查询要求服务支持 `/chat/completions` 的 JSON 模式，请使用不自动联网的模型。无需配置全局 Key。
- 试问「按部门统计启用用户数，按人数降序」「按月统计登录失败率」「关联登录日志和用户，列出失败次数最多的 5 个部门」。支持连续追问。模型收到当前问题、最近三条后台提问及可用接口和字段说明，返回结构化查询计划。后端根据当前账号的权限校验数据源和字段，使用绑定参数构造只读查询，不执行模型生成的 SQL，不把后台记录交给模型。名称、账号等文本筛选值应使用提问中的原文，部分状态码和日期可由模型转换。请核对回答中的关联键、条件和统计口径。
- PostgreSQL 在完整可见范围内执行内连接、左连接、主从表关联、多字段及年/月/日分组、计数、去重计数、合计、均值、极值、条件占比、分组后筛选、排序和前 N 项。关联按匹配行统计，统计人数时可明确要求按用户 ID 去重。只对最终结果按每页 10 项分页，不限制参与统计的行数。在线用户来自 Redis，会话快照由后端交给 PostgreSQL 参与计算。
- [CRUD 控制器模板](i-tools/i-boot4-initializr/templates/crud/ModelController.java)自动为主表和从表声明 [@AssistantTable](i-web/i-boot4-admin-web-starter/src/main/java/com/i/boot/admin/starter/annotation/AssistantTable.java)。旧项目或手写模块可在具有 `@SaCheckPermission` 的固定路径 GET 查询方法上添加 `@AssistantTable(Order.class)`，返回 `PageResult<T>`、`List<T>` 或详情 DTO。只开放返回类型与实体的共同字段。用 `@Tag`、`@Schema` 补充业务含义。
- SQL 查询不经过原业务 Service 和 MyBatis 拦截器。仅当该权限可读整表时使用默认映射；按登录用户隔离时用 `@AssistantTable(value = Order.class, owner = "ownerId")`。涉及租户、部门、逻辑删除或脱敏的模块，应先映射到落实相同限制的只读视图，再开放给助手。
- 查询无结果不会自动联网。明确需要搜索时，勾选「仅本次搜索互联网」，本条问题将原文发送给配置的模型服务，不附带历史、字段目录或查询结果。使用外部服务时，请先移除内部系统名、账号、IP 等信息。该功能要求模型服务支持 `/responses` 和 `web_search`，只有搜索完成并返回引用时才展示回答与来源。

## 定时任务与初始配置

管理端内置单实例调度器，无需单独启动任务服务。进入「定时任务管理」，可设置参数、预览未来三次执行时间、启停、执行一次和查看记录。同一数据库和 schema 只运行一个管理后端，部署时先停旧实例。新任务默认停用，[注册任务与权限说明](docs/定时任务.md)提供可运行示例。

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

规则管理和 API 限流的集成测试在临时生成的项目中运行，仓库根目录的 `mvn test` 不会执行它们。准备好 Docker Compose 后，在仓库根目录执行：

```bash
mvn -pl i-web/i-boot4-admin-web-starter,i-web/i-boot4-api-web-starter -am clean install
pnpm --dir i-tools/i-boot4-initializr verify:delivery
```

验收脚本会启动隔离的 PostgreSQL，默认使用 Caffeine；要验证 Redis，运行 `IBOOT_CACHE=redis pnpm --dir i-tools/i-boot4-initializr verify:delivery`。可用 `IBOOT_PG_IMAGE`、`IBOOT_REDIS_IMAGE` 和 `IBOOT_WEB_IMAGE` 指定本地镜像。

- `RuleFlowTest` 在生成的 Admin 项目中验证规则管理和角色授权。`dev.mjs verify` 自动设置所需的 `IBOOT_VERIFY_LOCAL=true`。
- `RateLimitFlowTest` 在共享该数据库的 API 项目中验证 HTTP 限流、恢复和刷新路由移除。验收脚本直接运行 Maven 测试，无需该环境变量。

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

已有 OpenResty 镜像时，可先执行 `export IBOOT_WEB_IMAGE=openresty/openresty:alpine` 复用它，默认基础镜像为 `nginx:alpine`。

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
