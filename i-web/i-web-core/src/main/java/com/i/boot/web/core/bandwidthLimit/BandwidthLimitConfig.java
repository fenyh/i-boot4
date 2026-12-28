package com.i.boot.web.core.bandwidthLimit;

import com.i.boot.utils.constant.ExcludePathPatternsConstant;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 带宽限速配置类
 */
@Configuration
public class BandwidthLimitConfig implements WebMvcConfigurer {

    private BandwidthLimitInterceptor bandwidthLimitInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(bandwidthLimitInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(ExcludePathPatternsConstant.EXCLUDE_PATH_PATTERNS);
    }

    @Bean
    public BandwidthLimitInterceptor bandwidthLimitInterceptor() {
        if (bandwidthLimitInterceptor == null) {
            bandwidthLimitInterceptor = new BandwidthLimitInterceptor();
        }
        return bandwidthLimitInterceptor;
    }

    @Bean
    public BandwidthLimitManager bandwidthLimitManager() {
        return new BandwidthLimitManager();
    }
}