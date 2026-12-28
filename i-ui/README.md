# i-ui — 管理端前端（Ant Design Vue + pnpm）

> 独立前端工程，`pnpm` 管理，对接后端 `/apis`，已包含 RBAC 及系统管理页面。

## 1. 环境要求

- Node ≥ 18，pnpm 8.15.0（见根 `package.json#packageManager`）
- 后端已启动，或已有可用的团队开发后端地址

```bash
node -v   # ≥ 18
pnpm -v   # 8.15.0
```

## 2. 安装与命令

```bash
pnpm i            # 安装依赖
pnpm dev          # 开发：http://localhost:3000
pnpm build        # 生产构建：产物 dist/
pnpm preview      # 预览 dist
pnpm test         # 单测（vitest + jsdom）
pnpm test:watch   # 监听模式
```

提交前运行 `pnpm test` 和 `pnpm build`。

## 3. 代理配置

`vite.config.ts` 默认将 `/apis/**` 代理到 `http://localhost:8081`。可在 `.env.development.local` 中覆盖：

```dotenv
VITE_API_TARGET=http://localhost:8082
```

- initializr 会在 `.env.development` 中写入实际管理后端地址，多模块顺序不影响前端连接。
- 开发期前端请求 `/apis/**` 自动转发至配置的后端，无需跨域配置。
- 生产环境需由网关/Nginx 将 `/apis` 转发至后端实例；`axios` 基地址为空（`src/utils/request.ts:4`），依赖同源 `/apis`。

## 4. 目录与路由

```
src/
  api/system/                 # 系统接口
  api/business/               # 生成的业务接口
  views/system/{user,role,menu,dic,dept,log,file,notice,job}/   # List/Form
  views/business/*/List.vue   # 生成的业务列表
  views/login/index.vue
  components/{ICrud.vue, DictSelect.vue, UploadChunk.vue, ImportExcelButton.vue}
  directives/permission.ts
  stores/user.ts
  router/index.ts
  utils/request.ts
```

路由（`src/router/index.ts`）：

- `/` 跳转至 `/dashboard`。系统页面显式注册，`views/business/*/List.vue` 自动映射到 `/business/*`。
- 缺少 `userInfo` 时跳转到 `/login`；登录后按需加载菜单和权限。

## 5. 权限说明

### 5.1 数据来源

- 浏览器通过 HttpOnly Cookie 维持会话。`src/stores/user.ts` 将 `userInfo`、`menus` 和 `perms` 缓存在本地，用于页面展示。
- `App.vue` 从后端返回的菜单构建侧栏。菜单或角色变更后，重新登录以刷新本地缓存。

### 5.2 指令 `v-permission`

```vue
<a-button v-permission="'sys:user:add'">新增</a-button>
<a-button v-permission="['sys:user:add','sys:user:update']">编辑</a-button>
```

实现见 `src/directives/permission.ts:9`：

- `hasPermission(perms, userPerms)` 判空、通配 `*` / `*:*:*`、数组任一命中即通过。
- `v-permission` 在 `mounted/updated` 时若无权限则 `el.parentNode.removeChild(el)`，并兼容 `localStorage.perms` 与 `userPerms` 双源。

测试：`src/__tests__/permission.spec.ts`。

### 5.3 注意事项

- 按钮权限与 `sys_menu.permission_mark` 和后端 `@SaCheckPermission` 保持一致。系统用户新增是 `sys:user:add`，生成的客户管理查询是 `biz:customer:page`。
- 调试时可在控制台执行 `localStorage.getItem('perms')` 查看当前权限集。
- 文件接口统一由 `i-web-core` 提供，admin/API 通过 URL 前缀配置复用。分页列表要求登录，admin 额外校验 `sys:file:page`；菜单与默认超管角色授权由 admin starter 的 Flyway 增量迁移提供。验证权限时保留 `sa-token.annotation.ignore=false`。

## 6. 构建与验证

```bash
pnpm test && pnpm build
```

- 单测覆盖权限指令和系统管理页面；
- 构建产物 `dist/` 可由 `pnpm preview` 或任意静态服务托管。

## 7. 常见问题

- `401 / 跳回登录`：检查登录响应的 `Set-Cookie` 和后续 `/apis` 请求的 Cookie，确认代理指向同一后端。
- `代理不生效`：确认 `VITE_API_TARGET` 与管理后端地址一致；生产需网关转发 `/apis`。
