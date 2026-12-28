package com.i.boot.web.core.configuration;

/**
 * RSA 密钥参数（供业务侧提供数据库等外部来源的密钥）
 *
 * @param privateKey 私钥
 * @param publicKey  公钥
 * @author : hui
 * date : 2026/8/23
 */
public record RsaSecretParam(String privateKey, String publicKey) {
}
