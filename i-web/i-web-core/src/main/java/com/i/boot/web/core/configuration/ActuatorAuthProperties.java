package com.i.boot.web.core.configuration;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Actuator 端点 Basic 认证配置
 * <p>
 * 生产环境建议通过环境变量覆盖明文默认值。
 *
 * @author : hui
 * date : 2026/8/23
 */
@Data
@Component
@ConfigurationProperties(value = "i-boot.actuator.auth")
public class ActuatorAuthProperties {

    /**
     * 是否启用 actuator Basic 认证，默认开启
     */
    private boolean enabled = true;

    private String username;

    private String password;

    @PostConstruct
    public void validate() {
        if (enabled && (!StringUtils.hasText(username) || !StringUtils.hasText(password))) {
            throw new IllegalStateException(
                    "i-boot.actuator.auth 已启用但未配置 username/password，请补充配置或设置 i-boot.actuator.auth.enabled=false");
        }
    }
}
