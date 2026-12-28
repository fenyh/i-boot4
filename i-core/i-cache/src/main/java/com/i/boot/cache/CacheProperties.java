package com.i.boot.cache;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 缓存配置属性
 *
 * @author : hui
 * date : 2026/4/3
 */
@Data
@ConfigurationProperties(prefix = "i-boot.cache")
public class CacheProperties {

    /**
     * 缓存类型：caffeine, redis
     */
    private String type = "redis";

    /**
     * Caffeine 缓存最大容量（仅对 Caffeine 有效）
     */
    private Long maximumSize = 10000L;

    /**
     * 是否启用统计信息
     */
    private Boolean enableStats = false;
}
