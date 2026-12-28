package com.i.boot.service.monitor;

import cn.dev33.satoken.httpauth.basic.SaHttpBasicUtil;
import cn.dev33.satoken.interceptor.SaInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author : hui
 * @date : Created in 2024/5/9 10:18
 * @description :
 */
@Order()
@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration implements WebMvcConfigurer {

    @Value("iboot:${SBA_PASSWORD}")
    private String userNameAndPassword;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器，校验规则为 StpUtil.checkLogin() 登录校验。
        registry.addInterceptor(
                        new SaInterceptor(handle -> SaHttpBasicUtil.check(userNameAndPassword)))
                .addPathPatterns("/**");
    }

}
