const assert = require("node:assert/strict");
const fs = require("node:fs");
const os = require("node:os");
const path = require("node:path");
const test = require("node:test");

const { generateProject } = require("../dist/index.js");

function tempOutput(name) {
  return path.join(os.tmpdir(), `iboot4-generator-test-${name}-${process.pid}`);
}

function read(file) {
  return fs.readFileSync(file, "utf-8");
}

test("单模块 caffeine 工程生成完整骨架且不含 Redis 依赖", () => {
  const output = tempOutput("caffeine");
  fs.rmSync(output, { recursive: true, force: true });

  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  });

  assert.ok(fs.existsSync(path.join(output, "src/main/java/com/acme/admin/Application.java")));
  assert.ok(fs.existsSync(path.join(output, "src/main/resources/db/migration/V2026__baseline.sql")));
  const pom = read(path.join(output, "pom.xml"));
  assert.match(pom, /<artifactId>i-boot4-admin-web-starter<\/artifactId>/);
  assert.doesNotMatch(pom, /redisson|sa-token-redisson|lock4j/);
  assert.match(read(path.join(output, "src/main/resources/application.yml")), /type: caffeine/);
  assert.ok(fs.existsSync(path.join(output, "acme-admin-web/package.json")));
  assert.match(read(path.join(output, "README.md")), /pnpm --dir acme-admin-web install/);
  assert.match(read(path.join(output, "README.md")), /mvn spring-boot:run -Dspring-boot.run.profiles=dev/);
  assert.equal(read(path.join(output, "acme-admin-web/.env.development")), "VITE_API_TARGET=http://localhost:8081\n");
});

test("redis 工程按预期引入 Redisson、Sa-Token 和 Lock4j", () => {
  const output = tempOutput("redis");
  fs.rmSync(output, { recursive: true, force: true });

  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "redis",
    type: "admin",
    output,
  });

  const pom = read(path.join(output, "pom.xml"));
  assert.match(pom, /redisson-spring-boot-starter/);
  assert.match(pom, /sa-token-redisson-spring-boot-starter/);
  assert.match(pom, /lock4j-redisson-spring-boot-starter/);
  const yml = read(path.join(output, "src/main/resources/application.yml"));
  assert.match(yml, /cache:\s+type: redis/);
  assert.match(yml, /limit:\s+type: redis/);
  assert.match(yml, /hot:\s+type: redis/);
});

test("多模块工程让应用模块依赖 core 并生成管理前端", () => {
  const output = tempOutput("multi");
  fs.rmSync(output, { recursive: true, force: true });

  generateProject({
    groupId: "com.acme",
    artifactId: "demo-service",
    pkg: "com.acme.demo",
    cacheType: "redis",
    type: "admin",
    modules: "demo-admin-api,demo-app-api,demo-core",
    output,
  });

  const rootPom = read(path.join(output, "pom.xml"));
  assert.match(rootPom, /<module>demo-admin-api<\/module>/);
  assert.match(rootPom, /<module>demo-app-api<\/module>/);
  assert.match(rootPom, /<module>demo-core<\/module>/);

  const adminPom = read(path.join(output, "demo-admin-api/pom.xml"));
  assert.match(adminPom, /<artifactId>demo-core<\/artifactId>/);
  assert.match(adminPom, /redisson-spring-boot-starter/);
  assert.doesNotMatch(adminPom, /<version>4\.1\.0<\/version>/);
  assert.match(adminPom, /<finalName>demo-admin-api<\/finalName>/);
  const corePom = read(path.join(output, "demo-core/pom.xml"));
  assert.match(corePom, /<artifactId>i-mybatis<\/artifactId>/);
  assert.match(corePom, /<artifactId>i-web-core<\/artifactId>/);

  assert.match(read(path.join(output, "demo-admin-api/src/main/resources/application.yml")), /port: 8081/);
  assert.match(read(path.join(output, "demo-app-api/src/main/resources/application.yml")), /port: 8082/);

  const compose = read(path.join(output, "docker-compose.yml"));
  assert.match(compose, /demo-admin-api:/);
  assert.match(compose, /demo-app-api:/);
  assert.match(compose, /'8081:8081'/);
  assert.match(compose, /'8082:8082'/);
  assert.match(compose, /JAVA_OPTS=/);
  assert.match(compose, /driver: json-file/);
  assert.match(compose, /image: demo-admin-api:1\.0\.0-SNAPSHOT/);

  const webDir = path.join(output, "demo-admin-web");
  const webPackage = JSON.parse(read(path.join(webDir, "package.json")));
  assert.equal(webPackage.name, "demo-admin-web");
  assert.ok(fs.existsSync(path.join(webDir, "src/views/system/user/List.vue")));
  assert.match(read(path.join(output, "README.md")), /mvn install -Dmaven.test.skip=true/);
});

