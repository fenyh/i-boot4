#!/usr/bin/env node
import { upgrade } from "./upgrade";
import { generateCrud, designCrud } from "./crud";
import { createInterface } from "node:readline/promises";
import { Command } from "commander";
import * as fs from "fs";
import * as path from "path";

// i-boot4 一键工程脚手架 CLI
// 支持: i-boot4 init --groupId com.acme --artifactId acme-cli --package com.acme.cli --with caffeine|redis --type admin -o /tmp/acme-cli

const I_BOOT4_VERSION = "1.0.4";
const VALID_CACHE_TYPES = ["caffeine", "redis"];
const VALID_PROJECT_TYPES = ["admin", "api"];

function ensureDir(dir: string) {
  fs.mkdirSync(dir, { recursive: true });
}

function writeFile(filePath: string, content: string) {
  ensureDir(path.dirname(filePath));
  fs.writeFileSync(filePath, content, "utf-8");
}

function copyDirectory(sourceDir: string, targetDir: string) {
  for (const entry of fs.readdirSync(sourceDir, { withFileTypes: true })) {
    if (["node_modules", "dist", ".git"].includes(entry.name)) continue;
    const source = path.join(sourceDir, entry.name);
    const target = path.join(targetDir, entry.name);
    if (entry.isDirectory()) {
      copyDirectory(source, target);
    } else if (entry.isFile()) {
      ensureDir(path.dirname(target));
      fs.copyFileSync(source, target);
    }
  }
}

function packageToPath(pkg: string): string {
  return pkg.replace(/\./g, "/");
}

function evaluateTemplateCondition(expression: string, vars: Record<string, string>): boolean {
  return expression.split(/\s*\|\|\s*/).some((orPart) =>
    orPart.split(/\s*&&\s*/).every((andPart) => {
      const match = andPart.trim().match(/^\$([A-Za-z0-9_]+)\s*(==|!=)\s*"([^"]*)"$/);
      if (!match) {
        throw new Error(`模板条件无法解析: ${andPart.trim()}`);
      }
      const [, key, operator, expected] = match;
      const matched = (vars[key] ?? "") === expected;
      return operator === "==" ? matched : !matched;
    }),
  );
}

function resolveTemplateConditionals(content: string, vars: Record<string, string>): string {
  function renderSegment(segment: string): string {
    let output = "";
    let cursor = 0;
    while (true) {
      const ifIndex = segment.indexOf("#if", cursor);
      const endIndex = segment.indexOf("#end", cursor);
      if (ifIndex === -1 && endIndex === -1) {
        return output + segment.slice(cursor);
      }
      if (ifIndex === -1 || (endIndex !== -1 && endIndex < ifIndex)) {
        throw new Error("模板 #end 缺少对应的 #if");
      }
      output += segment.slice(cursor, ifIndex);
      const openParen = segment.indexOf("(", ifIndex);
      const closeParen = segment.indexOf(")", openParen);
      if (openParen === -1 || closeParen === -1) {
        throw new Error("模板 #if 条件缺少括号");
      }
      const expression = segment.slice(openParen + 1, closeParen);

      let depth = 1;
      let scan = closeParen + 1;
      let bodyEnd = -1;
      while (depth > 0) {
        const nextIf = segment.indexOf("#if", scan);
        const nextEnd = segment.indexOf("#end", scan);
        if (nextEnd === -1) {
          throw new Error("模板 #if 缺少对应的 #end");
        }
        if (nextIf !== -1 && nextIf < nextEnd) {
          depth += 1;
          scan = nextIf + 3;
        } else {
          depth -= 1;
          if (depth === 0) bodyEnd = nextEnd;
          scan = nextEnd + 4;
        }
      }
      const body = segment.slice(closeParen + 1, bodyEnd);
      if (evaluateTemplateCondition(expression, vars)) {
        output += renderSegment(body);
      }
      cursor = bodyEnd + 4;
    }
  }
  return renderSegment(content);
}

/**
 * 简单模板渲染：处理 $cacheType、${groupId}、${artifactId}、${package} 和 #if 等
 */
function renderTemplateContent(content: string, vars: Record<string, string>): string {
  let out = content
    .split("\n")
    .filter((line) => !line.trim().startsWith("#set("))
    .join("\n");
  out = resolveTemplateConditionals(out, vars);
  for (const [k, v] of Object.entries(vars)) {
    out = out.split(`$${k}`).join(v);
    out = out.split(`\${${k}}`).join(v);
  }
  out = out.replace(/\$\{symbol_dollar\}/g, "$");
  out = out.replace(/\$symbol_dollar/g, "$");
  if (/#if\b|#end\b/.test(out)) {
    throw new Error("模板渲染后仍存在未处理的 #if/#end");
  }
  return out;
}

