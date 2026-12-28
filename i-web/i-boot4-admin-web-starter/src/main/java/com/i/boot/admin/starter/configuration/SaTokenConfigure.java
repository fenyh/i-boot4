package com.i.boot.admin.starter.configuration;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import com.i.boot.utils.constant.ExcludePathPatternsConstant;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/3/31 22:52
 * @description :
 */
@Order(2000)
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    private static final List<String> DEFAULT_EXCLUDES = Arrays.asList(
            "/sys/admin/captcha/*",
            "/sys/admin/user/login",
            "/sys/core/rsa/get",
            "/file/*",
            // actuator 不走登录态校验，由 ActuatorBasicAuthFilter 的 Basic 认证接管
            // （SBA Server 通过客户端注册元数据中的凭据访问）
            "/actuator/*",
            "/actuator/**"
    );

    @Value("${i-boot.sa-token.excludes:}")
    private String extraExcludes;
    @Value("${sa-token.annotation.ignore:false}")
    private Boolean ignoreAnnotation;

    @Value("${sa-token.timeout:1800}")
    private Long timeout;

    @Value("${i-boot.file-upload.url-prefix:/sys/core/file}")
    private String fileUrlPrefix;

    // 注册拦截器
    @Override
    public void addInterceptors(final @NonNull InterceptorRegistry registry) {
        List<String> excludes = new ArrayList<>(DEFAULT_EXCLUDES);
        excludes.addAll(ExcludePathPatternsConstant.EXCLUDE_PATH_PATTERNS);
        if (extraExcludes != null && !extraExcludes.isBlank()) {
            for (String path : extraExcludes.split(",")) {
                path = path.trim();
                if (!path.isEmpty()) {
                    excludes.add(path);
                }
            }
        }
        // 注册 Sa-Token 拦截器，校验规则为 StpUtil.checkLogin() 登录校验。
        registry.addInterceptor(
                        new SaInterceptor(
                                handle -> {
                                    StpUtil.checkLogin();
                                    if (timeout > 0) {
                                        StpUtil.renewTimeout(timeout);
                                    }
                                }
                        )
                                .isAnnotation(!this.ignoreAnnotation))
                .addPathPatterns("/**")
                .excludePathPatterns(excludes)
                .order(Integer.MAX_VALUE);
        if (!this.ignoreAnnotation) {
            registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkPermission("sys:file:page"))
                            .isAnnotation(false))
                    .addPathPatterns(this.fileUrlPrefix + "/page")
                    .excludePathPatterns(excludes)
                    .order(Integer.MAX_VALUE);
        }
    }
}