test("多模块管理应用排在后面时前端代理使用实际端口", () => {
  const output = tempOutput("admin-second");
  fs.rmSync(output, { recursive: true, force: true });
  generateProject({
    groupId: "com.acme",
    artifactId: "demo-service",
    pkg: "com.acme.demo",
    cacheType: "caffeine",
    type: "admin",
    modules: "demo-core,demo-app-api,demo-admin-api",
    output,
  });

  const adminYml = read(path.join(output, "demo-admin-api/src/main/resources/application.yml"));
  const port = adminYml.match(/^  port: (\d+)$/m)[1];
  assert.equal(port, "8082");
  assert.equal(read(path.join(output, "demo-admin-web/.env.development")), `VITE_API_TARGET=http://localhost:${port}\n`);
  assert.match(read(path.join(output, "demo-admin-web/vite.config.ts")), /env\.VITE_API_TARGET/);
});

test("单模块和多模块 Compose 均透传连接配置与口令", () => {
  for (const modules of [undefined, "demo-admin-api,demo-app-api,demo-core"]) {
    const output = tempOutput(modules ? "compose-multi-env" : "compose-env");
    fs.rmSync(output, { recursive: true, force: true });
    generateProject({
      groupId: "com.acme",
      artifactId: "demo-service",
      pkg: "com.acme.demo",
      cacheType: "redis",
      type: "admin",
      modules,
      adminWeb: false,
      output,
    });

    const compose = read(path.join(output, "docker-compose.yml"));
    for (const name of [
      "POSTGRES_HOST", "POSTGRES_PORT", "POSTGRES_DATABASE", "POSTGRES_SCHEMA", "POSTGRES_USERNAME", "POSTGRES_PASSWORD",
      "REDIS_HOST", "REDIS_PORT", "REDIS_PASSWORD", "SBA_PASSWORD", "ACTUATOR_PASSWORD", "JASYPT_PRIVATE_KEY",
    ]) {
      assert.equal(compose.match(new RegExp(`^      - ${name}$`, "gm"))?.length, modules ? 2 : 1, name);
    }
    assert.match(read(path.join(output, ".gitignore")), /^\.env$/m);
  }
});

test("非法参数应在生成前报错且不创建输出目录", () => {
  const output = tempOutput("invalid");
  fs.rmSync(output, { recursive: true, force: true });

  assert.throws(() => generateProject({
    groupId: "com.invalid",
    artifactId: "bad name",
    pkg: "com.invalid",
    cacheType: "caffeine",
    type: "admin",
    output,
  }), /artifactId 非法/);
  assert.equal(fs.existsSync(output), false);

  assert.throws(() => generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "memcached",
    type: "admin",
    output,
  }), /--with 仅支持/);
  assert.equal(fs.existsSync(output), false);

  assert.throws(() => generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "web",
    output,
  }), /--type 仅支持/);
  assert.equal(fs.existsSync(output), false);
});

