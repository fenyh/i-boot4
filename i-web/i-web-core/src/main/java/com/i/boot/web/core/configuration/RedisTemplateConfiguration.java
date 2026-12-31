package com.i.boot.web.core.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * RedisTemplate 配置，仅在 Redis 缓存模式下生效。
 * <p>
 * GenericJacksonJsonRedisSerializer 内部使用 com.fasterxml.jackson（由 spring-data-redis 传递引入），
 * 与 REST API 层使用的 tools.jackson 3.x 互不冲突、各自独立。
 *
 * @author : hui
 * @date : Created in 2024/3/24 22:30
 */
@Configuration
@ConditionalOnClass(RedisTemplate.class)
@ConditionalOnProperty(name = "i-boot.cache.type", havingValue = "redis", matchIfMissing = true)
public class RedisTemplateConfiguration {

    @Bean("redisTemplate")
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        GenericJacksonJsonRedisSerializer jsonSerializer = GenericJacksonJsonRedisSerializer.create(
                GenericJacksonJsonRedisSerializer.GenericJacksonJsonRedisSerializerBuilder::enableUnsafeDefaultTyping);
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringRedisSerializer);
        template.setHashKeySerializer(stringRedisSerializer);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        template.afterPropertiesSet();
        return template;
    }
}