function templatePath(...segments: string[]): string {
  return path.join(__dirname, "..", "templates", ...segments);
}

function readTemplate(...segments: string[]): string {
  const file = templatePath(...segments);
  if (!fs.existsSync(file)) {
    throw new Error(`模板文件缺失: ${file}`);
  }
  return fs.readFileSync(file, "utf-8");
}

function generateAdminWeb(webDir: string, artifactId: string, serverPort = 8081) {
  const templateDir = templatePath("admin-web");
  const packageJsonPath = path.join(templateDir, "package.json");
  if (!fs.existsSync(packageJsonPath)) {
    throw new Error(`管理端前端模板缺失: ${templateDir}`);
  }
  copyDirectory(templateDir, webDir);

  const targetPackageJson = path.join(webDir, "package.json");
  const packageJson = JSON.parse(fs.readFileSync(targetPackageJson, "utf-8"));
  packageJson.name = artifactId;
  packageJson.version = "1.0.0-SNAPSHOT";
  fs.writeFileSync(targetPackageJson, `${JSON.stringify(packageJson, null, 2)}\n`, "utf-8");

  const indexPath = path.join(webDir, "index.html");
  const indexHtml = fs.readFileSync(indexPath, "utf-8").replace(/<title>[^<]*<\/title>/, `<title>${artifactId}</title>`);
  fs.writeFileSync(indexPath, indexHtml, "utf-8");
  writeFile(path.join(webDir, ".env.development"), `VITE_API_TARGET=http://localhost:${serverPort}\n`);
}

function buildPom(vars: { groupId: string; artifactId: string; pkg: string; cacheType: string; type: string }): string {
  const template = readTemplate("backend", "pom.xml");
  const rendered = renderTemplateContent(template, {
    groupId: vars.groupId,
    artifactId: vars.artifactId,
    package: vars.pkg,
    cacheType: vars.cacheType,
    iBoot4Version: I_BOOT4_VERSION,
    starter: starterForType(vars.type),
  });
  return rendered
    .replace(/\$\{groupId\}/g, vars.groupId)
    .replace(/\$\{artifactId\}/g, vars.artifactId)
    .replace(/\$\{package\}/g, vars.pkg)
    .replace(/\$cacheType/g, vars.cacheType);
}

type ModuleSpec = {
  artifactId: string;
  kind: "core" | "application";
  type: string;
};

function modulePackage(pkg: string, artifactId: string): string {
  let parts = artifactId
    .split(/[^A-Za-z0-9]+/)
    .filter(Boolean)
    .map((part) => part.toLowerCase());
  const packageParts = pkg.split(".");
  if (parts.length > 0 && packageParts[packageParts.length - 1] === parts[0]) {
    parts = parts.slice(1);
  }
  const suffix = parts.join(".");
  return suffix ? `${pkg}.${suffix}` : pkg;
}

function starterForType(type: string): string {
  const starterMap: Record<string, string> = {
    admin: "i-boot4-admin-web-starter",
    api: "i-boot4-api-web-starter",
  };
  return starterMap[type] || starterMap.api;
}

function validateInput(opts: {
  groupId: string;
  artifactId: string;
  pkg: string;
  cacheType: string;
  type: string;
}) {
  if (!/^[a-zA-Z][a-zA-Z0-9_.]*$/.test(opts.groupId)) {
    throw new Error(`groupId 非法: ${opts.groupId}`);
  }
  if (!/^[a-zA-Z][a-zA-Z0-9._-]*$/.test(opts.artifactId)) {
    throw new Error(`artifactId 非法: ${opts.artifactId}`);
  }
  if (!/^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$/.test(opts.pkg)) {
    throw new Error(`package 非法: ${opts.pkg}`);
  }
  if (!VALID_CACHE_TYPES.includes(opts.cacheType)) {
    throw new Error(`--with 仅支持 caffeine|redis: ${opts.cacheType}`);
  }
  if (!VALID_PROJECT_TYPES.includes(opts.type)) {
    throw new Error(`--type 仅支持 admin|api（定时任务使用 admin）: ${opts.type}`);
  }
  if (opts.pkg.split(".").some((part) => ["package", "class", "interface", "enum", "record"].includes(part))) {
    throw new Error(`package 含 Java 保留字: ${opts.pkg}`);
  }
}

function moduleType(artifactId: string, fallbackType: string): string {
  if (artifactId.includes("admin")) return "admin";
  if (artifactId.endsWith("-job")) throw new Error("独立 Job Starter 已移除，请在 admin 模块注册任务");
  if (artifactId.includes("api")) return "api";
  return fallbackType;
}