test("单模块按工程类型选择 starter 并生成根协作文件", () => {
  const output = tempOutput("api");
  fs.rmSync(output, { recursive: true, force: true });

  generateProject({
    groupId: "com.acme",
    artifactId: "acme-api",
    pkg: "com.acme.api",
    cacheType: "caffeine",
    type: "api",
    output,
  });

  const pom = read(path.join(output, "pom.xml"));
  assert.match(pom, /<artifactId>i-boot4-api-web-starter<\/artifactId>/);
  assert.doesNotMatch(pom, /<artifactId>i-boot4-admin-web-starter<\/artifactId>/);
  const app = read(path.join(output, "src/main/java/com/acme/api/Application.java"));
  assert.ok(fs.existsSync(path.join(output, "README.md")));
  assert.ok(fs.existsSync(path.join(output, ".gitignore")));
  assert.match(read(path.join(output, ".gitignore")), /target\//);
  assert.doesNotMatch(read(path.join(output, "README.md")), /undefined/);
});

test("独立 job 已移除，拒绝生成无效的执行器", () => {
  const output = tempOutput("job");
  assert.throws(() => generateProject({
    groupId: "com.acme", artifactId: "acme-job", pkg: "com.acme.job",
    cacheType: "caffeine", type: "job", output,
  }), /定时任务使用 admin/);
});

test("生成配置不携带明文口令和硬编码密钥", () => {
  const output = tempOutput("security");
  fs.rmSync(output, { recursive: true, force: true });

  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  });

  const devYml = read(path.join(output, "src/main/resources/application-dev.yml"));
  assert.doesNotMatch(devYml, /^\s*password:\s*[^\s$]/m);
  assert.match(devYml, /\$\{POSTGRES_PASSWORD\}/);
  assert.match(devYml, /\$\{POSTGRES_HOST:127\.0\.0\.1\}:\$\{POSTGRES_PORT:5432\}/);
  assert.match(devYml, /\$\{REDIS_PASSWORD\}/);
  assert.match(devYml, /host: \$\{REDIS_HOST:127\.0\.0\.1\}/);
  assert.match(devYml, /port: \$\{REDIS_PORT:16379\}/);
  assert.match(devYml, /\$\{SBA_PASSWORD\}/);

  const yml = read(path.join(output, "src/main/resources/application.yml"));
  assert.doesNotMatch(yml, /private-key-string: MIIC/);
  assert.match(yml, /\$\{JASYPT_PRIVATE_KEY:\}/);
  assert.match(yml, /baseline-on-migrate: false/);
});

test("API 的 caffeine 工程显式关闭 Redis 限流依赖路径", () => {
  const output = tempOutput("api-caffeine");
  fs.rmSync(output, { recursive: true, force: true });

  generateProject({
    groupId: "com.acme",
    artifactId: "acme-api",
    pkg: "com.acme.api",
    cacheType: "caffeine",
    type: "api",
    output,
  });

  const pom = read(path.join(output, "pom.xml"));
  assert.doesNotMatch(pom, /redisson-spring-boot-starter/);
  const yml = read(path.join(output, "src/main/resources/application.yml"));
  assert.match(yml, /limit:\s*\n\s*type: sentinel/);
  assert.match(yml, /hot:\s*\n\s*type: sentinel/);
});

test("多模块关闭管理端时仍生成根 README 和 gitignore", () => {
  const output = tempOutput("no-admin-web");
  fs.rmSync(output, { recursive: true, force: true });

  generateProject({
    groupId: "com.acme",
    artifactId: "api-service",
    pkg: "com.acme.api",
    cacheType: "caffeine",
    type: "api",
    modules: "api-app-api,api-core",
    adminWeb: false,
    output,
  });

  assert.ok(fs.existsSync(path.join(output, "README.md")));
  assert.ok(fs.existsSync(path.join(output, ".gitignore")));
  assert.ok(!fs.existsSync(path.join(output, "api-service-admin-web")));
  assert.doesNotMatch(read(path.join(output, "README.md")), /## 管理端前端|undefined/);
});

test("非空输出目录拒绝生成避免半成品覆盖", () => {
  const output = tempOutput("nonempty");
  fs.rmSync(output, { recursive: true, force: true });
  fs.mkdirSync(output, { recursive: true });
  fs.writeFileSync(path.join(output, "keep.txt"), "keep", "utf-8");

  assert.throws(() => generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  }), /输出目录非空/);
  assert.equal(read(path.join(output, "keep.txt")), "keep");
});

