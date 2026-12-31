# 第三方组件和数据

项目源码使用 Apache-2.0。构建过程中 Maven 和 pnpm 下载的第三方依赖分别适用各自许可证。分发包含依赖的 JAR、前端构建产物或镜像时，按实际版本保留对应版权和许可声明。

| 内容 | 版本和来源 |
| --- | --- |
| Spring Boot、MyBatis-Flex、Sa-Token、Hutool、ip2region 等 Java 依赖 | [根 POM](pom.xml) 与子模块 POM |
| Vue、Ant Design Vue、Vite 等管理端依赖 | [管理端锁文件](i-ui/pnpm-lock.yaml) |
| CLI 及其编译依赖 | [CLI 锁文件](i-tools/i-boot4-initializr/pnpm-lock.yaml) |
| PostgreSQL、Redis 开发镜像 | [开发环境配置](i-tools/i-boot4-initializr/templates/dev/compose.dev.yml) |

仓库不附带 IP 归属地数据库。需要该功能时，自备已获授权且与查询库兼容的 ip2region_v4.xdb 和 ip2region_v6.xdb，放到应用 classpath 根目录。两份数据缺失任一份时，日志中的归属地显示为未知。

区划数据仅为演示。根据业务需要在自己的工程中新增 Flyway 迁移导入区划，保留数据来源和使用授权。

以下是 1.0.3-i 根 POM 管理的组件和管理端、CLI 的直接依赖，按 Maven POM 与 npm 包元数据整理。各应用实际引入的组件可能不同，清单不含完整传递依赖。

## Java 版本管理（[pom.xml](pom.xml)）

