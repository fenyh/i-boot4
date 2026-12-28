package com.i.boot.web.core.configuration;

import java.util.Optional;

/**
 * RSA 密钥来源扩展点：由业务模块按需实现并注册为 Spring Bean，
 * web-core 不直接依赖任何业务 Service。
 *
 * @author : hui
 * date : 2026/8/23
 */
public interface RsaSecretParamProvider {

    /**
     * 提供外部配置的 RSA 密钥（如数据库系统参数 secret_rsa），无则返回 empty
     *
     * @return 密钥参数
     */
    Optional<RsaSecretParam> provide();
}
