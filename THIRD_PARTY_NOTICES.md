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
