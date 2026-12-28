package com.i.boot.web.core.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Actuator 安全装配：为 /actuator/** 启用 HTTP Basic 认证。
 * <p>
 * 登录态校验(sa-token)与端点认证(Basic)职责分离：
 * sa-token 侧继续排除 /actuator/**，本过滤器负责端点认证；
 * Spring Boot Admin Server 轮询时使用客户端注册元数据中的凭据，不受影响。
 *
 * @author : hui
 * date : 2026/8/23
 */
@Configuration(proxyBeanMethods = false)
public class ActuatorSecurityConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "i-boot.actuator.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<ActuatorBasicAuthFilter> actuatorBasicAuthFilter(ActuatorAuthProperties properties) {
        FilterRegistrationBean<ActuatorBasicAuthFilter> registration =
                new FilterRegistrationBean<>(new ActuatorBasicAuthFilter(properties));
        registration.addUrlPatterns("/actuator/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        registration.setName("actuatorBasicAuthFilter");
        return registration;
    }
}