function parseModules(rawModules: string | undefined, fallbackType: string): ModuleSpec[] | null {
  if (!rawModules?.trim()) return null;
  const moduleIds = rawModules
    .split(",")
    .map((value) => value.trim())
    .filter(Boolean);
  if (moduleIds.length < 2) {
    throw new Error("--modules 至少需要两个模块，例如 demo-admin-api,demo-app-api,demo-core");
  }
  const unique = new Set<string>();
  for (const moduleId of moduleIds) {
    if (!/^[A-Za-z0-9][A-Za-z0-9._-]*$/.test(moduleId)) {
      throw new Error(`模块 artifactId 非法: ${moduleId}`);
    }
    if (unique.has(moduleId)) {
      throw new Error(`模块 artifactId 重复: ${moduleId}`);
    }
    unique.add(moduleId);
  }
  const core = moduleIds.find((moduleId) => /(^|[-_.])core$/.test(moduleId));
  return moduleIds.map((artifactId) => ({
    artifactId,
    kind: artifactId === core ? "core" : "application",
    type: moduleType(artifactId, fallbackType),
  }));
}

function buildMultiModuleRootPom(groupId: string, artifactId: string, modules: ModuleSpec[]): string {
  const moduleXml = modules.map((module) => `        <module>${module.artifactId}</module>`).join("\n");
  return `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.i.boot</groupId>
        <artifactId>i-boot4</artifactId>
        <version>${I_BOOT4_VERSION}</version>
    </parent>
    <groupId>${groupId}</groupId>
    <artifactId>${artifactId}</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <name>${artifactId}</name>
    <description>${artifactId}</description>
    <packaging>pom</packaging>
    <modules>
${moduleXml}
    </modules>
</project>
`;
}

function buildRootGitignore(): string {
  return `target/
logs/
node_modules/
dist/
.DS_Store
.idea/
.vscode/
.settings/
.classpath
.project
.env
.env.*.local
*.iml
*.log
`;
}

function buildRootReadme(vars: {
  artifactId: string;
  type: string;
  cacheType: string;
  modules?: ModuleSpec[];
  adminWeb?: string;
}): string {
  const moduleNames = vars.modules?.map((module) => module.artifactId).join(", ");
  const backendCommands = vars.modules
    ? vars.modules
        .filter((module) => module.kind === "application")
        .map((module) => `mvn -f ${module.artifactId}/pom.xml spring-boot:run -Dspring-boot.run.profiles=dev`)
    : ["mvn spring-boot:run -Dspring-boot.run.profiles=dev"];
  const adminSection = vars.adminWeb
    ? [
        "## 管理端前端",
        "",
        "```bash",
        `pnpm --dir ${vars.adminWeb} install`,
        `pnpm --dir ${vars.adminWeb} dev`,
        "```",
        "",
      ]
    : [];
  const lines = [
    `# ${vars.artifactId}`,
    "",
    "由 i-boot4 initializr 生成的 Spring Boot 工程。",
    "",
    "## 前置环境",
    "",
    "- JDK 25",
    "- Maven 3.9.x",
    vars.adminWeb ? "- Node.js 18+ / pnpm 8.15.0（仅管理端前端需要）" : null,
    "- PostgreSQL（schema: i-boot）",
    "- Redis（cacheType=redis 时需要）",
    "",
    "## 本地启动",
    "",
    "```bash",
    vars.modules ? "mvn install -Dmaven.test.skip=true" : "mvn verify -Dmaven.test.skip=true",
    ...backendCommands,
    "```",
    "",
    ...adminSection,
    "## 配置",
    "",
    `- 工程类型：${vars.type}`,
    `- 缓存类型：${vars.cacheType}`,
    moduleNames ? `- Maven 模块：${moduleNames}` : null,
    "- PG/Redis/SBA/Actuator 连接信息通过环境变量注入，变量清单见 `application-dev.yml`。",
    "- Docker Compose 透传同名环境变量，可通过 shell 或根目录 `.env` 配置；数据库与 Redis 主机须使用容器可访问的地址。",
    vars.adminWeb ? "- 前端开发代理已写入 `.env.development`，可通过 `VITE_API_TARGET` 覆盖。" : null,
    "- Flyway 默认初始化空 schema；迁移脚本不包含 DROP TABLE，已有表的 schema 会直接报错而不是清库。",
    "",
    "## 验证",
    "",
    "```bash",
    "mvn verify",
    vars.adminWeb ? `pnpm --dir ${vars.adminWeb} test && pnpm --dir ${vars.adminWeb} build` : null,
    "```",
  ].filter((line): line is string => line !== null);
  return `${lines.join("\n")}\n`;
}