| 坐标 | 版本 | 许可声明 |
| --- | --- | --- |
| org.assertj:assertj-core | 4.0.0-M1 | Apache-2.0 |
| com.mybatis-flex:mybatis-flex-spring-boot4-starter | 1.11.8 | The Apache Software License, Version 2.0 |
| org.projectlombok:lombok | 1.18.46 | The MIT License |
| cn.hutool:hutool-all | 5.8.47 | Mulan Permissive Software License，Version 2 |
| cn.hutool:hutool-bom | 5.8.47 | Mulan Permissive Software License，Version 2 |
| com.alibaba:transmittable-thread-local | 2.14.5 | Apache 2 |
| org.slf4j:slf4j-api | 2.0.18 | MIT |
| org.dromara.x-file-storage:x-file-storage-spring | 2.3.0 | The Apache Software License, Version 2.0 |
| commons-io:commons-io | 2.22.0 | Apache-2.0 |
| org.apache.tika:tika-core | 3.3.2 | Apache-2.0 |
| com.github.stuxuhai:jpinyin | 1.1.8 | The GNU General Public License v3.0 |
| org.lionsoul:ip2region | 3.3.7 | The Apache Software License, Version 2.0 |
| com.github.oshi:oshi-core | 7.5.0 | MIT |
| com.github.f4b6a3:uuid-creator | 6.1.1 | MIT License |
| com.yomahub:liteflow-spring-boot-starter | 2.16.1.3 | Apache-2.0 |
| commons-beanutils:commons-beanutils | 1.11.0 | 待核实 |
| com.ibeetl:beetl-springboot-starter-jdk17 | 3.21.2.RELEASE | BSD License |
| com.googlecode.aviator:aviator | 5.4.4 | GNU LESSER GENERAL PUBLIC LICENSE |
| cn.idev.excel:fastexcel | 1.3.0 | Apache License, Version 2.0 |
| com.github.whvcse:easy-captcha | 1.6.2 | The Apache Software License, Version 2.0 |
| org.dromara.sms4j:sms4j-spring-boot-starter | 3.3.5 | Apache 2 |
| org.dromara.sms4j:sms4j-email-jakarta-core | 3.3.5 | Apache 2 |
| io.netty:netty-all | 4.2.17.Final | 待核实 |
| org.mybatis.spring.boot:mybatis-spring-boot-starter | 4.1.0 | Apache License, Version 2.0 |
| org.postgresql:postgresql | 42.7.13 | BSD-2-Clause |
| com.dtflys.forest:forest-spring-boot3-starter | 1.8.0 | The MIT License (MIT) |
| com.squareup.okio:okio | 3.18.1 | The Apache Software License, Version 2.0 |
| com.squareup.okhttp3:okhttp | 5.5.0 | The Apache Software License, Version 2.0 |
| org.springdoc:springdoc-openapi-starter-webmvc-ui | 3.1.0 | The Apache License, Version 2.0 |
| com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter | 4.5.0 | The Apache Software License, Version 2.0 |
| org.dromara.x-easypdf:x-easypdf-pdfbox | 3.2.1 | Mulan Permissive Software License，Version 2 (Mulan PSL v2) |
| de.codecentric:spring-boot-admin-starter-server | 4.1.2 | Apache License, Version 2.0 |
| de.codecentric:spring-boot-admin-starter-client | 4.1.2 | Apache License, Version 2.0 |
| tools.jackson.core:jackson-core | 3.2.2 | The Apache Software License, Version 2.0 |
| com.fasterxml.jackson.core:jackson-annotations | 2.22 | The Apache Software License, Version 2.0 |
| tools.jackson.core:jackson-databind | 3.2.2 | The Apache Software License, Version 2.0 |
| tools.jackson.dataformat:jackson-dataformat-yaml | 3.2.2 | 待核实 |
| tools.jackson.module:jackson-module-jsonSchema | 3.2.2 | 待核实 |
| com.microsoft.onnxruntime:onnxruntime | 1.29.0 | MIT License |
| ai.djl.mxnet:mxnet-engine | 0.36.0 | The Apache License, Version 2.0 |
| ai.djl.opencv:opencv | 0.36.0 | The Apache License, Version 2.0 |
| ai.djl:api | 0.36.0 | The Apache License, Version 2.0 |
| org.springframework.ai:spring-ai-starter-model-openai | 2.0.1 | Apache 2.0 |
| org.springframework.ai:spring-ai-client-chat | 2.0.1 | Apache 2.0 |
| org.springframework.ai:spring-ai-autoconfigure-model-chat-client | 2.0.1 | Apache 2.0 |
| cn.dev33:sa-token-spring-boot4-starter | 1.46.0 | Apache 2 |
| cn.dev33:sa-token-redisson-spring-boot-starter | 1.46.0 | Apache 2 |
| com.github.ben-manes.caffeine:caffeine | 3.2.4 | Apache License, Version 2.0 |
| org.redisson:redisson | 4.7.0 | Apache v2 |
| org.redisson:redisson-spring-boot-starter | 4.7.0 | Apache v2 |
| com.github.ulisesbocchio:jasypt-spring-boot-starter | 4.0.4 | MIT License |
| com.baomidou:lock4j-redisson-spring-boot-starter | 2.2.7 | Apache License, Version 2.0 |
| com.baomidou:lock4j-core | 2.2.7 | Apache License, Version 2.0 |
| com.alibaba.csp:sentinel-parameter-flow-control | 1.8.10 | Apache License, Version 2.0 |
| com.alibaba.csp:sentinel-core | 1.8.10 | Apache License, Version 2.0 |
| io.github.resilience4j:resilience4j-spring-boot4 | 2.4.0 | Apache-2.0 |
| org.aspectj:aspectjtools | 1.9.25.1 | Eclipse Public License - v 2.0 |
| eu.bitwalker:UserAgentUtils | 1.21 | New BSD License |
| org.flywaydb:flyway-core | 13.3.0 | Apache License, Version 2.0 |
| org.flywaydb:flyway-database-postgresql | 13.3.0 | Apache License, Version 2.0 |
| cn.zlinchuan:ds-core | 1.0.1 | The Apache License, Version 2.0 |
| jakarta.validation:jakarta.validation-api | 3.1.1 | Apache License 2.0 |
| org.bouncycastle:bcpkix-jdk18on | 1.84 | Bouncy Castle Licence |

## [i-ui](i-ui/pnpm-lock.yaml)

| 包 | 版本 | 许可声明 |
| --- | --- | --- |
| @ant-design/icons-vue | 7.0.1 | MIT |
| ant-design-vue | 4.2.6 | MIT |
| axios | 1.19.0 | MIT |
| jsencrypt | 3.5.4 | MIT |
| pinia | 2.3.1 | MIT |
| vue | 3.5.41 | MIT |
| vue-router | 4.6.4 | MIT |
| @vitejs/plugin-vue | 5.2.4 | MIT |
| @vue/test-utils | 2.4.11 | MIT |
| jsdom | 24.1.3 | MIT |
| typescript | 5.9.3 | Apache-2.0 |
| vite | 5.4.21 | MIT |
| vitest | 1.6.1 | MIT |
| vue-tsc | 2.2.12 | MIT |

## [i-boot4-initializr](i-tools/i-boot4-initializr/pnpm-lock.yaml)

| 包 | 版本 | 许可声明 |
| --- | --- | --- |
| commander | 12.1.0 | MIT |
| @types/node | 22.20.1 | MIT |
| typescript | 5.9.3 | Apache-2.0 |
