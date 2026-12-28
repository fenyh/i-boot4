package com.i.boot.utils.constant;

import java.util.Arrays;
import java.util.List;

/**
 * 静态资源与文档等无需拦截处理的排除路径（去重后的统一清单）
 *
 * @author : hui
 * @date : Created in 2024/5/22 15:22
 */
public final class ExcludePathPatternsConstant {

    /**
     * 单层静态资源后缀（Spring PathMatcher 的 * 只匹配单层路径）
     */
    public static final List<String> EXCLUDE_PATH_PATTERNS = Arrays.asList(
            "/**/*.js", "/**/*.gif", "/**/*.jpg", "/**/*.png", "/**/*.css", "/**/*.ico",
            "/**/*.mp4", "/**/fonts/*", "/**/*.html", "/**/*.htm",
            "/druid/*", "/common/**", "/auth/**", "/security/**",
            "/swagger-ui.html", "/swagger-ui/**", "/doc.html",
            "/swagger-resources/**", "/configuration/security", "/configuration/ui",
            "/v3/api-docs/**", "/v2/api-docs",
            "/error", "/webjars/**",
            "/**/favicon.ico",
            "/webSocket/**"
    );

    private ExcludePathPatternsConstant() {
    }
}