function buildModulePom(vars: {
  groupId: string;
  rootArtifactId: string;
  module: ModuleSpec;
  cacheType: string;
  coreArtifactId?: string;
}): string {
  const { groupId, rootArtifactId, module, cacheType, coreArtifactId } = vars;
  const localCore = module.kind === "application" && coreArtifactId && coreArtifactId !== module.artifactId
    ? `
        <dependency>
            <groupId>${groupId}</groupId>
            <artifactId>${coreArtifactId}</artifactId>
            <version>${"${project.version}"}</version>
        </dependency>`
    : "";
  const cacheDeps =
    cacheType === "redis" && module.kind === "application"
      ? `
        <dependency>
            <groupId>org.redisson</groupId>
            <artifactId>redisson-spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-redisson-spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>lock4j-redisson-spring-boot-starter</artifactId>
        </dependency>`
      : "";
  const appDeps = module.kind === "application"
    ? `
        <dependency>
            <groupId>com.i.boot</groupId>
            <artifactId>${starterForType(module.type)}</artifactId>
            <version>${I_BOOT4_VERSION}</version>
        </dependency>${cacheDeps}
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>`
    : "";
  const testAndLombok = `
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc-test</artifactId>
            <scope>test</scope>
        </dependency>`;
  const coreDeps = module.kind === "core"
    ? `
        <dependency>
            <groupId>com.i.boot</groupId>
            <artifactId>i-mybatis</artifactId>
            <version>${I_BOOT4_VERSION}</version>
        </dependency>
        <dependency>
            <groupId>com.i.boot</groupId>
            <artifactId>i-web-core</artifactId>
            <version>${I_BOOT4_VERSION}</version>
        </dependency>`
    : "";
  const plugins = module.kind === "application"
    ? `
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <includeSystemScope>true</includeSystemScope>
                </configuration>
                <executions>
                    <execution>
                        <goals><goal>repackage</goal></goals>
                    </execution>
                </executions>
            </plugin>`
    : "";
  return `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>${groupId}</groupId>
        <artifactId>${rootArtifactId}</artifactId>
        <version>1.0.0-SNAPSHOT</version>
        <relativePath>../pom.xml</relativePath>
    </parent>
    <artifactId>${module.artifactId}</artifactId>
    <name>${module.artifactId}</name>
    <packaging>jar</packaging>
    <dependencies>${localCore}${coreDeps}${appDeps}${testAndLombok}
    </dependencies>
    <build>
        <finalName>${module.artifactId}</finalName>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.15.0</version>
                <configuration>
                    <encoding>UTF-8</encoding>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                            <version>${"${lombok.version}"}</version>
                        </path>
                        <path>
                            <groupId>com.mybatis-flex</groupId>
                            <artifactId>mybatis-flex-processor</artifactId>
                            <version>${"${mybatis-flex.version}"}</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>${plugins}
            <plugin>
                <artifactId>maven-deploy-plugin</artifactId>
                <version>3.1.4</version>
                <configuration><skip>true</skip></configuration>
            </plugin>
        </plugins>
    </build>
</project>
`;
}

function buildApplicationJava(pkg: string, scanBasePackage?: string): string {
  const imports = [
    "org.springframework.boot.SpringApplication",
    "org.springframework.boot.autoconfigure.SpringBootApplication",
  ];
  const annotations: string[] = [];
  annotations.push(
    scanBasePackage
      ? `@SpringBootApplication(scanBasePackages = "${scanBasePackage}")`
      : "@SpringBootApplication",
  );
  return `package ${pkg};

${imports.map((item) => `import ${item};`).join("\n")}

${annotations.join("\n")}
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
`;
}

function buildApplicationYml(artifactId: string, cacheType: string, serverPort = 8081, type = "admin"): string {
  const template = readTemplate("backend", "src", "main", "resources", "application.yml");
  const rendered = renderTemplateContent(template, {
    artifactId,
    groupId: "",
    package: "",
    cacheType,
    type,
  }).replace(/\n{3,}/g, "\n\n");
  return rendered
    .replace(/^(\s*)port:\s*8081$/m, `$1port: ${serverPort}`)
    .replace(/\$\{artifactId\}/g, artifactId)
    .replace(/\$cacheType/g, cacheType);
}

function buildApplicationDevYml(cacheType: string): string {
  const template = readTemplate("backend", "src", "main", "resources", "application-dev.yml");
  return renderTemplateContent(template, { cacheType, artifactId: "", groupId: "", package: "" });
}

function buildDockerfile(artifactId: string): string {
  const template = readTemplate("backend", "Dockerfile");
  return renderTemplateContent(template, { artifactId, cacheType: "caffeine", groupId: "", package: "" })
    .replace(/\$\{artifactId\}/g, artifactId);
}

