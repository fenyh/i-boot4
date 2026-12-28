package com.i.boot.cache;

import com.i.boot.cache.caffeine.CaffeineCache;
import com.i.boot.cache.redis.RedisCache;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

/**
 * 缓存配置类，根据条件选择合适的缓存实现
 *
 * @author : hui
 * @date : Created in 2024/11/8 15:00
 */
@Configuration
@EnableConfigurationProperties(CacheProperties.class)
public class CacheConfiguration {

    private static final Set<String> SUPPORTED_CACHE_TYPES = Set.of("redis", "caffeine");

    private final CacheProperties cacheProperties;

    public CacheConfiguration(CacheProperties cacheProperties) {
        this.cacheProperties = cacheProperties;
        if (!SUPPORTED_CACHE_TYPES.contains(cacheProperties.getType())) {
            throw new IllegalArgumentException("不支持的缓存类型: " + cacheProperties.getType()
                    + "，仅支持 redis/caffeine");
        }
    }

    @Bean("iCache")
    @ConditionalOnProperty(name = "i-boot.cache.type", havingValue = "caffeine", matchIfMissing = false)
    public Cache caffeineCache() {
        return new CaffeineCache(cacheProperties.getMaximumSize(), cacheProperties.getEnableStats());
    }

    @Bean("iCache")
    @ConditionalOnProperty(name = "i-boot.cache.type", havingValue = "redis", matchIfMissing = true)
    public Cache redisCache() {
        return new RedisCache();
    }
}
