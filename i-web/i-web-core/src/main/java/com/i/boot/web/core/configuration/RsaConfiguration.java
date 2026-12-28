package com.i.boot.web.core.configuration;

import cn.hutool.crypto.asymmetric.RSA;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RSA 密钥装配：
 * 1，优先取业务侧通过 {@link RsaSecretParamProvider} 提供的密钥（如数据库系统参数 secret_rsa）
 * 2，如未提供，则使用 yml 中配置的
 * 3，如未配置，则为当前进程生成临时密钥
 *
 * @author : hui
 * date : 2026/8/23
 */
@Configuration
public class RsaConfiguration {

    @Bean
    public RSA rsa(RsaKeyProperties rsaKeyProperties,
                   ObjectProvider<RsaSecretParamProvider> secretProvider) {
        RsaSecretParam secret = secretProvider.stream()
                .map(RsaSecretParamProvider::provide)
                .flatMap(java.util.Optional::stream)
                .filter(p -> p.privateKey() != null && p.publicKey() != null)
                .findFirst()
                .orElse(null);
        if (secret != null) {
            //优先取业务侧提供的RSA秘钥
            return new RSA(secret.privateKey(), secret.publicKey());
        }
        if (rsaKeyProperties.getPrivateKey() == null && rsaKeyProperties.getPublicKey() == null) {
            var keys = cn.hutool.crypto.SecureUtil.generateKeyPair("RSA", 2048);
            return new RSA(keys.getPrivate(), keys.getPublic());
        }
        return new RSA(rsaKeyProperties.getPrivateKey(), rsaKeyProperties.getPublicKey());
    }
}