function buildCompose(artifactId: string): string {
  const template = readTemplate("backend", "docker-compose.yml");
  return renderTemplateContent(template, {
    artifactId, cacheType: "caffeine", groupId: "", package: "",
    applicationEnvironment: buildComposeEnvironment(),
  })
    .replace(/\$\{artifactId\}/g, artifactId);
}

function buildComposeEnvironment(): string {
  return [
    "SPRING_PROFILES_ACTIVE",
    "POSTGRES_HOST", "POSTGRES_PORT", "POSTGRES_DATABASE", "POSTGRES_SCHEMA", "POSTGRES_USERNAME", "POSTGRES_PASSWORD",
    "REDIS_HOST", "REDIS_PORT", "REDIS_PASSWORD",
    "IBOOT_ADMIN_PASSWORD", "SBA_PASSWORD", "ACTUATOR_PASSWORD", "JASYPT_PRIVATE_KEY",
    "UPLOAD_MAX_REQUEST_SIZE", "UPLOAD_MAX_FILE_SIZE",
  ].map((name) => `      - ${name}`).join("\n");
}

function buildMultiModuleDockerfile(defaultModule: string): string {
  const template = readTemplate("backend", "Dockerfile");
  const jvmOptions = template
    .match(/ENV JAVA_OPTS="([^"]+)"/)?.[1]
    ?.replace(/\$\{symbol_dollar\}/g, "$");
  if (!jvmOptions) {
    throw new Error("Dockerfile 模板缺少 JAVA_OPTS");
  }
  return `FROM eclipse-temurin:25-jre
ARG APP_MODULE=${defaultModule}
LABEL maintainer="\${APP_MODULE}"
WORKDIR /home/lin/app/
ARG JAR_FILE=\${APP_MODULE}/target/\${APP_MODULE}.jar

ENV TZ=Asia/Shanghai
RUN ln -sf /usr/share/zoneinfo/\$TZ /etc/localtime && echo \$TZ > /etc/timezone

ENV JAVA_OPTS="${jvmOptions}"

COPY \${JAR_FILE} app.jar
ENTRYPOINT ["sh", "-c", "exec java \$JAVA_OPTS -jar app.jar"]
`;
}

function buildAllApplicationsCompose(applications: ModuleSpec[]): string {
  const services = applications.map((module, index) => {
    const serverPort = 8081 + index;
    return `  ${module.artifactId}:
    build:
      context: .
      args:
        APP_MODULE: ${module.artifactId}
    image: ${module.artifactId}:1.0.0-SNAPSHOT
    volumes:
      - /etc/localtime:/etc/localtime:ro
      - ./logs:/home/lin/app/logs
      - /tmp/upload/file:/tmp/upload/file
    ports:
      - '${serverPort}:${serverPort}'
    restart: always
    stop_grace_period: 75s
    environment:
      - TZ=Asia/Shanghai
      - JAVA_OPTS=-Xmx256m -Xms256m -XX:+UnlockExperimentalVMOptions -XX:+UseZGC -Dfile.encoding=UTF-8
${buildComposeEnvironment()}
    logging:
      driver: json-file
      options:
        max-size: 100m
        max-file: "3"`;
  });
  return `services:\n${services.join("\n")}\n`;
}

function buildRootFrontendPackage(rootArtifactId: string, webArtifactId: string): string {
  return JSON.stringify({
    name: rootArtifactId,
    version: "1.0.0-SNAPSHOT",
    private: true,
    scripts: {
      "web:dev": `pnpm --dir ${webArtifactId} dev`,
      "web:build": `pnpm --dir ${webArtifactId} build`,
      "web:test": `pnpm --dir ${webArtifactId} test`,
    },
    packageManager: "pnpm@8.15.0",
  }, null, 2) + "\n";
}

function buildPnpmWorkspace(webArtifactId: string): string {
  return `packages:\n  - "${webArtifactId}"\n`;
}

function buildLogback(): string {
  return renderTemplateContent(
    readTemplate("backend", "src", "main", "resources", "logback-spring.xml"),
    {},
  );
}

function buildBaselineSql(): string {
  return readTemplate("backend", "src", "main", "resources", "db", "migration", "V2026__baseline.sql");
}

