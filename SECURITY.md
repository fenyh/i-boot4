# 安全反馈

请通过 GitHub 仓库的 Security → Report a vulnerability 私下报告安全问题。入口尚未开放时，请在 Issue 中仅请求维护者提供私密联系方式。

请提供版本、影响范围、复现条件和脱敏日志。不要公开真实凭据、客户数据或未修复问题的利用细节。

管理端在空库首次迁移时生成独立的 RSA 密钥对，并读取 IBOOT_ADMIN_PASSWORD。请保护数据库与备份，勿将开发环境变量文件提交到版本库。JASYPT_PRIVATE_KEY 仅用于另行加密的配置，和登录密钥分开管理。