test("生成的 Dockerfile 明确复制 Maven 可执行 jar", () => {
  const output = tempOutput("dockerfile");
  fs.rmSync(output, { recursive: true, force: true });

  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  });
  const dockerfile = read(path.join(output, "Dockerfile"));
  assert.match(dockerfile, /ARG JAR_FILE=target\/acme-admin\.jar/);
  assert.match(dockerfile, /COPY \$\{JAR_FILE\} app\.jar/);
  assert.match(dockerfile, /exec java \$JAVA_OPTS -jar app\.jar/);
  assert.doesNotMatch(dockerfile, /java \$\{JAVA_OPTS\} -jar acme-admin\.jar/);
  const compose = read(path.join(output, "docker-compose.yml"));
  assert.doesNotMatch(compose, /\/home\/lin\/app\/acme-admin\/:\/home\/lin\/app\/acme-admin\//);
  assert.doesNotMatch(compose, /SPRING_PROFILES_ACTIVE=test/);
  assert.doesNotMatch(compose, /1panel-network/);
  assert.match(compose, /build: \./);
  assert.match(compose, /image: acme-admin:1\.0\.0-SNAPSHOT/);

  const multiOutput = tempOutput("dockerfile-multi");
  fs.rmSync(multiOutput, { recursive: true, force: true });
  generateProject({
    groupId: "com.acme",
    artifactId: "demo-service",
    pkg: "com.acme.demo",
    cacheType: "caffeine",
    type: "admin",
    modules: "demo-admin-api,demo-app-api,demo-core",
    output: multiOutput,
  });
  const multiDockerfile = read(path.join(multiOutput, "Dockerfile"));
  assert.match(multiDockerfile, /exec java \$JAVA_OPTS -jar app\.jar/);
  assert.match(multiDockerfile, /ARG APP_MODULE=demo-admin-api/);
  assert.match(multiDockerfile, /ARG JAR_FILE=\$\{APP_MODULE\}\/target\/\$\{APP_MODULE\}\.jar/);
  assert.match(multiDockerfile, /COPY \$\{JAR_FILE\} app\.jar/);
});

test("baseline 迁移不包含破坏性删表语句", () => {
  const output = tempOutput("baseline");
  fs.rmSync(output, { recursive: true, force: true });
  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  });
  assert.doesNotMatch(
    read(path.join(output, "src/main/resources/db/migration/V2026__baseline.sql")),
    /DROP TABLE IF EXISTS/i,
  );
});

test("生成的 logback 配置是可直接解析的 XML", () => {
  const output = tempOutput("logback");
  fs.rmSync(output, { recursive: true, force: true });
  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  });
  const logback = read(path.join(output, "src/main/resources/logback-spring.xml"));
  assert.match(logback.trimStart(), /^<\?xml/);
  assert.doesNotMatch(logback, /#set\(|$symbol_dollar/);
});

test("baseline 外链菜单不写入旧环境地址", () => {
  const output = tempOutput("menu-links");
  fs.rmSync(output, { recursive: true, force: true });
  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  });
  const baseline = read(path.join(output, "src/main/resources/db/migration/V2026__baseline.sql"));
  assert.doesNotMatch(baseline, /8\.134\.190\.95|:18081/);
  assert.doesNotMatch(baseline, /sys:job:xxl|\/u-job-admin\/|194749554655993856/);
  assert.match(baseline, /'\/monitor\/wallboard'/);
});

test("baseline 为角色和关联表生成本身唯一约束", () => {
  const output = tempOutput("unique-index");
  fs.rmSync(output, { recursive: true, force: true });
  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  });
  const baseline = read(path.join(output, "src/main/resources/db/migration/V2026__baseline.sql"));
  assert.match(baseline, /CREATE UNIQUE INDEX "idx_role_name"/);
  assert.match(baseline, /CREATE UNIQUE INDEX "idx_role_menu_relation"/);
  assert.match(baseline, /CREATE UNIQUE INDEX "idx_user_role_relation"/);
});

test("生成的工程提供文件分页和可覆盖的普通上传上限", () => {
  const output = tempOutput("file-page");
  fs.rmSync(output, { recursive: true, force: true });
  generateProject({
    groupId: "com.acme",
    artifactId: "acme-admin",
    pkg: "com.acme.admin",
    cacheType: "caffeine",
    type: "admin",
    output,
  });
  const yml = read(path.join(output, "src/main/resources/application.yml"));
  assert.match(yml, /max-file-size: \$\{UPLOAD_MAX_FILE_SIZE:100MB\}/);
  const fileApi = read(path.join(output, "acme-admin-web/src/api/system/file.ts"));
  assert.match(fileApi, /\/apis\/sys\/admin\/file\/page/);
});