function generateProject(opts: {
  groupId: string;
  artifactId: string;
  pkg: string;
  cacheType: string;
  type: string;
  output: string;
  modules?: string;
  adminWeb?: boolean;
  example?: boolean;
}) {
  const {
    groupId,
    artifactId,
    pkg,
    cacheType,
    type,
    output,
    modules: rawModules,
    adminWeb = true,
  } = opts;
  if (!groupId || !artifactId || !pkg || !output) {
    throw new Error("groupId/artifactId/package/output 均为必填");
  }
  validateInput({ groupId, artifactId, pkg, cacheType, type });
  const normalizedCache = cacheType;
  const normalizedType = type;
  const modules = parseModules(rawModules, normalizedType);

  if (opts.example && (!adminWeb || !(modules ? modules.some(m => m.type === "admin") : type === "admin"))) {
    throw new Error("--example 需要管理端和管理前端");
  }
  if (fs.existsSync(output) && fs.readdirSync(output).length > 0) {
    throw new Error(`输出目录非空: ${output}`);
  }
  ensureDir(output);

  if (!modules) {
    // 单模块兼容模式
    const pom = buildPom({ groupId, artifactId, pkg, cacheType: normalizedCache, type: normalizedType });
    writeFile(path.join(output, "pom.xml"), pom);

    const appJava = buildApplicationJava(pkg);
    writeFile(path.join(output, "src", "main", "java", packageToPath(pkg), "Application.java"), appJava);
    writeFile(
      path.join(output, "src", "main", "resources", "application.yml"),
      buildApplicationYml(artifactId, normalizedCache, 8081, normalizedType),
    );
    writeFile(path.join(output, "src", "main", "resources", "application-dev.yml"), buildApplicationDevYml(normalizedCache));
    writeFile(path.join(output, "src", "main", "resources", "logback-spring.xml"), buildLogback());
    writeFile(path.join(output, "src", "main", "resources", "db", "migration", "V2026__baseline.sql"), buildBaselineSql());
    writeFile(path.join(output, "Dockerfile"), buildDockerfile(artifactId));
    writeFile(path.join(output, "docker-compose.yml"), buildCompose(artifactId));
    writeFile(path.join(output, ".gitignore"), buildRootGitignore());
    const webArtifactId = normalizedType === "admin" && adminWeb ? `${artifactId}-web` : undefined;
    if (webArtifactId) {
      generateAdminWeb(path.join(output, webArtifactId), webArtifactId);
    }
    writeFile(path.join(output, "README.md"), buildRootReadme({
      artifactId,
      type: normalizedType,
      cacheType: normalizedCache,
      adminWeb: webArtifactId,
    }));
  } else {
    // 多模块模式：根工程只负责聚合，所有可运行模块各自生成启动类和配置。
    writeFile(path.join(output, "pom.xml"), buildMultiModuleRootPom(groupId, artifactId, modules));
    const coreArtifactId = modules.find((module) => module.kind === "core")?.artifactId;
    const applications = modules.filter((module) => module.kind === "application");
    let applicationIndex = 0;
    for (const module of modules) {
      const moduleDir = path.join(output, module.artifactId);
      writeFile(
        path.join(moduleDir, "pom.xml"),
        buildModulePom({ groupId, rootArtifactId: artifactId, module, cacheType: normalizedCache, coreArtifactId }),
      );
      if (module.kind !== "application") continue;

      const pkgForModule = modulePackage(pkg, module.artifactId);
      writeFile(
        path.join(moduleDir, "src", "main", "java", packageToPath(pkgForModule), "Application.java"),
        buildApplicationJava(pkgForModule, pkg),
      );
      writeFile(
        path.join(moduleDir, "src", "main", "resources", "application.yml"),
        buildApplicationYml(module.artifactId, normalizedCache, 8081 + applicationIndex, module.type),
      );
      writeFile(path.join(moduleDir, "src", "main", "resources", "application-dev.yml"), buildApplicationDevYml(normalizedCache));
      writeFile(path.join(moduleDir, "src", "main", "resources", "logback-spring.xml"), buildLogback());
      writeFile(path.join(moduleDir, "src", "main", "resources", "db", "migration", "V2026__baseline.sql"), buildBaselineSql());
      writeFile(path.join(moduleDir, "Dockerfile"), buildDockerfile(module.artifactId));
      applicationIndex += 1;
    }
    if (applications.length > 0) {
      writeFile(path.join(output, "Dockerfile"), buildMultiModuleDockerfile(applications[0].artifactId));
      writeFile(path.join(output, "docker-compose.yml"), buildAllApplicationsCompose(applications));
    }
    const adminApi = modules.find((module) => /(^|[-_.])admin-api$/.test(module.artifactId));
    const webArtifactId = adminWeb
      ? adminApi
        ? adminApi.artifactId.replace(/[-_.]api$/, "-web")
        : `${artifactId}-admin-web`
      : undefined;
    if (webArtifactId) {
      const adminIndex = applications.findIndex((module) => module.type === "admin");
      generateAdminWeb(path.join(output, webArtifactId), webArtifactId, 8081 + (adminIndex < 0 ? 0 : adminIndex));
      writeFile(path.join(output, "package.json"), buildRootFrontendPackage(artifactId, webArtifactId));
      writeFile(path.join(output, "pnpm-workspace.yaml"), buildPnpmWorkspace(webArtifactId));
    }
    writeFile(path.join(output, ".gitignore"), buildRootGitignore());
    writeFile(path.join(output, "README.md"), buildRootReadme({
      artifactId,
      type: normalizedType,
      cacheType: normalizedCache,
      modules,
      adminWeb: webArtifactId,
    }));
  }

  const apps = modules?.filter(m => m.kind === "application") ?? [{ type, artifactId: "." }];
  const backend = apps.find(m => m.type === "admin")?.artifactId;
  for (const app of apps) {
    const resources = path.join(output, app.artifactId, "src/main/resources");
    writeFile(path.join(resources, "application-prod.yml"), readTemplate("dev", "application-prod.yml"));
    if (app.type === "admin") {
      const migration = "V20261227__InitializeAdmin.java";
      writeFile(path.join(output, app.artifactId, "src/main/java/db/migration", migration), readTemplate("dev", migration));
      writeFile(path.join(resources, "db/migration/V20261228__areas.sql"), readTemplate("dev", "areas.sql"));
    }
  }
  if (backend && adminWeb) {
    const web = fs.readdirSync(output).find(dir => fs.existsSync(path.join(output, dir, "vite.config.ts")))!;
    const config = { backend, web, cache: normalizedCache, pkg: modules ? modulePackage(pkg, backend) : pkg };
    writeFile(path.join(output, "iboot.json"), JSON.stringify(config, null, 2) + "\n");
    for (const name of ["dev.mjs", "compose.dev.yml", "deliver.mjs"]) writeFile(path.join(output, name), readTemplate("dev", name));
    const service = backend === "." ? artifactId : backend;
    const port = 8081 + apps.findIndex(m => m.type === "admin");
    const nginx = readTemplate("dev", "nginx.conf").replace("{{service}}", service).replace("{{port}}", String(port));
    writeFile(path.join(output, web, "nginx.conf"), nginx);
    writeFile(path.join(output, web, "Dockerfile"), readTemplate("dev", "web.Dockerfile"));
    writeFile(path.join(output, web, ".dockerignore"), "*\n!dist/\n!nginx.conf\n");
    writeFile(path.join(output, ".dockerignore"), "**\n!**/target/\n!**/target/*.jar\n");
    const overrides = apps.map(m => `  ${m.artifactId === "." ? artifactId : m.artifactId}:
    environment:
      SPRING_PROFILES_ACTIVE: prod${m.type === "admin" ? "\n      IBOOT_FILE_UPLOAD: ${IBOOT_FILE_UPLOAD:-false}" : ""}`).join("\n");
    writeFile(path.join(output, "compose.release.yml"), `services:
${overrides}
  admin-web-ui:
    build:
      context: ./${web}
      args:
        WEB_IMAGE: \${IBOOT_WEB_IMAGE:-nginx:alpine}
    ports: ["\${WEB_PORT:-3000}:80"]
    depends_on: [${service}]
`);
    if (opts.example) generateCrud(output, "biz_product", "商品管理", "public", false, true, {
      dict: ["featured=sys_yes_no"], image: ["cover_url"], attachment: ["manual_url"],
      range: ["price", "production_date", "listed_at"]
    });
    fs.appendFileSync(path.join(output, "README.md"), "\n**部署限制：同一数据库和 schema 只运行一个管理后端，更新时先停旧实例再启动新实例，避免重复调度。**\n\n本地快速启动：node dev.mjs（需 Docker、Maven、pnpm）。首次超管 iboot 密码见 .env.dev.local。停止依赖：node dev.mjs down。外部库首启须设置 IBOOT_ADMIN_PASSWORD。\n");
  }
  console.log(`[i-boot4] 工程已生成: ${output}`);
  const webSummary = modules && adminWeb
    ? ` web=${modules.find((module) => /(^|[-_.])admin-api$/.test(module.artifactId))?.artifactId.replace(/[-_.]api$/, "-web") || `${artifactId}-admin-web`}`
    : !modules && adminWeb && normalizedType === "admin"
      ? ` web=${artifactId}-web`
      : "";
  const moduleSummary = modules ? ` modules=${modules.map((module) => module.artifactId).join(",")}${webSummary}` : "";
  console.log(`  groupId=${groupId} artifactId=${artifactId} package=${pkg} cacheType=${normalizedCache} type=${normalizedType}${moduleSummary} i-boot4=${I_BOOT4_VERSION}`);
}

