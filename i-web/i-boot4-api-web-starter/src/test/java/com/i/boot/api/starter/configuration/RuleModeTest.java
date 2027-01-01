package com.i.boot.api.starter.configuration;

import com.i.boot.api.starter.limit.LocalRateLimitAspect;
import com.i.boot.api.starter.limit.RedissonRateLimitAspect;
import com.i.boot.api.starter.service.impl.LocalRateLimitRuleLoader;
import com.i.boot.api.starter.service.impl.LocalSentinelHotAndOutRuleLoader;
import com.i.boot.api.starter.service.impl.SysRateLimitRuleLoadOrRefreshSubscriber;
import com.i.boot.api.starter.service.impl.SysSentinelHotAndOutRuleLoadOrRefreshRefreshSubscriber;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RuleModeTest {
    private static final Class<?>[] COMPONENTS = {
            LocalRateLimitAspect.class, RedissonRateLimitAspect.class,
            LocalRateLimitRuleLoader.class, SysRateLimitRuleLoadOrRefreshSubscriber.class,
            LocalSentinelHotAndOutRuleLoader.class, SysSentinelHotAndOutRuleLoadOrRefreshRefreshSubscriber.class
    };

    @Test
    void followsCacheWhenModesAreMissing() {
        assertEquals(Set.of(LocalRateLimitAspect.class, LocalRateLimitRuleLoader.class,
                LocalSentinelHotAndOutRuleLoader.class), registered(Map.of("i-boot.cache.type", "caffeine")));
        var redis = Set.of(RedissonRateLimitAspect.class, SysRateLimitRuleLoadOrRefreshSubscriber.class,
                SysSentinelHotAndOutRuleLoadOrRefreshRefreshSubscriber.class);
        assertEquals(redis, registered(Map.of("i-boot.cache.type", "redis")));
        assertEquals(Set.of(LocalRateLimitAspect.class, LocalRateLimitRuleLoader.class,
                LocalSentinelHotAndOutRuleLoader.class), registered(Map.of()));
    }

    @Test
    void explicitModesOverrideCacheIndependently() {
        assertEquals(Set.of(LocalRateLimitAspect.class, LocalRateLimitRuleLoader.class,
                SysSentinelHotAndOutRuleLoadOrRefreshRefreshSubscriber.class),
                registered(Map.of("i-boot.cache.type", "redis", "i-boot.rate.limit.type", "sentinel")));
        assertEquals(Set.of(RedissonRateLimitAspect.class, SysRateLimitRuleLoadOrRefreshSubscriber.class,
                LocalSentinelHotAndOutRuleLoader.class),
                registered(Map.of("i-boot.cache.type", "caffeine", "i-boot.rate.limit.type", "redis")));
        assertEquals(Set.of(RedissonRateLimitAspect.class, SysRateLimitRuleLoadOrRefreshSubscriber.class,
                LocalSentinelHotAndOutRuleLoader.class),
                registered(Map.of("i-boot.cache.type", "redis", "i-boot.rate.hot.type", "sentinel")));
    }

    private Set<Class<?>> registered(Map<String, Object> properties) {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", properties));
            context.register(COMPONENTS);
            return Stream.of(COMPONENTS)
                    .filter(type -> context.getBeanFactory().getBeanNamesForType(type).length > 0)
                    .collect(Collectors.toSet());
        }
    }
}