test("商品示例拒绝重复生成，保留已有业务修改", () => {
  const output = tempOutput("business");
  generateProject({ groupId: "com.acme", artifactId: "shop", pkg: "com.acme.shop",
    cacheType: "caffeine", type: "admin", output, example: true });
  const file = path.join(output, "shop-web/src/views/business/product/List.vue");
  fs.appendFileSync(file, "\n<!-- 自定义业务 -->");
  const before = read(file);
  const dir = path.join(output, "src/main/resources/db/migration");
  const migrations = fs.readdirSync(dir);
  assert.ok(migrations.some(file => /^V(\d+)__biz_product_menu\.sql$/.test(file)
    && Number(file.split("__")[0].slice(1)) > 20270101));
  const { generateCrud } = require("../dist/crud.js");
  assert.throws(() => generateCrud(output, "biz_product", "商品管理", "public", false, true), /未覆盖/);
  assert.deepEqual(fs.readdirSync(dir), migrations);
  assert.equal(read(file), before);
});

test("字典绑定错误时不写入业务文件", () => {
  const output = tempOutput("invalid-dict");
  generateProject({ groupId: "com.acme", artifactId: "shop", pkg: "com.acme.shop",
    cacheType: "caffeine", type: "admin", output });
  const { generateCrud } = require("../dist/crud.js");
  const generate = (...bindings) => generateCrud(output, "biz_product", "商品管理", "public", false, true, { dict: bindings });
  assert.throws(() => generate("featured="), /绑定格式/);
  assert.throws(() => generate("missing=sys_yes_no"), /找不到/);
  assert.throws(() => generate("available=sys_yes_no"), /文本或整数/);
  assert.throws(() => generate("featured=sys_yes_no", "featured=sys_status_code"), /重复绑定/);
  assert.throws(() => generate("featured=x", "product_name=y", "remark=z", "cover_url=a", "manual_url=b"), /未绑定字典或文件/);
  assert.equal(fs.existsSync(path.join(output, "shop-web/src/views/business/product/List.vue")), false);
});

test("文件和范围参数拒绝类型错误与同列多重绑定", () => {
  const output = tempOutput("invalid-fields");
  generateProject({ groupId: "com.acme", artifactId: "shop", pkg: "com.acme.shop",
    cacheType: "caffeine", type: "admin", output });
  const { generateCrud } = require("../dist/crud.js");
  const generate = options => generateCrud(output, "biz_product", "商品管理", "public", false, true, options);
  assert.throws(() => generate({ image: ["price"] }), /文件地址需要文本列/);
  assert.throws(() => generate({ range: ["product_name"] }), /范围仅支持/);
  assert.throws(() => generate({ image: ["cover_url"], attachment: ["cover_url"] }), /字段绑定冲突/);
  assert.throws(() => generate({ dict: ["featured=sys_yes_no"], image: ["featured"] }), /字段绑定冲突/);
});

test("同版本升级识别公共组件定制，只向新目录导出", () => {
  const { upgrade } = require("../dist/upgrade.js");
  const output = tempOutput("upgrade");
  generateProject({ groupId: "com.acme", artifactId: "shop", pkg: "com.acme.shop",
    cacheType: "caffeine", type: "admin", output });
  const version = require("../package.json").version;
  assert.equal(upgrade(output, version).size, 0);
  const file = "shop-web/src/components/ICrud.vue";
  const original = read(path.join(output, file));
  fs.writeFileSync(path.join(output, file), "custom");
  const destination = tempOutput("candidate");
  upgrade(output, version, destination);
  assert.equal(read(path.join(output, file)), "custom");
  assert.equal(read(path.join(destination, file)), original);
  assert.throws(() => upgrade(output, version, destination), /EEXIST/);
});

test("非管理应用拒绝生成依赖管理 starter 的示例", () => {
  const output = tempOutput("api-example");
  assert.throws(() => generateProject({ groupId: "com.acme", artifactId: "shop", pkg: "com.acme.shop",
    cacheType: "caffeine", type: "api", output, example: true }), /需要管理端/);
  assert.equal(fs.existsSync(output), false);
});
