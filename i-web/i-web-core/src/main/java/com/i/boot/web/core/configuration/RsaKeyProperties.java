package com.i.boot.web.core.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author : hui
 * @date : Created in 2024/3/29 23:19
 * @description :
 * 1，注入RSA方式，或优先取数据库中系统参数配置中的secret_rsa，如未配置，
 * 2，则使用yml中配置的，
 * 3，如未配置，则生成进程级密钥
 */
@Component
@ConfigurationProperties(value = "u.rsa")
@Data
public class RsaKeyProperties {

    private String privateKey;

    private String publicKey;

}