const program = new Command();
program
  .name("i-boot4")
  .description("i-boot4 脚手架 CLI")
  .version(I_BOOT4_VERSION);

program
  .command("init")
  .description("初始化 i-boot4 工程")
  .requiredOption("--groupId <groupId>", "Maven groupId")
  .requiredOption("--artifactId <artifactId>", "Maven artifactId")
  .option("--package <package>", "Java 包名")
  .option("--with <cache>", "缓存类型 caffeine|redis", "caffeine")
  .option("--type <type>", "工程类型 admin|api（定时任务使用 admin）", "admin")
  .option("--modules <modules>", "多模块列表，逗号分隔；以 -core 结尾的模块作为公共核心模块")
  .option("--example", "生成可运行商品管理示例")
  .option("--no-admin-web", "不生成 demo-admin-web 管理后台前端模块")
  .option("-o, --output <dir>", "输出目录")
  .option("--outputDir <dir>", "输出目录（兼容）")
  .action((options) => {
    const pkg = (options.package as string) || (options as any).pkg;
    // commander 会将 --package 转为 options.package，但 package 为保留字，需兼容
    const pkgVal = pkg || (options as any)["package"];
    const output = (options.output as string) || (options.outputDir as string);
    if (!pkgVal) {
      console.error("error: required option '--package <package>' not specified");
      process.exit(1);
    }
    if (!output) {
      console.error("error: required option '-o, --output <dir>' not specified");
      process.exit(1);
    }
    const cacheType = (options.with as string) || "caffeine";
    const typeRaw = (options.type as string) || "admin";
    try {
      generateProject({
        groupId: options.groupId as string,
        artifactId: options.artifactId as string,
        pkg: pkgVal as string,
        cacheType,
        type: typeRaw as string,
        modules: options.modules as string | undefined,
        example: options.example,
        adminWeb: options.adminWeb as boolean,
        output: path.resolve(output as string),
      });
    } catch (e: any) {
      console.error(`[error] 生成失败: ${e.message}`);
      process.exit(1);
    }
  });

