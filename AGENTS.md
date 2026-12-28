# i-boot4 协作指南

适用于整个仓库。默认用中文沟通、写文档和注释。环境搭建与完整示例见 [README](README.md)。

## 开始改动前

- 先看 `git status --short`，保留已有改动。沿调用链找到实际生效的代码，再看同模块的相似实现和测试。
- 只改当前任务需要的内容。不要顺手重构、批量格式化、升级依赖或引入新工具。
- 不为假设中的低概率竞态或安全边界增加复杂度。确有必要时，先说明触发条件、影响、发生概率和预计改动量，征得同意再做。

## 按任务找源码

| 任务 | 从这里开始 |
| --- | --- |
| 缓存、认证、持久化等可复用能力 | `i-core/` 对应组件，沿用 `@EnableXxx` 和条件配置 |
| Web 公共逻辑、系统业务 | 分别看 `i-web/i-web-core/`、`i-web/i-boot4-system-base/` |
| 管理端、API装配 | `i-web/i-boot4-*-web-starter/`，按目标模块现有方式注册，检查 `AutoConfiguration.imports` |
| 示例应用、独立服务 | `i-demo/` 放启动示例；`i-service/` 放监控服务 |
| 管理端页面 | `i-ui/src/` 下的 `views/`、`api/`、`router/`；侧栏从 `App.vue` 读取后端菜单 |
| 项目生成器 | `i-tools/i-boot4-initializr/src/` 放 CLI 逻辑，`templates/backend/` 放后端模板 |

## 跨模块改动

- **权限**：逐项核对后端 `@SaCheckPermission`、`sys_menu.permission_mark` 和前端 `v-permission`。检查 `sys_role_menu` 的授权关系。前端控制展示，后端负责鉴权。验证有权限和无权限两条路径。
- **数据库**：在所属模块的 `src/main/resources/db/migration/` 新增版本唯一的 Flyway 迁移，保留已执行的脚本。共享管理端变更放在 Admin Starter，避免只改 Demo 初始化数据。
- **生成文件**：有 `generated`、`DO NOT EDIT` 或 `@generated` 文件头时，改源头再生成。CLI 构建会重建 `templates/admin-web/` 并覆盖 `templates/dev/areas.sql`，源头分别是 `i-ui/` 和 `i-demo/i-demo-admin/src/main/resources/db/migration/init_area.sql`。同步规则见 [sync-admin-web.mjs](i-tools/i-boot4-initializr/scripts/sync-admin-web.mjs)。

## 写代码

- 外部输入在入口校验一次。内部使用已确定类型的值，避免重复判空、转换或校验。
- 主函数顺序表达正常流程。校验和复杂细节放在下方；只为复用、隔离复杂逻辑或表达清晰概念抽函数。注释只解释不明显的约束和反直觉行为。
- Java/XML 用四空格缩进，包名沿用 `com.i.boot.*`。依赖版本由根 `pom.xml` 管理，保留 `${revision}` 继承。
- Vue/TypeScript 用两空格缩进、单引号，省略行末分号。组件用 PascalCase，函数和变量用 camelCase。
- 生产密钥通过环境变量注入。不要提交凭据、私钥或本地环境配置。

## 按改动验证

从仓库根目录运行。后端使用 JDK 25、Maven 3.9.x；前端和 CLI 使用 Node.js 18+，分别按各自 `package.json` 的 `packageManager` 选择 pnpm 版本。

| 改动 | 验证方式 |
| --- | --- |
| Java 模块 | `mvn -pl i-core/i-cache -am test`，将示例路径换成目标模块；公共能力变更时加入受影响的调用模块 |
| 管理端 | `pnpm --dir i-ui test`；涉及页面或打包时再跑 `pnpm --dir i-ui build` |
| CLI 或模板 | `pnpm --dir i-tools/i-boot4-initializr test`，已包含模板同步和编译 |
| 生成项目的交付流程 | 准备好本次修改的 starter 和 Docker Compose 后运行 `pnpm --dir i-tools/i-boot4-initializr verify:delivery`，已包含 CLI 测试 |
| 仅文档 | 核对路径、命令和链接，运行 `git diff --check` |

- 修复缺陷时补能复现问题的回归测试，调用真实实现，少用 mock。后端用 JUnit Jupiter，前端用 `i-ui/src/__tests__/*.spec.ts` 下的 Vitest 用例。
- Demo 上下文测试依赖 PostgreSQL 和 Redis（开发端口 `16379`）。
- 交付前检查差异，说明行为变化、验证结果和未验证项。涉及迁移或配置时写明使用方需要执行的步骤。提交信息优先用 `fix(admin): 修复字典权限校验` 这样的格式。
