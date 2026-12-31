package com.i.boot.cache;

import com.i.boot.cache.caffeine.CaffeineCache;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CacheConfigurationTest {

    @EnableCache
    static class Application {
    }

    @Test
    void caffeineStartsWithoutRedisAndExposesOneCache() {
        try (var context = contextWithType("caffeine")) {
            context.refresh();
            var cache = context.getBean(Cache.class);
            assertSame(cache, context.getBean("iCache"));
            assertInstanceOf(CaffeineCache.class, cache);
            cache.setString("item", "stored");
            assertEquals("stored", cache.getString("item"));
        }
    }

    @Test
    void unsupportedCacheFailsAtStartup() {
        try (var context = contextWithType("unknown")) {
            var error = assertThrows(BeanCreationException.class, context::refresh);
            assertInstanceOf(IllegalArgumentException.class, error.getMostSpecificCause());
            assertTrue(error.getMostSpecificCause().getMessage().contains("unknown"));
        }
    }

    private AnnotationConfigApplicationContext contextWithType(String type) {
        var context = new AnnotationConfigApplicationContext();
        context.getEnvironment().getPropertySources().addFirst(
                new MapPropertySource("test", Map.of("i-boot.cache.type", type)));
        context.register(Application.class);
        return context;
    }
}