program.command("create")
  .description("交互式创建管理项目")
  .action(async () => {
    const input = createInterface({ input: process.stdin, output: process.stdout });
    try {
      const artifactId = (await input.question("项目名 [mall]: ")).trim() || "mall";
      const groupId = (await input.question("组织包名 [com.acme]: ")).trim() || "com.acme";
      const pkg = groupId + "." + artifactId.replace(/[-_.]/g, "").toLowerCase();
      const cacheType = (await input.question("缓存 caffeine/redis [caffeine]: ")).trim() || "caffeine";
      const multi = (await input.question("拆分管理端、应用端和 core？[y/N] ")).trim().toLowerCase() === "y";
      const example = (await input.question("附带商品 CRUD 示例？[Y/n] ")).trim().toLowerCase() !== "n";
      generateProject({ groupId, artifactId, pkg, type: "admin", cacheType, example,
        output: path.resolve(artifactId),
        modules: multi ? [artifactId + "-admin-api", artifactId + "-app-api", artifactId + "-core"].join(",") : undefined });
      console.log("启动：node " + artifactId + "/dev.mjs");
    } finally {
      input.close();
    }
  });

program.command("upgrade")
  .option("-o, --output <dir>", "已生成的管理工程", ".")
  .option("--export <dir>", "导出到新建目录供对比，不修改业务工程")
  .action(opts => {
    try {
      upgrade(path.resolve(opts.output), I_BOOT4_VERSION, opts.export);
    } catch (error: any) {
      program.error(error.message);
    }
  });

program.command("generate").command("crud")
  .requiredOption("--table <table>", "PostgreSQL 表名")
  .option("--title <title>", "菜单标题")
  .option("--design <html>", "输出本地可视化配置页，不写业务代码")
  .option("--ai <program>", "设计时调用本机模型命令，从标准输入读取提示并输出 JSON")
  .option("--tree <column>", "树形上级列，根节点使用 NULL")
  .option("--lookup <relation>", "关联列=关联表.显示列")
  .option("--detail <relation>", "明细表.主表外键列")
  .option("--image <columns...>", "图片地址列")
  .option("--attachment <columns...>", "附件地址列")
  .option("--range <columns...>", "数值、日期或时间范围查询列")
  .option("--dict <bindings...>", "绑定字典，例如 dic_status=sys_status_code featured=sys_yes_no")
  .option("--schema <schema>", "表所在 schema", "public")
  .option("--local", "通过 dev.mjs 启动的 PostgreSQL 读取表结构")
  .option("-o, --output <dir>", "已生成的管理工程", ".")
  .action(opts => {
    try {
      if (opts.design) return designCrud(opts);
      if (opts.ai) throw new Error("--ai 只用于 --design 预览");
      generateCrud(path.resolve(opts.output), opts.table, opts.title || opts.table, opts.schema, opts.local, false, opts);
    } catch (error: any) {
      program.error(error.message);
    }
  });

// 兼容直接传参风格：支持 --package 值含点号
if (require.main === module) {
  program.parseAsync(process.argv).catch(error => program.error(error.message));
}

export { generateProject };
