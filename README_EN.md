# i-boot4

Build a PostgreSQL administration app with Java 25, Spring Boot 4, Vue and TypeScript. The CLI generates a Maven application, a web UI and CRUD endpoints with menu permissions.

Start with JDK 25, Maven 3.9.x, Node.js 18+, pnpm and Docker Compose. Run these commands from the repository root:

```sh
mvn -pl i-web/i-boot4-admin-web-starter,i-web/i-boot4-api-web-starter -am install
pnpm --dir i-tools/i-boot4-initializr install --frozen-lockfile
pnpm --dir i-tools/i-boot4-initializr build
node i-tools/i-boot4-initializr/dist/index.js init --example --groupId com.example --artifactId mall --package com.example.mall --with caffeine -o mall
cd mall
node dev.mjs
```

Sign in at http://localhost:3000/login as iboot. The first password is stored in the local .env.dev.local file under IBOOT_ADMIN_PASSWORD. Use an empty database for the first migration.

Version 1.0.4 separates rate limits from Sentinel rules. The two admin pages are opt-in. Start Admin first to migrate the shared PostgreSQL schema. Restart each API instance after editing rules. The HTTP refresh endpoints have been removed. Online user management requires Redis. See the [configuration and upgrade guide](docs/流控与在线用户.md).

The CRUD generator supports dictionary fields, uploads, range filters, trees, lookups and master-detail forms. Use the --design option to preview field mappings. The upgrade command compares shared files without modifying your project.

The admin application includes a single-instance Cron scheduler. Registered jobs start disabled. You can set parameters, preview the next three runs, trigger a job manually and view execution history.

[Chinese guide](README.md) · [License](LICENSE) · [Security](SECURITY.md)
